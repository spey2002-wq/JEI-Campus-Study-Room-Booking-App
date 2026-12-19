package com.jei.campusbooking

import android.app.Application
import com.jei.campusbooking.data.AppDatabase
import com.jei.campusbooking.data.repository.BookingRepository
import com.jei.campusbooking.data.repository.RoomRepository

class JEIApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }

    val roomRepository: RoomRepository by lazy {
        RoomRepository(database.studyRoomDao())
    }

    val bookingRepository: BookingRepository by lazy {
        BookingRepository(database.reservationDao(), database.studyRoomDao(), database.userDao())
    }
}
