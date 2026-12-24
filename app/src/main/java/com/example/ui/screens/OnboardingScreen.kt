package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CoilBundledImage
import com.example.ui.components.LifeLinkBrandMark
import com.example.ui.components.rememberTactilePressState
import com.example.ui.components.tactilePress
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceCard

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onSkipToDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (ctaPressed, ctaPointer) = rememberTactilePressState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            LifeLinkBrandMark(showDemoPill = true, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                CoilBundledImage(
                    resId = R.drawable.img_onboarding_light_1798101650485,
                    contentDescription = "Minimal smartphone displaying a protective shield and location card",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Because every second matters.",
                style = MaterialTheme.typography.displayLarge,
                color = InkPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.core_message),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Inspired by Chitralahari, this prototype demonstrates how smartphone motion and GPS signals verify a possible impact and notify your family.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Clean hairline-divided feature list (no cramped mini card soup)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Column {
                    CapabilityRow(
                        icon = Icons.Outlined.Speed,
                        title = "Motion verification",
                        detail = "Simulated accelerometer and gyroscope spikes"
                    )
                    HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                    CapabilityRow(
                        icon = Icons.Outlined.GpsFixed,
                        title = "Last known location",
                        detail = "Pinned coordinates shared with family contacts"
                    )
                    HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                    CapabilityRow(
                        icon = Icons.Outlined.Notifications,
                        title = "15-second check-in",
                        detail = "Cancel false alarms before any alert is dispatched"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.demo_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Thumb-friendly bottom action dock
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
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = onGetStarted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .tactilePress(ctaPressed)
                            .then(ctaPointer)
                            .testTag("onboarding_get_started_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGreen,
                            contentColor = SurfaceCard
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                    ) {
                        Text(
                            text = "Get started",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onSkipToDemo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("onboarding_skip_demo_button")
                    ) {
                        Text(
                            text = "Open demo dashboard directly",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CapabilityRow(
    icon: ImageVector,
    title: String,
    detail: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = BrandGreen,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )
        }
    }
}
