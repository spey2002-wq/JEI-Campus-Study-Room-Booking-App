package com.jei.campusbooking.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.jei.campusbooking.data.entity.StudyRoom
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyRoomDao {
    @Insert
    suspend fun insertAll(rooms: List<StudyRoom>)

    @Query("SELECT * FROM study_rooms ORDER BY building ASC, room_name ASC")
    fun observeAll(): Flow<List<StudyRoom>>

    @Query("SELECT * FROM study_rooms WHERE room_id = :roomId")
    fun observeById(roomId: Long): Flow<StudyRoom?>

    @Query("SELECT * FROM study_rooms WHERE room_id = :roomId")
    suspend fun getById(roomId: Long): StudyRoom?

    @Query("UPDATE study_rooms SET is_available = :available WHERE room_id = :roomId")
    suspend fun setAvailability(roomId: Long, available: Boolean)
}
