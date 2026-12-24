package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LifeLinkUiState
import com.example.ui.components.LiveSensorChart
import com.example.ui.components.SimulatedNoticeRow
import com.example.ui.components.SkeletonChartCard
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandGreenText
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CriticalRedBorder
import com.example.ui.theme.CriticalRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceCard
import kotlinx.coroutines.delay

@Composable
fun SensorMonitorScreen(
    uiState: LifeLinkUiState,
    onToggleStream: () -> Unit,
    onSimulateAccident: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isBootstrapping by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(450L)
        isBootstrapping = false
    }

    val telemetry = uiState.telemetry
    val totalG = telemetry.current.totalG
    val isSpike = telemetry.isImpactSpike || totalG > 2.4f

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sensor telemetry",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Motion & GPS verification stream",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
                OutlinedButton(
                    onClick = onToggleStream,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderStrong),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sensor_toggle_stream_button")
                ) {
                    Icon(
                        imageVector = if (uiState.isSensorSimulationRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (uiState.isSensorSimulationRunning) "Pause" else "Resume",
                        color = InkPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            SimulatedNoticeRow(text = "DEMO SENSOR DATA – SIMULATED. Live readings below are generated for demonstration.")

            // Unified Movement, G-Force & Speed Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (isSpike) CriticalRedSoft else SurfaceCard,
                border = BorderStroke(1.dp, if (isSpike) CriticalRedBorder else BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.3f)
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Movement",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = telemetry.movementStatus,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSpike) CriticalRed else InkPrimary
                        )
                    }
                    VerticalDivider(color = BorderSubtle, modifier = Modifier.height(34.dp))
                    Column(
                        modifier = Modifier
                            .weight(0.75f)
                            .padding(horizontal = 14.dp)
                    ) {
                        Text("Impact", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%.2f G", totalG),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSpike) CriticalRed else BrandGreenText
                        )
                    }
                    VerticalDivider(color = BorderSubtle, modifier = Modifier.height(34.dp))
                    Column(
                        modifier = Modifier
                            .weight(0.8f)
                            .padding(horizontal = 14.dp)
                    ) {
                        Text("Speed", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%.0f km/h", telemetry.speedKmh),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold
                            ),
                            color = InkPrimary
                        )
                    }
                }
            }

            if (isBootstrapping) {
                SkeletonChartCard()
                SkeletonChartCard()
            } else {
                LiveSensorChart(
                    title = "Accelerometer",
                    unit = "m/s²",
                    xSeries = telemetry.history.map { it.accelX },
                    ySeries = telemetry.history.map { it.accelY },
                    zSeries = telemetry.history.map { it.accelZ },
                    maxAbsRange = if (isSpike) 30f else 14f,
                    isAlertSpike = isSpike
                )

                LiveSensorChart(
                    title = "Gyroscope",
                    unit = "rad/s",
                    xSeries = telemetry.history.map { it.gyroX },
                    ySeries = telemetry.history.map { it.gyroY },
                    zSeries = telemetry.history.map { it.gyroZ },
                    maxAbsRange = if (isSpike) 8f else 1.2f,
                    isAlertSpike = isSpike
                )
            }

            // GPS Coordinates Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GPS coordinates", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = telemetry.formattedCoords,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontSize = 15.sp
                            ),
                            color = InkPrimary
                        )
                    }
                    Text(
                        text = "±${telemetry.gpsAccuracyMeters} m",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = BrandGreenText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Thumb-friendly bottom trigger dock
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
                Button(
                    onClick = onSimulateAccident,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .height(48.dp)
                        .testTag("sensor_simulate_accident_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CriticalRed,
                        contentColor = SurfaceCard
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                ) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simulate accident impact", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
