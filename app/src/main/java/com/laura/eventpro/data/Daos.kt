package com.laura.eventpro.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services WHERE userId = :userId ORDER BY name")
    fun observeByUser(userId: Long): Flow<List<ServiceEntity>>

    @Query("SELECT COUNT(*) FROM services WHERE userId = :userId")
    suspend fun getServiceCount(userId: Long): Int

    @Insert
    suspend fun insert(service: ServiceEntity): Long

    @Update
    suspend fun update(service: ServiceEntity)

    @Delete
    suspend fun delete(service: ServiceEntity)
}

@Dao
abstract class ReservationDao {
    @Transaction
    @Query("SELECT * FROM reservations ORDER BY createdAt DESC")
    abstract fun observeAll(): Flow<List<ReservationWithServices>>

    @Transaction
    @Query("SELECT * FROM reservations WHERE userId = :userId ORDER BY createdAt DESC")
    abstract fun observeByUser(userId: Long): Flow<List<ReservationWithServices>>

    @Insert
    abstract suspend fun insert(reservation: ReservationEntity): Long

    @Update
    abstract suspend fun update(reservation: ReservationEntity)

    @Delete
    abstract suspend fun delete(reservation: ReservationEntity)

    @Insert
    abstract suspend fun insertRefs(refs: List<ReservationServiceCrossRef>)

    @Query("DELETE FROM reservation_services WHERE reservationId = :id")
    abstract suspend fun deleteRefs(id: Long)

    @Query("UPDATE reservations SET status = :status WHERE id = :id")
    abstract suspend fun updateStatus(id: Long, status: String)

    @Transaction
    open suspend fun saveWithServices(reservation: ReservationEntity, serviceIds: List<Long>) {
        val id = if (reservation.id == 0L) {
            insert(reservation)
        } else {
            update(reservation)
            deleteRefs(reservation.id)
            reservation.id
        }
        insertRefs(serviceIds.map { ReservationServiceCrossRef(id, it) })
    }
}
