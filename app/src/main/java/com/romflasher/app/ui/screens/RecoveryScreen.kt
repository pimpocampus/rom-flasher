package com.romflasher.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.romflasher.app.data.models.Recovery
import com.romflasher.app.data.models.RecoveryType
import com.romflasher.app.ui.DeviceViewModel
import com.romflasher.app.ui.RecoveryViewModel
import com.romflasher.app.ui.theme.*

@Composable
fun RecoveryScreen(
    onNavigateBack: () -> Unit,
    recoveryViewModel: RecoveryViewModel = hiltViewModel(),
    deviceViewModel: DeviceViewModel = hiltViewModel()
) {
    val uiState by recoveryViewModel.uiState.collectAsState()
    val device by deviceViewModel.connectedDevice.collectAsState()

    LaunchedEffect(device?.codename) {
        recoveryViewModel.setDeviceCodename(device?.codename)
    }

    Scaffold(
        topBar = {
            SimpleTopBar(title = "Recovery", onNavigateBack = onNavigateBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Boot to Recovery quick action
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
                    Column {
                        Text("Boot to Recovery", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Reboot directly into recovery mode",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = recoveryViewModel::bootToRecovery,
                        enabled = device != null
                    ) {
                        Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Boot")
                    }
                }
            }

            Text(
                "Available Recoveries",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DeepPurple)
                    }
                }
                uiState.isInstalling -> {
                    InstallProgressCard(
                        step = uiState.currentStep,
                        progress = uiState.progressPercent
                    )
                }
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.recoveries, key = { it.id }) { recovery ->
                            RecoveryCard(
                                recovery = recovery,
                                onInstall = { recoveryViewModel.installRecovery(recovery) },
                                isDeviceConnected = device != null
                            )
                        }
                        if (uiState.recoveries.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No recoveries found for your device",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            uiState.successMessage?.let { msg ->
                SuccessBanner(msg) { recoveryViewModel.clearMessages() }
            }
            uiState.errorMessage?.let { err ->
                ErrorBanner(err) { recoveryViewModel.clearMessages() }
            }
        }
    }
}

@Composable
private fun RecoveryCard(
    recovery: Recovery,
    onInstall: () -> Unit,
    isDeviceConnected: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.BuildCircle,
                null,
                tint = when (recovery.type) {
                    RecoveryType.TWRP -> DeepPurple
                    RecoveryType.ORANGEFOX -> CoralRed
                    else -> MaterialTheme.colorScheme.secondary
                },
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(recovery.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "v${recovery.version} • ${recovery.sizeBytes / 1_048_576} MB",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(recovery.type.name, style = MaterialTheme.typography.labelSmall, color = DeepPurple)
            }
            Button(
                onClick = onInstall,
                enabled = isDeviceConnected,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepPurple),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Install", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun InstallProgressCard(step: String, progress: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                progress = { progress / 100f },
                color = DeepPurple,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(step, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = DeepPurple
            )
        }
    }
}
