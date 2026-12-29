package com.mohamedaminelouati.oplayer

import android.os.Bundle
import android.os.Build
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.util.Rational
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.mohamedaminelouati.oplayer.ui.feature.library.HomeScreen
import com.mohamedaminelouati.oplayer.ui.navigation.Screen
import com.mohamedaminelouati.oplayer.ui.navigation.AppSection
import com.mohamedaminelouati.oplayer.ui.navigation.SectionBarItem
import com.mohamedaminelouati.oplayer.ui.navigation.SectionBottomBar
import com.mohamedaminelouati.oplayer.ui.navigation.SectionPager
import com.mohamedaminelouati.oplayer.ui.navigation.SectionSwitcherSheet
import com.mohamedaminelouati.oplayer.ui.navigation.rememberSectionScrollGate
import com.mohamedaminelouati.oplayer.ui.common.rememberReduceMotion
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import com.mohamedaminelouati.oplayer.ui.feature.youtube.YouTubeScreen
import com.mohamedaminelouati.oplayer.ui.feature.youtube.YouTubeSectionState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.ui.res.stringResource
import com.mohamedaminelouati.oplayer.ui.feature.player.VideoPlayerScreen
import com.mohamedaminelouati.oplayer.ui.feature.settings.SettingsScreen
import com.mohamedaminelouati.oplayer.ui.theme.OMediaPlayerTheme
import androidx.compose.runtime.saveable.rememberSaveable
import com.mohamedaminelouati.oplayer.data.SecurityLockType
import com.mohamedaminelouati.oplayer.ui.feature.security.AppLockScreen

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedaminelouati.oplayer.viewmodel.VideoViewModel
import com.mohamedaminelouati.oplayer.viewmodel.AudioViewModel
import com.mohamedaminelouati.oplayer.viewmodel.ThemeViewModel
import com.mohamedaminelouati.oplayer.ui.feature.player.AudioPlayerScreen
import com.mohamedaminelouati.oplayer.media.PlaybackConnection
import com.mohamedaminelouati.oplayer.ui.common.NowPlayingBar
import com.mohamedaminelouati.oplayer.ui.common.rememberReduceMotion
import com.mohamedaminelouati.oplayer.util.findActivity
import kotlinx.coroutines.launch
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@OptIn(ExperimentalSharedTransitionApi::class)
@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private var isPlayerActive = false
    private var isInPictureInPictureModeState by mutableStateOf(false)
    private var videoViewModel: VideoViewModel? = null
    private var audioViewModel: AudioViewModel? = null

    @Inject
    lateinit var playbackConnection: PlaybackConnection

    override fun attachBaseContext(newBase: android.content.Context) {
        com.mohamedaminelouati.oplayer.util.LocaleHelper.captureSystemLocale(newBase)
        val lang = com.mohamedaminelouati.oplayer.util.LocaleHelper.getSavedLanguage(newBase)
        com.mohamedaminelouati.oplayer.util.LocaleHelper.useIndianNumerals = com.mohamedaminelouati.oplayer.util.LocaleHelper.getSavedIndianNumerals(newBase)
        if (lang.isEmpty() && !com.mohamedaminelouati.oplayer.util.LocaleHelper.useIndianNumerals) {
            super.attachBaseContext(newBase)
        } else {
            super.attachBaseContext(com.mohamedaminelouati.oplayer.util.LocaleHelper.createConfigurationContext(newBase, lang))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Bloque L: sin este permiso la notificación multimedia no aparece en Android 13+.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
        if (com.mohamedaminelouati.oplayer.util.MiuiPermissions.isMiui()) {
            val prefs = getSharedPreferences("vaulttube_permissions", MODE_PRIVATE)
            if (!prefs.getBoolean("lock_screen_prompted", false)) {
                prefs.edit().putBoolean("lock_screen_prompted", true).apply()
                com.mohamedaminelouati.oplayer.util.MiuiPermissions
                    .openLockScreenPermissionSettings(this)
            }
        }
        setContent {

            val themeViewModel: ThemeViewModel = hiltViewModel()
            val mainVideoViewModel: VideoViewModel = hiltViewModel(this@MainActivity)
            val securityLockType by mainVideoViewModel.securityLockType.collectAsState()
            val securityAppLockEnabled by mainVideoViewModel.securityAppLockEnabled.collectAsState()

            var isAppUnlocked by rememberSaveable { mutableStateOf(false) }

            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, securityAppLockEnabled, securityLockType) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP && securityAppLockEnabled && securityLockType != SecurityLockType.NONE) {
                        isAppUnlocked = false
                    }
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_START) {
                        mainVideoViewModel.autoSync()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            val appTheme by themeViewModel.theme.collectAsState()
            val dynamicColor by themeViewModel.dynamicColor.collectAsState()
            val artworkColorEnabled by themeViewModel.artworkColor.collectAsState()
            val appIconPrimary by themeViewModel.appIconPrimaryColor.collectAsState()
            val appIconSecondary by themeViewModel.appIconSecondaryColor.collectAsState()
            val backgroundImageUri by themeViewModel.backgroundImageUri.collectAsState()
            val backgroundFocus by themeViewModel.backgroundFocus.collectAsState()

            LaunchedEffect(appIconPrimary, appIconSecondary) {
                com.mohamedaminelouati.oplayer.util.AppIconManager.updateTaskDescription(
                    this@MainActivity,
                    appIconPrimary,
                    appIconSecondary
                )
            }
            val textTruncationMode by themeViewModel.textTruncationMode.collectAsState()
            val savePositionOnQuit by themeViewModel.savePositionOnQuit.collectAsState()
            val showHistoryDate by themeViewModel.showHistoryDate.collectAsState()
            val darkPrimaryColor by themeViewModel.darkPrimaryColor.collectAsState()
            val darkSecondaryColor by themeViewModel.darkSecondaryColor.collectAsState()
            val lightPrimaryColor by themeViewModel.lightPrimaryColor.collectAsState()
            val lightSecondaryColor by themeViewModel.lightSecondaryColor.collectAsState()
            val artworkUri = playbackConnection.currentMediaItem
                .collectAsStateWithLifecycle().value
                ?.mediaMetadata?.artworkUri?.toString()
            val artworkPalette = com.mohamedaminelouati.oplayer.ui.theme.ArtworkColors
                .rememberArtworkColors(if (artworkColorEnabled) artworkUri else null)
            
            val isDarkTheme = when (appTheme) {
                com.mohamedaminelouati.oplayer.data.AppTheme.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                com.mohamedaminelouati.oplayer.data.AppTheme.LIGHT -> false
                com.mohamedaminelouati.oplayer.data.AppTheme.DARK -> true
            }

            val appLanguage by themeViewModel.appLanguage.collectAsState()
            val useIndianNumerals by themeViewModel.useIndianNumerals.collectAsState()
            LaunchedEffect(useIndianNumerals) {
                com.mohamedaminelouati.oplayer.util.LocaleHelper.useIndianNumerals = useIndianNumerals
            }
            val baseActivityContext = androidx.compose.ui.platform.LocalContext.current
            val currentSystemConfig = androidx.compose.ui.platform.LocalConfiguration.current
            val localizedContext = remember(appLanguage, useIndianNumerals, baseActivityContext, currentSystemConfig) {
                if (appLanguage.isEmpty() && !useIndianNumerals) {
                    baseActivityContext
                } else {
                    com.mohamedaminelouati.oplayer.util.LocaleHelper.getLocalizedContext(baseActivityContext, appLanguage)
                }
            }
            val localizedConfiguration = remember(appLanguage, useIndianNumerals, currentSystemConfig) {
                if (appLanguage.isEmpty() && !useIndianNumerals) {
                    currentSystemConfig
                } else {
                    val locale = com.mohamedaminelouati.oplayer.util.LocaleHelper.getEffectiveLocale(appLanguage)
                    val config = Configuration(currentSystemConfig)
                    config.setLocale(locale)
                    config.setLayoutDirection(locale)
                    config
                }
            }
            val layoutDirection = remember(appLanguage) {
                if (appLanguage.isEmpty()) {
                    val locale = com.mohamedaminelouati.oplayer.util.LocaleHelper.systemLocale
                    val direction = androidx.core.text.TextUtilsCompat.getLayoutDirectionFromLocale(locale)
                    if (direction == android.view.View.LAYOUT_DIRECTION_RTL) {
                        androidx.compose.ui.unit.LayoutDirection.Rtl
                    } else {
                        androidx.compose.ui.unit.LayoutDirection.Ltr
                    }
                } else {
                    com.mohamedaminelouati.oplayer.util.LocaleHelper.getLayoutDirection(appLanguage)
                }
            }

            CompositionLocalProvider(
                androidx.compose.ui.platform.LocalContext provides localizedContext,
                androidx.compose.ui.platform.LocalConfiguration provides localizedConfiguration,
                androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection
            ) {
                key(appLanguage) {
                    OMediaPlayerTheme(
                        appTheme = appTheme,
                        dynamicColor = dynamicColor,
                        oledBlack = false,
                        textTruncationMode = textTruncationMode,
                        savePositionOnQuit = savePositionOnQuit,
                        showHistoryDate = showHistoryDate,
                        darkPrimaryColor = androidx.compose.ui.graphics.Color(darkPrimaryColor),
                        darkSecondaryColor = androidx.compose.ui.graphics.Color(darkSecondaryColor),
                        lightPrimaryColor = androidx.compose.ui.graphics.Color(lightPrimaryColor),
                        lightSecondaryColor = androidx.compose.ui.graphics.Color(lightSecondaryColor),
                        artworkPrimary = artworkPalette?.first,
                        artworkSecondary = artworkPalette?.second,
                        artworkColorsEnabled = artworkColorEnabled
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            val navController = rememberNavController()
                            val reduceMotion = rememberReduceMotion()

                    DisposableEffect(Unit) {
                        val consumer = androidx.core.util.Consumer<Intent> { intent ->
                            navController.handleDeepLink(intent)
                        }
                        addOnNewIntentListener(consumer)
                        onDispose { removeOnNewIntentListener(consumer) }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (backgroundImageUri.isNotBlank()) {
                            coil.compose.AsyncImage(
                                model = backgroundImageUri,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                alignment = com.mohamedaminelouati.oplayer.ui.feature.settings.backgroundAlignment(backgroundFocus),
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f))
                            )
                        }
                        SharedTransitionLayout {
                            androidx.compose.runtime.CompositionLocalProvider(
                                com.mohamedaminelouati.oplayer.ui.common.LocalSharedTransitionScope
                                    provides this@SharedTransitionLayout,
                            ) {
                            NavHost(
                                navController = navController,
                                startDestination = Screen.Main.route
                            ) {
                            composable(
                                route = Screen.Main.route,
                                arguments = listOf(navArgument("tab") { 
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }),
                                deepLinks = listOf(
                                    navDeepLink { uriPattern = "omediaplayer://main?tab={tab}" }
                                )
                            ) { backStackEntry ->
                                val tab = backStackEntry.arguments?.getString("tab")
                                isPlayerActive = false
                                
                                val homeTab = when(tab) {
                                    "videos" -> com.mohamedaminelouati.oplayer.ui.feature.library.MediaTab.VIDEOS
                                    "audios" -> com.mohamedaminelouati.oplayer.ui.feature.library.MediaTab.AUDIOS
                                    else -> null
                                }

                                val activity = this@MainActivity
                                val videoVM: VideoViewModel = hiltViewModel(activity)
                                val audioVM: AudioViewModel = hiltViewModel(activity)
                                videoViewModel = videoVM
                                audioViewModel = audioVM

                                MainScreen(
                                    videoVM, 
                                    audioVM,
                                    playbackConnection,
                                    navController,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@composable,
                                    isDarkTheme = isDarkTheme,
                                    initialTab = homeTab,
                                    artworkColorEnabled = artworkColorEnabled
                                )
                            }
                            composable(
                                route = Screen.Player.route,
                                arguments = listOf(
                                    navArgument("videoUri") { type = NavType.StringType },
                                    navArgument("from") { 
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    },
                                    navArgument("pos") {
                                        type = NavType.LongType
                                        defaultValue = -1L
                                    }
                                ),
                                enterTransition = {
                                    fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                            scaleIn(initialScale = 0.95f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                                },
                                exitTransition = {
                                    fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                            scaleOut(targetScale = 0.95f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                                },
                                popEnterTransition = {
                                    fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                            scaleIn(initialScale = 0.95f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                                },
                                popExitTransition = {
                                    fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                            scaleOut(targetScale = 0.95f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                                }
                            ) { backStackEntry ->
                                val encodedUri = backStackEntry.arguments?.getString("videoUri") ?: ""
                                val decodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeDecodeUri(encodedUri)
                                val initialPos = backStackEntry.arguments?.getLong("pos") ?: -1L
                                DisposableEffect(Unit) {
                                    isPlayerActive = true
                                    onDispose { isPlayerActive = false }
                                }
                                val fromParam = backStackEntry.arguments?.getString("from")
                                VideoPlayerScreen(
                                    videoUri = decodedUri, 
                                    from = fromParam,
                                    viewModel = videoViewModel!!,
                                    isDarkTheme = isDarkTheme,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@composable,
                                    initialPosition = initialPos,
                                    isInPiPMode = isInPictureInPictureModeState,
                                    onBack = { 
                                        videoViewModel?.setSelectedFolder(null)
                                        if (!navController.popBackStack()) {
                                            navController.navigate(Screen.Main.createRoute("videos")) {
                                                popUpTo(Screen.Main.route) { inclusive = false }
                                            }
                                        }
                                    },
                                    onAudioTransition = { audioUri ->
                                        navController.navigate(Screen.AudioPlayer.createRoute(audioUri)) {
                                            popUpTo(Screen.Player.route) { inclusive = true }
                                        }
                                    },
                                    onSectionSelected = { target ->
                                        navController.previousBackStackEntry
                                            ?.savedStateHandle
                                            ?.set("section", AppSection.indexOf(target))
                                        navController.popBackStack()
                                    }
                                )
                            }
                            composable(
                                route = Screen.AudioPlayer.route,
                                arguments = listOf(
                                    navArgument("audioUri") { type = NavType.StringType },
                                    navArgument("from") { 
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    },
                                    navArgument("pos") {
                                        type = NavType.LongType
                                        defaultValue = -1L
                                    }
                                ),
                                enterTransition = {
                                    if (reduceMotion) {
                                        EnterTransition.None
                                    } else {
                                        slideInHorizontally(
                                            animationSpec = tween(260, easing = FastOutSlowInEasing),
                                            initialOffsetX = { it / 3 },
                                        ) + fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing))
                                    }
                                },
                                exitTransition = {
                                    if (reduceMotion) ExitTransition.None
                                    else fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing))
                                },
                                popEnterTransition = {
                                    if (reduceMotion) EnterTransition.None
                                    else fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing))
                                },
                                popExitTransition = {
                                    if (reduceMotion) {
                                        ExitTransition.None
                                    } else {
                                        slideOutHorizontally(
                                            animationSpec = tween(260, easing = FastOutSlowInEasing),
                                            targetOffsetX = { it / 3 },
                                        ) + fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing))
                                    }
                                },
                            ) { backStackEntry ->
                                val encodedUri = backStackEntry.arguments?.getString("audioUri") ?: ""
                                val decodedUri = com.mohamedaminelouati.oplayer.util.MediaUtils.safeDecodeUri(encodedUri)
                                val initialPos = backStackEntry.arguments?.getLong("pos") ?: -1L
                                
                                DisposableEffect(Unit) {
                                    isPlayerActive = false
                                    onDispose {}
                                }
                                val fromParam = backStackEntry.arguments?.getString("from")
                                AudioPlayerScreen(
                                    audioUri = decodedUri,
                                    from = fromParam,
                                    viewModel = hiltViewModel(this@MainActivity),
                                    initialPosition = initialPos,
                                    onBack = { 
                                        audioViewModel?.setSelectedFolder(null)
                                        if (!navController.popBackStack()) {
                                            navController.navigate(Screen.Main.createRoute("audios")) {
                                                popUpTo(Screen.Main.route) { inclusive = false }
                                            }
                                        }
                                    },
                                    onVideoTransition = { videoUri ->
                                        navController.navigate(Screen.Player.createRoute(videoUri)) {
                                            popUpTo(Screen.AudioPlayer.route) { inclusive = true }
                                        }
                                    },
                                    onSectionSelected = { target ->
                                        navController.previousBackStackEntry
                                            ?.savedStateHandle
                                            ?.set("section", AppSection.indexOf(target))
                                        navController.popBackStack()
                                    },
                                    onAudioTransition = { newAudioUri ->
                                        navController.navigate(Screen.AudioPlayer.createRoute(newAudioUri)) {
                                            popUpTo(Screen.AudioPlayer.route) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(
                                route = Screen.Remote.route,
                                arguments = listOf(
                                    navArgument("payload") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val payload = backStackEntry.arguments?.getString("payload") ?: ""
                                val remote = Screen.Remote.decode(payload)
                                val remoteUrl = remote?.url.orEmpty()
                                LaunchedEffect(remoteUrl) {
                                    if (remoteUrl.isNotBlank()) {
                                        val currentUri = playbackConnection.mediaController.value
                                            ?.currentMediaItem?.localConfiguration?.uri?.toString()
                                        if (currentUri == remoteUrl) return@LaunchedEffect
                                        val handoff = com.mohamedaminelouati.oplayer.media.RemoteQueueHandoff.take()
                                        if (handoff != null && handoff.first.size > 1) {
                                            com.mohamedaminelouati.oplayer.media.RemoteNowPlaying.set(handoff.first)
                                            playbackConnection.playRemoteQueue(
                                                items = handoff.first,
                                                startIndex = handoff.second,
                                                isVideo = !(remote?.isMusic ?: false),
                                            )
                                        } else {
                                            com.mohamedaminelouati.oplayer.media.RemoteNowPlaying.set(
                                                listOf(
                                                    com.mohamedaminelouati.oplayer.media.RemoteItem(
                                                        url = remoteUrl,
                                                        title = remote?.title.orEmpty(),
                                                        artist = remote?.artist,
                                                        artworkUrl = remote?.artworkUrl,
                                                        mediaId = remote?.videoId?.let { "vaulttube://youtube/$it" },
                                                    )
                                                )
                                            )
                                            playbackConnection.playRemote(
                                                url = remoteUrl,
                                                title = remote?.title,
                                                artist = remote?.artist,
                                                artworkUrl = remote?.artworkUrl,
                                                mediaId = remote?.videoId?.let { "vaulttube://youtube/$it" },
                                                isVideo = !(remote?.isMusic ?: false),
                                            )
                                        }
                                    }
                                }
                                DisposableEffect(Unit) {
                                    isPlayerActive = true
                                    onDispose { isPlayerActive = false }
                                }
                                val activity = this@MainActivity
                                val remoteVm: VideoViewModel = hiltViewModel(activity)
                                // Mantiene suscrito Auto-PiP mientras se ve el reproductor.
                                val autoPipSubscribed by remoteVm.autoPip.collectAsStateWithLifecycle()
                                videoViewModel = remoteVm
                                VideoPlayerScreen(
                                    videoUri = remoteUrl,
                                    from = "youtube",
                                    viewModel = remoteVm,
                                    isDarkTheme = isDarkTheme,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@composable,
                                    initialPosition = -1L,
                                    isInPiPMode = isInPictureInPictureModeState,
                                    remoteVideoId = remote?.videoId,
                                    remoteTitle = remote?.title,
                                    remoteChannel = remote?.artist,
                                    remoteChannelId = remote?.channelId,
                                    remoteThumbnail = remote?.artworkUrl,
                                    remoteDuration = remote?.duration,
                                    remoteViews = remote?.views,
                                    remotePublished = remote?.published,
                                    onBack = {
                                        if (!navController.popBackStack()) {
                                            navController.navigate(Screen.Main.route) {
                                                popUpTo(Screen.Main.route) { inclusive = false }
                                            }
                                        }
                                    },
                                    onSectionSelected = { target ->
                                        navController.previousBackStackEntry
                                            ?.savedStateHandle
                                            ?.set("section", AppSection.indexOf(target))
                                        navController.popBackStack()
                                    },
                                    onAudioTransition = { audioUri ->
                                        navController.navigate(Screen.AudioPlayer.createRoute(audioUri)) {
                                            popUpTo(Screen.Remote.route) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(
                                route = Screen.MusicRemote.route,
                                arguments = listOf(
                                    navArgument("payload") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val payload = backStackEntry.arguments?.getString("payload") ?: ""
                                val remote = Screen.MusicRemote.decode(payload)
                                val remoteUrl = remote?.url.orEmpty()
                                LaunchedEffect(remoteUrl) {
                                    if (remoteUrl.isNotBlank()) {
                                        val handoff = com.mohamedaminelouati.oplayer.media.RemoteQueueHandoff.take()
                                        if (handoff != null && handoff.first.size > 1) {
                                            com.mohamedaminelouati.oplayer.media.RemoteNowPlaying.set(handoff.first)
                                            playbackConnection.playRemoteQueue(
                                                items = handoff.first,
                                                startIndex = handoff.second,
                                                isVideo = false,
                                            )
                                        } else {
                                            com.mohamedaminelouati.oplayer.media.RemoteNowPlaying.set(
                                                listOf(
                                                    com.mohamedaminelouati.oplayer.media.RemoteItem(
                                                        url = remoteUrl,
                                                        title = remote?.title.orEmpty(),
                                                        artist = remote?.artist,
                                                        artworkUrl = remote?.artworkUrl,
                                                        mediaId = remote?.videoId?.let { "vaulttube://youtube/$it" },
                                                    )
                                                )
                                            )
                                            playbackConnection.playRemote(
                                                url = remoteUrl,
                                                title = remote?.title,
                                                artist = remote?.artist,
                                                artworkUrl = remote?.artworkUrl,
                                                mediaId = remote?.videoId?.let { "vaulttube://youtube/$it" },
                                                isVideo = false,
                                            )
                                        }
                                    }
                                }
                                com.mohamedaminelouati.oplayer.ui.feature.player.MusicNowPlayingScreen(
                                    playbackConnection = playbackConnection,
                                    onBack = {
                                        if (!navController.popBackStack()) {
                                            navController.navigate(Screen.Main.route) {
                                                popUpTo(Screen.Main.route) { inclusive = false }
                                            }
                                        }
                                    },
                                )
                            }
                            composable(
                                route = Screen.Settings.route,
                                enterTransition = {
                                    fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                            slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(200, easing = FastOutSlowInEasing))
                                },
                                exitTransition = {
                                    fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                            slideOutHorizontally(targetOffsetX = { -it / 4 }, animationSpec = tween(200, easing = FastOutSlowInEasing))
                                },
                                popEnterTransition = {
                                    fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                            slideInHorizontally(initialOffsetX = { -it / 4 }, animationSpec = tween(200, easing = FastOutSlowInEasing))
                                },
                                popExitTransition = {
                                    fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                            slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(200, easing = FastOutSlowInEasing))
                                }
                            ) {
                                SettingsScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route = Screen.Downloads.route,
                                enterTransition = {
                                    fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                            slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = tween(200, easing = FastOutSlowInEasing))
                                },
                                exitTransition = { fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) },
                                popEnterTransition = { fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) },
                                popExitTransition = {
                                    fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                                            slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = tween(200, easing = FastOutSlowInEasing))
                                },
                            ) {
                                com.mohamedaminelouati.oplayer.ui.feature.downloads.DownloadsScreen(
                                    onBack = { navController.popBackStack() },
                                    onPlay = { uri, isVideo ->
                                        if (isVideo) {
                                            navController.navigate(Screen.Player.createRoute(uri, from = "downloads"))
                                        } else {
                                            navController.navigate(Screen.AudioPlayer.createRoute(uri, from = "downloads"))
                                        }
                                    },
                                )
                            }
                        }
                        }
                    }

                    if (securityAppLockEnabled && securityLockType != SecurityLockType.NONE && !isAppUnlocked) {
                        AppLockScreen(
                            lockType = securityLockType,
                            videoViewModel = mainVideoViewModel,
                            onUnlocked = { isAppUnlocked = true }
                        )
                    }
                }
            }
        }
    }
}
}
}

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (isPlayerActive) {
            if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP || keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN) {
                videoViewModel?.dispatchVolumeKeyEvent(keyCode)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPictureInPictureModeState = isInPictureInPictureMode
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val autoPip = videoViewModel?.autoPip?.value ?: false
        if (autoPip && isPlayerActive) {
            val player = playbackConnection.mediaController.value
            if (player != null && player.isPlaying) {
                val isVideo = player.videoSize.width > 0 || player.videoSize.height > 0
                if (isVideo) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val rational = if (player.videoSize.width > 0 && player.videoSize.height > 0) {
                            val aspect = player.videoSize.width.toFloat() / player.videoSize.height.toFloat()
                            if (aspect in 0.45f..2.35f) Rational(player.videoSize.width, player.videoSize.height) else Rational(16, 9)
                        } else Rational(16, 9)
                        val builder = PictureInPictureParams.Builder().setAspectRatio(rational)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            builder.setAutoEnterEnabled(true)
                        }
                        enterPictureInPictureMode(builder.build())
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainScreen(
    videoViewModel: VideoViewModel,
    audioViewModel: AudioViewModel,
    playbackConnection: PlaybackConnection,
    navController: NavHostController,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    isDarkTheme: Boolean,
    initialTab: com.mohamedaminelouati.oplayer.ui.feature.library.MediaTab? = null,
    artworkColorEnabled: Boolean = false
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(Unit) {
        com.mohamedaminelouati.oplayer.data.UserProfilePreferences.init(context)
        com.mohamedaminelouati.oplayer.data.HiddenMediaStore.init(context)
        com.mohamedaminelouati.oplayer.data.TrashStore.init(context)
        com.mohamedaminelouati.oplayer.data.PrivatePlaylistStore.init(context)
        com.mohamedaminelouati.oplayer.data.MetadataOverridesStore.init(context)
    }
    val userProfile by com.mohamedaminelouati.oplayer.data.UserProfilePreferences.state.collectAsStateWithLifecycle()
    if (!userProfile.onboardingDone) {
        com.mohamedaminelouati.oplayer.ui.feature.onboarding.OnboardingScreen(
            initial = userProfile,
            onDone = { com.mohamedaminelouati.oplayer.data.UserProfilePreferences.save(it) },
            onSkip = {
                com.mohamedaminelouati.oplayer.data.UserProfilePreferences.save(
                    userProfile.copy(onboardingDone = true),
                )
            },
        )
        return
    }
    val activity = remember(context) { context.findActivity() }
    val keepScreenOnWhenPaused by videoViewModel.keepScreenOnWhenPaused.collectAsStateWithLifecycle()
    val currentMediaItem by playbackConnection.currentMediaItem.collectAsStateWithLifecycle()
    val isPlaying by playbackConnection.isPlaying.collectAsStateWithLifecycle()
    var isSelectionActive by remember { mutableStateOf(false) }

    LaunchedEffect(currentMediaItem, isPlaying, keepScreenOnWhenPaused) {
        activity?.window?.let { window ->
            val shouldKeepOn = currentMediaItem != null && (isPlaying || keepScreenOnWhenPaused)
            if (shouldKeepOn) {
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    var section by rememberSaveable { mutableStateOf(AppSection.PLAYER) }
    // Bloque B4: el reproductor devuelve la seccion elegida en su barra inferior.
    val sectionRequest by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("section", -1)
        ?.collectAsStateWithLifecycle()
        ?: remember { mutableIntStateOf(-1) }
    LaunchedEffect(sectionRequest) {
        if (sectionRequest >= 0) {
            section = AppSection.fromIndex(sectionRequest)
            navController.currentBackStackEntry?.savedStateHandle?.set("section", -1)
        }
    }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var showSwitcher by remember { mutableStateOf(false) }
    val youtubeState = remember { YouTubeSectionState() }
    val youtubeMusicState = remember { YouTubeSectionState() }
    val reduceMotion = rememberReduceMotion()
    val isShortsActive = section == AppSection.YOUTUBE && youtubeState.selectedTab == YouTubeSectionState.SHORTS_TAB
    val sectionGate = rememberSectionScrollGate()
    val pagerState = rememberPagerState(
        initialPage = AppSection.indexOf(section),
        pageCount = { AppSection.paged.size },
    )
    val sectionStateHolder = rememberSaveableStateHolder()
    val mainScope = rememberCoroutineScope()

    // F0B: barra inferior minimizada por defecto; asoma al deslizar desde los bordes
    // o desde abajo y se vuelve a minimizar sola.
    var libraryBarVisible by remember { mutableStateOf(false) }
    var libraryBarRevealTick by remember { mutableIntStateOf(0) }
    val revealLibraryBar: () -> Unit = {
        libraryBarVisible = true
        libraryBarRevealTick += 1
    }
    LaunchedEffect(libraryBarVisible, libraryBarRevealTick) {
        if (libraryBarVisible) {
            kotlinx.coroutines.delay(4000L)
            libraryBarVisible = false
        }
    }

    // El swipe manda: al cambiar de pagina se actualiza la seccion activa.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (!settingsOpen) section = AppSection.fromIndex(page)
        }
    }
    // Y tocar la barra mueve el pager hasta la seccion elegida.
    LaunchedEffect(section) {
        val target = AppSection.indexOf(section)
        val alreadySettled = pagerState.currentPage == target && pagerState.currentPageOffsetFraction == 0f
        if (!alreadySettled) pagerState.animateScrollToPage(target)
    }

    val mainBarItems = listOf(
        SectionBarItem(stringResource(R.string.nav_player), Icons.Default.PlayArrow),
        SectionBarItem(stringResource(R.string.nav_youtube), Icons.Default.SmartDisplay),
        SectionBarItem(stringResource(R.string.nav_yt_music), Icons.Default.MusicNote),
        SectionBarItem(stringResource(R.string.nav_my_music), Icons.Default.Person),
    )

    val miniVisible = currentMediaItem != null && !isSelectionActive && !isShortsActive

    Scaffold(
        bottomBar = {
            Column {
                // VT-435: con "reducir movimiento" no se anima el mini reproductor.
                AnimatedVisibility(
                    visible = miniVisible,
                    enter = if (reduceMotion) EnterTransition.None
                    else slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = if (reduceMotion) ExitTransition.None
                    else slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    Box(
                        modifier = if (libraryBarVisible && !settingsOpen) Modifier
                        else Modifier.navigationBarsPadding(),
                    ) {
                    NowPlayingBar(
                        playbackConnection = playbackConnection,
                        onAudioClick = { uri ->
                            navController.navigate(Screen.AudioPlayer.createRoute(uri))
                        },
                        onVideoClick = { uri ->
                            if (uri.startsWith("http://") || uri.startsWith("https://")) {
                                val meta = currentMediaItem?.mediaMetadata
                                val queueIndex = playbackConnection.mediaController.value?.currentMediaItemIndex ?: 0
                                val queueItem = com.mohamedaminelouati.oplayer.media.RemoteNowPlaying.itemAt(queueIndex)
                                val videoId = queueItem?.mediaId
                                    ?.takeIf { it.startsWith("vaulttube://youtube/") }
                                    ?.removePrefix("vaulttube://youtube/")
                                    ?: currentMediaItem?.mediaId
                                        ?.takeIf { it.startsWith("vaulttube://youtube/") }
                                        ?.removePrefix("vaulttube://youtube/")
                                navController.navigate(
                                    Screen.Remote.createRoute(
                                        url = uri,
                                        title = queueItem?.title?.takeIf { it.isNotBlank() }
                                            ?: meta?.title?.toString(),
                                        artist = queueItem?.artist ?: meta?.artist?.toString(),
                                        artworkUrl = queueItem?.artworkUrl ?: meta?.artworkUri?.toString(),
                                        videoId = videoId,
                                    )
                                )
                            } else {
                                navController.navigate(Screen.Player.createRoute(uri))
                            }
                        }
                    )
                    }
                }
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.dp)
                )
                // F0B: la barra de 4 secciones arranca oculta; asoma con los gestos y se
                // minimiza sola. El mini reproductor ocupa su lugar cuando esta oculta y
                // queda encima cuando la barra asoma.
                AnimatedVisibility(
                    visible = libraryBarVisible && !settingsOpen,
                    enter = if (reduceMotion) EnterTransition.None
                    else slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = if (reduceMotion) ExitTransition.None
                    else slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                ) {
                    SectionBottomBar(
                        section = section,
                        items = mainBarItems,
                        selectedIndex = AppSection.indexOf(section),
                        onItemSelected = { index ->
                            section = AppSection.fromIndex(index)
                            libraryBarVisible = false
                        },
                        onLongPress = { showSwitcher = true },
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
        val playerArtwork = currentMediaItem?.mediaMetadata?.artworkUri
        val artworkPalette = com.mohamedaminelouati.oplayer.ui.theme.ArtworkColors
            .rememberArtworkPalette(playerArtwork?.toString())
        if (playerArtwork != null && artworkColorEnabled) {
            val tintA = artworkPalette?.first ?: MaterialTheme.colorScheme.primary
            val tintB = artworkPalette?.second ?: MaterialTheme.colorScheme.tertiary
            coil.compose.AsyncImage(
                model = playerArtwork,
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(56.dp)
                    .graphicsLayer {
                        scaleX = 1.25f
                        scaleY = 1.25f
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(
                                tintA.copy(alpha = 0.35f),
                                tintB.copy(alpha = 0.20f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.82f),
                            )
                        )
                    )
            )
        }
        if (settingsOpen) {
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                SettingsScreen(
                    onBack = {
                        settingsOpen = false
                        // Vuelve a la seccion desde la que se abrieron los ajustes.
                        val target = AppSection.indexOf(section)
                        if (pagerState.currentPage != target) {
                            mainScope.launch { pagerState.scrollToPage(target) }
                        }
                    },
                )
            }
        } else {
            SectionPager(
                pagerState = pagerState,
                gate = sectionGate,
                modifier = Modifier.padding(padding).fillMaxSize(),
                onBarShow = { revealLibraryBar() },
                onBottomSwipeUp = { revealLibraryBar() },
            ) { pageSection, isCurrent ->
                sectionStateHolder.SaveableStateProvider(pageSection.name) {
                    when (pageSection) {
                        AppSection.PLAYER -> HomeScreen(
                            viewModel = videoViewModel,
                            audioViewModel = audioViewModel,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            onVideoClick = { videoUri, pos, from ->
                                navController.navigate(Screen.Player.createRoute(videoUri, from = from, pos = pos))
                            },
                            onAudioClick = { audioUri, pos, from ->
                                navController.navigate(Screen.AudioPlayer.createRoute(audioUri, from = from, pos = pos))
                            },
                            onSettingsClick = { settingsOpen = true },
                            onOpenDownloads = { navController.navigate(Screen.Downloads.route) },
                            isFocused = isCurrent,
                            initialTab = initialTab,
                            onSelectionModeChange = { isSelectionActive = it }
                        )

                        AppSection.YOUTUBE -> YouTubeScreen(
                            musicMode = false,
                            state = youtubeState,
                            onPlay = { item, url, queue, startIndex ->
                                com.mohamedaminelouati.oplayer.media.RemoteQueueHandoff.put(queue, startIndex)
                                navController.navigate(
                                    Screen.Remote.createRoute(
                                        url = url,
                                        title = item.title,
                                        artist = item.channel,
                                        artworkUrl = item.thumbnailUrl,
                                        videoId = item.videoId,
                                        channelId = item.channelId,
                                        duration = item.duration,
                                        views = item.viewsText,
                                    )
                                )
                            },
                            onPlayMusic = { item, url, queue, startIndex ->
                                com.mohamedaminelouati.oplayer.media.RemoteQueueHandoff.put(queue, startIndex)
                                navController.navigate(
                                    Screen.MusicRemote.createRoute(
                                        url = url,
                                        title = item.title,
                                        artist = item.channel,
                                        artworkUrl = item.thumbnailUrl,
                                        videoId = item.videoId,
                                        channelId = item.channelId,
                                        duration = item.duration,
                                    )
                                )
                            },
                            playbackConnection = playbackConnection,
                            onOpenDownloads = { navController.navigate(Screen.Downloads.route) },
                            onSettingsClick = { settingsOpen = true },
                            modifier = Modifier.fillMaxSize(),
                        )

                        AppSection.YOUTUBE_MUSIC -> YouTubeScreen(
                            musicMode = true,
                            state = youtubeMusicState,
                            onPlay = { item, url, queue, startIndex ->
                                com.mohamedaminelouati.oplayer.media.RemoteQueueHandoff.put(queue, startIndex)
                                navController.navigate(
                                    Screen.MusicRemote.createRoute(
                                        url = url,
                                        title = item.title,
                                        artist = item.channel,
                                        artworkUrl = item.thumbnailUrl,
                                        videoId = item.videoId,
                                        channelId = item.channelId,
                                        duration = item.duration,
                                    )
                                )
                            },
                            onPlayMusic = { item, url, queue, startIndex ->
                                com.mohamedaminelouati.oplayer.media.RemoteQueueHandoff.put(queue, startIndex)
                                navController.navigate(
                                    Screen.MusicRemote.createRoute(
                                        url = url,
                                        title = item.title,
                                        artist = item.channel,
                                        artworkUrl = item.thumbnailUrl,
                                        videoId = item.videoId,
                                        channelId = item.channelId,
                                        duration = item.duration,
                                    )
                                )
                            },
                            playbackConnection = playbackConnection,
                            onOpenDownloads = { navController.navigate(Screen.Downloads.route) },
                            onSettingsClick = { settingsOpen = true },
                            modifier = Modifier.fillMaxSize(),
                        )

                        AppSection.MY_MUSIC -> com.mohamedaminelouati.oplayer.ui.feature.musicprofile.MusicProfileScreen(
                            modifier = Modifier.fillMaxSize(),
                            onSettingsClick = { settingsOpen = true },
                        )

                        AppSection.SETTINGS -> Unit
                    }
                }
            }
        }
        // Bloque E: mini ventana de video arrastrable en la pantalla principal.
        if (!settingsOpen && section == AppSection.PLAYER && !isSelectionActive) {
            com.mohamedaminelouati.oplayer.ui.common.FloatingVideoWindow(
                playbackConnection = playbackConnection,
                onExpand = {
                    currentMediaItem?.localConfiguration?.uri?.let { uri ->
                        navController.navigate(Screen.Player.createRoute(uri.toString()))
                    }
                },
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomEnd)
                    .padding(padding)
                    .padding(12.dp),
            )
        }
        }
    }

    if (showSwitcher) {
        SectionSwitcherSheet(
            current = section,
            onSelect = { target ->
                showSwitcher = false
                section = target
                libraryBarVisible = false
            },
            onDismiss = { showSwitcher = false },
        )
    }
}
