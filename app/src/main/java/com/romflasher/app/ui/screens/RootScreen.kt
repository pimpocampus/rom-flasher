package com.romflasher.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.romflasher.app.data.models.RootType
import com.romflasher.app.ui.DeviceViewModel
import com.romflasher.app.ui.theme.*

/**
 * Screen for managing root options (Magisk, SuperSU, KernelSU).
 */
@Composable
fun RootScreen(
    onNavigateBack: () -> Unit,
    deviceViewModel: DeviceViewModel = hiltViewModel()
) {
    val device by deviceViewModel.connectedDevice.collectAsState()

    Scaffold(
        topBar = { SimpleTopBar(title = "Root Options", onNavigateBack = onNavigateBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Root status banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CoralRed.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, null, tint = CoralRed, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Root Status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                if (device != null) "Device connected – root status unknown" else "No device connected",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text("Choose Root Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            item {
                RootOptionCard(
                    name = "Magisk",
                    description = "The most popular root solution. Systemless root with module support, MagiskHide, and Zygisk. Recommended for most users.",
                    type = RootType.MAGISK,
                    version = "27.0",
                    isRecommended = true,
                    isDeviceConnected = device != null,
                    onInstall = { /* TODO: trigger flash */ }
                )
            }

            item {
                RootOptionCard(
                    name = "Magisk Canary",
                    description = "Latest development build of Magisk. May include experimental features and bug fixes before stable release.",
                    type = RootType.MAGISK_CANARY,
                    version = "27.x (Canary)",
                    isRecommended = false,
                    isDeviceConnected = device != null,
                    onInstall = { }
                )
            }

            item {
                RootOptionCard(
                    name = "KernelSU",
                    description = "Kernel-based root solution. Provides root access through kernel module for supported devices.",
                    type = RootType.KERNELSU,
                    version = "1.0",
                    isRecommended = false,
                    isDeviceConnected = device != null,
                    onInstall = { }
                )
            }

            item {
                RootOptionCard(
                    name = "SuperSU",
                    description = "Classic root solution by Chainfire. Legacy support for older devices. Not actively maintained.",
                    type = RootType.SUPERSU,
                    version = "2.82",
                    isRecommended = false,
                    isDeviceConnected = device != null,
                    onInstall = { }
                )
            }

            item {
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                BootloaderWarningCard()
            }
        }
    }
}

@Composable
private fun RootOptionCard(
    name: String,
    description: String,
    type: RootType,
    version: String,
    isRecommended: Boolean,
    isDeviceConnected: Boolean,
    onInstall: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isRecommended) CardDefaults.outlinedCardBorder() else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Shield,
                        null,
                        tint = when (type) {
                            RootType.MAGISK, RootType.MAGISK_CANARY -> DeepPurple
                            RootType.KERNELSU -> SuccessGreen
                            RootType.SUPERSU -> CoralRed
                        },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                if (isRecommended) {
                    Badge(containerColor = SuccessGreen) {
                        Text("Recommended", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "v$version",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onInstall,
                enabled = isDeviceConnected,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecommended) DeepPurple else MaterialTheme.colorScheme.secondary
                )
            ) {
                Icon(Icons.Filled.InstallMobile, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Install $name")
            }
        }
    }
}

@Composable
private fun BootloaderWarningCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Warning, null, tint = WarningAmber, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    "Bootloader Must Be Unlocked",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = WarningAmber
                )
                Text(
                    "Rooting requires an unlocked bootloader. Unlocking will wipe your device. Back up your data first.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private val WarningAmber = com.romflasher.app.ui.theme.WarningAmber
