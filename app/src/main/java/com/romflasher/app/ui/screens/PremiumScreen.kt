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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.romflasher.app.ui.theme.CoralRed
import com.romflasher.app.ui.theme.DeepPurple
import com.romflasher.app.ui.theme.SuccessGreen

@Composable
fun PremiumScreen(onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            SimpleTopBar(title = "Premium", onNavigateBack = onNavigateBack)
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
                // Hero banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(DeepPurple, CoralRed)))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.Stars,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "ROM Flasher Premium",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Unlock the full power of your Android device",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            item {
                Text(
                    "Premium Features",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                PremiumFeatureCard(
                    icon = Icons.Filled.RocketLaunch,
                    title = "500+ Premium ROMs",
                    description = "Access an exclusive library of hand-picked, stable, and feature-rich ROMs for Samsung and Motorola devices."
                )
            }

            item {
                PremiumFeatureCard(
                    icon = Icons.Filled.CloudOff,
                    title = "Ad-Free Experience",
                    description = "Browse and flash without any interruptions. Clean, distraction-free interface."
                )
            }

            item {
                PremiumFeatureCard(
                    icon = Icons.Filled.Tune,
                    title = "Advanced Flash Options",
                    description = "Partition-level flashing, selective wipe, multi-ROM support, and kernel flashing."
                )
            }

            item {
                PremiumFeatureCard(
                    icon = Icons.Filled.CloudUpload,
                    title = "Unlimited Cloud Backups",
                    description = "Store unlimited device backups securely in the cloud. Access them from anywhere."
                )
            }

            item {
                PremiumFeatureCard(
                    icon = Icons.Filled.SupportAgent,
                    title = "Priority Support",
                    description = "Get direct access to our ROM flashing experts with guaranteed 24-hour response time."
                )
            }

            item {
                Text(
                    "Choose Your Plan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                PricingCard(
                    planName = "Monthly",
                    price = "$4.99/month",
                    description = "Billed monthly, cancel anytime",
                    isPopular = false,
                    onSubscribe = { /* TODO: billing */ }
                )
            }

            item {
                PricingCard(
                    planName = "Yearly",
                    price = "$35.99/year",
                    description = "Save 40% vs monthly",
                    isPopular = true,
                    onSubscribe = { /* TODO: billing */ }
                )
            }

            item {
                PricingCard(
                    planName = "Lifetime",
                    price = "$79.99",
                    description = "One-time payment, lifetime access",
                    isPopular = false,
                    onSubscribe = { /* TODO: billing */ }
                )
            }

            item {
                Text(
                    "Purchases are processed by Google Play. Cancel subscriptions anytime from Google Play Store → Subscriptions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun PremiumFeatureCard(icon: ImageVector, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(DeepPurple.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = DeepPurple, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PricingCard(
    planName: String,
    price: String,
    description: String,
    isPopular: Boolean,
    onSubscribe: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPopular) DeepPurple.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
        ),
        border = if (isPopular) {
            CardDefaults.outlinedCardBorder().copy(
                brush = Brush.horizontalGradient(listOf(DeepPurple, CoralRed))
            )
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(planName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (isPopular) {
                        Spacer(Modifier.width(8.dp))
                        Badge(containerColor = CoralRed) {
                            Text("POPULAR", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Text(
                    price,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepPurple
                )
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = onSubscribe,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPopular) DeepPurple else MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(if (isPopular) "Subscribe" else "Get")
            }
        }
    }
}
