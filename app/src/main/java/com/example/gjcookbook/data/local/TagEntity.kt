package com.example.gjcookbook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_tags")
data class TagEntity(
    @PrimaryKey val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)
