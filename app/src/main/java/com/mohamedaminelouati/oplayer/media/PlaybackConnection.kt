package com.mohamedaminelouati.oplayer.media

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.mohamedaminelouati.oplayer.service.PlaybackService
import com.mohamedaminelouati.oplayer.util.MediaUtils
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import androidx.media3.common.util.UnstableApi
import com.mohamedaminelouati.oplayer.data.RecentPlayback
import com.mohamedaminelouati.oplayer.data.ThemePreferences
import com.mohamedaminelouati.oplayer.data.repository.PlaybackRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val FADE_STEPS = 9
private const val FADE_STEP_MILLIS = 20L

@Singleton
class PlaybackConnection @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playbackRepository: PlaybackRepository,
    private val themePreferences: ThemePreferences,
    private val appDao: com.mohamedaminelouati.oplayer.data.AppDao
) {
    private var lastStatUri: String? = null
    private var lastStatAt = 0L
    private val statsDedupeMs = 3_000L

    @androidx.annotation.OptIn(UnstableApi::class)
    private val _mediaController = MutableStateFlow<MediaController?>(null)
    @androidx.annotation.OptIn(UnstableApi::class)
    val mediaController = _mediaController.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentMediaItem = MutableStateFlow<MediaItem?>(null)
    val currentMediaItem = _currentMediaItem.asStateFlow()

    private val _repeatMode = MutableStateFlow(PlayerRepeatMode.OFF)
    val repeatMode = _repeatMode.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled = _shuffleEnabled.asStateFlow()

    private val _livePlaybackProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val livePlaybackProgress = _livePlaybackProgress.asStateFlow()

    private val _skipSilenceEnabled = MutableStateFlow(false)
    val skipSilenceEnabled = _skipSilenceEnabled.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var progressJob: Job? = null
    private var volumeFadeJob: Job? = null

    init {
        scope.launch {
            themePreferences.skipSilenceEnabled.collect { enabled ->
                _skipSilenceEnabled.value = enabled
            }
        }
    }

    private var repetitionCounter = 0

    @androidx.annotation.OptIn(UnstableApi::class)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    
    private var isInitializing = false
    private val pendingActions = mutableListOf<() -> Unit>()

    @androidx.annotation.OptIn(UnstableApi::class)
    fun ensureController() {
        initializeController()
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    private fun initializeController(onInitialized: (() -> Unit)? = null) {
        if (_mediaController.value != null) {
            onInitialized?.invoke()
            return
        }
        if (onInitialized != null) {
            pendingActions.add(onInitialized)
        }
        if (isInitializing) return
        isInitializing = true

        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken)
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    runCatching { controller.release() }
                    _mediaController.value = null
                    controllerFuture = null
                    isInitializing = false
                }
            })
            .buildAsync()
        controllerFuture?.addListener({
            val controller = try {
                controllerFuture?.get()
            } catch (t: Throwable) {
                null
            }
            if (controller == null) {
                controllerFuture = null
                isInitializing = false
                pendingActions.clear()
                return@addListener
            }
            _mediaController.value = controller
            _isPlaying.value = controller.isPlaying
            _currentMediaItem.value = controller.currentMediaItem
            applyExoRepeatMode(controller, _repeatMode.value)
            if (controller.isPlaying) {
                startProgressUpdates()
            }
            
            controller.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                    if (isPlaying) {
                        startProgressUpdates()
                        saveCurrentProgress()
                    } else {
                        stopProgressUpdates()
                        saveCurrentProgress()
                    }
                }

                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    if (!playWhenReady) {
                        saveCurrentProgress()
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val previousItem = _currentMediaItem.value
                    val previousUri = previousItem?.localConfiguration?.uri?.toString() ?: previousItem?.mediaId
                    val currentUri = mediaItem?.localConfiguration?.uri?.toString() ?: mediaItem?.mediaId
                    _currentMediaItem.value = mediaItem

                    val isSameItem = previousUri != null && currentUri != null && previousUri == currentUri
                    if (!isSameItem) {
                        repetitionCounter = 0
                    }

                    val mode = _repeatMode.value
                    if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) {
                        if (mode.targetRepeats > 0) {
                            repetitionCounter++
                            if (repetitionCounter >= mode.targetRepeats) {
                                controller.repeatMode = Player.REPEAT_MODE_OFF
                                _repeatMode.value = PlayerRepeatMode.OFF
                                repetitionCounter = 0
                            }
                        }
                    } else if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                        repetitionCounter = 0
                        if (mode.targetRepeats > 0) {
                            controller.repeatMode = Player.REPEAT_MODE_OFF
                            _repeatMode.value = PlayerRepeatMode.OFF
                        }
                    }

                    scope.launch {
                        val persistedSkipSilence = themePreferences.skipSilenceEnabled.first()
                        if (_skipSilenceEnabled.value != persistedSkipSilence) {
                            setSkipSilenceEnabled(persistedSkipSilence, persist = false)
                        }
                    }

                    if (previousUri != null) {
                        val queueItem = _currentQueue.value.find { it.uri == previousUri }
                        if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                            val dur = queueItem?.duration ?: 0L
                            _livePlaybackProgress.value = _livePlaybackProgress.value + (previousUri to 1.0f)
                            saveCompletedItem(previousUri, dur, queueItem)
                        } else {
                            saveCurrentProgress(targetUri = previousUri)
                        }
                    }

                    if (currentUri != null) {
                        val queueItem = _currentQueue.value.find { it.uri == currentUri }
                        val isVideo = queueItem?.isVideo ?: (mediaItem?.let { MediaUtils.isVideoMediaItem(it) } ?: false)
                        val stableUri = mediaItem?.mediaId
                            ?.takeIf { it.startsWith("vaulttube://") }
                            ?: currentUri.takeUnless {
                                it.startsWith("vaulttube-merge://") || it.startsWith("http://") || it.startsWith("https://")
                            }
                            ?: mediaItem?.mediaId
                            ?: currentUri
                        recordItemStarted(
                            uri = stableUri,
                            position = controller.currentPosition.coerceAtLeast(0L),
                            duration = queueItem?.duration ?: controller.duration.coerceAtLeast(0L),
                            isVideo = isVideo,
                            title = queueItem?.title ?: mediaItem?.mediaMetadata?.title?.toString(),
                            artist = queueItem?.artist ?: mediaItem?.mediaMetadata?.artist?.toString()
                        )
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        saveCurrentProgress()
                    } else if (playbackState == Player.STATE_ENDED) {
                        val currentUri = _currentMediaItem.value?.localConfiguration?.uri?.toString() ?: _currentMediaItem.value?.mediaId
                        if (currentUri != null) {
                            val dur = controller.duration.coerceAtLeast(0L)
                            val queueItem = _currentQueue.value.find { it.uri == currentUri }
                            _livePlaybackProgress.value = _livePlaybackProgress.value + (currentUri to 1.0f)
                            saveCompletedItem(currentUri, dur, queueItem)
                        }
                    }
                }

                override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                    val count = controller.mediaItemCount
                    if (count == 0) {
                        if (_currentQueue.value.isNotEmpty()) {
                            _currentQueue.value = emptyList()
                        }
                        return
                    }
                    val currentList = _currentQueue.value
                    val uriMap = currentList.associateBy { it.uri }
                    val syncedQueue = (0 until count).mapNotNull { i ->
                        val item = controller.getMediaItemAt(i)
                        val uriStr = item.localConfiguration?.uri?.toString() ?: item.mediaId
                        uriMap[uriStr] ?: currentList.find { Uri.decode(it.uri) == Uri.decode(uriStr) }
                    }
                    if (syncedQueue.isNotEmpty() && syncedQueue != currentList) {
                        _currentQueue.value = syncedQueue
                    }
                }
            })
            
            isInitializing = false
            val actionsToRun = pendingActions.toList()
            pendingActions.clear()
            actionsToRun.forEach { it.invoke() }
        }, MoreExecutors.directExecutor())
    }

    private fun applyExoRepeatMode(controller: MediaController, mode: PlayerRepeatMode) {
        when (mode) {
            PlayerRepeatMode.OFF -> controller.repeatMode = Player.REPEAT_MODE_OFF
            PlayerRepeatMode.ONE,
            PlayerRepeatMode.TWO,
            PlayerRepeatMode.THREE -> controller.repeatMode = Player.REPEAT_MODE_ONE
            PlayerRepeatMode.ALL -> controller.repeatMode = Player.REPEAT_MODE_ALL
        }
    }

    fun setShuffleEnabled(enabled: Boolean) {
        _shuffleEnabled.value = enabled
        _mediaController.value?.shuffleModeEnabled = enabled
    }

    fun cycleRepeatMode() {
        val nextMode = _repeatMode.value.next()
        setRepeatMode(nextMode)
    }

    fun setRepeatMode(mode: PlayerRepeatMode) {
        _repeatMode.value = mode
        repetitionCounter = 0
        val controller = _mediaController.value ?: return
        applyExoRepeatMode(controller, mode)
        if (mode.isActive && controller.playbackState == Player.STATE_ENDED) {
            controller.seekTo(0L)
            controller.play()
        }
    }

    fun play() {
        val controller = _mediaController.value ?: return
        if (controller.playbackState == Player.STATE_ENDED) {
            controller.seekTo(0L)
        }
        volumeFadeJob?.cancel()
        controller.volume = 0f
        controller.play()
        volumeFadeJob = scope.launch {
            repeat(FADE_STEPS) { step ->
                delay(FADE_STEP_MILLIS)
                controller.volume = (step + 1).toFloat() / FADE_STEPS
            }
        }
    }

    fun pause() {
        val controller = _mediaController.value ?: return
        volumeFadeJob?.cancel()
        volumeFadeJob = scope.launch {
            repeat(FADE_STEPS) { step ->
                controller.volume = 1f - (step + 1).toFloat() / FADE_STEPS
                delay(FADE_STEP_MILLIS)
            }
            controller.pause()
            controller.volume = 1f
        }
    }
    fun stop() = _mediaController.value?.stop()

    /** Inserta un medio justo después del actual (VT-280). */
    fun enqueueNext(uri: String, title: String, isVideo: Boolean) {
        val controller = _mediaController.value ?: return
        val index = (controller.currentMediaItemIndex + 1)
            .coerceIn(0, controller.mediaItemCount)
        controller.addMediaItem(index, buildQueueItem(uri, title, isVideo))
    }

    /** Añade un medio al final de la cola (VT-280). */
    fun enqueueEnd(uri: String, title: String, isVideo: Boolean) {
        val controller = _mediaController.value ?: return
        controller.addMediaItem(buildQueueItem(uri, title, isVideo))
    }

    private fun buildQueueItem(uri: String, title: String, isVideo: Boolean): MediaItem {
        val metadata = androidx.media3.common.MediaMetadata.Builder()
            .setTitle(title)
            .setMediaType(
                if (isVideo) {
                    androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO
                } else {
                    androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC
                },
            )
            .build()
        return MediaItem.Builder()
            .setUri(uri)
            .setMediaId(uri)
            .setMimeType(if (isVideo) "video/*" else "audio/*")
            .setMediaMetadata(metadata)
            .build()
    }

    /**
     * Reproduce un enlace remoto (YouTube) usando el mismo servicio Media3.
     * Inicializa el controlador si aún no existe.
     */
    @androidx.annotation.OptIn(UnstableApi::class)
    fun playRemote(
        url: String,
        title: String? = null,
        artist: String? = null,
        artworkUrl: String? = null,
        mediaId: String? = null,
        isVideo: Boolean = false,
    ) {
        initializeController {
            val controller = _mediaController.value ?: return@initializeController
            val metadata = MediaMetadata.Builder().apply {
                title?.let { setTitle(it) }
                artist?.let { setArtist(it) }
                artworkUrl?.let { setArtworkUri(Uri.parse(it)) }
                setIsPlayable(true)
                setMediaType(if (isVideo) MediaMetadata.MEDIA_TYPE_VIDEO else MediaMetadata.MEDIA_TYPE_MUSIC)
            }.build()
            val item = MediaItem.Builder()
                .setUri(url)
                .setMimeType(if (isVideo) "video/*" else "audio/*")
                .setMediaId(mediaId ?: url)
                .setMediaMetadata(metadata)
                .build()
            controller.setMediaItem(item)
            controller.prepare()
            controller.play()
        }
    }

    /**
     * Reproduce una lista remota completa (YouTube / YouTube Music) con cola
     * real: permite siguiente/anterior y al terminar pasa a la siguiente pista
     * en lugar de repetir la misma.
     */
    @androidx.annotation.OptIn(UnstableApi::class)
    fun playRemoteQueue(
        items: List<RemoteItem>,
        startIndex: Int,
        isVideo: Boolean = false,
    ) {
        if (items.isEmpty()) return
        initializeController {
            val controller = _mediaController.value ?: return@initializeController
            val mediaItems = items.map { entry ->
                val metadata = MediaMetadata.Builder().apply {
                    setTitle(entry.title)
                    entry.artist?.let { setArtist(it) }
                    entry.artworkUrl?.let { setArtworkUri(Uri.parse(it)) }
                    setIsPlayable(true)
                    setMediaType(if (isVideo) MediaMetadata.MEDIA_TYPE_VIDEO else MediaMetadata.MEDIA_TYPE_MUSIC)
                }.build()
                MediaItem.Builder()
                    .setUri(entry.url)
                    .setMimeType(if (isVideo) "video/*" else "audio/*")
                    .setMediaId(entry.mediaId ?: entry.url)
                    .setMediaMetadata(metadata)
                    .build()
            }
            val safeIndex = startIndex.coerceIn(0, mediaItems.lastIndex)
            controller.setMediaItems(mediaItems, safeIndex, 0L)
            controller.repeatMode = Player.REPEAT_MODE_OFF
            applyExoRepeatMode(controller, _repeatMode.value)
            controller.shuffleModeEnabled = _shuffleEnabled.value
            controller.prepare()
            controller.play()
        }
    }

    fun setSkipSilenceEnabled(enabled: Boolean, persist: Boolean = true) {
        _skipSilenceEnabled.value = enabled
        val controller = _mediaController.value
        if (controller != null) {
            val args = Bundle().apply { putBoolean("enabled", enabled) }
            controller.sendCustomCommand(
                SessionCommand(PlaybackService.ACTION_SET_SKIP_SILENCE, Bundle.EMPTY),
                args
            )
        }
        if (persist) {
            scope.launch {
                themePreferences.saveSkipSilenceEnabled(enabled)
            }
        }
    }

    private val _currentQueue = MutableStateFlow<List<PlaybackQueueItem>>(emptyList())
    val currentQueue = _currentQueue.asStateFlow()

    private val _playbackSource = MutableStateFlow<PlaybackSource>(PlaybackSource.None)
    val playbackSource = _playbackSource.asStateFlow()

    fun setQueue(items: List<PlaybackQueueItem>) {
        _currentQueue.value = items
    }

    fun clearQueue() {
        _currentQueue.value = emptyList()
    }

    fun clearLiveProgress() {
        _livePlaybackProgress.value = emptyMap()
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            var tickCounter = 0
            while (isActive) {
                val controller = _mediaController.value
                if (controller != null && controller.isPlaying) {
                    val uri = controller.currentMediaItem?.localConfiguration?.uri?.toString()
                        ?: controller.currentMediaItem?.mediaId
                    val duration = controller.duration
                    val position = controller.currentPosition
                    if (uri != null && duration > 0L) {
                        val progress = (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                        _livePlaybackProgress.value = _livePlaybackProgress.value + (uri to progress)
                    }
                    tickCounter++
                    if (tickCounter >= 6) {
                        tickCounter = 0
                        saveCurrentProgress()
                    }
                }
                delay(500)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    fun recordItemStarted(
        uri: String,
        position: Long = 0L,
        duration: Long = 0L,
        isVideo: Boolean = false,
        title: String? = null,
        artist: String? = null,
        size: Long = 0L
    ) {
        // MediaController solo se puede leer desde el hilo principal: se captura aqui,
        // antes de saltar a Dispatchers.IO, para no lanzar IllegalStateException.
        val artworkFromController = _mediaController.value
            ?.currentMediaItem?.mediaMetadata?.artworkUri?.toString()
        scope.launch(Dispatchers.IO) {
            if (themePreferences.isHistoryPaused.first()) return@launch
            val existing = playbackRepository.getRecentPlayback(uri)
            val queueItem = _currentQueue.value.find { it.uri == uri }
            val finalDuration = if (duration > 0L) duration else (queueItem?.duration ?: existing?.duration ?: 0L)
            val finalPos = if (position > 0L) position else (existing?.position ?: 0L)
            val resolvedIsVideo = if (isVideo) true else (queueItem?.isVideo ?: (existing?.mediaType == "video"))
            val rawTitle = title ?: queueItem?.title ?: existing?.name
            val resolvedName = MediaUtils.resolveMediaTitle(rawTitle, uri, context)
            val finalArtist = artist ?: queueItem?.artist ?: existing?.artist
            val finalSize = if (size > 0L) size else (existing?.size ?: 0L)

            val recordToSave = existing?.copy(
                position = finalPos,
                duration = finalDuration,
                lastPlayed = System.currentTimeMillis(),
                name = resolvedName
            ) ?: RecentPlayback(
                uri = uri,
                position = finalPos,
                duration = finalDuration,
                lastPlayed = System.currentTimeMillis(),
                mediaType = if (resolvedIsVideo) "video" else "audio",
                name = resolvedName,
                artist = finalArtist,
                size = finalSize
            )
            playbackRepository.saveRecentPlayback(recordToSave)

            val now = System.currentTimeMillis()
            if (uri != lastStatUri || now - lastStatAt > statsDedupeMs) {
                lastStatUri = uri
                lastStatAt = now
                val day = java.time.LocalDate.now().toString()
                val previous = appDao.getPlayStat(day, uri)
                // Caratula para las historias: la del album si es audio local,
                // la del propio item si es video o contenido remoto.
                val albumId = queueItem?.albumId
                val artworkUri = when {
                    albumId != null && albumId > 0L -> MediaUtils.albumArtUri(albumId).toString()
                    else -> artworkFromController
                } ?: previous?.artworkUri
                appDao.upsertPlayStat(
                    com.mohamedaminelouati.oplayer.data.PlayStat(
                        day = day,
                        mediaUri = uri,
                        title = resolvedName,
                        artist = finalArtist,
                        isVideo = resolvedIsVideo,
                        playCount = (previous?.playCount ?: 0) + 1,
                        durationMs = if (finalDuration > 0L) finalDuration else (previous?.durationMs ?: 0L),
                        artworkUri = artworkUri,
                        albumId = albumId ?: previous?.albumId,
                    )
                )
            }
        }
    }

    fun saveCurrentProgress(targetUri: String? = null, overridePosition: Long? = null) {
        val controller = _mediaController.value ?: return
        val currentItem = controller.currentMediaItem
        val currentUri = targetUri ?: currentItem?.localConfiguration?.uri?.toString() ?: currentItem?.mediaId ?: return
        val duration = controller.duration
        val position = overridePosition ?: controller.currentPosition

        scope.launch(Dispatchers.IO) {
            if (themePreferences.isHistoryPaused.first()) return@launch

            val queueItem = _currentQueue.value.find { it.uri == currentUri }
            val existing = playbackRepository.getRecentPlayback(currentUri)
            val finalDuration = if (duration > 0L) duration else (queueItem?.duration ?: existing?.duration ?: 0L)
            val finalPosition = position.coerceAtLeast(0L)
            val isVideo = queueItem?.isVideo ?: existing?.let { it.mediaType == "video" } ?: currentItem?.let { MediaUtils.isVideoMediaItem(it) } ?: false
            val rawTitle = queueItem?.title ?: existing?.name ?: currentItem?.mediaMetadata?.title?.toString()
            val resolvedName = MediaUtils.resolveMediaTitle(rawTitle, currentUri, context)
            val finalArtist = queueItem?.artist ?: existing?.artist ?: currentItem?.mediaMetadata?.artist?.toString()

            val recordToSave = existing?.copy(
                position = finalPosition,
                duration = finalDuration,
                lastPlayed = System.currentTimeMillis(),
                name = resolvedName
            ) ?: RecentPlayback(
                uri = currentUri,
                position = finalPosition,
                duration = finalDuration,
                lastPlayed = System.currentTimeMillis(),
                mediaType = if (isVideo) "video" else "audio",
                name = resolvedName,
                artist = finalArtist,
                size = existing?.size ?: 0L
            )
            playbackRepository.saveRecentPlayback(recordToSave)
        }
    }

    private fun saveCompletedItem(uri: String, duration: Long, queueItem: PlaybackQueueItem?) {
        scope.launch(Dispatchers.IO) {
            if (themePreferences.isHistoryPaused.first()) return@launch

            val existing = playbackRepository.getRecentPlayback(uri)
            val finalDuration = if (duration > 0L) duration else (existing?.duration ?: queueItem?.duration ?: 0L)
            val isVideo = queueItem?.isVideo ?: (existing?.mediaType == "video")
            val rawTitle = queueItem?.title ?: existing?.name
            val resolvedName = MediaUtils.resolveMediaTitle(rawTitle, uri, context)
            val finalArtist = queueItem?.artist ?: existing?.artist

            val recordToSave = existing?.copy(
                position = finalDuration,
                duration = finalDuration,
                lastPlayed = System.currentTimeMillis(),
                name = resolvedName
            ) ?: RecentPlayback(
                uri = uri,
                position = finalDuration,
                duration = finalDuration,
                lastPlayed = System.currentTimeMillis(),
                mediaType = if (isVideo) "video" else "audio",
                name = resolvedName,
                artist = finalArtist,
                size = existing?.size ?: 0L
            )
            playbackRepository.saveRecentPlayback(recordToSave)
        }
    }

    fun moveQueueItem(from: Int, to: Int, fallbackItems: List<PlaybackQueueItem>? = null) {
        val current = (_currentQueue.value.ifEmpty { fallbackItems ?: emptyList() }).toMutableList()
        if (from in current.indices && to in current.indices && from != to) {
            val item = current.removeAt(from)
            current.add(to, item)
            _currentQueue.value = current
        }
        val controller = _mediaController.value ?: return
        if (from in 0 until controller.mediaItemCount && to in 0 until controller.mediaItemCount) {
            runCatching { controller.moveMediaItem(from, to) }
        }
    }

    fun removeQueueItem(index: Int, fallbackItems: List<PlaybackQueueItem>? = null) {
        val current = (_currentQueue.value.ifEmpty { fallbackItems ?: emptyList() }).toMutableList()
        if (index in current.indices) {
            val removed = current.removeAt(index)
            _currentQueue.value = current
            val controller = _mediaController.value
            if (controller != null && index in 0 until controller.mediaItemCount) {
                val matches = controller.currentMediaItem?.mediaId == removed.uri ||
                    controller.getMediaItemAt(index).mediaId == removed.uri
                if (matches) runCatching { controller.removeMediaItem(index) }
            }
            return
        }
        val controller = _mediaController.value ?: return
        if (index in 0 until controller.mediaItemCount) {
            runCatching { controller.removeMediaItem(index) }
        }
    }

    fun removeQueueItems(uris: Collection<String>, fallbackItems: List<PlaybackQueueItem>? = null) {
        if (uris.isEmpty()) return
        val uriSet = uris.map { it.trim() }.toSet()
        val controller = _mediaController.value
        if (controller != null) {
            val count = controller.mediaItemCount
            val indicesToRemove = mutableListOf<Int>()
            for (i in 0 until count) {
                val item = controller.getMediaItemAt(i)
                val uriStr = item.localConfiguration?.uri?.toString() ?: item.mediaId
                if (uriSet.any { u -> u == uriStr || Uri.decode(u) == Uri.decode(uriStr) }) {
                    indicesToRemove.add(i)
                }
            }
            indicesToRemove.sortedDescending().forEach { idx ->
                if (idx in 0 until controller.mediaItemCount) {
                    controller.removeMediaItem(idx)
                }
            }
        }
        val current = (_currentQueue.value.ifEmpty { fallbackItems ?: emptyList() })
        _currentQueue.value = current.filterNot { qItem ->
            uriSet.any { u -> u == qItem.uri || Uri.decode(u) == Uri.decode(qItem.uri) }
        }
    }

    fun playPlaylist(
        playlistItems: List<com.mohamedaminelouati.oplayer.data.PlaylistItem>,
        startIndex: Int,
        videos: List<com.mohamedaminelouati.oplayer.data.VideoModel>,
        audios: List<com.mohamedaminelouati.oplayer.data.AudioModel>,
        startPositionMs: Long = 0L,
        videosByUri: Map<String, com.mohamedaminelouati.oplayer.data.VideoModel>? = null,
        audiosByUri: Map<String, com.mohamedaminelouati.oplayer.data.AudioModel>? = null
    ) {
        if (_mediaController.value == null) {
            initializeController { playPlaylist(playlistItems, startIndex, videos, audios, startPositionMs, videosByUri, audiosByUri) }
            return
        }
        val controller = _mediaController.value ?: return
        if (playlistItems.isEmpty()) return

        val videoIndex = videosByUri ?: videos.associateBy { it.uri.toString() }
        val audioIndex = audiosByUri ?: audios.associateBy { it.uri.toString() }

        val queueItems = playlistItems.map { item ->
            if (item.mediaType == "video") {
                val video = videoIndex[item.mediaUri]
                PlaybackQueueItem(
                    uri = item.mediaUri,
                    title = video?.name ?: item.mediaUri.substringAfterLast("/"),
                    duration = video?.duration ?: 0L,
                    isVideo = true
                )
            } else {
                val audio = audioIndex[item.mediaUri]
                PlaybackQueueItem(
                    uri = item.mediaUri,
                    title = audio?.name ?: item.mediaUri.substringAfterLast("/"),
                    duration = audio?.duration ?: 0L,
                    isVideo = false,
                    artist = audio?.artist,
                    albumId = audio?.albumId
                )
            }
        }
        val playlistId = playlistItems.firstOrNull()?.playlistId ?: -1
        _playbackSource.value = PlaybackSource.Playlist(playlistId)
        setQueue(queueItems)

        val mediaItems = playlistItems.map { item ->
            if (item.mediaType == "video") {
                val video = videoIndex[item.mediaUri]
                val title = video?.name ?: item.mediaUri.substringAfterLast("/")
                MediaItem.Builder()
                    .setUri(item.mediaUri)
                    .setMediaId(item.mediaUri)
                    .setMimeType("video/*")
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(title))
                            .setArtist("")
                            .setAlbumTitle("")
                            .setAlbumArtist("")
                            .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO)
                            .build()
                    )
                    .build()
            } else {
                val audio = audioIndex[item.mediaUri]
                val title = audio?.name ?: item.mediaUri.substringAfterLast("/")
                val albumArtUri = audio?.let { MediaUtils.albumArtUri(it.albumId) }
                MediaItem.Builder()
                    .setUri(item.mediaUri)
                    .setMediaId(item.mediaUri)
                    .setMimeType("audio/*")
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(title))
                            .setArtist(com.mohamedaminelouati.oplayer.util.MetadataCleaner.cleanArtist(audio?.artist, ""))
                            .setAlbumTitle("")
                            .setAlbumArtist("")
                            .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC)
                            .build()
                    )
                    .build()
            }
        }

        if (mediaItems.isEmpty()) return

        val safeIndex = startIndex.coerceIn(0, mediaItems.size - 1)
        val selectedItem = playlistItems[safeIndex]
        val isVideo = selectedItem.mediaType == "video"
        val video = if (isVideo) videoIndex[selectedItem.mediaUri] else null
        val audio = if (!isVideo) audioIndex[selectedItem.mediaUri] else null
        recordItemStarted(
            uri = selectedItem.mediaUri,
            position = startPositionMs,
            duration = video?.duration ?: audio?.duration ?: 0L,
            isVideo = isVideo,
            title = video?.name ?: audio?.name,
            artist = audio?.artist,
            size = video?.size ?: audio?.size ?: 0L
        )

        val clickedMediaId = mediaItems[safeIndex].mediaId
        if (controller.currentMediaItem?.mediaId == clickedMediaId) {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.playWhenReady = true
            controller.play()
            return
        }

        controller.stop()
        controller.clearMediaItems()
        controller.setMediaItems(mediaItems, safeIndex, startPositionMs)
        repetitionCounter = 0
        applyExoRepeatMode(controller, _repeatMode.value)
        controller.prepare()
        controller.playWhenReady = true
        controller.play()
    }

    fun playHistory(
        historyItems: List<com.mohamedaminelouati.oplayer.data.RecentPlayback>,
        startIndex: Int,
        videos: List<com.mohamedaminelouati.oplayer.data.VideoModel>,
        audios: List<com.mohamedaminelouati.oplayer.data.AudioModel>,
        audiosByUri: Map<String, com.mohamedaminelouati.oplayer.data.AudioModel>? = null,
        resumePosition: Boolean = true
    ) {
        if (_mediaController.value == null) {
            initializeController { playHistory(historyItems, startIndex, videos, audios, audiosByUri, resumePosition) }
            return
        }
        val controller = _mediaController.value ?: return
        if (historyItems.isEmpty()) return

        val audioIndex = audiosByUri ?: audios.associateBy { it.uri.toString() }

        val queueItems = historyItems.map { item ->
            val isVideo = item.mediaType == "video"
            val audio = if (!isVideo) audioIndex[item.uri] else null
            PlaybackQueueItem(
                uri = item.uri,
                title = item.name,
                duration = item.duration,
                isVideo = isVideo,
                artist = audio?.artist,
                albumId = audio?.albumId
            )
        }
        _playbackSource.value = PlaybackSource.History
        setQueue(queueItems)

        val mediaItems = historyItems.map { item ->
            val isVideo = item.mediaType == "video"
            if (isVideo) {
                MediaItem.Builder()
                    .setUri(item.uri)
                    .setMediaId(item.uri)
                    .setMimeType("video/*")
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(item.name))
                            .setArtist("")
                            .setAlbumTitle("")
                            .setAlbumArtist("")
                            .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO)
                            .build()
                    )
                    .build()
            } else {
                val audio = audioIndex[item.uri]
                val albumArtUri = audio?.let { MediaUtils.albumArtUri(it.albumId) }
                MediaItem.Builder()
                    .setUri(item.uri)
                    .setMediaId(item.uri)
                    .setMimeType("audio/*")
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(item.name))
                            .setArtist("")
                            .setAlbumTitle("")
                            .setAlbumArtist("")
                            .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC)
                            .build()
                    )
                    .build()
            }
        }

        if (mediaItems.isEmpty()) return

        val safeIndex = startIndex.coerceIn(0, mediaItems.size - 1)
        val selectedHistory = historyItems[safeIndex]
        val clickedMediaId = mediaItems[safeIndex].mediaId
        recordItemStarted(
            uri = selectedHistory.uri,
            position = if (resumePosition) selectedHistory.position else 0L,
            duration = selectedHistory.duration,
            isVideo = selectedHistory.mediaType == "video",
            title = selectedHistory.name,
            artist = selectedHistory.artist,
            size = selectedHistory.size
        )

        if (controller.currentMediaItem?.mediaId == clickedMediaId) {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.playWhenReady = true
            controller.play()
            return
        }

        val initialPos = if (resumePosition) selectedHistory.position.coerceAtLeast(0L) else 0L
        controller.stop()
        controller.clearMediaItems()
        controller.setMediaItems(mediaItems, safeIndex, initialPos)
        repetitionCounter = 0
        applyExoRepeatMode(controller, _repeatMode.value)
        controller.prepare()
        controller.playWhenReady = true
        controller.play()
    }

    fun playVideos(
        videos: List<com.mohamedaminelouati.oplayer.data.VideoModel>,
        startIndex: Int,
        startPositionMs: Long = 0L
    ) {
        if (_mediaController.value == null) {
            initializeController { playVideos(videos, startIndex, startPositionMs) }
            return
        }
        val controller = _mediaController.value ?: return
        if (videos.isEmpty()) return

        val queueItems = videos.map { video ->
            PlaybackQueueItem(
                uri = video.uri.toString(),
                title = video.name,
                duration = video.duration,
                isVideo = true
            )
        }
        _playbackSource.value = PlaybackSource.Folder
        setQueue(queueItems)

        val mediaItems = videos.map { video ->
            MediaItem.Builder()
                .setUri(video.uri)
                .setMediaId(video.uri.toString())
                .setMimeType("video/*")
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(video.name))
                        .setArtist("")
                        .setAlbumTitle("")
                        .setAlbumArtist("")
                        .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO)
                        .build()
                )
                .build()
        }
        val safeIndex = startIndex.coerceIn(0, mediaItems.size - 1)
        val selectedVideo = videos[safeIndex]
        val clickedMediaId = mediaItems[safeIndex].mediaId
        recordItemStarted(
            uri = selectedVideo.uri.toString(),
            position = startPositionMs,
            duration = selectedVideo.duration,
            isVideo = true,
            title = selectedVideo.name,
            size = selectedVideo.size
        )
        if (controller.currentMediaItem?.mediaId == clickedMediaId) {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.playWhenReady = true
            controller.play()
            return
        }

        controller.stop()
        controller.clearMediaItems()
        controller.setMediaItems(mediaItems, safeIndex, startPositionMs)
        repetitionCounter = 0
        applyExoRepeatMode(controller, _repeatMode.value)
        controller.prepare()
        controller.playWhenReady = true
        controller.play()
    }

    fun playAudios(
        audios: List<com.mohamedaminelouati.oplayer.data.AudioModel>,
        startIndex: Int,
        startPositionMs: Long = 0L
    ) {
        if (_mediaController.value == null) {
            initializeController { playAudios(audios, startIndex, startPositionMs) }
            return
        }
        val controller = _mediaController.value ?: return
        if (audios.isEmpty()) return

        val queueItems = audios.map { audio ->
            PlaybackQueueItem(
                uri = audio.uri.toString(),
                title = audio.name,
                duration = audio.duration,
                isVideo = false,
                artist = audio.artist,
                albumId = audio.albumId
            )
        }
        _playbackSource.value = PlaybackSource.Folder
        setQueue(queueItems)

        val mediaItems = audios.map { audio ->
            val albumArtUri = MediaUtils.albumArtUri(audio.albumId)
            MediaItem.Builder()
                .setUri(audio.uri)
                .setMediaId(audio.uri.toString())
                .setMimeType("audio/*")
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(audio.name))
                        .setArtist(com.mohamedaminelouati.oplayer.util.MetadataCleaner.cleanArtist(audio.artist, ""))
                        .setAlbumTitle("")
                        .setAlbumArtist("")
                        .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC)
                        .build()
                )
                .build()
        }
        val safeIndex = startIndex.coerceIn(0, mediaItems.size - 1)
        val selectedAudio = audios[safeIndex]
        val clickedMediaId = mediaItems[safeIndex].mediaId
        recordItemStarted(
            uri = selectedAudio.uri.toString(),
            position = startPositionMs,
            duration = selectedAudio.duration,
            isVideo = false,
            title = selectedAudio.name,
            artist = selectedAudio.artist,
            size = selectedAudio.size
        )
        if (controller.currentMediaItem?.mediaId == clickedMediaId) {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.playWhenReady = true
            controller.play()
            return
        }

        controller.stop()
        controller.clearMediaItems()
        controller.setMediaItems(mediaItems, safeIndex, startPositionMs)
        repetitionCounter = 0
        applyExoRepeatMode(controller, _repeatMode.value)
        controller.prepare()
        controller.playWhenReady = true
        controller.play()
    }

    fun playMixedMedia(
        items: List<com.mohamedaminelouati.oplayer.data.SearchMediaItem>,
        startIndex: Int,
        startPositionMs: Long = 0L
    ) {
        if (_mediaController.value == null) {
            initializeController { playMixedMedia(items, startIndex, startPositionMs) }
            return
        }
        val controller = _mediaController.value ?: return
        if (items.isEmpty()) return

        val queueItems = items.map { item ->
            val audio = (item as? com.mohamedaminelouati.oplayer.data.SearchMediaItem.Audio)?.model
            PlaybackQueueItem(
                uri = item.uri.toString(),
                title = item.name,
                duration = item.duration,
                isVideo = item.isVideo,
                artist = audio?.artist,
                albumId = audio?.albumId
            )
        }
        _playbackSource.value = PlaybackSource.Folder
        setQueue(queueItems)

        val mediaItems = items.map { item ->
            if (item.isVideo) {
                MediaItem.Builder()
                    .setUri(item.uri)
                    .setMediaId(item.uri.toString())
                    .setMimeType("video/*")
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(item.name))
                            .setArtist("")
                            .setAlbumTitle("")
                            .setAlbumArtist("")
                            .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO)
                            .build()
                    )
                    .build()
            } else {
                val audio = (item as? com.mohamedaminelouati.oplayer.data.SearchMediaItem.Audio)?.model
                MediaItem.Builder()
                    .setUri(item.uri)
                    .setMediaId(item.uri.toString())
                    .setMimeType("audio/*")
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(com.mohamedaminelouati.oplayer.util.MetadataCleaner.clean(item.name))
                            .setArtist(com.mohamedaminelouati.oplayer.util.MetadataCleaner.cleanArtist(audio?.artist, ""))
                            .setAlbumTitle(audio?.album ?: "")
                            .setAlbumArtist("")
                            .setArtworkUri(
                                audio?.albumId
                                    ?.takeIf { it > 0L }
                                    ?.let { com.mohamedaminelouati.oplayer.util.MediaUtils.albumArtUri(it) },
                            )
                            .setMediaType(androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC)
                            .build()
                    )
                    .build()
            }
        }
        val safeIndex = startIndex.coerceIn(0, mediaItems.size - 1)
        val selectedItem = items[safeIndex]
        val audio = (selectedItem as? com.mohamedaminelouati.oplayer.data.SearchMediaItem.Audio)?.model
        val clickedMediaId = mediaItems[safeIndex].mediaId
        recordItemStarted(
            uri = selectedItem.uri.toString(),
            position = startPositionMs,
            duration = selectedItem.duration,
            isVideo = selectedItem.isVideo,
            title = selectedItem.name,
            artist = audio?.artist,
            size = audio?.size ?: 0L
        )
        if (controller.currentMediaItem?.mediaId == clickedMediaId) {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.playWhenReady = true
            controller.play()
            return
        }

        controller.stop()
        controller.clearMediaItems()
        controller.setMediaItems(mediaItems, safeIndex, startPositionMs)
        repetitionCounter = 0
        applyExoRepeatMode(controller, _repeatMode.value)
        controller.prepare()
        controller.playWhenReady = true
        controller.play()
    }
}

data class PlaybackQueueItem(
    val uri: String,
    val title: String,
    val duration: Long,
    val isVideo: Boolean,
    val artist: String? = null,
    val albumId: Long? = null
)

sealed class PlaybackSource {
    object None : PlaybackSource()
    object Folder : PlaybackSource()
    object History : PlaybackSource()
    data class Playlist(val playlistId: Int) : PlaybackSource()
}
