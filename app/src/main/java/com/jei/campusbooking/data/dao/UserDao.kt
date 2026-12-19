package com.jei.campusbooking.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.jei.campusbooking.data.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE user_id = :userId LIMIT 1")
    fun observeUser(userId: Long): Flow<User?>
}
