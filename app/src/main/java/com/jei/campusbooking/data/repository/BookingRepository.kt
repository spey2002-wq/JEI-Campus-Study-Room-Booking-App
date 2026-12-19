package com.jei.campusbooking.data.repository

import com.jei.campusbooking.data.dao.ReservationDao
import com.jei.campusbooking.data.dao.StudyRoomDao
import com.jei.campusbooking.data.dao.UserDao
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.data.entity.ReservationDetail
import com.jei.campusbooking.data.entity.User
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BookingRepository(
    private val reservationDao: ReservationDao,
    private val studyRoomDao: StudyRoomDao,
    private val userDao: UserDao
) {
    suspend fun login(email: String, passwordHash: String): User? {
        val user = userDao.findByEmail(email.trim()) ?: return null
        return if (user.passwordHash == passwordHash) user else null
    }

    fun observeUser(userId: Long): Flow<User?> = userDao.observeUser(userId)

    fun observeSlots(roomId: Long, date: String): Flow<List<Reservation>> {
        return reservationDao.observeSlots(roomId, date)
    }

    fun observeMyBookings(userId: Long): Flow<List<ReservationDetail>> {
        return reservationDao.observeForUser(userId)
    }

    suspend fun createBooking(
        userId: Long,
        roomId: Long,
        date: String,
        start: String,
        end: String,
        purpose: String
    ): CreateBookingResult {
        val room = studyRoomDao.getById(roomId) ?: return CreateBookingResult.RoomMissing
        if (!room.isAvailable) return CreateBookingResult.RoomClosed
        val conflicts = reservationDao.countConflicts(roomId, date, start, end)
        if (conflicts > 0) return CreateBookingResult.Conflict
        val createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        val id = reservationDao.insert(
            Reservation(
                userId = userId,
                roomId = roomId,
                reservationDate = date,
                startTime = start,
                endTime = end,
                purpose = purpose,
                status = Reservation.CONFIRMED,
                createdAt = createdAt
            )
        )
        return CreateBookingResult.Success(id)
    }

    suspend fun updateStatus(reservationId: Long, status: String) {
        reservationDao.updateStatus(reservationId, status)
    }
}

sealed class CreateBookingResult {
    data class Success(val reservationId: Long) : CreateBookingResult()
    data object Conflict : CreateBookingResult()
    data object RoomClosed : CreateBookingResult()
    data object RoomMissing : CreateBookingResult()
}
