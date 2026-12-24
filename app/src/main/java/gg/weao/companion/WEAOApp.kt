package gg.weao.companion

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import kotlin.math.roundToInt
import gg.weao.companion.ui.screens.CompareScreen
import gg.weao.companion.ui.screens.ExploitDetailScreen
import gg.weao.companion.ui.screens.ExploitsScreen
import gg.weao.companion.ui.screens.FunPaySellerScreen
import gg.weao.companion.ui.screens.KeyMarketsScreen
import gg.weao.companion.ui.screens.MissingExploitScreen
import gg.weao.companion.ui.screens.MoreScreen
import gg.weao.companion.ui.screens.ScriptCatalogScreen
import gg.weao.companion.ui.screens.ScriptsScreen
import gg.weao.companion.ui.screens.SwipeDeckScreen
import gg.weao.companion.ui.screens.VersionsScreen
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.LocalReduceMotion
import gg.weao.companion.ui.theme.LocalThemeSpec
import kotlinx.coroutines.delay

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
    val scriptCatalog by viewModel.scriptCatalog.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val showUpdateSheet by viewModel.showUpdateSheet.collectAsStateWithLifecycle()
    val autoUpdate by viewModel.autoUpdate.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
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
        durationMillis: Int = 340,
        delayMillis: Int = 0,
        easing: androidx.compose.animation.core.Easing = IosMotion.Decelerate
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

    // Some emulator renderers crash when replaying a blurred RenderNode during navigation.
    val canBlur = Build.VERSION.SDK_INT >= 31 && view.isHardwareAccelerated &&
        Build.HARDWARE != "ranchu" && Build.HARDWARE != "goldfish"
    val backdrop = if (canBlur && !reduceMotion) rememberGraphicsLayer() else null
    Box(Modifier.fillMaxSize()) {
        AmbientBackground()
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (showBottomBar) 92.dp else 20.dp)
            ) { data ->
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .shadow(
                            14.dp,
                            CircleShape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.28f),
                            spotColor = Color.Black.copy(alpha = 0.34f)
                        )
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.96f))
                        .border(
                            if (lightTheme) 1.dp else 0.9.dp,
                            if (lightTheme) LocalThemeSpec.current.glassRimCool.copy(alpha = 0.45f)
                            else Color.White.copy(alpha = 0.28f),
                            CircleShape
                        )
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    data.visuals.actionLabel?.let { label ->
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { data.performAction() }
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                WeaoBottomBar(
                    backdrop = backdrop,
                    currentRoute = route ?: "exploits",
                    navController = navController,
                    simpleMode = simpleMode
                )
            }
        }
    ) { innerPadding ->
        val capture = if (backdrop != null && showBottomBar) Modifier.drawWithContent {
            backdrop.record { this@drawWithContent.drawContent() }
            drawLayer(backdrop)
        } else Modifier
        NavHost(
            navController = navController,
            startDestination = "exploits",
            modifier = Modifier
                .fillMaxSize()
                .then(capture)
        ) {
            composable(
                route = "exploits",
                enterTransition = {
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.982f, animationSpec = calmTween(280))
                },
                exitTransition = {
                    fadeOut(calmTween(150)) + scaleOut(targetScale = 0.975f, animationSpec = calmTween(220))
                },
                popEnterTransition = {
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.975f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(150)) }
            ) {
                ExploitsScreen(
                    dockPadding = innerPadding.calculateBottomPadding(),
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
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.982f, animationSpec = calmTween(280))
                },
                exitTransition = {
                    fadeOut(calmTween(150)) + scaleOut(targetScale = 0.975f, animationSpec = calmTween(220))
                },
                popEnterTransition = {
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.975f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(150)) }
            ) {
                VersionsScreen(
                    dockPadding = innerPadding.calculateBottomPadding(),
                    state = versionsState,
                    onRefresh = viewModel::refreshVersions,
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "scripts",
                enterTransition = {
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.982f, animationSpec = calmTween(280))
                },
                exitTransition = {
                    fadeOut(calmTween(150)) + scaleOut(targetScale = 0.975f, animationSpec = calmTween(220))
                },
                popEnterTransition = {
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.975f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(150)) }
            ) {
                ScriptsScreen(
                    dockPadding = innerPadding.calculateBottomPadding(),
                    scripts = savedScripts,
                    onSave = viewModel::saveScript,
                    onDelete = viewModel::deleteScript,
                    onTogglePin = viewModel::togglePinScript,
                    onDuplicate = viewModel::duplicateScript,
                    onCopyTracked = viewModel::incrementScriptCopy,
                    onAddTemplate = viewModel::addScriptFromTemplate,
                    onImportBackup = viewModel::importScriptsBackup,
                    onOpenCatalog = { navController.navigate("script-catalog") },
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "script-catalog",
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = calmTween(380, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(190))
                },
                exitTransition = { fadeOut(calmTween(170)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 4 },
                        animationSpec = calmTween(350, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(210))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(360, easing = IosMotion.Decelerate)
                    ) + fadeOut(calmTween(220))
                }
            ) {
                val savedIds = remember(savedScripts) { savedScripts.mapTo(HashSet()) { it.id } }
                ScriptCatalogScreen(
                    state = scriptCatalog,
                    savedIds = savedIds,
                    onSearch = viewModel::searchScriptCatalog,
                    onFiltersChange = viewModel::setCatalogFilters,
                    onResetFilters = viewModel::resetCatalogFilters,
                    onRefresh = viewModel::refreshScriptCatalog,
                    onLoadMore = viewModel::loadMoreCatalogScripts,
                    onSaveScript = viewModel::saveCatalogScript,
                    onFetchCode = viewModel::fetchCatalogScriptCode,
                    onBack = { navController.popBackStack() },
                    snackbarHostState = snackbarHostState
                )
            }
            composable(
                route = "more",
                enterTransition = {
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.982f, animationSpec = calmTween(280))
                },
                exitTransition = {
                    fadeOut(calmTween(150)) + scaleOut(targetScale = 0.975f, animationSpec = calmTween(220))
                },
                popEnterTransition = {
                    fadeIn(calmTween(210)) + scaleIn(initialScale = 0.975f, animationSpec = calmTween(280))
                },
                popExitTransition = { fadeOut(calmTween(150)) }
            ) {
                MoreScreen(
                    dockPadding = innerPadding.calculateBottomPadding(),
                    theme = theme,
                    onThemeChange = viewModel::setTheme,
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
                    onOpenCatalog = { navController.navigate("script-catalog") },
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
                        animationSpec = calmTween(380, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(190))
                },
                exitTransition = { fadeOut(calmTween(170)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 4 },
                        animationSpec = calmTween(350, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(210))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(360, easing = IosMotion.Decelerate)
                    ) + fadeOut(calmTween(220))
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
                        animationSpec = calmTween(380, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(190))
                },
                exitTransition = { fadeOut(calmTween(170)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 4 },
                        animationSpec = calmTween(350, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(210))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(360, easing = IosMotion.Decelerate)
                    ) + fadeOut(calmTween(220))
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
                        animationSpec = calmTween(380, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(190))
                },
                exitTransition = { fadeOut(calmTween(170)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 4 },
                        animationSpec = calmTween(350, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(210))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(360, easing = IosMotion.Decelerate)
                    ) + fadeOut(calmTween(220))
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
                        animationSpec = calmTween(380, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(190))
                },
                exitTransition = { fadeOut(calmTween(170)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 4 },
                        animationSpec = calmTween(350, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(210))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(360, easing = IosMotion.Decelerate)
                    ) + fadeOut(calmTween(220))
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
                        animationSpec = calmTween(380, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(190))
                },
                exitTransition = { fadeOut(calmTween(170)) },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 4 },
                        animationSpec = calmTween(350, easing = IosMotion.Decelerate)
                    ) + fadeIn(calmTween(210))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = calmTween(360, easing = IosMotion.Decelerate)
                    ) + fadeOut(calmTween(220))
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
    backdrop: GraphicsLayer?,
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
    var dragX by remember { mutableFloatStateOf(0f) }
    var pressed by remember { mutableStateOf(false) }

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

    val themeSpec = LocalThemeSpec.current
    val light = !themeSpec.isDark
    val colors = MaterialTheme.colorScheme
    val accent = themeSpec.navGlow
    val ink = colors.onSurface
    val base = themeSpec.navBase
    val motion = if (reduceMotion) snap<Float>() else IosMotion.snappySpring()
    val lensBounce = if (reduceMotion) snap<Float>() else IosMotion.bouncySpring()
    Box(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            Modifier.widthIn(max = if (simpleMode) 354.dp else 440.dp)
                .fillMaxWidth().height(68.dp)
                .shadow(18.dp, CircleShape,
                    ambientColor = Color.Black.copy(alpha = if (light) 0.14f else 0.32f),
                    spotColor = Color.Black.copy(alpha = if (light) 0.22f else 0.40f))
                .clip(CircleShape)
        ) {
            // The navigation content is transparent between rows. Underpaint the
            // blurred copy so unfiltered text cannot leak through those gaps.
            Box(Modifier.fillMaxSize().background(base))
            if (backdrop != null) {
                var origin by remember { mutableStateOf(Offset.Zero) }
                Box(Modifier.fillMaxSize()
                    .onGloballyPositioned { origin = it.positionInRoot() }
                    .blur(18.dp)
                    .drawBehind {
                        translate(-origin.x, -origin.y) { drawLayer(backdrop) }
                    })
            }
            val tabWidth = (maxWidth - 12.dp) / tabs.size
            val step = with(density) { tabWidth.toPx() }
            val maxX = step * tabs.lastIndex
            val activeIndex = if (dragging) dragTarget else selectedIndex
            val xTarget = if (dragging) dragX else selectedIndex * step
            val x by animateFloatAsState(
                targetValue = xTarget,
                animationSpec = if (dragging) snap() else motion,
                label = "tabLensPosition"
            )
            // Secondary trailing edge creates authentic liquid droplet stretch while moving or dragging.
            val trailX by animateFloatAsState(
                targetValue = xTarget,
                animationSpec = if (reduceMotion) snap() else spring(
                    dampingRatio = 0.72f,
                    stiffness = 290f
                ),
                label = "tabLensTrail"
            )
            val stretchPx = kotlin.math.abs(x - trailX)
            val stretchRatio = if (step > 0f) (stretchPx / step).coerceIn(0f, 0.55f) else 0f
            val lift by animateFloatAsState(
                targetValue = if (pressed || dragging) 1f else 0f,
                animationSpec = motion,
                label = "tabLensPress"
            )
            val normalizedPos = if (maxX > 0f) (x / maxX).coerceIn(0f, 1f) else 0.5f

            Box(Modifier.fillMaxSize()
                .background(if (backdrop == null) Brush.horizontalGradient(listOf(
                    accent.copy(alpha = if (light) 0.085f else 0.12f),
                    Color.Transparent,
                    colors.secondary.copy(alpha = if (light) 0.075f else 0.10f)
                )) else Brush.verticalGradient(listOf(
                    base.copy(alpha = if (light) 0.84f else 0.44f),
                    base.copy(alpha = if (light) 0.92f else 0.54f)
                )))
                .background(Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (light) 0.26f else 0.14f),
                    0.35f to Color.White.copy(alpha = if (light) 0.06f else 0.028f),
                    1f to colors.secondary.copy(alpha = if (light) 0.06f else 0.055f)
                ))
                .drawBehind {
                    // Traveling top specular reflection following the active liquid droplet
                    val sheenCenter = Offset(size.width * (0.15f + 0.70f * normalizedPos), 0f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (light) 0.28f else 0.16f),
                                Color.Transparent
                            ),
                            center = sheenCenter,
                            radius = size.width * 0.30f
                        ),
                        radius = size.width * 0.30f,
                        center = sheenCenter
                    )
                }
                .border(if (light) 1.dp else 0.95.dp, Brush.linearGradient(
                    0f to if (light) themeSpec.glassRimCool.copy(alpha = 0.52f) else Color.White.copy(alpha = 0.52f),
                    0.40f to themeSpec.glassRimCool.copy(alpha = if (light) 0.34f else 0.14f),
                    0.70f to colors.primary.copy(alpha = if (light) 0.26f else 0.14f),
                    1f to if (light) themeSpec.glassRimCool.copy(alpha = 0.48f) else Color.White.copy(alpha = 0.36f)
                ), CircleShape))

            Box(Modifier.fillMaxSize().padding(6.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        try { waitForUpOrCancellation() } finally { pressed = false }
                    }
                }
                .pointerInput(step, selectedIndex, tabs.size) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragging = true
                            dragTarget = selectedIndex
                            dragX = (it.x - step / 2f).coerceIn(0f, maxX)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragX = (change.position.x - step / 2f).coerceIn(0f, maxX)
                            val next = (dragX / step).roundToInt().coerceIn(tabs.indices)
                            if (next != dragTarget) {
                                dragTarget = next
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragCancel = { dragging = false },
                        onDragEnd = {
                            dragging = false
                            navigateTo(tabs[dragTarget])
                        }
                    )
                }
            ) {
                // Liquid Glass active bubble droplet: expands and stretches organically in flight
                val bubbleCenterX = (x + trailX) * 0.5f
                val extraW = if (reduceMotion) 0f else stretchPx * 0.55f
                Box(Modifier
                    .offset { IntOffset((bubbleCenterX - extraW * 0.5f).roundToInt(), 0) }
                    .size(
                        width = tabWidth + with(density) { extraW.toDp() },
                        height = 56.dp
                    )
                    .graphicsLayer {
                        scaleX = 1f + 0.045f * lift + stretchRatio * 0.14f
                        scaleY = 1f + 0.11f * lift - stretchRatio * 0.07f
                    }
                    .shadow(
                        elevation = (4f + 6f * lift).dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = accent.copy(alpha = if (light) 0.18f else 0.34f),
                        spotColor = Color.Black.copy(alpha = if (light) 0.14f else 0.38f)
                    )
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(
                        if (light) accent.copy(alpha = 0.22f + 0.06f * lift) else Color.White.copy(alpha = 0.16f + 0.08f * lift),
                        accent.copy(alpha = if (light) 0.14f else 0.28f),
                        accent.copy(alpha = if (light) 0.18f else 0.18f)
                    )))
                    .drawBehind {
                        // Convex inner glass dome highlight at top of droplet
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (light) 0.38f else 0.26f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.36f, size.height * 0.08f),
                                radius = size.width * 0.58f
                            ),
                            radius = size.width * 0.58f,
                            center = Offset(size.width * 0.36f, size.height * 0.08f)
                        )
                        // Subtle chromatic bottom caustic glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accent.copy(alpha = if (light) 0.22f else 0.34f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.64f, size.height * 1.02f),
                                radius = size.width * 0.54f
                            ),
                            radius = size.width * 0.54f,
                            center = Offset(size.width * 0.64f, size.height * 1.02f)
                        )
                    }
                    .border(1.dp, Brush.linearGradient(
                        0f to if (light) accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.66f),
                        0.38f to Color.White.copy(alpha = if (light) 0.34f else 0.14f),
                        0.68f to accent.copy(alpha = if (light) 0.34f else 0.30f),
                        1f to if (light) accent.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.44f)
                    ), CircleShape))
                Row(Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { index, tab ->
                        val active = index == activeIndex
                        val color by animateColorAsState(
                            if (active) {
                                if (light) accent else androidx.compose.ui.graphics.lerp(accent, Color.White, 0.39f)
                            } else ink.copy(alpha = 0.78f),
                            animationSpec = if (reduceMotion) snap() else tween(190, easing = IosMotion.Smooth),
                            label = "tabInk"
                        )
                        val scale by animateFloatAsState(
                            targetValue = if (active) (1.10f + 0.04f * lift) else 1f,
                            animationSpec = lensBounce,
                            label = "tabIcon"
                        )
                        var iconPop by remember { mutableStateOf(0f) }
                        LaunchedEffect(active, reduceMotion) {
                            if (active && !reduceMotion) {
                                iconPop = -2.2f
                                delay(95)
                                iconPop = 0f
                            } else {
                                iconPop = 0f
                            }
                        }
                        val iconLiftY by animateFloatAsState(
                            targetValue = iconPop,
                            animationSpec = lensBounce,
                            label = "tabIconLift"
                        )
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight()
                                .semantics { selected = index == selectedIndex }
                                .clickable(interactionSource = null, indication = null, role = Role.Tab) {
                                    navigateTo(tab)
                                },
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(tab.icon, contentDescription = null, tint = color,
                                modifier = Modifier.size(23.dp).graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationY = with(density) { iconLiftY.dp.toPx() }
                                })
                            Spacer(Modifier.height(2.dp))
                            Text(stringResource(tab.labelRes), fontSize = 10.sp, lineHeight = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = color, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
