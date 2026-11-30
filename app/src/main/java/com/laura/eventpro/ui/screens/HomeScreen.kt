package com.laura.eventpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.laura.eventpro.data.remote.WeatherApiService
import com.laura.eventpro.ui.theme.RoseLight
import com.laura.eventpro.viewmodel.EventViewModel

@Composable
fun HomeScreen(vm: EventViewModel, onServices: () -> Unit, onReservations: () -> Unit) {
    val services by vm.services.collectAsState()
    val reservations by vm.reservations.collectAsState()
    var weatherInfo by remember { mutableStateOf("Cargando clima...") }

    LaunchedEffect(Unit) {
        try {
            val response = WeatherApiService.instance.getWeather()
            if (response.isSuccessful && response.body()?.current_weather != null) {
                val cw = response.body()!!.current_weather!!
                weatherInfo = "Clima en Pereira: ${cw.temperature}°C (Viento: ${cw.windspeed} km/h)"
            } else {
                weatherInfo = "Clima no disponible"
            }
        } catch (e: Exception) {
            weatherInfo = "Modo offline (Clima no disponible)"
        }
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Todo evento empieza con una buena idea", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Planea, organiza y cotiza celebraciones y eventos empresariales desde un solo lugar.")

        // Widget de Clima (Segunda API externa Open-Meteo)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("🌤️ $weatherInfo", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = RoseLight), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("EVENTOS CON ESTILO", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Tu evento, organizado a tu manera", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Bodas · Cumpleaños · Quinceañeros · Empresariales")
                Button(onClick = onServices, modifier = Modifier.fillMaxWidth()) { Text("Explorar servicios") }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Servicios", "${services.size}", Modifier.weight(1f))
            StatCard("Reservas creadas", "${reservations.size}", Modifier.weight(1f))
        }
        OutlinedButton(onClick = onReservations, modifier = Modifier.fillMaxWidth()) { Text("Crear o consultar reservas") }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
