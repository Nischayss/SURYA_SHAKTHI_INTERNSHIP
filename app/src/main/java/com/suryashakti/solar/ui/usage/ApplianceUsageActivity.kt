package com.suryashakti.solar.ui.usage

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.suryashakti.solar.data.model.Appliance
import com.suryashakti.solar.data.repository.EnergyViewModel
import com.suryashakti.solar.ui.theme.SuryaShaktiTheme

class ApplianceUsageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SuryaShaktiTheme(statusBarColor = Color(0xFFFBBF24)) {
                ApplianceScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplianceScreen(viewModel: EnergyViewModel = viewModel(), onBack: () -> Unit) {
    val context = LocalContext.current
    val appliances by viewModel.allAppliances.observeAsState(emptyList())
    val gridBalance by viewModel.availableGridBalance.observeAsState(0f)
    val isDark = isSystemInDarkTheme()

    var name by remember { mutableStateOf("") }
    var dailyKwh by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var kwhError by remember { mutableStateOf(false) }
    
    // Default to DAY view
    var isMonthly by remember { mutableStateOf(false) }
    
    // Empty input, let user decide
    var inputKwh by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    val selectedAppliances = remember { mutableStateListOf<Int>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Energy Budget", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFBBF24),
                    titleContentColor = Color.White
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Power, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Energy Budget & Usage", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBBF24))
                }
            }

            // 1. Runtime Calculator Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🧮", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Runtime Calculator", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), fontSize = 18.sp)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = inputKwh,
                                onValueChange = { inputKwh = it },
                                label = { Text("Enter kWh") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFFBBF24),
                                    focusedLabelColor = Color(0xFFFBBF24),
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    val kwh = inputKwh.toFloatOrNull() ?: 0f
                                    if (kwh > 0) {
                                        val targetList = if (selectedAppliances.isEmpty()) appliances else appliances.filter { it.id in selectedAppliances }
                                        if (targetList.isNotEmpty()) {
                                            val totalDailyWatts = targetList.sumOf { it.watts.toDouble() }.toFloat()
                                            val days = kwh / totalDailyWatts
                                            resultText = "With ${String.format("%.1f", kwh)} kWh, selected items can run for ${String.format("%.1f", days)} days."
                                        } else {
                                            Toast.makeText(context, "Add appliances first", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(56.dp)
                            ) {
                                Text("CHECK", fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                        
                        AnimatedVisibility(visible = resultText != null) {
                            Text(
                                resultText ?: "",
                                color = Color(0xFFFBBF24),
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }

            // 2. Consumption Split Card
            item {
                val totalMonthly = appliances.sumOf { (it.watts * 30).toDouble() }.toFloat()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Typical Consumption Split", color = Color.Gray, fontSize = 16.sp)
                        Box(modifier = Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                            AndroidView(
                                factory = { ctx -> 
                                    PieChart(ctx).apply { 
                                        description.isEnabled = false
                                        legend.isEnabled = false
                                        holeRadius = 65f
                                        transparentCircleRadius = 70f
                                        setHoleColor(android.graphics.Color.TRANSPARENT)
                                        setDrawEntryLabels(true)
                                        setEntryLabelTextSize(10f)
                                        setUsePercentValues(true)
                                    } 
                                },
                                update = { chart -> 
                                    chart.setEntryLabelColor(if (isDark) android.graphics.Color.WHITE else android.graphics.Color.BLACK)
                                    updatePieChart(chart, appliances, totalMonthly, isDark) 
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Total Budget", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                Text(String.format("%.2f", totalMonthly), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("kWh/mo", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // 3. Grid Balance Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFBBF24))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Grid Balance: ${String.format("%.2f", gridBalance ?: 0f)} kWh",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        Text(
                            "Your cumulative net energy profit/loss",
                            fontSize = 13.sp,
                            color = Color.Black.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // 4. Add Appliance Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFFFBBF24))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add New Appliance", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                        }
                        
                        OutlinedTextField(
                            value = name, 
                            onValueChange = { name = it; nameError = false }, 
                            label = { Text("Appliance Name") }, 
                            modifier = Modifier.fillMaxWidth(), 
                            shape = RoundedCornerShape(12.dp),
                            isError = nameError,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFBBF24),
                                focusedLabelColor = Color(0xFFFBBF24),
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )

                        OutlinedTextField(
                            value = dailyKwh, 
                            onValueChange = { dailyKwh = it; kwhError = false }, 
                            label = { Text("Daily Consumption (kWh/day)") }, 
                            modifier = Modifier.fillMaxWidth(), 
                            shape = RoundedCornerShape(12.dp),
                            isError = kwhError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFBBF24),
                                focusedLabelColor = Color(0xFFFBBF24),
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text("e.g. Fridge: 1.6, TV: 1.0, Fan: 0.8", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))

                        Button(
                            onClick = {
                                val w = dailyKwh.toFloatOrNull()
                                if (name.isNotEmpty() && w != null) {
                                    val emoji = when {
                                        name.contains("fridge", true) -> "🧊"
                                        name.contains("ac", true) -> "❄️"
                                        name.contains("light", true) -> "💡"
                                        name.contains("tv", true) -> "📺"
                                        name.contains("fan", true) -> "🌀"
                                        else -> "🔌"
                                    }
                                    viewModel.insertAppliance(Appliance(name = name, emoji = emoji, watts = w))
                                    name = ""; dailyKwh = ""
                                } else {
                                    nameError = name.isEmpty()
                                    kwhError = w == null
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("ADD APPLIANCE", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("What can you run?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(80.dp)
                                .background(if (!isMonthly) Color(0xFFFBBF24).copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                                .clickable { isMonthly = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("DAY", color = if (!isMonthly) Color(0xFFFBBF24) else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.LightGray))
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(80.dp)
                                .background(if (isMonthly) Color(0xFFFBBF24).copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                                .clickable { isMonthly = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("MONTH", color = if (isMonthly) Color(0xFFFBBF24) else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            items(appliances) { appliance ->
                val gridVal = gridBalance ?: 0f
                val covers = if (isMonthly) {
                    if (appliance.watts > 0) gridVal / (appliance.watts * 30) else 0f
                } else {
                    if (appliance.watts > 0) gridVal / appliance.watts else 0f
                }
                
                ApplianceItem(
                    appliance = appliance,
                    isMonthly = isMonthly,
                    gridCovers = covers,
                    isSelected = appliance.id in selectedAppliances,
                    onToggleSelect = {
                        if (appliance.id in selectedAppliances) selectedAppliances.remove(appliance.id)
                        else selectedAppliances.add(appliance.id)
                        resultText = null 
                    },
                    onDelete = { viewModel.deleteAppliance(appliance) }
                )
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun ApplianceItem(
    appliance: Appliance, 
    isMonthly: Boolean, 
    gridCovers: Float,
    isSelected: Boolean, 
    onToggleSelect: () -> Unit, 
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isSelected, 
                onCheckedChange = { onToggleSelect() }, 
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFBBF24))
            )
            Text(appliance.emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(appliance.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp)
                val displayKwh = if (isMonthly) appliance.watts * 30 else appliance.watts
                Text("${String.format("%.2f", displayKwh)} kWh/${if(isMonthly) "month" else "day"}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                val coversLabel = if(isMonthly) "months" else "days"
                Text(
                    "Grid covers ${String.format("%.1f", gridCovers)} $coversLabel",
                    color = Color(0xFF22C55E), 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 13.sp
                )
                IconButton(onClick = onDelete) { 
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFF87171).copy(alpha = 0.7f)) 
                }
            }
        }
    }
}

fun updatePieChart(chart: PieChart, appliances: List<Appliance>, totalMonthly: Float, isDark: Boolean) {
    if (appliances.isEmpty()) {
        chart.clear()
        return
    }
    val entries = appliances.map { PieEntry(it.watts * 30, it.name) }
    val dataSet = PieDataSet(entries, "").apply { 
        colors = listOf(
            android.graphics.Color.parseColor("#22C55E"), // Green
            android.graphics.Color.parseColor("#FBBF24"), // Yellow
            android.graphics.Color.parseColor("#60A5FA"), // Blue
            android.graphics.Color.parseColor("#F87171"), // Red
            android.graphics.Color.parseColor("#A78BFA")  // Purple
        )
        sliceSpace = 3f
        setDrawValues(true)
        valueTextColor = if (isDark) android.graphics.Color.WHITE else android.graphics.Color.BLACK
        valueTextSize = 10f
        valueFormatter = com.github.mikephil.charting.formatter.PercentFormatter(chart)
    }
    chart.data = PieData(dataSet)
    chart.invalidate()
}
