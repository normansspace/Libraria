package com.libraria.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val name: String,
    val passwordHash: String,
    val profilePhotoPath: String? = null,
    val joinedAt: Long = System.currentTimeMillis()
)
