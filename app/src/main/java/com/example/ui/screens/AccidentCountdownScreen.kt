package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LifeLinkUiState
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.rememberTactilePressState
import com.example.ui.components.tactilePress
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CriticalRedBorder
import com.example.ui.theme.CriticalRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceCard

@Composable
fun AccidentCountdownScreen(
    uiState: LifeLinkUiState,
    onImSafe: () -> Unit,
    onSendAlertNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onImSafe() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = uiState.isImpactPhase,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
            label = "impact_vs_countdown"
        ) { isImpact ->
            if (isImpact) {
                ImpactDetectionPhase(uiState = uiState)
            } else {
                VerificationCountdownPhase(
                    uiState = uiState,
                    onImSafe = onImSafe,
                    onSendAlertNow = onSendAlertNow
                )
            }
        }
    }
}

@Composable
private fun ImpactDetectionPhase(uiState: LifeLinkUiState) {
    val infinite = rememberInfiniteTransition(label = "shockwave")
    val wave by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_scale"
    )
    val waveAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        DemoModeBadge(label = "Simulated impact", isCritical = true)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Unusual impact detected",
            style = MaterialTheme.typography.displayLarge,
            color = InkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Verifying simulated accelerometer spike, gyroscope rotation, and sudden speed drop before starting the check-in timer.",
            style = MaterialTheme.typography.bodyLarge,
            color = InkMuted
        )

        Spacer(modifier = Modifier.height(36.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(180.dp)) {
                val r = size.minDimension / 2f
                drawCircle(
                    color = CriticalRed.copy(alpha = waveAlpha),
                    radius = r * wave,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = CriticalRedSoft,
                    radius = r * 0.55f
                )
            }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(CriticalRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = "Impact detected",
                    tint = SurfaceCard,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceCard,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CriticalRedBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImpactStatCell("Peak force", "4.2 G", Modifier.weight(1f))
                VerticalDivider(color = BorderSubtle, modifier = Modifier.height(34.dp))
                ImpactStatCell(
                    "Accel spike",
                    String.format(java.util.Locale.US, "%.1f m/s²", uiState.telemetry.current.accelX),
                    Modifier.weight(1f)
                )
                VerticalDivider(color = BorderSubtle, modifier = Modifier.height(34.dp))
                ImpactStatCell(
                    "Speed",
                    "${uiState.activeAlert?.speedBeforeImpact ?: 42} → 0",
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VerificationCountdownPhase(
    uiState: LifeLinkUiState,
    onImSafe: () -> Unit,
    onSendAlertNow: () -> Unit
) {
    val (safePressed, safePointer) = rememberTactilePressState()
    val (sendPressed, sendPointer) = rememberTactilePressState()

    val progress by animateFloatAsState(
        targetValue = (uiState.countdownSeconds / 15f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550),
        label = "countdown_arc"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            DemoModeBadge(label = "Safety check-in · Demo", isCritical = true)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Possible accident detected",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "If you do not respond before the timer hits zero, a simulated emergency alert will be sent to your registered contacts.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Clean Minimal Countdown Ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        drawArc(
                            color = BorderHairline,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = CriticalRed,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${uiState.countdownSeconds}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 58.sp,
                                lineHeight = 62.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = InkPrimary
                        )
                        Text(
                            text = "seconds left",
                            style = MaterialTheme.typography.labelMedium,
                            color = CriticalRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ImpactStatCell(
                        "Peak force",
                        String.format(java.util.Locale.US, "%.1f G", uiState.activeAlert?.peakGForce ?: 4.2f),
                        Modifier.weight(1f)
                    )
                    VerticalDivider(color = BorderSubtle, modifier = Modifier.height(30.dp))
                    ImpactStatCell("Contacts", "${uiState.contacts.size} ready", Modifier.weight(1f))
                    VerticalDivider(color = BorderSubtle, modifier = Modifier.height(30.dp))
                    ImpactStatCell("Location", "Locked", Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Queued location: ${uiState.activeAlert?.locationName ?: uiState.telemetry.locationName}",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Thumb-friendly bottom verification controls
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderHairline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onImSafe,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .tactilePress(safePressed)
                            .then(safePointer)
                            .testTag("im_safe_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGreen,
                            contentColor = SurfaceCard
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "I'm safe — cancel alert",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onSendAlertNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .tactilePress(sendPressed)
                            .then(sendPointer)
                            .testTag("send_emergency_alert_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CriticalRedBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CriticalRedSoft,
                            contentColor = CriticalRed
                        )
                    ) {
                        Icon(Icons.Outlined.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Send emergency alert now",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImpactStatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 14.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = InkPrimary
        )
    }
}
