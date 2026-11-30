package com.laura.eventpro.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.laura.eventpro.data.ServiceEntity
import com.laura.eventpro.ui.components.money
import com.laura.eventpro.viewmodel.EventViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DATE_REGEX = Regex("""^\d{2}/\d{2}/\d{4}$""")

// Catálogo profesional de respaldo garantizado para cotizar y reservar
private val professionalCatalog = listOf(
    ServiceEntity(id = 1L, userId = 0L, name = "Decoración Elegante", description = "Ambientación completa con telas, centros de mesa y arco floral", price = 850000, category = "Decoración", perGuest = false),
    ServiceEntity(id = 2L, userId = 0L, name = "Buffet Gourmet", description = "Menú de tres tiempos con opciones vegetarianas y sin gluten", price = 95000, category = "Catering y alimentación", perGuest = true),
    ServiceEntity(id = 3L, userId = 0L, name = "Fotografía Profesional", description = "Cobertura fotográfica completa con edición y galería digital", price = 780000, category = "Fotografía y video", perGuest = false),
    ServiceEntity(id = 4L, userId = 0L, name = "DJ Profesional", description = "DJ con equipo de sonido profesional, luces y playlist personalizada", price = 650000, category = "Música y DJ", perGuest = false),
    ServiceEntity(id = 5L, userId = 0L, name = "Salón Jardín", description = "Espacio al aire libre con capacidad para 150 personas", price = 2800000, category = "Salones y lugares", perGuest = false),
    ServiceEntity(id = 6L, userId = 0L, name = "Torta Personalizada", description = "Torta de diseño con sabores a elección y decoración temática", price = 380000, category = "Repostería y tortas", perGuest = false),
    ServiceEntity(id = 7L, userId = 0L, name = "Arreglo Floral Premium", description = "Arreglo con flores naturales de temporada para mesas principales", price = 250000, category = "Flores y arreglos", perGuest = false),
    ServiceEntity(id = 8L, userId = 0L, name = "Iluminación Ambiental", description = "Luces LED robóticas y ambientación cromática", price = 720000, category = "Iluminación y sonido", perGuest = false)
)

private fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String {
    val filename = "event_photo_${System.currentTimeMillis()}.jpg"
    val file = File(context.filesDir, filename)
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }
    return file.absolutePath
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationFormScreen(vm: EventViewModel, reservationId: Long, onDone: () -> Unit) {
    val context = LocalContext.current
    val roomServices by vm.services.collectAsState()
    val services = if (roomServices.isEmpty()) professionalCatalog else roomServices

    val reservations by vm.reservations.collectAsState()
    val existing = reservations.firstOrNull { it.reservation.id == reservationId }
    val key = existing?.reservation?.id ?: -1L

    var client by remember(key) { mutableStateOf(existing?.reservation?.client ?: "") }
    var email by remember(key) { mutableStateOf(existing?.reservation?.email ?: "") }
    var eventType by remember(key) { mutableStateOf(existing?.reservation?.eventType ?: "Boda") }
    var date by remember(key) { mutableStateOf(existing?.reservation?.date ?: "") }
    var guestsText by remember(key) { mutableStateOf(existing?.reservation?.guests?.toString() ?: "30") }
    var city by remember(key) { mutableStateOf(existing?.reservation?.city ?: "Pereira") }
    var photoPath by remember(key) { mutableStateOf(existing?.reservation?.photoPath ?: "") }
    
    // Estado para el diálogo del calendario Material 3
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    fun formatDate(timeInMillis: Long?): String {
        if (timeInMillis == null) return ""
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return formatter.format(Date(timeInMillis))
    }

    val selectedIds: SnapshotStateList<Long> = remember(key) {
        mutableStateListOf<Long>().apply { existing?.services?.forEach { add(it.id) } }
    }
    var error by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            val path = saveBitmapToInternalStorage(context, bitmap)
            photoPath = path
            Toast.makeText(context, "¡Foto guardada exitosamente!", Toast.LENGTH_SHORT).show()
        }
    }

    // Acelerómetro (Sensor físico: Agitar para limpiar formulario)
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        
        val listener = object : SensorEventListener {
            private var lastUpdate: Long = 0
            private var lastX = 0f
            private var lastY = 0f
            private var lastZ = 0f

            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
                    val curTime = System.currentTimeMillis()
                    if ((curTime - lastUpdate) > 1000) {
                        val diffTime = (curTime - lastUpdate)
                        lastUpdate = curTime
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]
                        val speed = Math.abs(x + y + z - lastX - lastY - lastZ) / diffTime * 10000

                        if (speed > 800) {
                            client = ""
                            email = ""
                            date = ""
                            guestsText = "30"
                            photoPath = ""
                            Toast.makeText(context, "¡Teléfono agitado! Formulario reiniciado.", Toast.LENGTH_SHORT).show()
                        }
                        lastX = x
                        lastY = y
                        lastZ = z
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val guests = guestsText.toIntOrNull() ?: 0
    val total = vm.calculateTotal(services.filter { it.id in selectedIds }, guests)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (existing == null) "Nueva reserva y cotización" else "Editar reserva", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("💡 Consejo: Agita tu teléfono para limpiar el formulario.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

        OutlinedTextField(client, { client = it }, label = { Text("Nombre del cliente") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(email, { email = it }, label = { Text("Correo electrónico") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))

        Text("Tipo de evento", fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Boda", "Cumpleaños", "Quinceañeros", "Eventos empresariales", "Graduaciones", "Reuniones especiales").forEach { option ->
                FilterChip(selected = eventType == option, onClick = { eventType = option }, label = { Text(option) })
            }
        }

        // Campo de fecha con selector de calendario Material 3
        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Fecha del evento (DD/MM/AAAA)") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                TextButton(onClick = { showDatePicker = true }) {
                    Text("📅", style = MaterialTheme.typography.titleMedium)
                }
            }
        )

        // Diálogo del Calendario
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        date = formatDate(datePickerState.selectedDateMillis)
                        showDatePicker = false
                    }) { Text("Aceptar") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        OutlinedTextField(city, { city = it }, label = { Text("Ciudad del evento") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(
            guestsText, { guestsText = it.filter(Char::isDigit) }, label = { Text("Cantidad de invitados") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedButton(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.fillMaxWidth()) {
            Text(if (photoPath.isBlank()) "📸 Tomar foto de referencia (Cámara)" else "📸 Foto capturada (Cambiar)")
        }
        if (photoPath.isNotBlank()) {
            Text("Archivo guardado: $photoPath", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }

        Text("Servicios asociados", fontWeight = FontWeight.SemiBold)
        services.forEach { s ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = s.id in selectedIds,
                    onCheckedChange = { if (it) selectedIds.add(s.id) else selectedIds.remove(s.id) }
                )
                Column(Modifier.weight(1f)) {
                    Text(s.name, fontWeight = FontWeight.Medium)
                    Text(if (s.perGuest) "${money(s.price)} por invitado" else money(s.price), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Text("Total estimado: ${money(total)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                when {
                    client.isBlank() -> error = "Ingresa el nombre del cliente."
                    email.isBlank() || !email.contains("@" ) -> error = "Ingresa un correo electrónico válido."
                    !DATE_REGEX.matches(date.trim()) -> error = "La fecha debe tener el formato DD/MM/AAAA."
                    guests < 1 -> error = "Ingresa una cantidad válida de invitados."
                    selectedIds.isEmpty() -> error = "Selecciona al menos un servicio."
                    else -> {
                        vm.saveReservation(
                            id = existing?.reservation?.id ?: 0L,
                            client = client,
                            email = email,
                            eventType = eventType,
                            date = date,
                            guests = guests,
                            city = city,
                            photoPath = photoPath,
                            serviceIds = selectedIds.toList()
                        )
                        onDone()
                    }
                }
            }
        ) { Text(if (existing == null) "Registrar reserva" else "Guardar cambios") }
        OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}
