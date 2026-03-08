package com.romflasher.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.romflasher.app.BuildConfig
import com.romflasher.app.ui.AppTheme
import com.romflasher.app.ui.SettingsViewModel
import com.romflasher.app.ui.theme.DeepPurple
import com.romflasher.app.ui.theme.SuccessGreen

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPremium: () -> Unit,
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by settingsViewModel.uiState.collectAsState()

    Scaffold(
        topBar = { SimpleTopBar(title = "Settings", onNavigateBack = onNavigateBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            // Premium section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepPurple.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = DeepPurple, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("ROM Flasher Premium", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    if (uiState.isPremium) "Active" else "Unlock all features",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (uiState.isPremium) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (!uiState.isPremium) {
                            Button(
                                onClick = onNavigateToPremium,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepPurple),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text("Upgrade") }
                        } else {
                            Icon(Icons.Filled.CheckCircle, null, tint = SuccessGreen)
                        }
                    }
                }
            }

            item {
                SettingsSectionHeader("Tools")
            }

            item {
                SettingsTextField(
                    label = "ADB Path",
                    value = uiState.adbPath,
                    onValueChange = settingsViewModel::setAdbPath,
                    placeholder = "adb"
                )
            }

            item {
                SettingsTextField(
                    label = "Fastboot Path",
                    value = uiState.fastbootPath,
                    onValueChange = settingsViewModel::setFastbootPath,
                    placeholder = "fastboot"
                )
            }

            item {
                SettingsSectionHeader("Appearance")
            }

            item {
                SettingsThemeSelector(
                    currentTheme = uiState.theme,
                    onThemeSelected = settingsViewModel::setTheme
                )
            }

            item {
                SettingsSectionHeader("Notifications")
            }

            item {
                SettingsSwitch(
                    label = "Enable Notifications",
                    description = "Flash progress and update alerts",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = settingsViewModel::setNotificationsEnabled
                )
            }

            item {
                SettingsSectionHeader("About")
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AboutRow("Version", BuildConfig.VERSION_NAME)
                        AboutRow("Build", BuildConfig.VERSION_CODE.toString())
                        AboutRow("API", BuildConfig.API_BASE_URL)
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = DeepPurple,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    var text by remember(value) { mutableStateOf(value) }

    OutlinedTextField(
        value = text,
        onValueChange = { text = it; onValueChange(it) },
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
private fun SettingsThemeSelector(currentTheme: AppTheme, onThemeSelected: (AppTheme) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            AppTheme.entries.forEach { theme ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(theme.name, style = MaterialTheme.typography.bodyMedium)
                    RadioButton(
                        selected = currentTheme == theme,
                        onClick = { onThemeSelected(theme) },
                        colors = RadioButtonDefaults.colors(selectedColor = DeepPurple)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitch(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = DeepPurple, checkedTrackColor = DeepPurple.copy(alpha = 0.4f))
            )
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            "$label: ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(80.dp)
        )
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
