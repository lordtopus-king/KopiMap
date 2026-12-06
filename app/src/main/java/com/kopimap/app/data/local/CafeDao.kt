package com.kopimap.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CafeDao {
    @Query("SELECT * FROM cafes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<CafeEntity>>

    @Query("SELECT * FROM cafes WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<CafeEntity?>

    @Query("SELECT * FROM cafes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CafeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cafe: CafeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(cafes: List<CafeEntity>)

    @Query("DELETE FROM cafes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM cafes")
    suspend fun count(): Int
}
