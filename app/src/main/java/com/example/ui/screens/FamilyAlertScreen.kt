package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LifeLinkUiState
import com.example.ui.components.AvatarInitials
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.SimulatedMapCard
import com.example.ui.components.SimulatedNoticeRow
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CriticalRedBorder
import com.example.ui.theme.CriticalRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceCard

@Composable
fun FamilyAlertScreen(
    uiState: LifeLinkUiState,
    onBack: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var showCallDialog by remember { mutableStateOf(false) }
    var showMapDialog by remember { mutableStateOf(false) }

    val alert = uiState.activeAlert
    val locationName = alert?.locationName ?: uiState.telemetry.locationName
    val coords = alert?.coords ?: uiState.telemetry.formattedCoords
    val timestamp = alert?.timestamp ?: "Dec 24, 2026 · Simulated"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("family_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = InkPrimary
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            DemoModeBadge(label = "Family view · Simulated", modifier = Modifier.padding(end = 12.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "Emergency alert received",
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Detected $timestamp",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = CriticalRed
                )
            }

            SimulatedNoticeRow(
                text = "FAMILY MEMBER VIEW – SIMULATED ALERT. Previewing what registered contacts see on their phone."
            )

            // Person Details Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CriticalRedBorder)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CriticalRedSoft)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = "Urgent alert",
                            tint = CriticalRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "No response to 15-second safety verification",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CriticalRed
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AvatarInitials(name = uiState.userProfile.fullName, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.userProfile.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary
                            )
                            Text(
                                text = "${uiState.userProfile.mobileNumber} · Blood group ${uiState.userProfile.bloodGroup}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = InkMuted
                            )
                        }
                    }
                }
            }

            SimulatedMapCard(
                locationName = locationName,
                coords = coords,
                isEmergency = true,
                heightRatio = 16f / 10f
            )

            // Recommended Actions Checklist
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Recommended next steps",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Column {
                        ChecklistStepRow("Call ${uiState.userProfile.fullName} right away to confirm if they can answer.")
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        ChecklistStepRow("Share the pinned GPS location with nearby family or friends.")
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        ChecklistStepRow("If unreachable after two calls, contact local emergency services (108 / 112) with the coordinates.")
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        ChecklistStepRow("Share blood group (${uiState.userProfile.bloodGroup}) with first responders if needed.")
                    }
                }
            }

            OutlinedButton(
                onClick = onResetDemo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("family_reset_demo_button"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderStrong)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset demonstration", color = InkPrimary, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Thumb-friendly bottom bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 580.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showMapDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("family_open_map_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderStrong)
                    ) {
                        Icon(Icons.Outlined.Map, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open map", color = InkPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { showCallDialog = true },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp)
                            .testTag("family_call_contact_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGreen,
                            contentColor = SurfaceCard
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                    ) {
                        Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call contact", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showCallDialog) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            containerColor = SurfaceCard,
            titleContentColor = InkPrimary,
            textContentColor = InkSecondary,
            title = { Text("Simulated call preview", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "In a production build, this button calls ${uiState.userProfile.fullName} (${uiState.userProfile.mobileNumber}). " +
                        "No real phone call is placed in demo mode.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showCallDialog = false }) {
                    Text("Close", color = BrandGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showMapDialog) {
        AlertDialog(
            onDismissRequest = { showMapDialog = false },
            containerColor = SurfaceCard,
            titleContentColor = InkPrimary,
            textContentColor = InkSecondary,
            title = { Text("Simulated GPS coordinates", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "$locationName\n$coords\n\nThese coordinates are simulated for prototype demonstration.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                )
            },
            confirmButton = {
                TextButton(onClick = { showMapDialog = false }) {
                    Text("Close", color = BrandGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun ChecklistStepRow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = BrandGreen,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary
        )
    }
}
