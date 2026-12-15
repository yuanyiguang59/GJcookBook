package com.example.gjcookbook.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM custom_tags ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<TagEntity>>

    @Query("SELECT name FROM custom_tags ORDER BY createdAt ASC")
    suspend fun getAllNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tag: TagEntity)

    @Query("DELETE FROM custom_tags WHERE name = :name")
    suspend fun delete(name: String)

    @Query("SELECT COUNT(*) FROM custom_tags WHERE name = :name")
    suspend fun countByName(name: String): Int
}
