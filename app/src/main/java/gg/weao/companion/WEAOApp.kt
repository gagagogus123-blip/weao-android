package gg.weao.companion

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.core.view.WindowCompat
import gg.weao.companion.data.UiMode
import gg.weao.companion.data.UpdateInstaller
import gg.weao.companion.data.bestRecommendationBySection
import gg.weao.companion.data.recommendationScore
import gg.weao.companion.ui.components.AmbientBackground
import gg.weao.companion.ui.components.LaunchScreen
import gg.weao.companion.ui.components.UpdateSheet
import gg.weao.companion.ui.components.WhatsNewSheet
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt
import gg.weao.companion.ui.screens.CompareScreen
import gg.weao.companion.ui.screens.ExploitDetailScreen
import gg.weao.companion.ui.screens.ExploitsScreen
import gg.weao.companion.ui.screens.FunPaySellerScreen
import gg.weao.companion.ui.screens.KeyMarketsScreen
import gg.weao.companion.ui.screens.MissingExploitScreen
import gg.weao.companion.ui.screens.MoreScreen
import gg.weao.companion.ui.screens.ScriptsScreen
import gg.weao.companion.ui.screens.SwipeDeckScreen
import gg.weao.companion.ui.screens.VersionsScreen
import gg.weao.companion.ui.theme.LocalReduceMotion

private data class BottomTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab("exploits", R.string.tab_exploits, Icons.Rounded.Bolt),
    BottomTab("versions", R.string.tab_versions, Icons.Rounded.SystemUpdateAlt),
    BottomTab("scripts", R.string.tab_scripts, Icons.Rounded.Code),
    BottomTab("more", R.string.tab_more, Icons.Rounded.MoreHoriz)
)

@Composable
fun WeaoApp(
    viewModel: MainViewModel,
    suppressOverlays: Boolean = false,
    initialRoute: String? = null,
    onRouteConsumed: () -> Unit = {}
) {
    val exploitsState by viewModel.exploits.collectAsStateWithLifecycle()
    val versionsState by viewModel.versions.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val recentlyViewed by viewModel.recentlyViewed.collectAsStateWithLifecycle()
    val exploitNotes by viewModel.exploitNotes.collectAsStateWithLifecycle()
    val funPaySeller by viewModel.funPaySeller.collectAsStateWithLifecycle()
    val savedScripts by viewModel.savedScripts.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val showUpdateSheet by viewModel.showUpdateSheet.collectAsStateWithLifecycle()
    val autoUpdate by viewModel.autoUpdate.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val accent by viewModel.accent.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val textSize by viewModel.textSize.collectAsStateWithLifecycle()
    val reduceMotion by viewModel.reduceMotion.collectAsStateWithLifecycle()
    val uiMode by viewModel.uiMode.collectAsStateWithLifecycle()
    val simpleMode = uiMode == UiMode.SIMPLE
    val showWhatsNew by viewModel.showWhatsNew.collectAsStateWithLifecycle()
    var showChangelog by remember { mutableStateOf(false) }
    var showLaunchPreview by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val bestBySection = remember(exploitsState.exploits) {
        bestRecommendationBySection(exploitsState.exploits)
    }
    val view = LocalView.current
    val lightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val overlaysPresent by rememberUpdatedState(showWhatsNew || showChangelog || showLaunchPreview || showUpdateSheet)

    LaunchedEffect(overlaysPresent, lightTheme) {
        val controller = view.context.findActivity()?.window?.let { window ->
            WindowCompat.getInsetsController(window, view)
        }
        controller?.isAppearanceLightStatusBars = lightTheme
        controller?.isAppearanceLightNavigationBars = lightTheme
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val showBottomBar = route == null || route in setOf("exploits", "versions", "scripts", "more")

    fun <T> calmTween(
        durationMillis: Int = 300,
        delayMillis: Int = 0,
        easing: androidx.compose.animation.core.Easing = FastOutSlowInEasing
    ): androidx.compose.animation.core.DurationBasedAnimationSpec<T> =
        if (reduceMotion) snap(delayMillis) else tween(durationMillis, delayMillis = delayMillis, easing = easing)

    LaunchedEffect(initialRoute, route) {
        val target = initialRoute ?: return@LaunchedEffect
        if (route == null) return@LaunchedEffect
        when (target) {
            "exploits", "versions" -> navController.navigate(target) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
            "compare" -> navController.navigate("compare") {
                launchSingleTop = true
            }
            "swipe" -> navController.navigate("swipe") {
                launchSingleTop = true
            }
        }
        onRouteConsumed()
    }

    Box(Modifier.fillMaxSize()) {
        AmbientBackground()
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    actionColor = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.small
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                WeaoBottomBar(
                    currentRoute = route ?: "exploits",
                    navController = navController,
                    simpleMode = simpleMode
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "exploits",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(
                route = "exploits",
                enterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.97f, animationSpec = calmTween(260))
                },
                exitTransition = {
                    fadeOut(calmTween(160)) + scaleOut(targetScale = 0.95f, animationSpec = calmTween(200))
                },
                popEnterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.95f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(140)) }
            ) {
                ExploitsScreen(
                    state = exploitsState,
                    filters = filters,
                    favorites = favorites,
                    recentSearches = recentSearches,
                    recentlyViewed = recentlyViewed,
                    simpleMode = simpleMode,
                    onFiltersChange = viewModel::setFilters,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onRememberSearch = viewModel::rememberSearch,
                    onClearRecentSearches = viewModel::clearRecentSearches,
                    onClearRecentlyViewed = viewModel::clearRecentlyViewed,
                    onRefresh = viewModel::refreshExploits,
                    onExploitClick = { exploit ->
                        navController.navigate("exploit/${exploit.id}")
                    },
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "versions",
                enterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.97f, animationSpec = calmTween(260))
                },
                exitTransition = {
                    fadeOut(calmTween(160)) + scaleOut(targetScale = 0.95f, animationSpec = calmTween(200))
                },
                popEnterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.95f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(140)) }
            ) {
                VersionsScreen(
                    state = versionsState,
                    onRefresh = viewModel::refreshVersions,
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "scripts",
                enterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.97f, animationSpec = calmTween(260))
                },
                exitTransition = {
                    fadeOut(calmTween(160)) + scaleOut(targetScale = 0.95f, animationSpec = calmTween(200))
                },
                popEnterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.95f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(140)) }
            ) {
                ScriptsScreen(
                    scripts = savedScripts,
                    onSave = viewModel::saveScript,
                    onDelete = viewModel::deleteScript,
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "more",
                enterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.97f, animationSpec = calmTween(260))
                },
                exitTransition = {
                    fadeOut(calmTween(160)) + scaleOut(targetScale = 0.95f, animationSpec = calmTween(200))
                },
                popEnterTransition = {
                    fadeIn(calmTween(220)) + scaleIn(initialScale = 0.95f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(140)) }
            ) {
                MoreScreen(
                    theme = theme,
                    onThemeChange = viewModel::setTheme,
                    accent = accent,
                    onAccentChange = viewModel::setAccent,
                    appLanguage = appLanguage,
                    onLanguageChange = viewModel::setAppLanguage,
                    textSize = textSize,
                    onTextSizeChange = viewModel::setTextSize,
                    reduceMotion = reduceMotion,
                    onReduceMotionChange = viewModel::setReduceMotion,
                    simpleMode = simpleMode,
                    onFullModeChange = { full ->
                        viewModel.setUiMode(if (full) UiMode.FULL else UiMode.SIMPLE)
                    },
                    onRandomExploit = {
                        exploitsState.exploits.randomOrNull()?.let { exploit ->
                            navController.navigate("exploit/${exploit.id}")
                        }
                    },
                    onOpenSwipeDeck = { navController.navigate("swipe") },
                    onOpenCompare = { navController.navigate("compare") },
                    onOpenKeyMarkets = { navController.navigate("key-markets") },
                    autoUpdate = autoUpdate,
                    updateState = updateState,
                    onToggleAutoUpdate = viewModel::setAutoUpdate,
                    onCheckUpdates = {
                        viewModel.checkForUpdates(force = true, showSheet = true)
                    },
                    onClearCache = viewModel::clearCache,
                    onOpenChangelog = { showChangelog = true },
                    onOpenLaunchPreview = { showLaunchPreview = true },
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "swipe",
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = calmTween(360, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                exitTransition = { fadeOut(calmTween(140)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = calmTween(320, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(340, easing = FastOutSlowInEasing)
                    ) + fadeOut(calmTween(240))
                }
            ) {
                SwipeDeckScreen(
                    exploits = exploitsState.exploits,
                    favorites = favorites,
                    loading = exploitsState.isLoading,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onOpenDetails = { exploit ->
                        navController.navigate("exploit/${exploit.id}")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "compare?left={left}&right={right}",
                arguments = listOf(
                    navArgument("left") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("right") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                ),
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = calmTween(360, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                exitTransition = { fadeOut(calmTween(140)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = calmTween(320, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(340, easing = FastOutSlowInEasing)
                    ) + fadeOut(calmTween(240))
                }
            ) { entry ->
                CompareScreen(
                    exploits = exploitsState.exploits,
                    initialLeftId = entry.arguments?.getString("left"),
                    initialRightId = entry.arguments?.getString("right"),
                    onBack = { navController.popBackStack() },
                    onOpenExploit = { exploit ->
                        navController.navigate("exploit/${exploit.id}")
                    }
                )
            }
            composable(
                route = "key-markets?exploitId={exploitId}",
                arguments = listOf(
                    navArgument("exploitId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                ),
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = calmTween(360, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                exitTransition = { fadeOut(calmTween(140)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = calmTween(320, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(340, easing = FastOutSlowInEasing)
                    ) + fadeOut(calmTween(240))
                }
            ) { entry ->
                KeyMarketsScreen(
                    exploits = exploitsState.exploits,
                    initialExploitId = entry.arguments?.getString("exploitId"),
                    onOpenSeller = { title ->
                        val route = if (title.isBlank()) {
                            "funpay-seller"
                        } else {
                            "funpay-seller?exploit=${Uri.encode(title)}"
                        }
                        navController.navigate(route)
                    },
                    onBack = { navController.popBackStack() },
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "funpay-seller?exploit={exploit}",
                arguments = listOf(
                    navArgument("exploit") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                ),
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = calmTween(360, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                exitTransition = { fadeOut(calmTween(140)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = calmTween(320, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(340, easing = FastOutSlowInEasing)
                    ) + fadeOut(calmTween(240))
                }
            ) { entry ->
                FunPaySellerScreen(
                    state = funPaySeller,
                    initialExploitTitle = entry.arguments?.getString("exploit"),
                    onRefresh = viewModel::refreshFunPaySeller,
                    onBack = { navController.popBackStack() },
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "exploit/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = calmTween(360, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                exitTransition = { fadeOut(calmTween(140)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = calmTween(320, easing = FastOutSlowInEasing)
                    ) + fadeIn(calmTween(220))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(340, easing = FastOutSlowInEasing)
                    ) + fadeOut(calmTween(240))
                }
            ) { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                val exploit = exploitsState.exploits.firstOrNull { it.id == id }
                if (exploit != null) {
                    LaunchedEffect(exploit.id) { viewModel.markViewed(exploit.id) }
                    val currentVersions = versionsState.current?.entries
                        ?.mapValues { it.value.hash }
                        .orEmpty()
                    val related = exploitsState.exploits
                        .filter { it.id != exploit.id && it.section == exploit.section }
                        .take(8)
                    val bestAlternative = exploitsState.exploits
                        .filter { it.id != exploit.id && it.section == exploit.section }
                        .maxByOrNull { recommendationScore(it) }
                    ExploitDetailScreen(
                        exploit = exploit,
                        currentVersions = currentVersions,
                        relatedExploits = related,
                        isFavorite = id in favorites,
                        onToggleFavorite = { viewModel.toggleFavorite(id) },
                        onExploitClick = { next ->
                            navController.navigate("exploit/${next.id}")
                        },
                        onOpenKeyMarkets = {
                            navController.navigate("key-markets?exploitId=${exploit.id}")
                        },
                        onCompare = {
                            val right = bestAlternative?.let { "&right=${it.id}" }.orEmpty()
                            navController.navigate("compare?left=${exploit.id}$right")
                        },
                        bestAlternative = bestAlternative,
                        bestRecommendation = bestBySection[exploit.section] ?: 0,
                        note = exploitNotes[exploit.id].orEmpty(),
                        simpleMode = simpleMode,
                        onSaveNote = { viewModel.setExploitNote(exploit.id, it) },
                        onBack = { navController.popBackStack() },
                        snackbarHostState = snackbarHostState,
                        loadChangelogs = viewModel::loadChangelogs
                    )
                } else {
                    MissingExploitScreen(
                        loading = exploitsState.isLoading,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
    }

    if (showLaunchPreview) {
        LaunchScreen(onSkip = { showLaunchPreview = false }, preview = true)
    }

    if (showUpdateSheet && !suppressOverlays && !showLaunchPreview) {
        UpdateSheet(
            state = updateState,
            onDismiss = viewModel::dismissUpdateSheet,
            onDownload = viewModel::downloadUpdate,
            onInstall = {
                val path = updateState.downloadedPath
                if (path != null && UpdateInstaller.install(context, File(path))) {
                    viewModel.dismissUpdateSheet()
                }
            },
            onRetry = {
                if (updateState.available && updateState.info != null) {
                    viewModel.downloadUpdate()
                } else {
                    viewModel.checkForUpdates(force = true, showSheet = true)
                }
            }
        )
    }

    when {
        showWhatsNew && !suppressOverlays && !showUpdateSheet && !showLaunchPreview -> {
            WhatsNewSheet(onDismiss = viewModel::dismissWhatsNew)
        }
        showChangelog && !suppressOverlays && !showUpdateSheet && !showLaunchPreview -> {
            WhatsNewSheet(onDismiss = { showChangelog = false })
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun WeaoBottomBar(
    currentRoute: String,
    navController: NavHostController,
    simpleMode: Boolean
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val reduceMotion = LocalReduceMotion.current
    val tabs = remember(simpleMode) {
        if (simpleMode) bottomTabs.filterNot { it.route == "scripts" } else bottomTabs
    }
    val selectedIndex = tabs
        .indexOfFirst { it.route == currentRoute }
        .coerceAtLeast(0)
    var dragTarget by remember { mutableIntStateOf(selectedIndex) }
    var dragging by remember { mutableStateOf(false) }
    var bubbleX by remember { mutableFloatStateOf(Float.NaN) }
    var bubbleVelocity by remember { mutableFloatStateOf(0f) }
    var targetX by remember { mutableFloatStateOf(Float.NaN) }
    var stretch by remember { mutableFloatStateOf(0f) }
    var pressed by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex) {
        if (!dragging) dragTarget = selectedIndex
    }

    fun navigateTo(tab: BottomTab) {
        if (tab.route == currentRoute) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 8.dp)
        ) {
            val barWidthPx = with(density) { maxWidth.toPx() }
            val itemWidthPx = barWidthPx / tabs.size
            val pillWidthPx = with(density) { 46.dp.toPx() }
            val pillHeight = 46.dp
            val maxBubbleX = (barWidthPx - pillWidthPx).coerceAtLeast(0f)
            // A compact rounded square around the icon. The label lives below it.
            val pillShape = RoundedCornerShape(15.dp)
            val centerFor: (Int) -> Float = { index ->
                (index * itemWidthPx + itemWidthPx / 2f - pillWidthPx / 2f)
                    .coerceIn(0f, maxBubbleX)
            }
            val visualIndex = if (dragging) dragTarget else selectedIndex
            val lightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
            val pressScale by animateFloatAsState(
                targetValue = if (pressed) 1.10f else 1f,
                animationSpec = if (reduceMotion) snap() else spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "navPressScale"
            )
            val bubbleColors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.tertiary,
                MaterialTheme.colorScheme.primary
            )
            val soapTintAlpha = if (lightTheme) 0.11f else 0.07f
            val rimAlpha = if (lightTheme) 0.72f else 0.88f
            val baseAlpha = if (lightTheme) 0.60f else 0.36f

            LaunchedEffect(barWidthPx, itemWidthPx, selectedIndex) {
                if (barWidthPx <= 0f) return@LaunchedEffect
                if (bubbleX.isNaN()) {
                    bubbleX = centerFor(selectedIndex)
                    bubbleVelocity = 0f
                }
                if (!dragging) {
                    targetX = centerFor(selectedIndex)
                }
            }

            // Underdamped spring simulation: the bubble lags, overshoots and
            // wobbles after release instead of snapping to the tab.
            LaunchedEffect(barWidthPx, itemWidthPx, pillWidthPx, reduceMotion) {
                var lastFrame = 0L
                while (true) {
                    withFrameNanos { now ->
                        if (bubbleX.isNaN() || targetX.isNaN()) return@withFrameNanos
                        if (lastFrame == 0L) lastFrame = now
                        val dt = ((now - lastFrame) / 1_000_000_000f)
                            .coerceIn(0.001f, 0.032f)
                        lastFrame = now
                        val target = targetX.coerceIn(0f, maxBubbleX)
                        if (reduceMotion) {
                            bubbleX = target
                            bubbleVelocity = 0f
                            stretch = 0f
                            return@withFrameNanos
                        }
                        val springK = 900f
                        val damping = 17f
                        val acceleration = -springK * (bubbleX - target) -
                            damping * bubbleVelocity
                        bubbleVelocity += acceleration * dt
                        val nextX = bubbleX + bubbleVelocity * dt
                        when {
                            nextX < 0f -> {
                                bubbleX = 0f
                                bubbleVelocity = -bubbleVelocity * 0.28f
                            }
                            nextX > maxBubbleX -> {
                                bubbleX = maxBubbleX
                                bubbleVelocity = -bubbleVelocity * 0.28f
                            }
                            else -> bubbleX = nextX
                        }
                        if (abs(bubbleX - target) < 0.35f &&
                            abs(bubbleVelocity) < 1.5f
                        ) {
                            bubbleX = target
                            bubbleVelocity = 0f
                        }
                        // Easier to stretch than before, but still bounded so
                        // the square never turns into a flat pancake.
                        stretch = (bubbleVelocity / 6500f)
                            .coerceIn(-0.16f, 0.16f)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            pressed = true
                            waitForUpOrCancellation()
                            pressed = false
                        }
                    }
                    .pointerInput(barWidthPx, itemWidthPx, pillWidthPx, selectedIndex) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                dragging = true
                                dragTarget = selectedIndex
                                targetX = (offset.x - pillWidthPx / 2f)
                                    .coerceIn(0f, maxBubbleX)
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val base = if (targetX.isNaN()) {
                                    centerFor(selectedIndex)
                                } else {
                                    targetX
                                }
                                targetX = (base + dragAmount).coerceIn(0f, maxBubbleX)
                                val nextIndex = ((targetX + pillWidthPx / 2f) / itemWidthPx)
                                    .toInt()
                                    .coerceIn(0, tabs.lastIndex)
                                if (nextIndex != dragTarget) {
                                    dragTarget = nextIndex
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDragEnd = {
                                val target = dragTarget
                                dragging = false
                                targetX = centerFor(target)
                                if (target != selectedIndex) {
                                    navigateTo(tabs[target])
                                }
                            },
                            onDragCancel = {
                                dragging = false
                                dragTarget = selectedIndex
                                targetX = centerFor(selectedIndex)
                            }
                        )
                    }
            ) {
                val drawX = if (bubbleX.isNaN()) centerFor(selectedIndex) else bubbleX
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = drawX.roundToInt(),
                                y = with(density) { 4.dp.roundToPx() }
                            )
                        }
                        .size(width = 46.dp, height = pillHeight)
                        .graphicsLayer {
                            scaleX = (1f + stretch) * pressScale
                            scaleY = (1f - stretch * 0.58f) * pressScale
                            rotationZ = stretch * 9f
                        }
                        .shadow(
                            elevation = if (pressed) 10.dp else 6.dp,
                            shape = pillShape,
                            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        )
                        .clip(pillShape)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = baseAlpha)
                        )
                        .drawBehind {
                            // Very light prismatic wash; the color lives mostly on the rim.
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = bubbleColors.map {
                                        it.copy(alpha = soapTintAlpha)
                                    },
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height)
                                )
                            )
                            val mainHighlight = Offset(
                                size.width * 0.30f,
                                size.height * 0.22f
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.58f),
                                        Color.White.copy(alpha = 0.12f),
                                        Color.Transparent
                                    ),
                                    center = mainHighlight,
                                    radius = size.width * 0.34f
                                ),
                                radius = size.width * 0.34f,
                                center = mainHighlight
                            )
                            val smallHighlight = Offset(
                                size.width * 0.76f,
                                size.height * 0.78f
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.22f),
                                        Color.Transparent
                                    ),
                                    center = smallHighlight,
                                    radius = size.width * 0.22f
                                ),
                                radius = size.width * 0.22f,
                                center = smallHighlight
                            )
                        }
                        .border(
                            width = 1.6.dp,
                            brush = Brush.sweepGradient(
                                colors = bubbleColors.map {
                                    it.copy(
                                        alpha = (rimAlpha * (1f + abs(stretch) * 0.8f))
                                            .coerceAtMost(1f)
                                    )
                                }
                            ),
                            shape = pillShape
                        )
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { index, tab ->
                        val active = index == visualIndex
                        val contentColor by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = if (reduceMotion) snap() else tween(180),
                            label = "navColor_$index"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (active) 1.12f else 1f,
                            animationSpec = if (reduceMotion) snap() else spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "navIconScale_$index"
                        )
                        val interaction = remember(tab.route) { MutableInteractionSource() }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null
                                ) { navigateTo(tab) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // The label sits below the bubble, not inside it.
                            Spacer(Modifier.height(14.dp))
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (active) MaterialTheme.colorScheme.onSurface else contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(Modifier.height(18.dp))
                            Text(
                                text = stringResource(tab.labelRes),
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
