package com.romflasher.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.romflasher.app.ui.theme.RomFlasherTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settingsState by settingsViewModel.uiState.collectAsState()

            val darkTheme = when (settingsState.theme) {
                com.romflasher.app.ui.AppTheme.DARK -> true
                com.romflasher.app.ui.AppTheme.LIGHT -> false
                com.romflasher.app.ui.AppTheme.SYSTEM -> isSystemInDarkTheme()
            }

            RomFlasherTheme(darkTheme = darkTheme) {
                RomFlasherNavGraph()
            }
        }
    }
}
