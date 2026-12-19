package com.jei.campusbooking.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["student_number"], unique = true),
        Index(value = ["email"], unique = true)
    ]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id")
    val userId: Long = 0,
    @ColumnInfo(name = "student_number")
    val studentNumber: String,
    @ColumnInfo(name = "full_name")
    val fullName: String,
    val email: String,
    @ColumnInfo(name = "password_hash")
    val passwordHash: String,
    val department: String,
    val role: String,
    @ColumnInfo(name = "created_at")
    val createdAt: String
) {
    fun isAdmin(): Boolean = role == ROLE_ADMIN

    companion object {
        const val ROLE_STUDENT = "STUDENT"
        const val ROLE_ADMIN = "ADMIN"
    }
}
