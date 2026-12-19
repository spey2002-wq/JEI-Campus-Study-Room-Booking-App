package com.jei.campusbooking.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.data.entity.ReservationDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface ReservationDao {
    @Insert
    suspend fun insert(reservation: Reservation): Long

    @Query(
        """
        SELECT COUNT(*) FROM reservations
        WHERE room_id = :roomId
          AND reservation_date = :date
          AND status = 'CONFIRMED'
          AND start_time < :endTime
          AND end_time > :startTime
        """
    )
    suspend fun countConflicts(roomId: Long, date: String, startTime: String, endTime: String): Int

    @Query(
        """
        SELECT * FROM reservations
        WHERE room_id = :roomId
          AND reservation_date = :date
          AND status = 'CONFIRMED'
        ORDER BY start_time ASC
        """
    )
    fun observeSlots(roomId: Long, date: String): Flow<List<Reservation>>

    @Query(
        """
        SELECT r.*, s.room_name AS room_name, s.building AS building
        FROM reservations r
        INNER JOIN study_rooms s ON r.room_id = s.room_id
        WHERE r.user_id = :userId
        ORDER BY r.reservation_date DESC, r.start_time DESC
        """
    )
    fun observeForUser(userId: Long): Flow<List<ReservationDetail>>

    @Query("UPDATE reservations SET status = :status WHERE reservation_id = :reservationId")
    suspend fun updateStatus(reservationId: Long, status: String)
}
