package com.jei.campusbooking.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_rooms",
    indices = [Index(value = ["room_name"], unique = true)]
)
data class StudyRoom(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "room_id")
    val roomId: Long = 0,
    @ColumnInfo(name = "room_name")
    val roomName: String,
    val building: String,
    val floor: Int,
    val capacity: Int,
    val equipment: String,
    @ColumnInfo(name = "is_available")
    val isAvailable: Boolean = true
) {
    fun floorLabel(): String = "${floor}F"

    fun equipmentLabel(): String = equipment.replace(",", ", ")
}
