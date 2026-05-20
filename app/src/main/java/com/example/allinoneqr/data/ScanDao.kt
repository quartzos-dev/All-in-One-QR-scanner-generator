package com.example.allinoneqr.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ScanRecord)

    @Query("SELECT * FROM scan_records ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ScanRecord>>
}
