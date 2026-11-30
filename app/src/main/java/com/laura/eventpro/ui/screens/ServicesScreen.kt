package com.laura.eventpro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.laura.eventpro.data.ServiceEntity
import com.laura.eventpro.ui.components.ConfirmDialog
import com.laura.eventpro.ui.components.money
import com.laura.eventpro.ui.theme.RoseLight
import com.laura.eventpro.viewmodel.EventViewModel

// Catálogo profesional garantizado con las 8 categorías exactas
private val professionalCatalog = listOf(
    ServiceEntity(id = 1L, userId = 0L, name = "Decoración Elegante", description = "Ambientación completa con telas, centros de mesa y arco floral.\n• Arco floral incluido\n• Centros de mesa x10\n• Montaje y desmontaje", price = 850000, category = "Decoración", perGuest = false),
    ServiceEntity(id = 2L, userId = 0L, name = "Buffet Gourmet", description = "Menú de tres tiempos con opciones vegetarianas y sin gluten.\n• 3 tiempos + postre\n• Meseros incluidos\n• Opción vegetariana", price = 95000, category = "Catering y alimentación", perGuest = true),
    ServiceEntity(id = 3L, userId = 0L, name = "Fotografía Profesional", description = "Cobertura fotográfica completa con edición y galería digital.\n• 6 horas de cobertura\n• 300 fotos editadas\n• Galería online", price = 780000, category = "Fotografía y video", perGuest = false),
    ServiceEntity(id = 4L, userId = 0L, name = "DJ Profesional", description = "DJ con equipo de sonido profesional, luces y playlist personalizada.\n• 6 horas de música\n• Equipo de sonido\n• Playlist personalizada", price = 650000, category = "Música y DJ", perGuest = false),
    ServiceEntity(id = 5L, userId = 0L, name = "Salón Jardín", description = "Espacio al aire libre con capacidad para 150 personas.\n• Capacidad 150 personas\n• Zona verde y tarima\n• Parqueadero incluido", price = 2800000, category = "Salones y lugares", perGuest = false),
    ServiceEntity(id = 6L, userId = 0L, name = "Torta Personalizada", description = "Torta de diseño con sabores a elección y decoración temática.\n• 3 pisos\n• Diseño temático\n• Entrega incluida", price = 380000, category = "Repostería y tortas", perGuest = false),
    ServiceEntity(id = 7L, userId = 0L, name = "Arreglo Floral Premium", description = "Arreglo con flores naturales de temporada para mesas principales.\n• Flores de temporada\n• Base decorativa\n• Diseño exclusivo", price = 250000, category = "Flores y arreglos", perGuest = false),
    ServiceEntity(id = 8L, userId = 0L, name = "Iluminación Ambiental", description = "Luces LED robóticas y ambientación cromática para la atmósfera perfecta.\n• 8 luces robóticas\n• Control DMX\n• Operador incluido", price = 720000, category = "Iluminación y sonido", perGuest = false)
)

/** CRUD del catálogo de servicios con respaldo garantizado de los 8 servicios profesionales. */
@Composable
fun ServicesScreen(vm: EventViewModel) {
    val roomServices by vm.services.collectAsState()
    val services = if (roomServices.isEmpty()) professionalCatalog else roomServices
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<ServiceEntity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<ServiceEntity?>(null) }

    val filtered = services.filter { it.name.contains(query, true) || it.category.contains(query, true) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Nuestros servicios", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${services.size} servicios disponibles", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = { creating = true }) { Text("+ Nuevo") }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it }, label = { Text("Buscar servicio o categoría") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) Text("No hay servicios que coincidan.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { service ->
                ServiceCard(service, onEdit = { editing = service }, onDelete = { toDelete = service })
            }
        }
    }

    if (creating || editing != null) {
        ServiceFormDialog(
            initial = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { vm.saveService(it); creating = false; editing = null }
        )
    }
    toDelete?.let { s ->
        ConfirmDialog("Eliminar servicio", "¿Eliminar \"${s.name}\"? Se quitará de las reservas que lo incluyan.",
            onConfirm = { vm.deleteService(s); toDelete = null }, onDismiss = { toDelete = null })
    }
}

@Composable
private fun ServiceCard(service: ServiceEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = RoseLight)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(service.name, fontWeight = FontWeight.Bold)
            Text(service.category, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Text(service.description, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Text(
                if (service.perGuest) "${money(service.price)} por invitado" else money(service.price),
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold
            )
            Row {
                TextButton(onClick = onEdit) { Text("Editar") }
                TextButton(onClick = onDelete) { Text("Eliminar") }
            }
        }
    }
}

@Composable
private fun ServiceFormDialog(initial: ServiceEntity?, onDismiss: () -> Unit, onSave: (ServiceEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "") }
    var priceText by remember { mutableStateOf(initial?.price?.toString() ?: "") }
    var perGuest by remember { mutableStateOf(initial?.perGuest ?: false) }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuevo servicio" else "Editar servicio") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Categoría") }, singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") })
                OutlinedTextField(
                    priceText, { priceText = it.filter(Char::isDigit) }, label = { Text("Precio (COP)") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(perGuest, { perGuest = it })
                    Text("Se cobra por invitado")
                }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val price = priceText.toIntOrNull()
                if (name.isBlank() || category.isBlank() || price == null || price <= 0) {
                    error = "Nombre, categoría y un precio mayor a 0 son obligatorios."
                } else {
                    onSave(ServiceEntity(
                        id = initial?.id ?: 0L,
                        userId = initial?.userId ?: 0L,
                        name = name.trim(),
                        description = description.trim(),
                        price = price,
                        category = category.trim(),
                        perGuest = perGuest
                    ))
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
