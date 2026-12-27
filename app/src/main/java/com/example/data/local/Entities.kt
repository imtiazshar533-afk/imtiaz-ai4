package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shop_entries")
data class ShopEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amountPkr: Double,
    val isIncome: Boolean,
    val category: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "autonomous_tasks")
data class AutonomousTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val goal: String,
    val currentStep: Int = 1,
    val totalSteps: Int = 5,
    val status: String = "Active",
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "assistant"
    val content: String,
    val featureId: String = "voice_hub",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "udhar_entries")
data class UdharEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val phone: String = "",
    val amountPkr: Double,
    val isSettled: Boolean = false,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "astra_memories")
data class AstraMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val tag: String = "General",
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_profile")
data class AppProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Imtiaz Shar",
    val email: String = "imtiazshar533@gmail.com",
    val isOwnerMode: Boolean = true,
    val voiceGender: String = "MALE", // "MALE" or "FEMALE"
    val creditsRemaining: Int = 50,
    val monthlyPlanActive: Boolean = false,
    val ownerPin: String = ""
)
