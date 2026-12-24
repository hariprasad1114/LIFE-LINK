package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccidentIncident
import com.example.model.IncidentFilter
import com.example.model.IncidentStatus
import com.example.ui.components.DemoModeBadge
import com.example.ui.components.SimulatedMapCard
import com.example.ui.theme.BorderHairline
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
fun HistoryScreen(
    incidents: List<AccidentIncident>,
    selectedFilter: IncidentFilter,
    onSelectFilter: (IncidentFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIncident by remember { mutableStateOf<AccidentIncident?>(null) }

    val filteredIncidents = remember(incidents, selectedFilter) {
        when (selectedFilter) {
            IncidentFilter.ALL -> incidents
            IncidentFilter.SENT -> incidents.filter { it.status == IncidentStatus.ALERT_SENT }
            IncidentFilter.SAFE -> incidents.filter { it.status == IncidentStatus.CANCELLED_SAFE }
            IncidentFilter.SOS -> incidents.filter { it.status == IncidentStatus.MANUAL_SOS }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Incident history",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Simulated alerts and cancelled check-ins",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
                DemoModeBadge()
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(IncidentFilter.entries) { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(filter) },
                        label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandGreen,
                            selectedLabelColor = SurfaceCard,
                            containerColor = SurfaceCard,
                            labelColor = InkSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderHairline,
                            selectedBorderColor = BrandGreen
                        ),
                        modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredIncidents.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "No incidents",
                            tint = InkMuted,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No matching incidents", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Run a simulated accident or switch filters to review logged events.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredIncidents, key = { it.id }) { incident ->
                        IncidentRowCard(
                            incident = incident,
                            onClick = { selectedIncident = incident }
                        )
                    }
                }
            }
        }
    }

    selectedIncident?.let { inc ->
        AlertDialog(
            onDismissRequest = { selectedIncident = null },
            containerColor = SurfaceCard,
            titleContentColor = InkPrimary,
            textContentColor = InkSecondary,
            title = { Text(inc.incidentType, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SimulatedMapCard(
                        locationName = inc.locationName,
                        coords = inc.coords,
                        isEmergency = inc.status != IncidentStatus.CANCELLED_SAFE,
                        heightRatio = 16f / 9f
                    )
                    Text(
                        text = inc.dateTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = InkMuted
                    )
                    Text(
                        text = "Status: ${inc.status.label}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = InkPrimary
                    )
                    if (inc.peakGForce > 0f) {
                        Text(
                            text = "Peak impact: ${String.format(java.util.Locale.US, "%.1f G", inc.peakGForce)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = CriticalRed
                        )
                    }
                    if (inc.contactsNotified.isNotEmpty()) {
                        Text(
                            text = "Notified: ${inc.contactsNotified.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary
                        )
                    }
                    Text(inc.note, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedIncident = null }) {
                    Text("Close", color = BrandGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun IncidentRowCard(
    incident: AccidentIncident,
    onClick: () -> Unit
) {
    val isSafe = incident.status == IncidentStatus.CANCELLED_SAFE
    val (tint, softBg, borderColor, icon) = when (incident.status) {
        IncidentStatus.ALERT_SENT -> Quad(CriticalRed, CriticalRedSoft, CriticalRedBorder, Icons.Outlined.Notifications)
        IncidentStatus.CANCELLED_SAFE -> Quad(BrandGreenText, BrandGreenSoft, BrandGreenBorder, Icons.Outlined.CheckCircle)
        IncidentStatus.MANUAL_SOS -> Quad(CriticalRed, CriticalRedSoft, CriticalRedBorder, Icons.Outlined.WarningAmber)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("incident_card_${incident.id}"),
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(softBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = incident.status.label,
                        tint = tint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = incident.incidentType,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = incident.dateTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = InkMuted
                    )
                }
                Surface(
                    color = softBg,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Text(
                        text = if (isSafe) "Safe" else "Alert",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = tint
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceSubtle, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = InkMuted, modifier = Modifier.size(15.dp))
                    Text(
                        text = incident.locationName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (incident.peakGForce > 0f) {
                    Text(
                        text = String.format(java.util.Locale.US, "%.1f G", incident.peakGForce),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = tint
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
