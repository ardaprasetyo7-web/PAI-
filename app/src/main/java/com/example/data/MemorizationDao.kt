package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemorizationDao {
    @Query("SELECT * FROM ayah_memorization")
    fun observeAll(): Flow<List<MemorizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MemorizationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MemorizationEntity>)

    @Query("DELETE FROM ayah_memorization WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteOne(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM ayah_memorization WHERE surahNumber = :surahNumber")
    suspend fun clearSurah(surahNumber: Int)
}
