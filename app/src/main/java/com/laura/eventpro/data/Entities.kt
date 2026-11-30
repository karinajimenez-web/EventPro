package com.laura.eventpro.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String = "",
    val photoPath: String = "",
    val city: String = "Pereira",
    val password: String = "1234"
)

@Entity(tableName = "services", indices = [Index("userId")])
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long, // Usuario al que pertenece el servicio
    val name: String,
    val description: String,
    val price: Int,
    val category: String,
    val perGuest: Boolean = false
)

@Entity(tableName = "reservations", indices = [Index("userId")])
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long, // Usuario al que pertenece la reserva
    val client: String,
    val email: String = "",
    val eventType: String,
    val date: String,
    val guests: Int,
    val status: String = "Pendiente", // Pendiente | Confirmada | Cancelada
    val total: Int,
    val photoPath: String = "",
    val city: String = "Pereira",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reservation_services",
    primaryKeys = ["reservationId", "serviceId"],
    foreignKeys = [
        ForeignKey(ReservationEntity::class, parentColumns = ["id"], childColumns = ["reservationId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ServiceEntity::class, parentColumns = ["id"], childColumns = ["serviceId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("serviceId")]
)
data class ReservationServiceCrossRef(val reservationId: Long, val serviceId: Long)

data class ReservationWithServices(
    @Embedded val reservation: ReservationEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(ReservationServiceCrossRef::class, parentColumn = "reservationId", entityColumn = "serviceId")
    )
    val services: List<ServiceEntity>
)
