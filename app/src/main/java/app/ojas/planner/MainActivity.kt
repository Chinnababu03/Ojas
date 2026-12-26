package app.ojas.planner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.ojas.planner.ui.components.OjasRootShell
import app.ojas.planner.ui.screens.AuthScreen
import app.ojas.planner.ui.state.OjasViewModel
import app.ojas.planner.ui.theme.OjasTheme

class MainActivity : ComponentActivity() {
    private val viewModel: OjasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = state.settings.theme.isDark

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
            }

            OjasTheme(
                themeId = state.settings.theme,
                surfaceStyle = state.settings.surfaceStyle,
            ) {
                AnimatedContent(
                    targetState = state.showAuthGate,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "authGateTransition",
                ) { needsAuth ->
                    if (needsAuth) {
                        AuthScreen(state = state, vm = viewModel)
                    } else {
                        OjasRootShell(state = state, vm = viewModel)
                    }
                }
            }
        }
    }
}
