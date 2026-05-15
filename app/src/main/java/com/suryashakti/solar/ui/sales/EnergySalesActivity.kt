package com.suryashakti.solar.ui.sales

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ShowChart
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.suryashakti.solar.data.model.SaleTransaction
import com.suryashakti.solar.data.repository.EnergyViewModel
import com.suryashakti.solar.ui.theme.SuryaShaktiTheme
import com.suryashakti.solar.utils.ThemeManager
import java.text.SimpleDateFormat
import java.util.*

class EnergySalesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            SuryaShaktiTheme(statusBarColor = Color(0xFFFBBF24)) {
                SalesScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(viewModel: EnergyViewModel = viewModel(), onBack: () -> Unit) {
    val context = LocalContext.current
    val sales by viewModel.allSales.observeAsState(emptyList())
    val gridBalance by viewModel.availableGridBalance.observeAsState(0f)
    val totalEarnings by viewModel.totalEarningsFromSales.observeAsState(0f)

    var kwhToSell by remember { mutableStateOf("") }
    var sellPrice by remember { mutableStateOf("") }
    var kwhError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Energy Sales", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sales & ROI", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBBF24))
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF22C55E)),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Total Earnings", color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Medium)
                        Text("₹${String.format("%.2f", totalEarnings ?: 0f)}", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShowChart, contentDescription = null, tint = Color(0xFFFBBF24))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Record New Sale", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
                        }
                        
                        val balance = gridBalance ?: 0f
                        Text("Grid Stored: ${String.format("%.2f", balance)} kWh", color = if (balance > 0) MaterialTheme.colorScheme.onSurfaceVariant else Color.Red, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = kwhToSell,
                            onValueChange = { kwhToSell = it; kwhError = false; errorMessage = "" },
                            label = { Text("kWh to Sell") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            isError = kwhError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = Color(0xFFFBBF24),
                                focusedLabelColor = Color(0xFFFBBF24)
                            )
                        )
                        if (kwhError) Text(errorMessage, color = Color.Red, fontSize = 12.sp)

                        OutlinedTextField(
                            value = sellPrice,
                            onValueChange = { sellPrice = it; priceError = false },
                            label = { Text("Selling Price (₹/unit)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            isError = priceError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = Color(0xFFFBBF24),
                                focusedLabelColor = Color(0xFFFBBF24)
                            )
                        )
                        if (priceError) Text("Enter valid price", color = Color.Red, fontSize = 12.sp)
                        
                        Button(
                            onClick = {
                                val kwh = kwhToSell.toFloatOrNull()
                                val price = sellPrice.toFloatOrNull()
                                val currentBalance = gridBalance ?: 0f
                                
                                if (currentBalance <= 0) {
                                    kwhError = true
                                    errorMessage = "No energy in grid to sell!"
                                    return@Button
                                }
                                
                                kwhError = kwh == null || kwh <= 0 || kwh > currentBalance
                                if (kwhError) {
                                    errorMessage = if (kwh == null || kwh <= 0) "Enter valid kWh" else "Cannot sell more than available grid balance!"
                                }
                                priceError = price == null || price <= 0
                                
                                if (!kwhError && !priceError) {
                                    val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                    viewModel.insertSale(SaleTransaction(date = date, kwhSold = kwh!!, pricePerUnit = price!!))
                                    kwhToSell = ""; sellPrice = ""
                                    Toast.makeText(context, "Sale Recorded!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("CONFIRM SALE", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        }
                    }
                }
            }

            item {
                Text("Transaction History", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }

            items(sales) { sale ->
                SaleItem(sale) { viewModel.deleteSale(sale) }
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun SaleItem(sale: SaleTransaction, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sale.date, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text("${sale.kwhSold} kWh @ ₹${sale.pricePerUnit}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text("+ ₹${String.format("%.2f", sale.totalAmount)}", color = Color(0xFF22C55E), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.5f))
            }
        }
    }
}
