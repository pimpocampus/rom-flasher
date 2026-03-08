package com.romflasher.app.ui

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class SettingsUiState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val adbPath: String = "adb",
    val fastbootPath: String = "fastboot",
    val notificationsEnabled: Boolean = true,
    val isPremium: Boolean = false,
    val appVersion: String = "1.0.0"
)

enum class AppTheme { LIGHT, DARK, SYSTEM }

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    companion object {
        val KEY_THEME = stringPreferencesKey("theme")
        val KEY_ADB_PATH = stringPreferencesKey("adb_path")
        val KEY_FASTBOOT_PATH = stringPreferencesKey("fastboot_path")
        val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
    }

    val uiState: StateFlow<SettingsUiState> = context.dataStore.data.map { prefs ->
        SettingsUiState(
            theme = AppTheme.valueOf(prefs[KEY_THEME] ?: AppTheme.SYSTEM.name),
            adbPath = prefs[KEY_ADB_PATH] ?: "adb",
            fastbootPath = prefs[KEY_FASTBOOT_PATH] ?: "fastboot",
            notificationsEnabled = prefs[KEY_NOTIFICATIONS] ?: true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            context.dataStore.edit { it[KEY_THEME] = theme.name }
        }
    }

    fun setAdbPath(path: String) {
        viewModelScope.launch {
            context.dataStore.edit { it[KEY_ADB_PATH] = path }
        }
    }

    fun setFastbootPath(path: String) {
        viewModelScope.launch {
            context.dataStore.edit { it[KEY_FASTBOOT_PATH] = path }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            context.dataStore.edit { it[KEY_NOTIFICATIONS] = enabled }
        }
    }
}
