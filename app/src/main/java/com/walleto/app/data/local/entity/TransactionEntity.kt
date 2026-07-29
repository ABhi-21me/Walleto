package com.walleto.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val merchantName: String,
    val category: String,
    val dateMillis: Long,
    val notes: String = "",
    val type: String, // "SPENT" or "ADDED"
    val captureMethod: String = "MANUAL", // "MANUAL" or "SCREENSHOT_OCR"
    val isAutoPredicted: Boolean = false,
    val ocrConfidence: Float? = null
)

