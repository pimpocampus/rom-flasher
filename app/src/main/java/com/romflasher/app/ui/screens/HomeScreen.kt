package com.romflasher.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.romflasher.app.data.models.ConnectionStatus
import com.romflasher.app.data.models.Device
import com.romflasher.app.ui.DeviceViewModel
import com.romflasher.app.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToRoms: () -> Unit,
    onNavigateToRecovery: () -> Unit,
    onNavigateToRoot: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onNavigateToSettings: () -> Unit,
    deviceViewModel: DeviceViewModel = hiltViewModel()
) {
    val device by deviceViewModel.connectedDevice.collectAsState()

    Scaffold(
        topBar = {
            HomeTopBar(onNavigateToSettings = onNavigateToSettings)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DeviceStatusCard(device = device, onRefresh = { deviceViewModel.refreshDevice() })
            }

            item {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                QuickActionsGrid(
                    onNavigateToRoms = onNavigateToRoms,
                    onNavigateToRecovery = onNavigateToRecovery,
                    onNavigateToRoot = onNavigateToRoot,
                    onNavigateToBackup = onNavigateToBackup
                )
            }

            item {
                AnnouncementBanner()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(onNavigateToSettings: () -> Unit) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(DeepPurple, CoralRed))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.FlashOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "ROM Flasher",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        actions = {
            IconButton(onClick = onNavigateToSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun DeviceStatusCard(device: Device?, onRefresh: () -> Unit) {
    val statusColor = when (device?.connectionStatus) {
        ConnectionStatus.CONNECTED -> SuccessGreen
        ConnectionStatus.UNAUTHORIZED -> WarningAmber
        ConnectionStatus.FASTBOOT -> DeepPurple
        ConnectionStatus.DOWNLOAD_MODE -> CoralRed
        else -> MaterialTheme.colorScheme.outline
    }

    val statusText = when (device?.connectionStatus) {
        ConnectionStatus.CONNECTED -> "Connected"
        ConnectionStatus.UNAUTHORIZED -> "Unauthorized – Enable USB Debugging"
        ConnectionStatus.FASTBOOT -> "Fastboot Mode"
        ConnectionStatus.DOWNLOAD_MODE -> "Download Mode"
        else -> "No Device Connected"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Connected Device",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (device != null && device.connectionStatus == ConnectionStatus.CONNECTED) {
                DeviceInfo(device = device)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.PhoneAndroid,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Connect your device via USB",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            TextButton(
                onClick = onRefresh,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Refresh")
            }
        }
    }
}

@Composable
private fun DeviceInfo(device: Device) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DeviceInfoRow("Model", "${device.manufacturer} ${device.model}")
        DeviceInfoRow("Android", device.androidVersion)
        DeviceInfoRow("Codename", device.codename)
        DeviceInfoRow("Bootloader", device.bootloaderStatus.name)
    }
}

@Composable
private fun DeviceInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun QuickActionsGrid(
    onNavigateToRoms: () -> Unit,
    onNavigateToRecovery: () -> Unit,
    onNavigateToRoot: () -> Unit,
    onNavigateToBackup: () -> Unit
) {
    val actions = listOf(
        QuickAction("Flash ROM", Icons.Filled.SystemUpdate, DeepPurple, onNavigateToRoms),
        QuickAction("Recovery", Icons.Filled.BuildCircle, Color(0xFF00BCD4), onNavigateToRecovery),
        QuickAction("Root", Icons.Filled.AdminPanelSettings, CoralRed, onNavigateToRoot),
        QuickAction("Backup", Icons.Filled.Backup, SuccessGreen, onNavigateToBackup)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        actions.forEach { action ->
            QuickActionCard(
                action = action,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickActionCard(action: QuickAction, modifier: Modifier = Modifier) {
    Card(
        onClick = action.onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(action.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = action.label,
                    tint = action.color,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AnnouncementBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = DeepPurple.copy(alpha = 0.15f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.NewReleases,
                contentDescription = null,
                tint = DeepPurple,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "New ROMs Available",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Android 15 ROMs for Samsung Galaxy S24 and Motorola Edge 50",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private data class QuickAction(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)
