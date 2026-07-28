package com.saloon.app.ui.screens.dashboard

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.saloon.app.data.db.entities.DailyStats
import com.saloon.app.ui.theme.SaloonCyan
import com.saloon.app.ui.theme.SaloonBlue
import com.saloon.app.ui.theme.SaloonBlueLight
import com.saloon.app.ui.theme.SurfaceVariant

@Composable
fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Dashboard",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        // Today & Month cards
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                label = "Today",
                count = state.todayCount,
                earnings = state.todayEarnings
            )
            StatCard(
                modifier = Modifier.weight(1f),
                label = "This Month",
                count = state.thisMonthCount,
                earnings = state.thisMonthEarnings
            )
        }

        // Chart section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.BarChart,
                            null,
                            tint = SaloonBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Earnings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    // 7 / 30 toggle
                    Row {
                        FilterChip(
                            selected = state.chartRangeDays == 7,
                            onClick = { viewModel.setChartRange(7) },
                            label = { Text("7D") },
                            modifier = Modifier.height(32.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        FilterChip(
                            selected = state.chartRangeDays == 30,
                            onClick = { viewModel.setChartRange(30) },
                            label = { Text("30D") },
                            modifier = Modifier.height(32.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (state.chartData.isEmpty() || state.chartData.all { it.earnings == 0L }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No data yet — start checking in customers!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    key(state.chartData) {
                        EarningsChart(
                            data = state.chartData,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(80.dp)) // bottom nav clearance
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    count: Int,
    earnings: Long
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ContentCut, null, tint = SaloonBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    "$count check-ins",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "LKR $earnings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SaloonCyan
                )
            }
        }
    }
}

@Composable
private fun EarningsChart(
    data: List<DailyStats>,
    modifier: Modifier = Modifier
) {
    val primaryArgb = SaloonBlue.toArgb()
    val onSurfaceArgb = SaloonBlueLight.toArgb()
    val gridArgb = AndroidColor.argb(40, 255, 255, 255)

    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                setDrawGridBackground(false)
                setBackgroundColor(AndroidColor.TRANSPARENT)
                setTouchEnabled(false)
                isScaleXEnabled = false
                isScaleYEnabled = false
                setExtraOffsets(8f, 8f, 8f, 8f)

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    textColor = onSurfaceArgb
                    gridColor = gridArgb
                    setDrawGridLines(true)
                    setDrawLabels(false)
                    granularity = 1f
                    textSize = 10f
                }
                axisLeft.apply {
                    textColor = onSurfaceArgb
                    gridColor = gridArgb
                    axisMinimum = 0f
                    textSize = 10f
                }
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            if (data.isEmpty()) { chart.clear(); return@AndroidView }

            val entries = data.mapIndexed { i, s -> Entry(i.toFloat(), s.earnings.toFloat()) }
            val labels = data.map { it.dateLabel.takeLast(5) } // MM-DD

            val dataSet = LineDataSet(entries, "Earnings").apply {
                color = primaryArgb
                setCircleColor(primaryArgb)
                lineWidth = 2.5f
                circleRadius = 4f
                circleHoleRadius = 2f
                setDrawValues(false)
                mode = LineDataSet.Mode.CUBIC_BEZIER
                setDrawFilled(true)
                fillColor = primaryArgb
                fillAlpha = 40
            }

            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            chart.data = LineData(dataSet)
            chart.animateX(400)
        },
        modifier = modifier
    )
}
