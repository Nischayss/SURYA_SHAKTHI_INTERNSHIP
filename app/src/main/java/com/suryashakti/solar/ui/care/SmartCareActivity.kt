package com.suryashakti.solar.ui.care

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suryashakti.solar.data.repository.EnergyViewModel
import com.suryashakti.solar.ui.theme.SuryaShaktiTheme
import com.suryashakti.solar.utils.NotificationHelper
import java.text.SimpleDateFormat
import java.util.*

class SmartCareActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SuryaShaktiTheme(statusBarColor = Color(0xFFFBBF24)) {
                SmartCareScreen(onBack = { finish() })
            }
        }
    }

    companion object {
        const val PREF_NAME = "smart_care_prefs"
        const val KEY_SYSTEM_COST = "system_cost"
        const val KEY_LAST_CLEANED = "last_cleaned"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartCareScreen(viewModel: EnergyViewModel = viewModel(), onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences(SmartCareActivity.PREF_NAME, Context.MODE_PRIVATE)
    
    val netGridSavings by viewModel.getTotalSavingsLifetime().observeAsState(0f)
    val saleEarnings by viewModel.totalEarningsFromSales.observeAsState(0f)
    
    var systemCost by remember { mutableFloatStateOf(prefs.getFloat(SmartCareActivity.KEY_SYSTEM_COST, 0f)) }
    var lastCleaned by remember { mutableStateOf(prefs.getString(SmartCareActivity.KEY_LAST_CLEANED, "Not recorded") ?: "Not recorded") }
    
    val totalROI = (netGridSavings ?: 0f) + (saleEarnings ?: 0f)
    val paybackProgress = if (systemCost > 0) (totalROI / systemCost).coerceIn(0f, 1f) else 0f

    var showCostDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var costInput by remember { mutableStateOf(systemCost.toString()) }

    val datePickerState = rememberDatePickerState()

    if (showCostDialog) {
        AlertDialog(
            onDismissRequest = { showCostDialog = false },
            title = { Text("Set Total System Cost (₹)") },
            text = {
                OutlinedTextField(
                    value = costInput,
                    onValueChange = { costInput = it },
                    label = { Text("Cost in ₹") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val cost = costInput.toFloatOrNull()
                    if (cost != null) {
                        prefs.edit().putFloat(SmartCareActivity.KEY_SYSTEM_COST, cost).apply()
                        systemCost = cost
                        showCostDialog = false
                        Toast.makeText(context, "Cost updated!", Toast.LENGTH_SHORT).show()
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24))) { Text("UPDATE", color = Color.Black) }
            }
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        calendar.timeInMillis = it
                        val localCalendar = Calendar.getInstance()
                        localCalendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                        
                        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(localCalendar.time)
                        prefs.edit().putString(SmartCareActivity.KEY_LAST_CLEANED, dateStr).apply()
                        lastCleaned = dateStr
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
                title = { Text("Smart Care & ROI", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Smart Care & ROI", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
            }

            // Payback Tracker Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("💰 Payback Tracker (ROI)", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total ROI = Grid Profit/Loss + Sold Profit", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = paybackProgress,
                        modifier = Modifier.fillMaxWidth().height(12.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp)),
                        color = if (totalROI >= 0) Color(0xFF22C55E) else Color(0xFFF87171),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ROI: ₹${String.format("%.2f", totalROI)}", color = if (totalROI >= 0) Color(0xFF22C55E) else Color(0xFFF87171), fontWeight = FontWeight.Bold)
                        Text("Target: ₹${systemCost.toInt()}", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showCostDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("UPDATE TOTAL SYSTEM COST", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

            // 3-Day Weather Forecast Panel
            WeatherForecastPanel()

            // RESTORED: Panel Maintenance with Add and Delete feature
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("🧼 Panel Maintenance", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                        if (lastCleaned != "Not recorded") {
                            IconButton(onClick = { 
                                prefs.edit().remove(SmartCareActivity.KEY_LAST_CLEANED).apply()
                                lastCleaned = "Not recorded"
                                Toast.makeText(context, "Log deleted", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF87171))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Last cleaned: $lastCleaned", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Pick Date", tint = Color(0xFFFBBF24))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                            prefs.edit().putString(SmartCareActivity.KEY_LAST_CLEANED, today).apply()
                            lastCleaned = today
                            Toast.makeText(context, "Marked as cleaned!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("MARK AS CLEANED TODAY", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

            Button(
                onClick = { NotificationHelper.sendPeakSunAlert(context) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SEND PEAK SUN ALERT", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@Composable
fun WeatherForecastPanel() {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⛅ 3-Day Forecast", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=weather"))
                    context.startActivity(intent)
                }) {
                    Icon(Icons.Default.OpenInNew, contentDescription = "Open Weather", tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val calendar = Calendar.getInstance()
                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                val dateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
                
                // Today
                ForecastItem(
                    day = "Today",
                    date = dateFormat.format(calendar.time),
                    emoji = "☀️",
                    condition = "Sunny",
                    modifier = Modifier.weight(1f)
                )
                
                // Tomorrow
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                ForecastItem(
                    day = dayFormat.format(calendar.time),
                    date = dateFormat.format(calendar.time),
                    emoji = "🌦️",
                    condition = "Rainy",
                    modifier = Modifier.weight(1f)
                )
                
                // Day After
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                ForecastItem(
                    day = dayFormat.format(calendar.time),
                    date = dateFormat.format(calendar.time),
                    emoji = "🌬️",
                    condition = "Windy",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ForecastItem(day: String, date: String, emoji: String, condition: String, modifier: Modifier = Modifier) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(day, style = MaterialTheme.typography.labelLarge, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(date, style = MaterialTheme.typography.labelSmall, color = Color.Gray.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 24.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(condition, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = onSurface)
    }
}
