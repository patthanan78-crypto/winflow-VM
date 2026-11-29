package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VmDao {
    @Query("SELECT * FROM vm_profiles ORDER BY id ASC")
    fun observeAll(): Flow<List<VmProfileEntity>>

    @Query("SELECT * FROM vm_profiles")
    suspend fun getAllOnce(): List<VmProfileEntity>

    @Query("SELECT COUNT(*) FROM vm_profiles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VmProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<VmProfileEntity>)

    @Update
    suspend fun update(entity: VmProfileEntity)

    @Query("DELETE FROM vm_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)
}
