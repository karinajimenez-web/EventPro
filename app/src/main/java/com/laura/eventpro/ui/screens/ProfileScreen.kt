package com.laura.eventpro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.laura.eventpro.ui.components.StatusChip
import com.laura.eventpro.ui.components.money
import com.laura.eventpro.ui.theme.RoseLight
import com.laura.eventpro.viewmodel.EventViewModel

/** Módulo 7: Perfil de Usuario, Inicio de sesión con 2 usuarios de prueba (Laura y Carlos) y Cerrar sesión. */
@Composable
fun ProfileScreen(vm: EventViewModel) {
    val currentUser by vm.currentUser.collectAsState()
    val reservations by vm.reservations.collectAsState()

    var name by remember(currentUser) { mutableStateOf(currentUser?.name ?: "") }
    var email by remember(currentUser) { mutableStateOf(currentUser?.email ?: "") }
    var phone by remember(currentUser) { mutableStateOf(currentUser?.phone ?: "") }
    var city by remember(currentUser) { mutableStateOf(currentUser?.city ?: "Pereira") }
    var editMode by remember { mutableStateOf(false) }

    if (currentUser == null) {
        // Pantalla de Inicio de Sesión / Multiusuario
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Iniciar Sesión en EventPro", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text("Selecciona un usuario de prueba para continuar", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoseLight)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👤 Usuario 1: Laura", fontWeight = FontWeight.Bold)
                    Text("laura@correo.com (Clave: 1234)", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { vm.loginUser("laura@correo.com") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Iniciar sesión como Laura")
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))

                    Text("👤 Usuario 2: Carlos", fontWeight = FontWeight.Bold)
                    Text("carlos@correo.com (Clave: 1234)", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { vm.loginUser("carlos@correo.com") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Iniciar sesión como Carlos")
                    }
                }
            }
        }
    } else {
        // Perfil del Cliente Activo
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Perfil de Usuario", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { vm.logout() }) {
                    Text("Cerrar sesión")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoseLight)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser!!.name.take(2).uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (editMode) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true)
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo electrónico") }, singleLine = true)
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") }, singleLine = true)
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Ciudad") }, singleLine = true)
                        Button(onClick = {
                            vm.updateProfile(name, email, phone, city, currentUser!!.photoPath)
                            editMode = false
                        }) { Text("Guardar cambios en Room") }
                    } else {
                        Text(currentUser!!.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(currentUser!!.email, style = MaterialTheme.typography.bodyMedium)
                        Text("📞 ${currentUser!!.phone} · 📍 ${currentUser!!.city}", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { editMode = true }) { Text("Editar datos personales") }
                    }
                }
            }

            // Historial de reservas exclusivo del usuario activo
            Text("Mis reservas (${reservations.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (reservations.isEmpty()) {
                Text("No tienes reservas registradas con este usuario.", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(reservations, key = { it.reservation.id }) { item ->
                        val r = item.reservation
                        Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(r.client, fontWeight = FontWeight.Bold)
                                    Text("${r.eventType} · ${r.date} · ${r.guests} invitados", style = MaterialTheme.typography.bodySmall)
                                    Text("Total: ${money(r.total)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                }
                                StatusChip(r.status)
                            }
                        }
                    }
                }
            }
        }
    }
}
