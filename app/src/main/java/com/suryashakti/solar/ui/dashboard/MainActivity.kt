package com.suryashakti.solar.ui.dashboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suryashakti.solar.data.model.EnergyLog
import com.suryashakti.solar.data.repository.EnergyViewModel
import com.suryashakti.solar.ui.care.SmartCareActivity
import com.suryashakti.solar.ui.log.GenerationLogActivity
import com.suryashakti.solar.ui.report.SavingsReportActivity
import com.suryashakti.solar.ui.sales.EnergySalesActivity
import com.suryashakti.solar.ui.theme.SuryaShaktiTheme
import com.suryashakti.solar.ui.usage.ApplianceUsageActivity
import com.suryashakti.solar.utils.ThemeManager
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val isDarkState = remember { mutableStateOf(ThemeManager.isDark(context)) }
            SuryaShaktiTheme(darkTheme = isDarkState.value, statusBarColor = Color(0xFFFBBF24)) {
                MainScreen(
                    isDark = isDarkState.value,
                    onThemeToggle = {
                        val newTheme = if (isDarkState.value) ThemeManager.THEME_LIGHT else ThemeManager.THEME_DARK
                        ThemeManager.saveTheme(context, newTheme)
                        isDarkState.value = !isDarkState.value
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: EnergyViewModel = viewModel(),
    isDark: Boolean,
    onThemeToggle: () -> Unit
) {
    val latestLog by viewModel.latestLog.observeAsState()
    val allLogs by viewModel.allLogs.observeAsState(emptyList())
    val last30Logs by viewModel.last30Days.observeAsState(emptyList())
    val gridBalance by viewModel.availableGridBalance.observeAsState(0f)
    val totalEarnings by viewModel.totalEarningsFromSales.observeAsState(0f)
    val lifetimeSavings by viewModel.getTotalSavingsLifetime().observeAsState(0f)

    var selectedDisplayDate by remember { mutableStateOf(Date()) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDisplayDate.time)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        calendar.timeInMillis = it
                        val localCalendar = Calendar.getInstance()
                        localCalendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                        selectedDisplayDate = localCalendar.time
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Surya-Shakti", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFBBF24),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = { BottomNavigationBar() }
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
            DashboardHeader(
                gridBalance = gridBalance ?: 0f, 
                isDark = isDark, 
                onThemeToggle = onThemeToggle,
                currentDate = selectedDisplayDate,
                onCalendarClick = { showDatePicker = true }
            )
            
            // Solar vs Grid Donut now uses Last 30 Days average as requested
            UsageDonutCard(last30Logs, gridBalance ?: 0f)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardStatCard("Today Gen.", "${String.format("%.2f", latestLog?.generatedKwh ?: 0f)} kWh", Icons.Default.Bolt, Color(0xFFFBBF24), Modifier.weight(1f))
                DashboardStatCard("Today Cons.", "${String.format("%.2f", latestLog?.consumedKwh ?: 0f)} kWh", Icons.Default.Power, Color(0xFFF87171), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BatteryLevelCard(latestLog?.batteryLevel ?: 0f, Modifier.weight(1f))
                
                // Total ROI = Lifetime Grid Profit/Loss + Sales Profit
                val totalROI = (lifetimeSavings ?: 0f) + (totalEarnings ?: 0f)
                TotalROICard(totalROI, Modifier.weight(1f))
            }

            Surface(
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Green Energy Independence", color = Color.Gray, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
            
            ConfigurationCard()
            
            LogTodayDataCard(viewModel, selectedDisplayDate)

            // Recent Logs Section to show that data IS being saved for multiple days
            if (allLogs.isNotEmpty()) {
                RecentLogsSection(allLogs.take(5))
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun RecentLogsSection(logs: List<EnergyLog>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Recent Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
        logs.forEach { log ->
            val profit = (log.generatedKwh - log.consumedKwh) * log.unitPrice
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(log.date, fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
                        Text("Gen: ${log.generatedKwh} | Cons: ${log.consumedKwh}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "₹${String.format("%.2f", profit)}", 
                        color = if (profit >= 0) Color(0xFF22C55E) else Color(0xFFF87171),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardHeader(
    gridBalance: Float, 
    isDark: Boolean, 
    onThemeToggle: () -> Unit,
    currentDate: Date,
    onCalendarClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Surya-Shakti", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
            }
            
            Surface(
                onClick = onThemeToggle,
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 2.dp
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode, 
                        contentDescription = null, 
                        modifier = Modifier.size(18.dp), 
                        tint = Color(0xFFFBBF24)
                    )
                    Text(
                        text = if (isDark) " LIGHT" else " DARK", 
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            val dateStr = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(currentDate)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onCalendarClick() }
            ) {
                Text(dateStr, style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Outlined.CalendarMonth, contentDescription = "Pick Date", tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
                Text(" Sunny", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            }
        }
        
        Text("Grid Balance: ${String.format("%.2f", gridBalance)} kWh", color = if(gridBalance >= 0) Color(0xFF22C55E) else Color(0xFFF87171), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigurationCard() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("surya_prefs", Context.MODE_PRIVATE)
    
    var panelCapacityInput by remember { mutableStateOf(prefs.getFloat("panel_capacity", 2.0f).toString()) }
    var unitRateInput by remember { mutableStateOf(prefs.getFloat("unit_price", 8.0f).toString()) }
    
    var selectedWeather by remember { mutableStateOf("Sunny") }
    var expanded by remember { mutableStateOf(false) }
    val weatherOptions = listOf("Sunny", "Cloudy", "Rainy", "Overcast")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Configuration", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = panelCapacityInput,
                    onValueChange = { 
                        panelCapacityInput = it
                        it.toFloatOrNull()?.let { v -> prefs.edit().putFloat("panel_capacity", v).apply() }
                    },
                    label = { Text("Panel (kW)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = Color(0xFFFBBF24),
                        focusedLabelColor = Color(0xFFFBBF24)
                    )
                )
                OutlinedTextField(
                    value = unitRateInput,
                    onValueChange = { 
                        unitRateInput = it
                        it.toFloatOrNull()?.let { v -> prefs.edit().putFloat("unit_price", v).apply() }
                    },
                    label = { Text("Rate (₹/u)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = Color(0xFFFBBF24),
                        focusedLabelColor = Color(0xFFFBBF24)
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Weather Forecast", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedWeather,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    weatherOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { selectedWeather = option; expanded = false }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            val factor = when(selectedWeather) { "Sunny" -> 6.2f; "Cloudy" -> 3.5f; "Rainy" -> 1.5f; else -> 2.5f }
            val cap = panelCapacityInput.toFloatOrNull() ?: 0f
            val est = cap * factor
            Text("~ ${String.format("%.1f", est)} kWh ($selectedWeather prediction)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogTodayDataCard(viewModel: EnergyViewModel, selectedDate: Date) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("surya_prefs", Context.MODE_PRIVATE)
    var gen by remember { mutableStateOf("") }
    var cons by remember { mutableStateOf("") }
    var batt by remember { mutableStateOf("") }
    
    var genError by remember { mutableStateOf(false) }
    var consError by remember { mutableStateOf(false) }
    var battError by remember { mutableStateOf(false) }

    var showMeterDialog by remember { mutableStateOf(false) }
    
    val dateLabel = SimpleDateFormat("dd MMM", Locale.getDefault()).format(selectedDate)

    Card(
        modifier = Modifier.fillMaxWidth(), 
        shape = RoundedCornerShape(24.dp), 
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), 
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFFFBBF24))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Data for $dateLabel", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
            }
            
            OutlinedTextField(
                value = gen, 
                onValueChange = { gen = it; genError = false }, 
                label = { Text("Solar Generated (kWh)") }, 
                modifier = Modifier.fillMaxWidth(), 
                shape = RoundedCornerShape(12.dp),
                isError = genError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    errorBorderColor = Color.Red,
                    errorLabelColor = Color.Red,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = Color(0xFFFBBF24),
                    focusedLabelColor = Color(0xFFFBBF24)
                )
            )
            if (genError) Text("Solar generation required", color = Color.Red, fontSize = 12.sp)

            OutlinedTextField(
                value = cons, 
                onValueChange = { cons = it; consError = false }, 
                label = { Text("Consumed (kWh)") }, 
                modifier = Modifier.fillMaxWidth(), 
                shape = RoundedCornerShape(12.dp),
                isError = consError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    errorBorderColor = Color.Red,
                    errorLabelColor = Color.Red,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = Color(0xFFFBBF24),
                    focusedLabelColor = Color(0xFFFBBF24)
                )
            )
            if (consError) Text("Consumption value required", color = Color.Red, fontSize = 12.sp)
            
            Text("Calculate from Meter Readings", color = Color(0xFFFBBF24), fontSize = 12.sp, modifier = Modifier.clickable { showMeterDialog = true })
            
            OutlinedTextField(
                value = batt, 
                onValueChange = { batt = it; battError = false }, 
                label = { Text("Battery Level (0-100%)") }, 
                modifier = Modifier.fillMaxWidth(), 
                shape = RoundedCornerShape(12.dp),
                isError = battError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    errorBorderColor = Color.Red,
                    errorLabelColor = Color.Red,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor = Color(0xFFFBBF24),
                    focusedLabelColor = Color(0xFFFBBF24)
                )
            )
            if (battError) Text("Battery level required", color = Color.Red, fontSize = 12.sp)
            
            Button(
                onClick = {
                    val g = gen.toFloatOrNull(); val c = cons.toFloatOrNull(); val b = batt.toFloatOrNull()
                    genError = gen.isEmpty() || g == null
                    consError = cons.isEmpty() || c == null
                    battError = batt.isEmpty() || b == null
                    
                    if (!genError && !consError && !battError) {
                        viewModel.insert(EnergyLog(
                            date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate), 
                            generatedKwh = g!!, consumedKwh = c!!, batteryLevel = b!!, 
                            weatherCondition = "Sunny", unitPrice = prefs.getFloat("unit_price", 8.0f)
                        ))
                        Toast.makeText(context, "Log Saved for $dateLabel!", Toast.LENGTH_SHORT).show()
                        gen = ""; cons = ""; batt = ""
                    }
                }, 
                modifier = Modifier.fillMaxWidth().height(56.dp), 
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.CheckBox, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SAVE LOG", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
    
    if (showMeterDialog) {
        MeterReadingsDialog(onDismiss = { showMeterDialog = false }, onConfirm = { result ->
            cons = String.format("%.2f", result)
            consError = false
            showMeterDialog = false
        })
    }
}

@Composable
fun MeterReadingsDialog(onDismiss: () -> Unit, onConfirm: (Float) -> Unit) {
    var start by remember { mutableStateOf("") }; var end by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, 
        title = { Text("Meter Calculation") }, 
        text = { 
            Column { 
                OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Reading") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Reading") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)) 
            } 
        }, 
        confirmButton = { 
            Button(onClick = {
                val s = start.toFloatOrNull() ?: 0f; val e = end.toFloatOrNull() ?: 0f
                if (e >= s) onConfirm(e - s)
            }) { Text("CALC") } 
        }
    )
}

@Composable
fun UsageDonutCard(logs: List<EnergyLog>, gridBalance: Float) {
    // Now calculates Solar Ratio based on Last 30 Days as requested
    val totalGen = logs.sumOf { it.generatedKwh.toDouble() }.toFloat()
    val totalCons = logs.sumOf { it.consumedKwh.toDouble() }.toFloat()
    val solarRatio = if (totalCons > 0) (totalGen / totalCons) else 0f
    val percent = (solarRatio * 100).toInt().coerceAtMost(100)

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Solar vs Grid (Last 30 Days)", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(20.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                CircularProgressIndicator(progress = solarRatio.coerceIn(0f, 1f), modifier = Modifier.fillMaxSize(), strokeWidth = 16.dp, color = Color(0xFFFBBF24), trackColor = MaterialTheme.colorScheme.surfaceVariant, strokeCap = androidx.compose.ui.graphics.StrokeCap.Round)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$percent%", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp), color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                    Text("Solar", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "${if(gridBalance >= 0) "+" else ""}${String.format("%.2f", gridBalance)} kWh in Grid ⚡", color = if(gridBalance >= 0) Color(0xFF22C55E) else Color(0xFFF87171), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Surface(color = Color(0xFF22C55E), shape = RoundedCornerShape(4.dp)) {
                Text("PROSUMER", color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DashboardStatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BatteryLevelCard(level: Float, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Battery", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            Text("${level.toInt()}%", style = MaterialTheme.typography.titleLarge, color = Color(0xFF22C55E), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = (level / 100f).coerceIn(0f, 1f), modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Color(0xFF22C55E), trackColor = MaterialTheme.colorScheme.surfaceVariant)
        }
    }
}

@Composable
fun TotalROICard(totalROI: Float, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Total ROI", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            Text("₹${String.format("%.2f", totalROI)}", style = MaterialTheme.typography.titleLarge, color = if(totalROI >= 0) Color(0xFF22C55E) else Color(0xFFF87171), fontWeight = FontWeight.Bold)
            Text("Grid + Sales", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        }
    }
}

@Composable
fun BottomNavigationBar() {
    val context = LocalContext.current
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shadowElevation = 16.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
        Row(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            BottomNavItem(Icons.Default.Assignment, "Logs") { context.startActivity(Intent(context, GenerationLogActivity::class.java)) }
            BottomNavItem(Icons.Default.BarChart, "Report") { context.startActivity(Intent(context, SavingsReportActivity::class.java)) }
            BottomNavItem(Icons.Default.Sell, "Sales") { context.startActivity(Intent(context, EnergySalesActivity::class.java)) }
            BottomNavItem(Icons.Default.Power, "Usage") { context.startActivity(Intent(context, ApplianceUsageActivity::class.java)) }
            BottomNavItem(Icons.Default.AutoAwesome, "Care") { context.startActivity(Intent(context, SmartCareActivity::class.java)) }
        }
    }
}

@Composable
fun BottomNavItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(modifier = Modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
    }
}
