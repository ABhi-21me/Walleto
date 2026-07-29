package com.walleto.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val name: String,
    val email: String = "",
    val monthlyBudget: Double,
    val occupation: String, // "Student", "Working Professional", "Freelancer", "Other"
    val WalletoScore: Int = 0
)

