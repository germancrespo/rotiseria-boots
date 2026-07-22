package com.example.rotiseria.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "USER", "BOT", "SYSTEM"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isOrderDraft: Boolean = false,
    val draftItemsJson: String? = null,
    val draftTotal: Double = 0.0
)
