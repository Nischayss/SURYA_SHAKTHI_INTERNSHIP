package com.suryashakti.solar.ui.log

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suryashakti.solar.data.model.EnergyLog
import com.suryashakti.solar.data.repository.EnergyViewModel
import com.suryashakti.solar.ui.theme.SuryaShaktiTheme
import com.suryashakti.solar.utils.DataExporter
import com.suryashakti.solar.utils.WeatherSimulator

class GenerationLogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SuryaShaktiTheme(statusBarColor = Color(0xFFFBBF24)) {
                LogScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(viewModel: EnergyViewModel = viewModel(), onBack: () -> Unit) {
    val context = LocalContext.current
    val logs by viewModel.allLogs.observeAsState(emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Generation Log", fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.HistoryEdu, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generation History", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBBF24))
                }
                Text(
                    "Detailed usage reports and historical solar performance logs.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Start) {
                    TextButton(onClick = onBack) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFFFBBF24))
                        Text(" HOME", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    TextButton(onClick = { viewModel.deleteAll() }) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFF87171))
                        Text(" CLEAR ALL", color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (logs.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No logs found.", color = Color.LightGray)
                    }
                }
            } else {
                items(logs) { log ->
                    LogItem(log, onDelete = { viewModel.deleteById(log.id) })
                }
            }
        }
    }
}

@Composable
fun LogItem(log: EnergyLog, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(log.date, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFFBBF24))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${WeatherSimulator.getWeatherEmoji(log.weatherCondition ?: "")} ${log.weatherCondition}", color = Color.Gray, fontSize = 14.sp)
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF87171).copy(alpha = 0.5f))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("☀️ ${log.generatedKwh} kWh", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                    Text("🔌 ${log.consumedKwh} kWh", fontWeight = FontWeight.Bold, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(16.dp))
                        Text(" ${log.batteryLevel.toInt()}%", color = Color(0xFF22C55E), fontWeight = FontWeight.Bold)
                    }
                    val profit = (log.generatedKwh - log.consumedKwh) * log.unitPrice
                    Text("₹${String.format("%.2f", profit)}", color = if (profit >= 0) Color(0xFF22C55E) else Color(0xFFF87171), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            }
        }
    }
}
