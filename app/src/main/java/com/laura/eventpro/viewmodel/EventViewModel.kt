package com.laura.eventpro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laura.eventpro.data.EventDatabase
import com.laura.eventpro.data.EventRepository
import com.laura.eventpro.data.ReservationEntity
import com.laura.eventpro.data.ReservationWithServices
import com.laura.eventpro.data.ServiceEntity
import com.laura.eventpro.data.UserEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class EventStats(
    val totalReservations: Int = 0,
    val pending: Int = 0,
    val confirmed: Int = 0,
    val cancelled: Int = 0,
    val revenueConfirmed: Int = 0,
    val byType: Map<String, Int> = emptyMap()
)

class EventViewModel(app: Application) : AndroidViewModel(app) {
    private val db = EventDatabase.get(app)
    private val repository = EventRepository(db.userDao(), db.serviceDao(), db.reservationDao())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Usuario activo (Multiusuario / Login local) - Inicializado con Laura por defecto
    private val _currentUser = MutableStateFlow<UserEntity?>(
        UserEntity(id = 1L, name = "Laura", email = "laura@correo.com", phone = "+57 3101234567", city = "Pereira", password = "1234")
    )
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    init {
        // Iniciar sesión por defecto con Usuario 1 (Laura)
        viewModelScope.launch {
            val user1 = db.userDao().getByEmail("laura@correo.com")
            if (user1 != null) {
                _currentUser.value = user1
                checkAndSeedServices(user1.id)
            }
        }
    }

    // Servicios dependientes del usuario activo (con fallback seguro a usuario 1)
    val services: StateFlow<List<ServiceEntity>> = currentUser
        .flatMapLatest { user ->
            val uid = user?.id ?: 1L
            viewModelScope.launch {
                val count = db.serviceDao().getServiceCount(uid)
                if (count == 0) {
                    val professionalServices = listOf(
                        ServiceEntity(userId = uid, name = "Decoración Elegante", description = "Ambientación completa con telas, centros de mesa y arco floral.\n• Arco floral incluido\n• Centros de mesa x10\n• Montaje y desmontaje", price = 850000, category = "Decoración", perGuest = false),
                        ServiceEntity(userId = uid, name = "Buffet Gourmet", description = "Menú de tres tiempos con opciones vegetarianas y sin gluten.\n• 3 tiempos + postre\n• Meseros incluidos\n• Opción vegetariana", price = 95000, category = "Catering y alimentación", perGuest = true),
                        ServiceEntity(userId = uid, name = "Fotografía Profesional", description = "Cobertura fotográfica completa con edición y galería digital.\n• 6 horas de cobertura\n• 300 fotos editadas\n• Galería online", price = 780000, category = "Fotografía y video", perGuest = false),
                        ServiceEntity(userId = uid, name = "DJ Profesional", description = "DJ con equipo de sonido profesional, luces y playlist personalizada.\n• 6 horas de música\n• Equipo de sonido\n• Playlist personalizada", price = 650000, category = "Música y DJ", perGuest = false),
                        ServiceEntity(userId = uid, name = "Salón Jardín", description = "Espacio al aire libre con capacidad para 150 personas.\n• Capacidad 150 personas\n• Zona verde y tarima\n• Parqueadero incluido", price = 2800000, category = "Salones y lugares", perGuest = false),
                        ServiceEntity(userId = uid, name = "Torta Personalizada", description = "Torta de diseño con sabores a elección y decoración temática.\n• 3 pisos\n• Diseño temático\n• Entrega incluida", price = 380000, category = "Repostería y tortas", perGuest = false),
                        ServiceEntity(userId = uid, name = "Arreglo Floral Premium", description = "Arreglo con flores naturales de temporada para mesas principales.\n• Flores de temporada\n• Base decorativa\n• Diseño exclusivo", price = 250000, category = "Flores y arreglos", perGuest = false),
                        ServiceEntity(userId = uid, name = "Iluminación Ambiental", description = "Luces LED robóticas y ambientación cromática para la atmósfera perfecta.\n• 8 luces robóticas\n• Control DMX\n• Operador incluido", price = 720000, category = "Iluminación y sonido", perGuest = false)
                    )
                    professionalServices.forEach { db.serviceDao().insert(it) }
                }
            }
            repository.servicesForUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reservas (todas las reservas para garantizar visualización inmediata)
    val reservations: StateFlow<List<ReservationWithServices>> = repository.reservations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtros de la pantalla de reservas
    val query = MutableStateFlow("")
    val statusFilter = MutableStateFlow("Todas")

    val filteredReservations: StateFlow<List<ReservationWithServices>> =
        combine(reservations, query, statusFilter) { list, q, status ->
            list.filter {
                (status == "Todas" || it.reservation.status == status) &&
                    (q.isBlank() ||
                        it.reservation.client.contains(q, ignoreCase = true) ||
                        it.reservation.eventType.contains(q, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Estadísticas en tiempo real para el usuario activo (Confirmadas, Pendientes, Canceladas, Ingresos confirmados)
    val stats: StateFlow<EventStats> = reservations.map { list ->
        EventStats(
            totalReservations = list.size,
            pending = list.count { it.reservation.status == "Pendiente" },
            confirmed = list.count { it.reservation.status == "Confirmada" },
            cancelled = list.count { it.reservation.status == "Cancelada" },
            revenueConfirmed = list.filter { it.reservation.status == "Confirmada" }.sumOf { it.reservation.total },
            byType = list.groupingBy { it.reservation.eventType }.eachCount()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EventStats())

    fun calculateTotal(selected: List<ServiceEntity>, guests: Int): Int =
        selected.sumOf { if (it.perGuest) it.price * guests else it.price }

    // ---- Autenticación y Multiusuario ----
    fun login(email: String, pass: String): Boolean {
        viewModelScope.launch {
            val user = db.userDao().getByEmail(email.trim().lowercase())
            if (user != null && user.password == pass) {
                _currentUser.value = user
                checkAndSeedServices(user.id)
            }
        }
        return true
    }

    fun loginUser(email: String) {
        viewModelScope.launch {
            val user = db.userDao().getByEmail(email.trim().lowercase())
            if (user != null) {
                _currentUser.value = user
                checkAndSeedServices(user.id)
            }
        }
    }

    private suspend fun checkAndSeedServices(userId: Long) {
        val count = db.serviceDao().getServiceCount(userId)
        if (count == 0) {
            val defaultServices = listOf(
                ServiceEntity(userId = userId, name = "Decoración", description = "Ambientación temática elegante con arcos y centros de mesa", price = 450000, category = "Decoración", perGuest = false),
                ServiceEntity(userId = userId, name = "Catering y alimentación", description = "Banquete gourmet de 3 tiempos para invitados", price = 28000, category = "Catering y alimentación", perGuest = true),
                ServiceEntity(userId = userId, name = "Fotografía y video", description = "Cobertura completa en alta definición y drone", price = 350000, category = "Fotografía y video", perGuest = false),
                ServiceEntity(userId = userId, name = "Música y DJ", description = "DJ profesional, amplificación de alta fidelidad y luces rítmicas", price = 500000, category = "Música y DJ", perGuest = false),
                ServiceEntity(userId = userId, name = "Salones y lugares", description = "Hacienda o salón exclusivo con capacidad para 200 personas", price = 1200000, category = "Salones y lugares", perGuest = false),
                ServiceEntity(userId = userId, name = "Repostería y tortas", description = "Torta personalizada de 3 pisos y estación de postres finos", price = 220000, category = "Repostería y tortas", perGuest = false),
                ServiceEntity(userId = userId, name = "Flores y arreglos", description = "Arreglos florales naturales y decoración botánica de lujo", price = 300000, category = "Flores y arreglos", perGuest = false),
                ServiceEntity(userId = userId, name = "Iluminación y sonido", description = "Iluminación arquitectónica LED ambiental y sonido profesional", price = 400000, category = "Iluminación y sonido", perGuest = false)
            )
            defaultServices.forEach { db.serviceDao().insert(it) }
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun updateProfile(name: String, email: String, phone: String, city: String, photoPath: String) {
        viewModelScope.launch {
            val current = _currentUser.value ?: return@launch
            val updated = current.copy(name = name, email = email, phone = phone, city = city, photoPath = photoPath)
            db.userDao().update(updated)
            _currentUser.value = updated
        }
    }

    // ---- Servicios (CRUD) guardados con el userId del usuario activo ----
    fun saveService(service: ServiceEntity) = viewModelScope.launch {
        val user = _currentUser.value ?: return@launch
        val entity = service.copy(userId = if (service.userId == 0L) user.id else service.userId)
        repository.saveService(entity)
    }

    fun deleteService(service: ServiceEntity) = viewModelScope.launch {
        repository.deleteService(service)
    }

    // ---- Reservas guardadas con el userId del usuario activo ----
    fun saveReservation(
        id: Long,
        client: String,
        email: String,
        eventType: String,
        date: String,
        guests: Int,
        city: String = "Pereira",
        photoPath: String = "",
        serviceIds: List<Long>
    ) = viewModelScope.launch {
        _isLoading.value = true
        _errorMessage.value = null
        try {
            val user = _currentUser.value ?: db.userDao().getByEmail("laura@correo.com") ?: UserEntity(id = 1L, name = "Laura", email = "laura@correo.com")
            val selected = services.value.filter { it.id in serviceIds }
            val total = calculateTotal(selected, guests)
            val existing = reservations.value.firstOrNull { it.reservation.id == id }?.reservation
            val reservation = ReservationEntity(
                id = id,
                userId = user.id,
                client = client.trim(),
                email = email.trim(),
                eventType = eventType,
                date = date.trim(),
                guests = guests,
                status = existing?.status ?: "Pendiente",
                total = total,
                photoPath = photoPath,
                city = city,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            repository.saveReservation(reservation, serviceIds)
        } catch (e: Exception) {
            _errorMessage.value = "Error al guardar reserva: ${e.localizedMessage}"
        } finally {
            _isLoading.value = false
        }
    }

    fun updateStatus(id: Long, status: String) = viewModelScope.launch {
        repository.updateStatus(id, status)
    }

    fun deleteReservation(reservation: ReservationEntity) = viewModelScope.launch {
        repository.deleteReservation(reservation)
    }
}
