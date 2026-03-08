package com.romflasher.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.romflasher.app.data.models.FlashStatus
import com.romflasher.app.data.models.FlashOptions
import com.romflasher.app.ui.FlashViewModel
import com.romflasher.app.ui.RomViewModel
import com.romflasher.app.ui.theme.*

@Composable
fun FlashScreen(
    romId: String,
    onNavigateBack: () -> Unit,
    flashViewModel: FlashViewModel = hiltViewModel(),
    romViewModel: RomViewModel = hiltViewModel()
) {
    val uiState by flashViewModel.uiState.collectAsState()
    val romUiState by romViewModel.uiState.collectAsState()
    val rom = romUiState.roms.find { it.id == romId }

    Scaffold(
        topBar = {
            FlashTopBar(
                onNavigateBack = { if (!uiState.isFlashing) onNavigateBack() },
                isFlashing = uiState.isFlashing
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.isFlashing) {
                FlashProgressView(uiState = uiState)
            } else {
                rom?.let { r ->
                    FlashOptionsView(
                        romName = r.name,
                        romVersion = r.version,
                        options = uiState.options,
                        onOptionsChange = flashViewModel::updateOptions,
                        onFlash = { flashViewModel.requestFlash(r) }
                    )
                } ?: run {
                    Text(
                        "ROM not found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Success message
            uiState.successMessage?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, tint = SuccessGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(msg, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
                LaunchedEffect(msg) {
                    kotlinx.coroutines.delay(3000)
                    flashViewModel.clearMessages()
                }
            }

            // Error message
            uiState.errorMessage?.let { err ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Error, null, tint = ErrorRed)
                        Spacer(Modifier.width(8.dp))
                        Text(err, color = ErrorRed)
                    }
                }
            }
        }
    }

    // Confirm dialog
    if (uiState.showConfirmDialog) {
        FlashConfirmDialog(
            romName = uiState.pendingRom?.name ?: "",
            options = uiState.options,
            onConfirm = flashViewModel::confirmFlash,
            onDismiss = flashViewModel::dismissConfirmDialog
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashTopBar(onNavigateBack: () -> Unit, isFlashing: Boolean) {
    TopAppBar(
        title = { Text("Flash ROM", fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onNavigateBack, enabled = !isFlashing) {
                Icon(Icons.Filled.ArrowBack, "Back")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun FlashOptionsView(
    romName: String,
    romVersion: String,
    options: FlashOptions,
    onOptionsChange: (FlashOptions) -> Unit,
    onFlash: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SystemUpdate, null, tint = DeepPurple, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(romName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Version $romVersion", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text("Flash Options", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            FlashOptionToggle(
                label = "Wipe Data / Factory Reset",
                description = "Erases all user data",
                checked = options.wipeData,
                onCheckedChange = { onOptionsChange(options.copy(wipeData = it)) },
                warningColor = true
            )
            FlashOptionToggle(
                label = "Wipe Cache Partition",
                description = "Recommended for clean install",
                checked = options.wipeCache,
                onCheckedChange = { onOptionsChange(options.copy(wipeCache = it)) }
            )
            FlashOptionToggle(
                label = "Reboot After Flash",
                description = "Automatically reboot when done",
                checked = options.rebootAfter,
                onCheckedChange = { onOptionsChange(options.copy(rebootAfter = it)) }
            )
            FlashOptionToggle(
                label = "Verify Checksum",
                description = "Verify file integrity before flashing",
                checked = options.verifyChecksum,
                onCheckedChange = { onOptionsChange(options.copy(verifyChecksum = it)) }
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onFlash,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepPurple
                )
            ) {
                Icon(Icons.Filled.FlashOn, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Flash Now", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FlashOptionToggle(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    warningColor: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (warningColor && checked) CoralRed else MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (warningColor) CoralRed else DeepPurple,
                checkedTrackColor = if (warningColor) CoralRed.copy(alpha = 0.4f) else DeepPurple.copy(alpha = 0.4f)
            )
        )
    }
}

@Composable
private fun FlashProgressView(uiState: com.romflasher.app.ui.FlashUiState) {
    val job = uiState.currentJob ?: return

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f, targetValue = 1f, label = "alpha",
        animationSpec = infiniteRepeatable(
            animation = tween(800), repeatMode = RepeatMode.Reverse
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                DeepPurple.copy(alpha = alpha),
                                DeepPurple.copy(alpha = 0.1f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (job.status == FlashStatus.COMPLETED) {
                    Icon(Icons.Filled.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                } else if (job.status == FlashStatus.FAILED) {
                    Icon(Icons.Filled.Error, null, tint = ErrorRed, modifier = Modifier.size(48.dp))
                } else {
                    CircularProgressIndicator(
                        progress = { job.progressPercent / 100f },
                        modifier = Modifier.size(56.dp),
                        color = DeepPurple,
                        strokeWidth = 5.dp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = when (job.status) {
                    FlashStatus.COMPLETED -> "Flash Successful!"
                    FlashStatus.FAILED -> "Flash Failed"
                    else -> "Flashing in Progress…"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = when (job.status) {
                    FlashStatus.COMPLETED -> SuccessGreen
                    FlashStatus.FAILED -> ErrorRed
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = job.currentStep,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (job.status != FlashStatus.COMPLETED && job.status != FlashStatus.FAILED) {
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { job.progressPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = DeepPurple,
                    trackColor = DeepPurple.copy(alpha = 0.2f)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "${job.progressPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DeepPurple
                )

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CoralRed.copy(alpha = 0.12f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, null, tint = CoralRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Do NOT disconnect your device!",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CoralRed
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashConfirmDialog(
    romName: String,
    options: FlashOptions,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Warning, null, tint = WarningAmber) },
        title = { Text("Confirm Flash", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("You are about to flash: $romName")
                if (options.wipeData) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "⚠ Wipe Data is enabled – ALL user data will be erased!",
                        color = CoralRed,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Make sure you have a backup before proceeding.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
            ) {
                Text("Flash Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private val WarningAmber = com.romflasher.app.ui.theme.WarningAmber
