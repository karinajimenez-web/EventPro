package com.laura.eventpro.data.remote

import retrofit2.Response
import retrofit2.http.*

data class RemoteReservation(
    val id: String? = null,
    val userEmail: String,
    val client: String,
    val email: String,
    val eventType: String,
    val date: String,
    val guests: Int,
    val status: String,
    val total: Int,
    val photoPath: String? = null,
    val city: String? = null
)

interface EventApiService {
    @GET("reservations")
    suspend fun getReservations(): Response<List<RemoteReservation>>

    @POST("reservations")
    suspend fun createReservation(@Body reservation: RemoteReservation): Response<RemoteReservation>

    @PUT("reservations/{id}")
    suspend fun updateReservation(@Path("id") id: String, @Body reservation: RemoteReservation): Response<RemoteReservation>

    @DELETE("reservations/{id}")
    suspend fun deleteReservation(@Path("id") id: String): Response<Unit>
}
