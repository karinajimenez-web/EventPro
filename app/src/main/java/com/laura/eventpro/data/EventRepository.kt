package com.laura.eventpro.data

import com.laura.eventpro.data.remote.EventApiService
import com.laura.eventpro.data.remote.RemoteReservation
import com.laura.eventpro.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow

class EventRepository(
    private val userDao: UserDao,
    private val serviceDao: ServiceDao,
    private val reservationDao: ReservationDao,
    private val apiService: EventApiService = RetrofitClient.apiService
) {
    fun servicesForUser(userId: Long): Flow<List<ServiceEntity>> = serviceDao.observeByUser(userId)
    val reservations: Flow<List<ReservationWithServices>> = reservationDao.observeAll()

    suspend fun saveService(service: ServiceEntity) = serviceDao.insert(service).let {
        if (it == 0L) serviceDao.update(service)
    }
    suspend fun deleteService(service: ServiceEntity) = serviceDao.delete(service)

    suspend fun saveReservation(reservation: ReservationEntity, serviceIds: List<Long>) {
        reservationDao.saveWithServices(reservation, serviceIds)
        try {
            val remote = RemoteReservation(
                userEmail = reservation.email,
                client = reservation.client,
                email = reservation.email,
                eventType = reservation.eventType,
                date = reservation.date,
                guests = reservation.guests,
                status = reservation.status,
                total = reservation.total,
                photoPath = reservation.photoPath,
                city = reservation.city
            )
            apiService.createReservation(remote)
        } catch (_: Exception) {}
    }

    suspend fun updateStatus(id: Long, status: String) = reservationDao.updateStatus(id, status)
    suspend fun deleteReservation(reservation: ReservationEntity) = reservationDao.delete(reservation)

    suspend fun fetchRemoteReservations(): Result<List<RemoteReservation>> {
        return try {
            val response = apiService.getReservations()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error remoto: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
