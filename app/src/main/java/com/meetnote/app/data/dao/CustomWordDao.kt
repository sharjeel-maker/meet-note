package com.meetnote.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.meetnote.app.data.entity.CustomWordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomWordDao {
    @Query("SELECT * FROM custom_vocabulary ORDER BY word ASC")
    fun getAllCustomWords(): Flow<List<CustomWordEntity>>

    @Query("SELECT word FROM custom_vocabulary")
    suspend fun getCustomWordList(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWord(customWord: CustomWordEntity)

    @Delete
    suspend fun deleteCustomWord(customWord: CustomWordEntity)
}
