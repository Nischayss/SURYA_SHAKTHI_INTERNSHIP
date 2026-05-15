package com.suryashakti.solar.ui.tips

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.suryashakti.solar.ui.theme.SuryaShaktiTheme

class TipsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SuryaShaktiTheme {
                TipsScreen(onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solar Energy Tips") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TipCard(
                "Optimize Peak Hours",
                "Run heavy appliances like washing machines and dishwashers between 11 AM and 3 PM when solar generation is at its peak."
            )
            TipCard(
                "Panel Maintenance",
                "Dust and debris can reduce efficiency by up to 25%. Clean your panels every 2-4 weeks for maximum yield."
            )
            TipCard(
                "Vampire Loads",
                "Unplug electronics when not in use. Even in standby, devices like TVs and chargers consume 'phantom' power."
            )
            TipCard(
                "Energy Efficient LED",
                "Switching to LED bulbs can reduce your lighting energy consumption by up to 80%."
            )
            TipCard(
                "Monitor Regularly",
                "Use the generation logs daily to identify patterns and adjust your usage accordingly."
            )
        }
    }
}

@Composable
fun TipCard(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
