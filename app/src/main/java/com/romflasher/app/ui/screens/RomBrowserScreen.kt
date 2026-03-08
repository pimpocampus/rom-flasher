package com.romflasher.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.romflasher.app.data.models.Rom
import com.romflasher.app.data.models.RomType
import com.romflasher.app.ui.DeviceViewModel
import com.romflasher.app.ui.RomViewModel
import com.romflasher.app.ui.theme.CoralRed
import com.romflasher.app.ui.theme.DeepPurple
import com.romflasher.app.ui.theme.SuccessGreen

@Composable
fun RomBrowserScreen(
    onNavigateBack: () -> Unit,
    onNavigateToFlash: (String) -> Unit,
    onNavigateToPremium: () -> Unit,
    romViewModel: RomViewModel = hiltViewModel(),
    deviceViewModel: DeviceViewModel = hiltViewModel()
) {
    val uiState by romViewModel.uiState.collectAsState()
    val device by deviceViewModel.connectedDevice.collectAsState()

    LaunchedEffect(device?.codename) {
        romViewModel.setDeviceCodename(device?.codename)
    }

    Scaffold(
        topBar = {
            RomBrowserTopBar(
                onNavigateBack = onNavigateBack,
                searchQuery = uiState.searchQuery,
                onSearchChange = romViewModel::setSearchQuery,
                onRefresh = romViewModel::refreshRoms
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Type filter chips
            TypeFilterRow(
                selectedType = uiState.selectedType,
                onTypeSelected = romViewModel::setTypeFilter
            )

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DeepPurple)
                    }
                }
                uiState.roms.isEmpty() -> {
                    EmptyRomList(onRefresh = romViewModel::refreshRoms)
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.roms, key = { it.id }) { rom ->
                            RomCard(
                                rom = rom,
                                deviceCodename = device?.codename,
                                onFlash = {
                                    if (rom.isPremium) onNavigateToPremium()
                                    else onNavigateToFlash(rom.id)
                                }
                            )
                        }
                    }
                }
            }

            uiState.errorMessage?.let { error ->
                Snackbar(modifier = Modifier.padding(16.dp)) {
                    Text(error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RomBrowserTopBar(
    onNavigateBack: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit
) {
    TopAppBar(
        title = {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search ROMs…", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(20.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Filled.ArrowBack, "Back")
            }
        },
        actions = {
            IconButton(onClick = onRefresh) {
                Icon(Icons.Filled.Refresh, "Refresh")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun TypeFilterRow(
    selectedType: RomType?,
    onTypeSelected: (RomType?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedType == null,
                onClick = { onTypeSelected(null) },
                label = { Text("All") },
                leadingIcon = if (selectedType == null) {
                    { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }
                } else null
            )
        }
        items(RomType.entries) { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = { onTypeSelected(if (selectedType == type) null else type) },
                label = { Text(type.name) },
                leadingIcon = if (selectedType == type) {
                    { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }
                } else null
            )
        }
    }
}

@Composable
private fun RomCard(
    rom: Rom,
    deviceCodename: String?,
    onFlash: () -> Unit
) {
    val isCompatible = deviceCodename == null ||
            rom.compatibleDevices.any { it.equals(deviceCodename, ignoreCase = true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = rom.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (rom.isPremium) {
                            Spacer(Modifier.width(6.dp))
                            Badge(containerColor = CoralRed) {
                                Text("PRO", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text(
                        text = "v${rom.version} • Android ${rom.androidVersion}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (rom.maintainer.isNotBlank()) {
                        Text(
                            text = "by ${rom.maintainer}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Badge(
                        containerColor = when (rom.type) {
                            RomType.CUSTOM -> DeepPurple.copy(alpha = 0.8f)
                            RomType.STOCK -> SuccessGreen.copy(alpha = 0.8f)
                            RomType.GSI -> CoralRed.copy(alpha = 0.8f)
                            RomType.FIRMWARE -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                        }
                    ) {
                        Text(rom.type.name, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = rom.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Star,
                            null,
                            tint = WarningAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            "%.1f".format(rom.rating),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "${rom.sizeBytes / 1_048_576} MB",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!isCompatible) {
                        Text(
                            "⚠ Incompatible",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralRed
                        )
                    }
                }

                Button(
                    onClick = onFlash,
                    enabled = isCompatible,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (rom.isPremium) CoralRed else DeepPurple
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        if (rom.isPremium) Icons.Filled.Lock else Icons.Filled.FlashOn,
                        null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (rom.isPremium) "PRO" else "Flash", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun EmptyRomList(onRefresh: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Filled.CloudOff,
                null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "No ROMs found",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onRefresh) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Refresh")
            }
        }
    }
}

// Color alias
private val WarningAmber = com.romflasher.app.ui.theme.WarningAmber
