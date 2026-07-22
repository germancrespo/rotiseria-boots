package com.example.rotiseria.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val price: Double,
    val category: String, // "Pollos y Parrilla", "Empanadas y Pizzas", "Platos Principales", "Guarniciones", "Bebidas", "Promos"
    val isAvailable: Boolean = true,
    val isSpecial: Boolean = false, // Menú del día
    val estimatedMinutes: Int = 20
)
