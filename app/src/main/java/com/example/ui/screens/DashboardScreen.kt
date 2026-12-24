package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LifeLinkUiState
import com.example.model.ProtectionStatus
import com.example.ui.components.AvatarInitials
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.rememberTactilePressState
import com.example.ui.components.tactilePress
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenBorder
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.BrandGreenText
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CriticalRedBorder
import com.example.ui.theme.CriticalRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSubtle

@Composable
fun DashboardScreen(
    uiState: LifeLinkUiState,
    onToggleProtection: (Boolean) -> Unit,
    onSimulateAccident: () -> Unit,
    onManualSos: () -> Unit,
    onOpenSensors: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenAlertView: () -> Unit,
    onResetDemo: () -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDemoChecklist by remember { mutableStateOf(false) }
    val (simPressed, simPointer) = rememberTactilePressState()
    val (sosPressed, sosPointer) = rememberTactilePressState()

    val isAlertState = uiState.protectionStatus == ProtectionStatus.ACCIDENT_DETECTED ||
        uiState.protectionStatus == ProtectionStatus.ALERT_SENT

    val statusDotColor by animateColorAsState(
        targetValue = when (uiState.protectionStatus) {
            ProtectionStatus.PROTECTED -> BrandGreen
            ProtectionStatus.PAUSED -> InkMuted
            ProtectionStatus.ACCIDENT_DETECTED, ProtectionStatus.ALERT_SENT -> CriticalRed
        },
        animationSpec = tween(250),
        label = "status_dot"
    )

    val statusLabel = when (uiState.protectionStatus) {
        ProtectionStatus.PROTECTED -> "YOU ARE PROTECTED"
        ProtectionStatus.PAUSED -> "PROTECTION PAUSED"
        ProtectionStatus.ACCIDENT_DETECTED -> "POSSIBLE ACCIDENT DETECTED"
        ProtectionStatus.ALERT_SENT -> "EMERGENCY ALERT SENT"
    }

    val statusDescription = when (uiState.protectionStatus) {
        ProtectionStatus.PROTECTED -> "Simulated motion and GPS monitoring active along your route."
        ProtectionStatus.PAUSED -> "Turn monitoring back on to resume simulated impact detection."
        ProtectionStatus.ACCIDENT_DETECTED -> "Safety verification countdown is in progress."
        ProtectionStatus.ALERT_SENT -> "Simulated alert delivered to ${uiState.contacts.size} registered contacts."
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Left-aligned header with avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.userProfile.fullName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Safety overview · HITEC City corridor",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DemoModeBadge()
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onEditProfile() }
                            .testTag("dashboard_avatar_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        AvatarInitials(name = uiState.userProfile.fullName, size = 40.dp)
                    }
                }
            }

            // Primary Status Card (calm white surface, 1dp hairline border, integrated toggle)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (isAlertState) CriticalRedSoft else SurfaceCard,
                border = BorderStroke(
                    width = 1.dp,
                    color = when (uiState.protectionStatus) {
                        ProtectionStatus.PROTECTED -> BrandGreenBorder
                        ProtectionStatus.PAUSED -> BorderHairline
                        else -> CriticalRedBorder
                    }
                )
            ) {
                Column {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusDotColor)
                            )
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = statusDotColor
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when (uiState.protectionStatus) {
                                            ProtectionStatus.PROTECTED -> BrandGreenSoft
                                            ProtectionStatus.PAUSED -> SurfaceSubtle
                                            else -> SurfaceCard
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isAlertState) Icons.Outlined.WarningAmber else Icons.Outlined.Shield,
                                    contentDescription = statusLabel,
                                    tint = statusDotColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (uiState.protectionStatus) {
                                        ProtectionStatus.PROTECTED -> "Crash monitoring is armed"
                                        ProtectionStatus.PAUSED -> "Monitoring is paused"
                                        ProtectionStatus.ACCIDENT_DETECTED -> "Verification needed"
                                        ProtectionStatus.ALERT_SENT -> "Family alert active"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = statusDescription,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isAlertState) CriticalRed else InkMuted
                                )
                            }
                        }

                        if (uiState.protectionStatus == ProtectionStatus.ALERT_SENT) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onOpenAlertView,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CriticalRed,
                                        contentColor = SurfaceCard
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("View alert", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(
                                    onClick = onResetDemo,
                                    border = BorderStroke(1.dp, BorderStrong),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = InkPrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset", color = InkPrimary, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = if (isAlertState) CriticalRedBorder else BorderSubtle, thickness = 1.dp)

                    // Integrated Protection Toggle Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Automatic detection",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary
                            )
                            Text(
                                text = if (uiState.isProtectionEnabled) "Simulating motion & GPS" else "Tap switch to arm",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }
                        Switch(
                            checked = uiState.isProtectionEnabled,
                            onCheckedChange = onToggleProtection,
                            modifier = Modifier.testTag("protection_toggle_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SurfaceCard,
                                checkedTrackColor = BrandGreen,
                                uncheckedThumbColor = SurfaceCard,
                                uncheckedTrackColor = BorderStrong,
                                uncheckedBorderColor = BorderStrong
                            )
                        )
                    }
                }
            }

            // Unified 3-column Telemetry Strip (tabular numerals, single hairline card)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenSensors() }
                    .testTag("dashboard_sensor_card"),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TelemetryCell(
                        label = "Sensors",
                        value = if (uiState.isProtectionEnabled) "Active" else "Idle",
                        valueColor = if (uiState.isProtectionEnabled) BrandGreenText else InkMuted,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 16.dp))
                    TelemetryCell(
                        label = "GPS lock",
                        value = "±${uiState.telemetry.gpsAccuracyMeters.toInt()} m",
                        valueColor = InkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 16.dp))
                    TelemetryCell(
                        label = "Battery",
                        value = "${uiState.telemetry.batteryPercent}%",
                        valueColor = InkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Registered Emergency Contacts Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Emergency contacts",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Manage",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandGreen,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenContacts() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenContacts() }
                        .testTag("dashboard_contacts_card"),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Column {
                        uiState.contacts.take(2).forEachIndexed { idx, contact ->
                            if (idx > 0) HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AvatarInitials(
                                    name = contact.name,
                                    size = 38.dp,
                                    isHighlighted = contact.isPrimary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = contact.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${contact.relation} · ${contact.phone}",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = InkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (contact.isPrimary) {
                                    Surface(
                                        color = BrandGreenSoft,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, BrandGreenBorder)
                                    ) {
                                        Text(
                                            text = "Primary",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandGreenText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                        contentDescription = "Open contact",
                                        tint = InkMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quiet Last Activity & Demo Guide
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Recent status",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Last activity",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkMuted
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = uiState.lastActivity,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = InkPrimary
                                )
                            }
                        }
                        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                        // Collapsible Demo Presentation Checklist
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDemoChecklist = !showDemoChecklist }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("demo_guide_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Presentation walkthrough (${uiState.completedDemoSteps.size}/10)",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = InkSecondary
                            )
                            Icon(
                                imageVector = if (showDemoChecklist) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (showDemoChecklist) "Collapse walkthrough" else "Expand walkthrough",
                                tint = InkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        AnimatedVisibility(visible = showDemoChecklist) {
                            val demoSteps = listOf(
                                1 to "Open dashboard overview",
                                2 to "Toggle accident protection ON",
                                3 to "Inspect live sensor waveforms",
                                4 to "Trigger simulate accident",
                                5 to "Observe impact verification spike",
                                6 to "Watch 15-second countdown",
                                7 to "Cancel safe or confirm alert",
                                8 to "Review simulated delivery status",
                                9 to "Open family emergency view",
                                10 to "Reset demonstration"
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                demoSteps.forEach { (num, title) ->
                                    val done = num in uiState.completedDemoSteps
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                            contentDescription = if (done) "Completed" else "Pending",
                                            tint = if (done) BrandGreen else InkMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "$num. $title",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (done) InkPrimary else InkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Thumb-friendly bottom action bar (kept in bottom reachable zone above tab bar)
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
                        .widthIn(max = 600.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSimulateAccident,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(48.dp)
                            .tactilePress(simPressed)
                            .then(simPointer)
                            .testTag("simulate_accident_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CriticalRedBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CriticalRedSoft,
                            contentColor = CriticalRed
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Simulate accident",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onManualSos,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .tactilePress(sosPressed)
                            .then(sosPointer)
                            .testTag("manual_sos_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CriticalRed,
                            contentColor = SurfaceCard
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                    ) {
                        Text(
                            text = "Manual SOS",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),
            color = valueColor
        )
    }
}
