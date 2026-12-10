package com.nutrilearn.app.ui.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutrilearn.app.ui.theme.NutriLearnTheme
import java.util.Locale

class HealthConnectRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val isDe = Locale.getDefault().language.equals("de", ignoreCase = true)
        setContent {
            NutriLearnTheme {
                RationaleContent(
                    isGerman = isDe,
                    onClose = { finish() }
                )
            }
        }
    }
}

@Composable
private fun RationaleContent(
    isGerman: Boolean,
    onClose: () -> Unit
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isGerman) "NutriLearn & Health Connect Datenschutz" else "NutriLearn & Health Connect Privacy",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isGerman) {
                    "NutriLearn nutzt Android Health Connect ausschließlich lokal auf deinem Gerät für zwei Funktionen:"
                } else {
                    "NutriLearn uses Android Health Connect strictly on your device for two features:"
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = if (isGerman) {
                    "• Lesen (Kalorienverbrauch, aktive Kalorien, Schritte & Trainingszeit): Vergleicht deine heute gegessenen Kalorien mit deinem tatsächlichen Verbrauch aus Google Fit, Mi Fitness, Samsung Health oder anderen Trackern."
                } else {
                    "• Read (Total & Active Calories Burned, Steps & Exercise): Compares your logged food intake against your daily calorie burn and activity from Google Fit, Mi Fitness, Samsung Health, or other fitness apps."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isGerman) {
                    "• Schreiben (Ernährung): Überträgt deine in NutriLearn erfassten Mahlzeiten, Makros und 24 Mikronährstoffe zurück in Health Connect, damit deine Fitness-Apps sie ebenfalls sehen."
                } else {
                    "• Write (Nutrition): Syncs meals, macros, and 24 micronutrients you log in NutriLearn back into Health Connect so your fitness apps can display them too."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isGerman) {
                    "Health-Connect-Aktivitätsdaten werden niemals an Dritte verkauft oder an Werbenetzwerke übertragen. Du kannst Berechtigungen jederzeit in den Health-Connect-Einstellungen widerrufen."
                } else {
                    "Health Connect activity data is never sold or shared with third-party advertisers. You can revoke permissions at any time in Health Connect settings."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isGerman) "Verstanden" else "Got it")
            }
        }
    }
}
