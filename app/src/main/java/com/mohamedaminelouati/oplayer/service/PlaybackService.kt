package com.mohamedaminelouati.oplayer.service

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.common.Player
import androidx.media3.session.CommandButton
import androidx.core.app.NotificationCompat
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionError
import com.mohamedaminelouati.oplayer.MainActivity
import com.mohamedaminelouati.oplayer.R
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint

import javax.inject.Inject
import com.mohamedaminelouati.oplayer.media.EqManager
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.analytics.AnalyticsListener.EventTime

import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.mohamedaminelouati.oplayer.data.ThemePreferences

@UnstableApi
@AndroidEntryPoint
class PlaybackService : MediaSessionService() {

    @Inject
    lateinit var eqManager: EqManager
    
    @Inject
    lateinit var themePreferences: ThemePreferences

    @Inject
    lateinit var playbackRepository: com.mohamedaminelouati.oplayer.data.repository.PlaybackRepository

    override fun attachBaseContext(newBase: android.content.Context) {
        val lang = com.mohamedaminelouati.oplayer.util.LocaleHelper.getSavedLanguage(newBase)
        super.attachBaseContext(com.mohamedaminelouati.oplayer.util.LocaleHelper.createConfigurationContext(newBase, lang))
    }

    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val lockScreenReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
            if (intent?.action != android.content.Intent.ACTION_SCREEN_ON) return
            if (mediaSession?.player?.currentMediaItem == null) return
            serviceScope.launch {
                kotlinx.coroutines.delay(600)
                val km = getSystemService(android.content.Context.KEYGUARD_SERVICE) as
                    android.app.KeyguardManager
                if (km.isKeyguardLocked) {
                    runCatching {
                        startActivity(
                            android.content.Intent(
                                this@PlaybackService,
                                com.mohamedaminelouati.oplayer.ui.feature.player.LockScreenPlayerActivity::class.java,
                            ).addFlags(
                                android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                                    android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP,
                            ),
                        )
                    }
                }
            }
        }
    }

    private var notifShowPrev = true
    private var notifShowRewind = true
    private var notifShowForward = true
    private var notifShowNext = true
    private var notifShowSpeed = false
    private var notifShowStop = false
    private var notifShowClose = false
    private var notifShowRepeat = false
    private var notifShowShuffle = false
    private var autoPlayNext = true
    private var closeAfterQueueEnds = false

    companion object {
        const val ACTION_SPEED = "com.mohamedaminelouati.oplayer.CYCLE_SPEED"
        const val ACTION_CLOSE = "com.mohamedaminelouati.oplayer.ACTION_CLOSE"
        const val ACTION_SET_SKIP_SILENCE = "com.mohamedaminelouati.oplayer.SET_SKIP_SILENCE"
    }

    override fun onCreate() {
        super.onCreate()
        
        serviceScope.launch {
            themePreferences.autoPlayNext.collect { autoPlayNext = it }
        }
        serviceScope.launch {
            themePreferences.closeAfterQueueEnds.collect { closeAfterQueueEnds = it }
        }

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                15_000,
                50_000,
                1_500,
                3_000
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val player = ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(MergeMediaSourceFactory(this))
            .setSeekParameters(SeekParameters.CLOSEST_SYNC)
            .setSeekBackIncrementMs(10000)
            .setSeekForwardIncrementMs(10000)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        // Mantiene la CPU despierta mientras suena: sin esto, con la pantalla
        // apagada el buffering se detiene y la reproduccion se corta.
        player.setWakeMode(C.WAKE_MODE_NETWORK)

        serviceScope.launch {
            themePreferences.gaplessEnabled.collect { enabled ->
                player.setPauseAtEndOfMediaItems(!enabled)
            }
        }

        // Foco de audio: si la preferencia dice pausar, ExoPlayer cede el audio
        // cuando otra app lo pide. Si no, sigue sonando junto a la otra app.
        val mediaAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        var lastFocusPref: Boolean? = null
        serviceScope.launch {
            themePreferences.pauseOnAudioFocusLoss.collect { pause ->
                if (pause == lastFocusPref) return@collect
                lastFocusPref = pause
                player.setAudioAttributes(mediaAttributes, pause)
            }
        }

        serviceScope.launch {
            themePreferences.skipSilenceEnabled.collect { enabled ->
                player.skipSilenceEnabled = enabled
            }
        }

        // Fundido cruzado: Media3 no lo trae nativo, así que bajamos el volumen
        // en el tramo final de cada pista y lo devolvemos al empezar la siguiente.
        val crossfadeState = java.util.concurrent.atomic.AtomicLong(0L)
        serviceScope.launch {
            themePreferences.crossfadeSeconds.collect { seconds ->
                crossfadeState.set(seconds.coerceIn(0, 12) * 1000L)
            }
        }
        serviceScope.launch {
            while (true) {
                kotlinx.coroutines.delay(250)
                val fade = crossfadeState.get()
                if (fade <= 0L || !player.isPlaying) {
                    if (player.volume != 1f) player.volume = 1f
                    continue
                }
                val duration = player.duration
                if (duration > fade) {
                    val remaining = duration - player.currentPosition
                    player.volume = when {
                        remaining > fade -> 1f
                        remaining <= 0L -> 1f
                        else -> (remaining.toFloat() / fade).coerceIn(0f, 1f)
                    }
                } else {
                    player.volume = 1f
                }
            }
        }

        player.addAnalyticsListener(object : AnalyticsListener {
            override fun onAudioSessionIdChanged(eventTime: EventTime, audioSessionId: Int) {
                super.onAudioSessionIdChanged(eventTime, audioSessionId)
                eqManager.setupEqualizer(audioSessionId)
            }
        })
        
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && !autoPlayNext) {
                    player.pause()
                }
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED && closeAfterQueueEnds) {
                    saveCurrentPlayback(player)
                    player.stop()
                    player.clearMediaItems()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        })

        val intent = Intent(this, com.mohamedaminelouati.oplayer.ui.feature.player.LockScreenPlayerActivity::class.java).apply {
            data = Uri.parse("omediaplayer://main?tab=audios")
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val rewindButton = CommandButton.Builder()
            .setDisplayName("Rewind 10s")
            .setIconResId(R.drawable.ic_notif_replay_10)
            .setPlayerCommand(Player.COMMAND_SEEK_BACK)
            .build()

        val forwardButton = CommandButton.Builder()
            .setDisplayName("Forward 10s")
            .setIconResId(R.drawable.ic_notif_forward_10)
            .setPlayerCommand(Player.COMMAND_SEEK_FORWARD)
            .build()

        val speedButton = CommandButton.Builder()
            .setDisplayName("Speed")
            .setIconResId(R.drawable.ic_speed)
            .setSessionCommand(SessionCommand(ACTION_SPEED, Bundle.EMPTY))
            .build()
            
        val closeButton = CommandButton.Builder()
            .setDisplayName(getString(R.string.action_close))
            .setIconResId(R.drawable.ic_close)
            .setSessionCommand(SessionCommand(ACTION_CLOSE, Bundle.EMPTY))
            .build()
            
        val stopButton = CommandButton.Builder()
            .setDisplayName("Stop")
            .setIconResId(R.drawable.ic_stop)
            .setPlayerCommand(Player.COMMAND_STOP)
            .build()
            
        val repeatButton = CommandButton.Builder()
            .setDisplayName("Repeat")
            .setIconResId(R.drawable.ic_repeat)
            .setPlayerCommand(Player.COMMAND_SET_REPEAT_MODE)
            .build()
            
        val shuffleButton = CommandButton.Builder()
            .setDisplayName("Shuffle")
            .setIconResId(R.drawable.ic_shuffle)
            .setPlayerCommand(Player.COMMAND_SET_SHUFFLE_MODE)
            .build()

        val sessionCallback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo
            ): MediaSession.ConnectionResult {
                val availableCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                    .add(SessionCommand(ACTION_SPEED, Bundle.EMPTY))
                    .add(SessionCommand(ACTION_CLOSE, Bundle.EMPTY))
                    .add(SessionCommand(ACTION_SET_SKIP_SILENCE, Bundle.EMPTY))
                    .build()

                val playerCommands = session.player.availableCommands.buildUpon()
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                    .add(Player.COMMAND_SEEK_TO_NEXT)
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                    .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                    .add(Player.COMMAND_SEEK_TO_MEDIA_ITEM)
                    .add(Player.COMMAND_SEEK_BACK)
                    .add(Player.COMMAND_SEEK_FORWARD)
                    .add(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)
                    .add(Player.COMMAND_SEEK_TO_DEFAULT_POSITION)
                    .add(Player.COMMAND_CHANGE_MEDIA_ITEMS)
                    .build()

                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(availableCommands)
                    .setAvailablePlayerCommands(playerCommands)
                    .setCustomLayout(listOf(rewindButton, forwardButton))
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle
            ): ListenableFuture<SessionResult> {
                when (customCommand.customAction) {

                    ACTION_SPEED -> {
                        val currentSpeed = player.playbackParameters.speed
                        val nextSpeed = when {
                            currentSpeed < 1.1f -> 1.25f
                            currentSpeed < 1.35f -> 1.5f
                            currentSpeed < 1.7f -> 2.0f
                            else -> 1.0f
                        }
                        player.setPlaybackSpeed(nextSpeed)
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }
                    ACTION_CLOSE -> {
                        saveCurrentPlayback(player)
                        player.stop()
                        player.clearMediaItems()
                        stopSelf()
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }
                    ACTION_SET_SKIP_SILENCE -> {
                        val enabled = args.getBoolean("enabled", false)
                        player.skipSilenceEnabled = enabled
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }
                }
                return Futures.immediateFuture(SessionResult(SessionError.ERROR_NOT_SUPPORTED))
            }
        }

        val notificationProvider = object : DefaultMediaNotificationProvider(this) {
            override fun getMediaButtons(
                session: MediaSession,
                playerCommands: Player.Commands,
                customLayout: ImmutableList<CommandButton>,
                showWhenCompact: Boolean
            ): ImmutableList<CommandButton> {
                val prevButton = CommandButton.Builder()
                    .setPlayerCommand(Player.COMMAND_SEEK_TO_PREVIOUS)
                    .setIconResId(androidx.media3.ui.R.drawable.exo_notification_previous)
                    .setDisplayName(getString(R.string.action_previous))
                    .setExtras(Bundle().apply { putInt(COMMAND_KEY_COMPACT_VIEW_INDEX, 0) })
                    .build()
                val rewindBtn = CommandButton.Builder()
                    .setPlayerCommand(Player.COMMAND_SEEK_BACK)
                    .setIconResId(R.drawable.ic_notif_replay_10)
                    .setDisplayName(getString(R.string.action_rewind_10))
                    .apply {
                        if (!notifShowPrev) {
                            setExtras(Bundle().apply { putInt(COMMAND_KEY_COMPACT_VIEW_INDEX, 0) })
                        }
                    }
                    .build()
                val playPauseBtn = CommandButton.Builder()
                    .setPlayerCommand(Player.COMMAND_PLAY_PAUSE)
                    .setIconResId(if (session.player.isPlaying) androidx.media3.ui.R.drawable.exo_notification_pause else androidx.media3.ui.R.drawable.exo_notification_play)
                    .setDisplayName(if (session.player.isPlaying) getString(R.string.action_pause) else getString(R.string.action_play))
                    .setExtras(Bundle().apply { putInt(COMMAND_KEY_COMPACT_VIEW_INDEX, 1) })
                    .build()
                val fwdBtn = CommandButton.Builder()
                    .setPlayerCommand(Player.COMMAND_SEEK_FORWARD)
                    .setIconResId(R.drawable.ic_notif_forward_10)
                    .setDisplayName(getString(R.string.action_forward_10))
                    .apply {
                        if (!notifShowNext) {
                            setExtras(Bundle().apply { putInt(COMMAND_KEY_COMPACT_VIEW_INDEX, 2) })
                        }
                    }
                    .build()
                val nextBtn = CommandButton.Builder()
                    .setPlayerCommand(Player.COMMAND_SEEK_TO_NEXT)
                    .setIconResId(androidx.media3.ui.R.drawable.exo_notification_next)
                    .setDisplayName(getString(R.string.action_next))
                    .setExtras(Bundle().apply { putInt(COMMAND_KEY_COMPACT_VIEW_INDEX, 2) })
                    .build()

                val buttons = mutableListOf<CommandButton>()
                if (notifShowShuffle) buttons.add(shuffleButton)
                if (notifShowPrev) buttons.add(prevButton)
                if (notifShowRewind) buttons.add(rewindBtn)
                
                buttons.add(playPauseBtn)
                
                if (notifShowForward) buttons.add(fwdBtn)
                if (notifShowNext) buttons.add(nextBtn)
                if (notifShowRepeat) buttons.add(repeatButton)
                if (notifShowSpeed) buttons.add(speedButton)
                if (notifShowStop) buttons.add(stopButton)
                if (notifShowClose) buttons.add(closeButton)
                
                return ImmutableList.copyOf(buttons)
            }

            override fun addNotificationActions(
                mediaSession: MediaSession,
                mediaButtons: ImmutableList<CommandButton>,
                builder: NotificationCompat.Builder,
                actionFactory: MediaNotification.ActionFactory
            ): IntArray {
                super.addNotificationActions(mediaSession, mediaButtons, builder, actionFactory)
                val prevIdx = mediaButtons.indexOfFirst { it.playerCommand == Player.COMMAND_SEEK_TO_PREVIOUS || it.playerCommand == Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM }
                val rewindIdx = mediaButtons.indexOfFirst { it.playerCommand == Player.COMMAND_SEEK_BACK }
                val playPauseIdx = mediaButtons.indexOfFirst { it.playerCommand == Player.COMMAND_PLAY_PAUSE }
                val nextIdx = mediaButtons.indexOfFirst { it.playerCommand == Player.COMMAND_SEEK_TO_NEXT || it.playerCommand == Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM }
                val fwdIdx = mediaButtons.indexOfFirst { it.playerCommand == Player.COMMAND_SEEK_FORWARD }

                val backIdx = if (prevIdx != -1) prevIdx else rewindIdx
                val forwardIdx = if (nextIdx != -1) nextIdx else fwdIdx

                val compactIndices = mutableListOf<Int>()
                if (backIdx != -1) compactIndices.add(backIdx)
                if (playPauseIdx != -1) compactIndices.add(playPauseIdx)
                if (forwardIdx != -1) compactIndices.add(forwardIdx)

                return compactIndices.toIntArray()
            }
        }
        setMediaNotificationProvider(notificationProvider)

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(pendingIntent)
            .setCallback(sessionCallback)
            .setCustomLayout(listOf(speedButton, closeButton))
            .build()

        androidx.core.content.ContextCompat.registerReceiver(
            this,
            lockScreenReceiver,
            android.content.IntentFilter(android.content.Intent.ACTION_SCREEN_ON),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        restoreQueueIfAny(player)
            
        serviceScope.launch {
            combine(
                themePreferences.notifShowPrevious,
                themePreferences.notifShowRewind,
                themePreferences.notifShowForward,
                themePreferences.notifShowNext,
                themePreferences.notifShowSpeed,
                themePreferences.notifShowStop,
                themePreferences.notifShowClose,
                themePreferences.notifShowRepeat,
                themePreferences.notifShowShuffle
            ) { values -> values }.collect { values ->
                notifShowPrev = values[0]
                notifShowRewind = values[1]
                notifShowForward = values[2]
                notifShowNext = values[3]
                notifShowSpeed = values[4]
                notifShowStop = values[5]
                notifShowClose = values[6]
                notifShowRepeat = values[7]
                notifShowShuffle = values[8]
                updateNotification()
            }
        }
    }

    private fun updateNotification() {
        mediaSession?.setCustomLayout(ImmutableList.of())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        // El sistema puede recuperar el servicio tras matarlo por memoria si la
        // reproduccion estaba activa.
        return START_STICKY
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        val pkg = controllerInfo.packageName
        val trusted = pkg == packageName ||
            pkg == "com.android.systemui" ||
            pkg == "android" ||
            pkg.startsWith("com.google.android.bluetooth")
        return if (trusted) mediaSession else null
    }

    /**
     * Guarda la cola completa y la posicion para poder reconstruir la
     * reproduccion si el sistema mata el proceso. Es bloqueante a proposito:
     * se invoca desde onDestroy, y un lanzamiento asincrono moriria con
     * serviceScope.cancel().
     */
    private fun persistQueueSnapshot(player: Player) {
        runCatching {
            if (player.mediaItemCount == 0) {
                kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                    themePreferences.saveRestoreQueue(null, 0, 0L)
                }
                return
            }
            val items = (0 until player.mediaItemCount).map { index ->
                val item = player.getMediaItemAt(index)
                mapOf(
                    "u" to (item.localConfiguration?.uri?.toString() ?: item.mediaId),
                    "t" to (item.mediaMetadata.title?.toString() ?: ""),
                    "a" to (item.mediaMetadata.artist?.toString() ?: ""),
                    "art" to (item.mediaMetadata.artworkUri?.toString() ?: ""),
                    "v" to (item.mediaMetadata.mediaType == androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO),
                )
            }
            val json = com.google.gson.Gson().toJson(items)
            kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                themePreferences.saveRestoreQueue(
                    json,
                    player.currentMediaItemIndex.coerceAtLeast(0),
                    player.currentPosition.coerceAtLeast(0L),
                )
            }
        }
    }

    /** Reconstruye la cola guardada sin iniciar reproduccion. */
    private fun restoreQueueIfAny(player: Player) {
        serviceScope.launch {
            val json = themePreferences.restoreQueueJson.first() ?: return@launch
            val index = themePreferences.restoreQueueIndex.first()
            val position = themePreferences.restoreQueuePosition.first()
            runCatching {
                val array = com.google.gson.JsonParser.parseString(json).asJsonArray
                val items = array.mapNotNull { element ->
                    val obj = element.asJsonObject
                    val uri = obj.get("u")?.asString?.takeIf { it.isNotBlank() }
                        ?: return@mapNotNull null
                    val isVideo = obj.get("v")?.asBoolean ?: false
                    val metadata = androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(obj.get("t")?.asString.orEmpty())
                        .setArtist(obj.get("a")?.asString.orEmpty())
                        .setMediaType(
                            if (isVideo) androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO
                            else androidx.media3.common.MediaMetadata.MEDIA_TYPE_MUSIC
                        )
                        .apply {
                            obj.get("art")?.asString?.takeIf { it.isNotBlank() }?.let {
                                setArtworkUri(android.net.Uri.parse(it))
                            }
                        }
                        .build()
                    androidx.media3.common.MediaItem.Builder()
                        .setUri(uri)
                        .setMediaMetadata(metadata)
                        .build()
                }
                if (items.isEmpty()) return@launch
                player.setMediaItems(
                    items,
                    index.coerceIn(0, items.lastIndex),
                    position.coerceAtLeast(0L),
                )
                player.prepare()
            }
        }
    }

    private fun saveCurrentPlayback(player: Player) {
        val currentItem = player.currentMediaItem ?: return
        val currentUri = currentItem.localConfiguration?.uri?.toString() ?: currentItem.mediaId ?: return
        val position = player.currentPosition.coerceAtLeast(0L)
        val duration = player.duration.coerceAtLeast(0L)
        try {
            kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                if (themePreferences.isHistoryPaused.first()) return@runBlocking
                val existing = playbackRepository.getRecentPlayback(currentUri)
                val rawTitle = currentItem.mediaMetadata.title?.toString()
                val rawArtist = currentItem.mediaMetadata.artist?.toString()
                val resolvedName = com.mohamedaminelouati.oplayer.util.MediaUtils.resolveMediaTitle(rawTitle, currentUri, this@PlaybackService)
                val isVideo = currentItem.mediaMetadata.mediaType == androidx.media3.common.MediaMetadata.MEDIA_TYPE_VIDEO ||
                        (currentItem.localConfiguration?.mimeType?.startsWith("video/") == true)
                val record = existing?.copy(
                    position = position,
                    duration = if (duration > 0L) duration else existing.duration,
                    lastPlayed = System.currentTimeMillis(),
                    name = resolvedName
                ) ?: com.mohamedaminelouati.oplayer.data.RecentPlayback(
                    uri = currentUri,
                    position = position,
                    duration = duration,
                    lastPlayed = System.currentTimeMillis(),
                    mediaType = if (isVideo) "video" else "audio",
                    name = resolvedName,
                    artist = rawArtist,
                    size = 0L
                )
                playbackRepository.saveRecentPlayback(record)
            }
        } catch (_: Exception) {}
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        // Si hay reproduccion activa, el servicio NO se detiene: la musica y el
        // audio del video deben seguir sonando al sacar la app de recientes.
        val player = mediaSession?.player ?: return
        if (player.isPlaying || player.playbackState == Player.STATE_BUFFERING) {
            saveCurrentPlayback(player)
            return
        }
        saveCurrentPlayback(player)
        player.pause()
        stopSelf()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(lockScreenReceiver) }
        mediaSession?.player?.let { player ->
            persistQueueSnapshot(player)
            saveCurrentPlayback(player)
        }
        serviceScope.cancel()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        eqManager.release()
        super.onDestroy()
    }
}

/**
 * Monta un MediaSource único a partir de un URI `vaulttube-merge://` que
 * contiene la pista de vídeo (sin audio) y la pista de audio por separado.
 */
@UnstableApi
private class MergeMediaSourceFactory(private val context: android.content.Context) : MediaSource.Factory {

    private val base = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(context)

    override fun setDrmSessionManagerProvider(provider: DrmSessionManagerProvider): MediaSource.Factory =
        apply { base.setDrmSessionManagerProvider(provider) }

    override fun setLoadErrorHandlingPolicy(policy: LoadErrorHandlingPolicy): MediaSource.Factory =
        apply { base.setLoadErrorHandlingPolicy(policy) }

    override fun getSupportedTypes(): IntArray = base.supportedTypes

    override fun createMediaSource(mediaItem: MediaItem): MediaSource {
        val uri = mediaItem.localConfiguration?.uri?.toString()
        val pair = com.mohamedaminelouati.oplayer.data.youtube.MergeUri.decode(uri)
        if (pair == null) return base.createMediaSource(mediaItem)

        val dataSourceFactory = DefaultDataSource.Factory(context)
        val factory = ProgressiveMediaSource.Factory(dataSourceFactory)
        val video = factory.createMediaSource(
            MediaItem.Builder()
                .setUri(pair.first)
                .setMimeType("video/*")
                .build(),
        )
        val audio = factory.createMediaSource(
            MediaItem.Builder()
                .setUri(pair.second)
                .setMimeType("audio/*")
                .build(),
        )
        return MergingMediaSource(video, audio)
    }
}
