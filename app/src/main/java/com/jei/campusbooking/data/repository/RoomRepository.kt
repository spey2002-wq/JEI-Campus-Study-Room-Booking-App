package com.jei.campusbooking.data.repository

import com.jei.campusbooking.data.dao.StudyRoomDao
import com.jei.campusbooking.data.entity.StudyRoom
import kotlinx.coroutines.flow.Flow

class RoomRepository(private val studyRoomDao: StudyRoomDao) {
    fun observeAll(): Flow<List<StudyRoom>> = studyRoomDao.observeAll()

    fun observeRoom(roomId: Long): Flow<StudyRoom?> = studyRoomDao.observeById(roomId)

    suspend fun setAvailability(roomId: Long, available: Boolean) {
        studyRoomDao.setAvailability(roomId, available)
    }
}
