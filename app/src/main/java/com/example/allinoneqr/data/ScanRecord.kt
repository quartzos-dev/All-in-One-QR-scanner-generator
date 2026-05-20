package com.example.allinoneqr.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val format: String,
    val isGenerated: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
