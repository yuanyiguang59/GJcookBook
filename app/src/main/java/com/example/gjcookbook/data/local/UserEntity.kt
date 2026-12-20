package com.example.gjcookbook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val passwordSalt: String,
    val passwordHash: String,
    val createdAt: Long,
)
