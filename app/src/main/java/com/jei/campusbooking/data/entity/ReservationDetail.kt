package com.jei.campusbooking.data.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class ReservationDetail(
    @Embedded val reservation: Reservation,
    @ColumnInfo(name = "room_name") val roomName: String,
    @ColumnInfo(name = "building") val building: String
)
