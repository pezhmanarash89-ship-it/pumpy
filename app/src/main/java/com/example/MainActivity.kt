package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PumpYarApp
import com.example.ui.PumpYarViewModel
import com.example.ui.theme.PumpYarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val viewModel: PumpYarViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val useDarkTheme = uiState.darkModeSetting != "light"

            PumpYarTheme(darkTheme = useDarkTheme) {
                PumpYarApp(uiState = uiState, viewModel = viewModel, isDark = useDarkTheme)
            }
        }
    }
}
