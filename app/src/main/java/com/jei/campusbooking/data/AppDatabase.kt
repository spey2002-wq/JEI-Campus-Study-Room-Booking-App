package com.jei.campusbooking.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jei.campusbooking.data.dao.ReservationDao
import com.jei.campusbooking.data.dao.StudyRoomDao
import com.jei.campusbooking.data.dao.UserDao
import com.jei.campusbooking.data.entity.Reservation
import com.jei.campusbooking.data.entity.StudyRoom
import com.jei.campusbooking.data.entity.User
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Database(
    entities = [User::class, StudyRoom::class, Reservation::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun studyRoomDao(): StudyRoomDao
    abstract fun reservationDao(): ReservationDao

    companion object {
        private const val NAME = "campus_booking_database"

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NAME
                ).addCallback(SeedCallback()).build().also { instance = it }
            }
        }
    }
}

private class SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        val today = LocalDate.now()
        val iso = DateTimeFormatter.ISO_LOCAL_DATE
        val created = "${today.format(iso)} 09:00:00"
        val studentHash = PasswordHasher.sha256("study123")
        val adminHash = PasswordHasher.sha256("admin123")

        db.execSQL(
            """
            INSERT INTO users (student_number, full_name, email, password_hash, department, role, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
            arrayOf("2025621055", "RAI SPANDAN", "spandan@jei.ac.kr", studentHash, "Computer Software", "STUDENT", created)
        )
        db.execSQL(
            """
            INSERT INTO users (student_number, full_name, email, password_hash, department, role, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
            arrayOf("20231001", "Kim Minjun", "minjun@jei.ac.kr", studentHash, "Computer Software", "STUDENT", created)
        )
        db.execSQL(
            """
            INSERT INTO users (student_number, full_name, email, password_hash, department, role, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
            arrayOf("20200077", "Park Hana", "hana@jei.ac.kr", adminHash, "Library", "ADMIN", created)
        )

        val rooms = listOf(
            arrayOf("Study Room A-101", "Main Library", 1, 4, "Whiteboard,Wi-Fi", 1),
            arrayOf("Study Room A-202", "Main Library", 2, 8, "Projector,Whiteboard,Wi-Fi", 1),
            arrayOf("Study Room A-305", "Main Library", 3, 6, "Whiteboard,Wi-Fi,Power outlets", 1),
            arrayOf("Quiet Room C-001", "Student Center", 0, 2, "Desk lamp,Wi-Fi", 0),
            arrayOf("Group Room B-201", "Engineering Hall", 2, 10, "Projector,TV,Whiteboard,Wi-Fi", 1),
            arrayOf("Seminar Room D-105", "Business Building", 1, 12, "Projector,Microphone,Wi-Fi", 1),
            arrayOf("Study Pod E-014", "Dormitory Hall", 1, 2, "Wi-Fi,Power outlets", 1),
            arrayOf("Media Room F-210", "IT Building", 2, 8, "Projector,PC,Wi-Fi", 1)
        )
        rooms.forEach { room ->
            db.execSQL(
                """
                INSERT INTO study_rooms (room_name, building, floor, capacity, equipment, is_available)
                VALUES (?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                room
            )
        }

        fun booking(userId: Int, roomId: Int, date: LocalDate, start: String, end: String, purpose: String, status: String) {
            db.execSQL(
                """
                INSERT INTO reservations
                (user_id, room_id, reservation_date, start_time, end_time, purpose, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf(userId, roomId, date.format(iso), start, end, purpose, status, created)
            )
        }

        booking(2, 2, today, "10:00", "12:00", "Midterm Prep", "CONFIRMED")
        booking(2, 1, today, "09:00", "11:00", "Self Study", "CONFIRMED")
        booking(1, 5, today.plusDays(1), "14:00", "16:00", "Group Study", "CONFIRMED")
        booking(1, 1, today.minusDays(6), "09:00", "11:00", "Self Study", "COMPLETED")
        booking(1, 3, today.minusDays(2), "13:00", "15:00", "Presentation", "CANCELLED")
    }
}
