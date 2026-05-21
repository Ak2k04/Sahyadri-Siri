package com.sahyadrisiri.app.ui.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.sahyadrisiri.app.domain.model.Stream
import com.sahyadrisiri.app.domain.model.StreamPoint
import com.sahyadrisiri.app.ui.theme.SahyadriBlue
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthMapScreen(
    viewModel: MapViewModel = hiltViewModel(),
    onReportClick: (String, String, Double, Double) -> Unit = { _, _, _, _ -> },
    onWikiClick: () -> Unit = {},
    onTrendClick: (String, String) -> Unit = { _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsState()
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(14.5, 75.0), 8f)
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    var lastToggledStream by remember { mutableStateOf<Stream?>(null) }

    LaunchedEffect(lastToggledStream) {
        lastToggledStream?.let { stream ->
            val firstPoint = stream.polyline.firstOrNull()
            if (firstPoint != null && uiState.selectedStreamIds.contains(stream.id)) {
                cameraState.animate(
                    CameraUpdateFactory.newLatLngZoom(LatLng(firstPoint.lat, firstPoint.lng), 9.5f),
                    1000
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraState,
            properties = MapProperties(mapType = MapType.TERRAIN),
            uiSettings = MapUiSettings(zoomControlsEnabled = false)
        ) {
            uiState.streams.forEach { stream ->
                if (uiState.selectedStreamIds.contains(stream.id) && stream.polyline.size >= 2) {
                    val points = stream.polyline.map { LatLng(it.lat, it.lng) }
                    Polyline(
                        points = points,
                        color = Color(stream.polylineColor()),
                        width = 12f,
                        clickable = true,
                        onClick = { viewModel.onStreamSelected(stream) }
                    )
                    Marker(
                        state = MarkerState(position = points.first()),
                        title = stream.name,
                        snippet = "${stream.statusLabel()} · ${stream.healthScore}/100",
                        onClick = { viewModel.onStreamSelected(stream); false }
                    )
                }
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = SahyadriBlue
            )
        }

        if (uiState.errorMessage != null) {
            Card(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Map Sync Error",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        uiState.errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Structured Header Column to hold Legend, Wiki Button, and Filter Chips cleanly
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 12.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Legend Card
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f))
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            Color(0xFF1565C0) to "Clean",
                            Color(0xFFF57C00) to "Warning",
                            Color(0xFF5D4037) to "Polluted"
                        ).forEach { (color, label) ->
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(modifier = Modifier.size(width = 20.dp, height = 4.dp),
                                    color = color, shape = RoundedCornerShape(2.dp)) {}
                                Text(label, style = MaterialTheme.typography.labelSmall,
                                    color = Color.DarkGray)
                            }
                        }
                    }
                }

                // Wiki button
                FloatingActionButton(
                    onClick = onWikiClick,
                    containerColor = Color.White.copy(alpha = 0.92f),
                    contentColor = SahyadriBlue,
                    shape = RoundedCornerShape(12.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
                ) {
                    Icon(Icons.Outlined.MenuBook, contentDescription = "Water Wiki")
                }
            }

            // Beautiful, Floating scrollable Chips selection bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.90f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(uiState.streams) { stream ->
                        val isSelected = uiState.selectedStreamIds.contains(stream.id)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.toggleStreamVisibility(stream.id)
                                if (!isSelected) {
                                    lastToggledStream = stream
                                }
                            },
                            label = { Text(stream.name, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SahyadriBlue,
                                selectedLabelColor = Color.White,
                                containerColor = Color.LightGray.copy(alpha = 0.15f),
                                labelColor = Color.DarkGray
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        }

        // Report FAB bottom-right
        FloatingActionButton(
            onClick = { onReportClick("", "", 0.0, 0.0) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = SahyadriBlue,
            contentColor = Color.White
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Report my stream")
        }
    }

    uiState.selectedStream?.let { stream ->
        val streamLoc = stream.polyline.firstOrNull() ?: StreamPoint(0.0, 0.0)
        ModalBottomSheet(
            onDismissRequest = { viewModel.onBottomSheetDismissed() },
            sheetState = sheetState
        ) {
            StreamBottomSheet(
                stream = stream,
                onReportClick = { onReportClick(stream.id, stream.name, streamLoc.lat, streamLoc.lng) },
                onTrendClick = { onTrendClick(stream.id, stream.name) }
            )
        }
    }
}

@Composable
fun StreamBottomSheet(
    stream: Stream,
    onReportClick: () -> Unit,
    onTrendClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 20.dp).padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(stream.name, style = MaterialTheme.typography.titleMedium)
                Text(stream.district, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val (bg, fg) = when (stream.scoreStatus) {
                "CLEAN"    -> Color(0xFFE6F1FB) to Color(0xFF0C447C)
                "WARNING"  -> Color(0xFFFFF8E1) to Color(0xFF633806)
                else       -> Color(0xFFFBE9E7) to Color(0xFF712B13)
            }
            Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${stream.healthScore}", style = MaterialTheme.typography.titleLarge, color = fg)
                    Text(stream.statusLabel(), style = MaterialTheme.typography.labelSmall, color = fg)
                }
            }
        }

        HorizontalDivider()
        Text(stream.summary, style = MaterialTheme.typography.bodyMedium)

        if (stream.kannadaSummary.isNotBlank()) {
            Text(stream.kannadaSummary, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (stream.alertTriggered && stream.alertReason != null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
                Text("Alert: ${stream.alertReason}",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFBF360C))
            }
        }

        // View Trend button
        OutlinedButton(
            onClick = onTrendClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = SahyadriBlue)
        ) {
            Icon(Icons.Outlined.ShowChart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("View Health Trend")
        }

        Button(onClick = onReportClick, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SahyadriBlue)) {
            Text("Report this stream", color = Color.White)
        }
        Spacer(Modifier.height(8.dp))
    }
}
