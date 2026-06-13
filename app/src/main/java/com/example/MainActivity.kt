package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HubScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.LauncherViewModel
import com.example.viewmodel.ScannedApp

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var activeScreen by remember { mutableStateOf("selection") } // "selection" or "management"
                    var selectedApp by remember { mutableStateOf<ScannedApp?>(null) }

                    // Elegant spring crossfade transitions between Dashboard Screen and Hub Screen
                    AnimatedContent(
                        targetState = activeScreen,
                        transitionSpec = {
                            (fadeIn(animationSpec = spring()) + slideInHorizontally { width -> width / 4 }) togetherWith
                                    (fadeOut(animationSpec = spring()) + slideOutHorizontally { width -> -width / 4 })
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            "selection" -> {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onAppSelected = { app ->
                                        selectedApp = app
                                        activeScreen = "management"
                                    }
                                )
                            }
                            "management" -> {
                                selectedApp?.let { app ->
                                    HubScreen(
                                        viewModel = viewModel,
                                        app = app,
                                        onBack = {
                                            activeScreen = "selection"
                                        }
                                    )
                                } ?: run {
                                    activeScreen = "selection"
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
