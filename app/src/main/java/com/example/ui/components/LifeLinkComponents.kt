package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.BrandGreenText
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.ChartAxisX
import com.example.ui.theme.ChartAxisY
import com.example.ui.theme.ChartAxisZ
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.CriticalRedBorder
import com.example.ui.theme.CriticalRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSubtle

/**
 * Tactile press micro-interaction: subtly scales to 0.98f on press without interfering with clicks.
 */
fun Modifier.tactilePress(pressed: Boolean): Modifier = composed {
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "tactile_scale"
    )
    this.scale(scale)
}

@Composable
fun rememberTactilePressState(): Pair<Boolean, Modifier> {
    var pressed by remember { mutableStateOf(false) }
    val pointerModifier = Modifier.pointerInput(Unit) {
        detectTapGestures(
            onPress = {
                pressed = true
                tryAwaitRelease()
                pressed = false
            }
        )
    }
    return pressed to pointerModifier
}

@Composable
fun LifeLinkBrandMark(
    modifier: Modifier = Modifier,
    showDemoPill: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BrandGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = "LIFE-LINK",
                tint = SurfaceCard,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = "LIFE-LINK",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.01).sp
            ),
            color = InkPrimary
        )
        if (showDemoPill) {
            Spacer(modifier = Modifier.weight(1f))
            DemoModeBadge()
        }
    }
}

@Composable
fun DemoModeBadge(
    modifier: Modifier = Modifier,
    label: String = "Demo mode",
    isCritical: Boolean = false
) {
    Surface(
        modifier = modifier,
        color = if (isCritical) CriticalRedSoft else SurfaceSubtle,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, if (isCritical) CriticalRedBorder else BorderHairline)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium
            ),
            color = if (isCritical) CriticalRed else InkMuted,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun SimulatedNoticeRow(
    text: String,
    modifier: Modifier = Modifier,
    isCritical: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = if (isCritical) CriticalRedSoft else SurfaceSubtle,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (isCritical) CriticalRedBorder else BorderHairline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Notice",
                tint = if (isCritical) CriticalRed else InkMuted,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = if (isCritical) CriticalRed else InkSecondary
            )
        }
    }
}

@Composable
fun AvatarInitials(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    isHighlighted: Boolean = false
) {
    val initials = name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "LL" }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (isHighlighted) BrandGreenSoft else SurfaceSubtle)
            .border(
                width = 1.dp,
                color = if (isHighlighted) BrandGreen.copy(alpha = 0.25f) else BorderHairline,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = if (size >= 44.dp) 14.sp else 12.sp
            ),
            color = if (isHighlighted) BrandGreenText else InkPrimary
        )
    }
}

@Composable
fun CoilBundledImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else null

    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun SimulatedMapCard(
    locationName: String,
    coords: String,
    modifier: Modifier = Modifier,
    isEmergency: Boolean = true,
    heightRatio: Float = 16f / 9f
) {
    val infinite = rememberInfiniteTransition(label = "map_pin")
    val pulseRadius by infinite.animateFloat(
        initialValue = 16f,
        targetValue = 44f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_radius"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )
    val pinColor = if (isEmergency) CriticalRed else BrandGreen

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(heightRatio)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            ) {
                CoilBundledImage(
                    resId = R.drawable.img_map_light_1798101650989,
                    contentDescription = "Map location for $locationName",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(96.dp)) {
                        drawCircle(
                            color = pinColor.copy(alpha = pulseAlpha),
                            radius = pulseRadius * density / 2f
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(pinColor)
                            .border(2.5.dp, SurfaceCard, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Pinned location",
                            tint = SurfaceCard,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    color = SurfaceCard.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Text(
                        text = if (isEmergency) "Simulated location" else "GPS lock · Simulated",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isEmergency) CriticalRed else BrandGreenText
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = locationName,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = coords,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = InkMuted
                    )
                }
            }
        }
    }
}

@Composable
fun LiveSensorChart(
    title: String,
    unit: String,
    xSeries: List<Float>,
    ySeries: List<Float>,
    zSeries: List<Float>,
    maxAbsRange: Float,
    isAlertSpike: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isAlertSpike) CriticalRedBorder else BorderHairline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Measured in $unit",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AxisLegendChip("X", ChartAxisX)
                    AxisLegendChip("Y", ChartAxisY)
                    AxisLegendChip("Z", ChartAxisZ)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CanvasBg)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            ) {
                val w = size.width
                val h = size.height
                val midY = h / 2f

                // Subtle hairline horizontal grid
                for (row in 1..3) {
                    val y = h * row / 4f
                    drawLine(BorderHairline, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                }

                if (isAlertSpike) {
                    drawLine(
                        color = CriticalRed.copy(alpha = 0.55f),
                        start = Offset(0f, h * 0.2f),
                        end = Offset(w, h * 0.2f),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }

                fun drawSeries(values: List<Float>, color: Color, widthDp: Float) {
                    if (values.size < 2) return
                    val path = Path()
                    val stepX = w / (values.size - 1).coerceAtLeast(1)
                    values.forEachIndexed { idx, v ->
                        val norm = (v / maxAbsRange).coerceIn(-1f, 1f)
                        val px = idx * stepX
                        val py = midY - norm * (h * 0.42f)
                        if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = widthDp.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                drawSeries(zSeries, ChartAxisZ, 1.5f)
                drawSeries(ySeries, ChartAxisY, 1.75f)
                drawSeries(xSeries, if (isAlertSpike) CriticalRed else ChartAxisX, 1.9f)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AxisValueCell("X", xSeries.lastOrNull() ?: 0f, if (isAlertSpike) CriticalRed else ChartAxisX, Modifier.weight(1f))
                AxisValueCell("Y", ySeries.lastOrNull() ?: 0f, ChartAxisY, Modifier.weight(1f))
                AxisValueCell("Z", zSeries.lastOrNull() ?: 0f, ChartAxisZ, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AxisLegendChip(axis: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = axis,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
    }
}

@Composable
private fun AxisValueCell(
    axis: String,
    value: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CanvasBg)
            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = "Axis $axis",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = String.format(java.util.Locale.US, "%+.2f", value),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ),
            color = InkPrimary
        )
    }
}

@Composable
fun SkeletonChartCard(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "skeleton_shimmer")
    val alpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SurfaceSubtle.copy(alpha = alpha))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceSubtle.copy(alpha = alpha))
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceSubtle.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}
