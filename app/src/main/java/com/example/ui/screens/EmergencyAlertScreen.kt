package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeliveryStepState
import com.example.model.LifeLinkUiState
import com.example.ui.components.AvatarInitials
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.SimulatedMapCard
import com.example.ui.components.SimulatedNoticeRow
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandGreen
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
fun EmergencyAlertScreen(
    uiState: LifeLinkUiState,
    onOpenFamilyView: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onResetDemo() }

    val alert = uiState.activeAlert
    val locationName = alert?.locationName ?: uiState.telemetry.locationName
    val coords = alert?.coords ?: uiState.telemetry.formattedCoords
    val timestamp = alert?.timestamp ?: "Just now"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Alert dispatched",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = InkMuted
                    )
                }
                DemoModeBadge(label = "Simulated alert", isCritical = true)
            }

            SimulatedNoticeRow(
                text = "Demonstration only — no real SMS messages, calls, or emergency services were contacted.",
                isCritical = true
            )

            // Critical Alert Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CriticalRedSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CriticalRedBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Emergency alert active",
                        tint = CriticalRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = alert?.triggerType ?: "Simulated emergency alert",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Text(
                            text = "Involving ${uiState.userProfile.fullName} · ${uiState.contacts.size} contacts notified",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CriticalRed
                        )
                    }
                }
            }

            SimulatedMapCard(
                locationName = locationName,
                coords = coords,
                isEmergency = true
            )

            // Exact Required Emergency Message
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Message payload",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Text(
                        text = uiState.formattedEmergencyMessage(),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                        color = InkSecondary
                    )
                }
            }

            // Notification Delivery Status Card
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Delivery status (simulated)",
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
                        uiState.deliveryStatuses.forEachIndexed { index, entry ->
                            if (index > 0) HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                            val labelColor by animateColorAsState(
                                targetValue = when (entry.smsState) {
                                    DeliveryStepState.DELIVERED -> BrandGreenText
                                    DeliveryStepState.SENDING -> InkPrimary
                                    DeliveryStepState.PENDING -> InkMuted
                                },
                                label = "delivery_status_color"
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AvatarInitials(
                                    name = entry.contact.name,
                                    size = 38.dp,
                                    isHighlighted = entry.smsState == DeliveryStepState.DELIVERED
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.contact.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "${entry.contact.relation} · ${entry.contact.phone}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = InkMuted
                                    )
                                }
                                when (entry.smsState) {
                                    DeliveryStepState.PENDING -> {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Outlined.Schedule, contentDescription = "Queued", tint = InkMuted, modifier = Modifier.size(16.dp))
                                            Text("Queued", style = MaterialTheme.typography.labelSmall, color = labelColor)
                                        }
                                    }
                                    DeliveryStepState.SENDING -> {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 1.8.dp,
                                                color = BrandGreen
                                            )
                                            Text("Sending", style = MaterialTheme.typography.labelSmall, color = labelColor)
                                        }
                                    }
                                    DeliveryStepState.DELIVERED -> {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Delivered", tint = BrandGreen, modifier = Modifier.size(15.dp))
                                                Text(
                                                    text = "Delivered",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = labelColor
                                                )
                                            }
                                            if (entry.timestamp.isNotEmpty()) {
                                                Text(
                                                    text = entry.timestamp,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.sp,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = InkMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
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
                        onClick = onResetDemo,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(50.dp)
                            .testTag("reset_demo_from_alert_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceSubtle,
                            contentColor = InkPrimary
                        )
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onOpenFamilyView,
                        modifier = Modifier
                            .weight(1.45f)
                            .height(50.dp)
                            .testTag("open_family_view_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGreen,
                            contentColor = SurfaceCard
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                    ) {
                        Icon(Icons.Outlined.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Family view", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
