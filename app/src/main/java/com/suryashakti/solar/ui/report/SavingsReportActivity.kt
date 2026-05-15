package com.suryashakti.solar.ui.report

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.suryashakti.solar.data.model.EnergyLog
import com.suryashakti.solar.data.repository.EnergyViewModel
import com.suryashakti.solar.ui.theme.SuryaShaktiTheme
import com.suryashakti.solar.utils.DataExporter
import com.suryashakti.solar.utils.ThemeManager

class SavingsReportActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            SuryaShaktiTheme(statusBarColor = Color(0xFFFBBF24)) {
                ReportScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: EnergyViewModel = viewModel(), onBack: () -> Unit) {
    val context = LocalContext.current
    val logs by viewModel.last30Days.observeAsState(emptyList())
    val totalEarnings by viewModel.totalEarningsFromSales.observeAsState(0f)
    val lifetimeGen by viewModel.getTotalGeneratedLifetime().observeAsState(0f)
    val totalKwhSold by viewModel.getTotalKwhSold().observeAsState(0f)
    val lifetimeSavings by viewModel.getTotalSavingsLifetime().observeAsState(0f)

    // Last 30 days grid profit/loss based on (g-c)*price
    val last30GridProfit = logs.sumOf { ((it.generatedKwh - it.consumedKwh) * it.unitPrice).toDouble() }.toFloat()
    
    val totalGen = logs.sumOf { it.generatedKwh.toDouble() }.toFloat()
    val totalCons = logs.sumOf { it.consumedKwh.toDouble() }.toFloat()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Energy Analytics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { DataExporter.shareLogsAsCsv(context, logs) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFBBF24),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BarChart, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Energy Analytics", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBBF24))
                }
            }

            Text("Last 30 Days Summary", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryReportCard("Generated", "${String.format("%.1f", totalGen)} kWh", Icons.Default.WbSunny, Color(0xFFFBBF24), Modifier.weight(1f))
                    SummaryReportCard("Consumed", "${String.format("%.1f", totalCons)} kWh", Icons.Default.Power, Color(0xFFF87171), Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryReportCard("Grid Profit/Loss", "₹${String.format("%.2f", last30GridProfit)}", Icons.Default.MonetizationOn, if (last30GridProfit >= 0) Color(0xFF22C55E) else Color(0xFFF87171), Modifier.weight(1f))
                    SummaryReportCard("Sales Profit", "₹${String.format("%.2f", totalEarnings ?: 0f)}", Icons.Default.Payments, Color(0xFF22C55E), Modifier.weight(1f))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timeline, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lifetime Performance", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), fontSize = 18.sp)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LifetimeRow("Total Generated", "${String.format("%.1f", lifetimeGen ?: 0f)} kWh", MaterialTheme.colorScheme.onSurface, true)
                    LifetimeRow("Total Sold", "${String.format("%.1f", totalKwhSold ?: 0f)} kWh", Color(0xFFFBBF24))
                    val totalROI = (lifetimeSavings ?: 0f) + (totalEarnings ?: 0f)
                    LifetimeRow("Total ROI (Grid + Sales)", "₹${String.format("%.2f", totalROI)}", if(totalROI >= 0) Color(0xFF22C55E) else Color(0xFFF87171))
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Weekly Comparison: Generated vs Consumed", color = Color.Gray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                        AndroidView(
                            factory = { ctx ->
                                BarChart(ctx).apply {
                                    description.isEnabled = false
                                    setTouchEnabled(true)
                                    xAxis.apply {
                                        position = XAxis.XAxisPosition.BOTTOM
                                        setDrawGridLines(false)
                                        granularity = 1f
                                        setCenterAxisLabels(true)
                                    }
                                    axisLeft.apply {
                                        setDrawGridLines(true)
                                        axisMinimum = 0f
                                    }
                                    axisRight.isEnabled = false
                                }
                            },
                            update = { chart -> updateChartData(chart, logs) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryReportCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(label, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.ExtraBold, color = color, fontSize = 18.sp)
        }
    }
}

@Composable
fun LifetimeRow(label: String, value: String, color: Color, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontWeight = FontWeight.Medium)
        Text(value, fontWeight = if(isBold) FontWeight.ExtraBold else FontWeight.Bold, color = color, fontSize = if(isBold) 18.sp else 16.sp)
    }
}

fun updateChartData(chart: BarChart, logs: List<EnergyLog>) {
    if (logs.isEmpty()) return
    val entriesGen = mutableListOf<BarEntry>()
    val entriesCons = mutableListOf<BarEntry>()
    val labels = mutableListOf<String>()
    
    val displayLogs = if (logs.size > 7) logs.take(7).reversed() else logs.reversed()
    displayLogs.forEachIndexed { index, log ->
        entriesGen.add(BarEntry(index.toFloat(), log.generatedKwh))
        entriesCons.add(BarEntry(index.toFloat(), log.consumedKwh))
        val parts = log.date.split("-")
        labels.add(if (parts.size == 3) "${parts[1]}-${parts[2]}" else log.date)
    }
    
    val setGen = BarDataSet(entriesGen, "Generated").apply {
        color = android.graphics.Color.parseColor("#FBBF24")
        setDrawValues(false)
    }
    val setCons = BarDataSet(entriesCons, "Consumed").apply {
        color = android.graphics.Color.parseColor("#F87171")
        setDrawValues(false)
    }
    
    val data = BarData(setGen, setCons)
    data.barWidth = 0.3f
    chart.data = data
    chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
    chart.xAxis.axisMinimum = 0f
    chart.xAxis.axisMaximum = labels.size.toFloat()
    chart.groupBars(0f, 0.3f, 0.05f)
    chart.invalidate()
}
