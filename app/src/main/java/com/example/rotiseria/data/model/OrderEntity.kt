package com.example.rotiseria.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val notes: String = "",
    val paymentMethod: String = "Efectivo", // "Efectivo", "Mercado Pago", "Transferencia", "Tarjeta"
    val totalAmount: Double,
    val status: String = "PENDING", // PENDING, PREPARING, READY, DELIVERED, CANCELLED
    val createdAt: Long = System.currentTimeMillis(),
    val itemsSummary: String // JSON or bullet points string of items
)
