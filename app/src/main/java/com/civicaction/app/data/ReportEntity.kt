package com.civicaction.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey
    val id: String,
    val imagePath: String,
    val latitude: Double,
    val longitude: Double,
    val category: String,
    val timestamp: Long,
    val isSynced: Boolean = false
)
