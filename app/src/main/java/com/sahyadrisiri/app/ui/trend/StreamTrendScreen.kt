package com.sahyadrisiri.app.ui.trend

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.sahyadrisiri.app.ui.theme.SahyadriBlue
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamTrendScreen(
    viewModel: TrendViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Trend") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SahyadriBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stream name header
            if (uiState.streamName.isNotBlank()) {
                Text(
                    uiState.streamName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SahyadriBlue)
                }
            } else if (uiState.snapshots.isNotEmpty()) {
                // Current score card
                ScoreOverviewCard(
                    currentScore = uiState.currentScore,
                    trendLabel = uiState.trendLabel,
                    trendSlope = uiState.trendSlope,
                    dataPoints = uiState.snapshots.size
                )

                // Chart
                TrendChart(
                    scores = uiState.snapshots.map { it.score },
                    timestamps = uiState.snapshots.map { it.timestampMs }
                )

                // Color zone legend
                ColorZoneLegend()

                // Stats card
                StatsCard(uiState)
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                ) {
                    Text(
                        "No trend data available yet. Submit reports to start building history!",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            uiState.errorMessage?.let { msg ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFBE9E7))) {
                    Text(msg, modifier = Modifier.padding(12.dp), color = Color(0xFFBF360C))
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ScoreOverviewCard(
    currentScore: Int,
    trendLabel: String,
    trendSlope: Double,
    dataPoints: Int
) {
    val (bgColor, textColor) = when {
        currentScore >= 80 -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        currentScore >= 50 -> Color(0xFFFFF8E1) to Color(0xFFE65100)
        else -> Color(0xFFFBE9E7) to Color(0xFFBF360C)
    }

    val trendIcon = when {
        trendSlope > 0.5  -> Icons.Outlined.TrendingUp
        trendSlope < -0.5 -> Icons.Outlined.TrendingDown
        else              -> Icons.Outlined.TrendingFlat
    }

    val trendColor = when {
        trendSlope > 0.5  -> Color(0xFF2E7D32)
        trendSlope < -0.5 -> Color(0xFFC62828)
        else              -> Color(0xFFF57C00)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Current Score", style = MaterialTheme.typography.labelMedium, color = textColor)
                Text(
                    "$currentScore/100",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text("$dataPoints data points", style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.7f))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(trendIcon, contentDescription = trendLabel, tint = trendColor, modifier = Modifier.size(36.dp))
                Text(
                    trendLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = trendColor
                )
                Text("7-day trend", style = MaterialTheme.typography.bodySmall, color = trendColor.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun TrendChart(scores: List<Int>, timestamps: List<Long>) {
    if (scores.isEmpty()) return

    val modelProducer = remember { CartesianChartModelProducer.build() }

    LaunchedEffect(scores) {
        modelProducer.runTransaction {
            lineSeries { series(scores.map { it.toDouble() }) }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "30-Day Health Score",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))

            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(),
                    startAxis = rememberStartAxis(),
                    bottomAxis = rememberBottomAxis()
                ),
                modelProducer = modelProducer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }
    }
}

@Composable
private fun ColorZoneLegend() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Score Zones", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

            listOf(
                Triple(Color(0xFF1565C0), "80–100: Clean", "Safe for most uses"),
                Triple(Color(0xFFF57C00), "50–79: Warning", "Use with caution"),
                Triple(Color(0xFF5D4037), "0–49: Polluted", "Do not use without treatment")
            ).forEach { (color, title, desc) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(width = 32.dp, height = 8.dp),
                        color = color,
                        shape = RoundedCornerShape(4.dp)
                    ) {}
                    Column {
                        Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsCard(uiState: TrendUiState) {
    val scores = uiState.snapshots.map { it.score }
    if (scores.isEmpty()) return

    val avg = scores.average().toInt()
    val min = scores.min()
    val max = scores.max()

    val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
    val firstDate = dateFormat.format(Date(uiState.snapshots.first().timestampMs))
    val lastDate = dateFormat.format(Date(uiState.snapshots.last().timestampMs))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Statistics ($firstDate – $lastDate)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("Average", "$avg")
                StatItem("Lowest", "$min")
                StatItem("Highest", "$max")
                StatItem("Samples", "${scores.size}")
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SahyadriBlue)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
