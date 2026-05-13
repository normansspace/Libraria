package com.libraria.app.data.db

import androidx.room.*

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT COUNT(*) FROM users WHERE email = :email")
    suspend fun emailExists(email: String): Int

    @Query("UPDATE users SET profilePhotoPath = :path WHERE email = :email")
    suspend fun updateProfilePhoto(email: String, path: String)

    @Query("SELECT profilePhotoPath FROM users WHERE email = :email")
    suspend fun getProfilePhotoPath(email: String): String?
}
