package gg.weao.companion

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gg.weao.companion.ui.components.LaunchScreen
import gg.weao.companion.ui.theme.IosMotion
import gg.weao.companion.ui.theme.WeaoTheme
import gg.weao.companion.util.WeaoDates
import kotlinx.coroutines.delay

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var pendingRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WeaoDates.updateLocale(this)
        pendingRoute = shortcutRoute(intent)
        setContent {
            val theme by viewModel.theme.collectAsStateWithLifecycle()
            val accent by viewModel.accent.collectAsStateWithLifecycle()
            val textSize by viewModel.textSize.collectAsStateWithLifecycle()
            val reduceMotion by viewModel.reduceMotion.collectAsStateWithLifecycle()
            val exploits by viewModel.exploits.collectAsStateWithLifecycle()
            var minimumElapsed by rememberSaveable { mutableStateOf(false) }
            var maximumElapsed by rememberSaveable { mutableStateOf(false) }
            var skipped by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                delay(1000)
                minimumElapsed = true
            }
            LaunchedEffect(Unit) {
                delay(2600)
                maximumElapsed = true
            }

            val showLaunch = !skipped &&
                !maximumElapsed &&
                (!minimumElapsed || (exploits.isLoading && exploits.exploits.isEmpty()))

            WeaoTheme(
                theme = theme,
                accent = accent,
                textSize = textSize,
                reduceMotion = reduceMotion
            ) {
                Box(Modifier.fillMaxSize()) {
                    WeaoApp(
                        viewModel = viewModel,
                        suppressOverlays = showLaunch,
                        initialRoute = pendingRoute,
                        onRouteConsumed = { pendingRoute = null }
                    )
                    AnimatedVisibility(
                        visible = showLaunch,
                        enter = EnterTransition.None,
                        exit = if (reduceMotion) {
                            ExitTransition.None
                        } else {
                            fadeOut(tween(420, easing = IosMotion.Decelerate)) + scaleOut(
                                targetScale = 1.055f,
                                animationSpec = tween(480, easing = IosMotion.Decelerate)
                            )
                        }
                    ) {
                        LaunchScreen(onSkip = { skipped = true })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingRoute = shortcutRoute(intent)
    }

    private fun shortcutRoute(intent: Intent?): String? =
        when (intent?.getStringExtra("shortcut")) {
            "exploits", "versions", "compare", "swipe" -> intent.getStringExtra("shortcut")
            else -> null
        }

    override fun onResume() {
        super.onResume()
        viewModel.setAppActive(true)
        viewModel.refreshIfStale()
    }

    override fun onPause() {
        viewModel.setAppActive(false)
        super.onPause()
    }
}
