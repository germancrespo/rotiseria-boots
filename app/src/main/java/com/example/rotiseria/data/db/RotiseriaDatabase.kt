package com.example.rotiseria.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.rotiseria.data.dao.BusinessSettingsDao
import com.example.rotiseria.data.dao.ChatMessageDao
import com.example.rotiseria.data.dao.MenuItemDao
import com.example.rotiseria.data.dao.OrderDao
import com.example.rotiseria.data.model.BusinessSettingsEntity
import com.example.rotiseria.data.model.ChatMessageEntity
import com.example.rotiseria.data.model.MenuItemEntity
import com.example.rotiseria.data.model.OrderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MenuItemEntity::class,
        OrderEntity::class,
        ChatMessageEntity::class,
        BusinessSettingsEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class RotiseriaDatabase : RoomDatabase() {
    abstract fun menuItemDao(): MenuItemDao
    abstract fun orderDao(): OrderDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun businessSettingsDao(): BusinessSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: RotiseriaDatabase? = null

        fun getDatabase(context: Context): RotiseriaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RotiseriaDatabase::class.java,
                    "rotiseria_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        if (database.menuItemDao().count() == 0 || database.businessSettingsDao().getSettingsSync() == null) {
                            populateDatabase(database)
                        }
                    }
                }
            }
        }

        private suspend fun populateDatabase(database: RotiseriaDatabase) {
            val menuDao = database.menuItemDao()
            val settingsDao = database.businessSettingsDao()
            val chatDao = database.chatMessageDao()
            val orderDao = database.orderDao()

            if (menuDao.count() == 0) {
                val initialMenu = listOf(
                    MenuItemEntity(
                        name = "Pollo al Spiedo entero c/ Papas Fritas",
                        description = "Pollo jugoso al spiedo marinado en hierbas aromáticas con papas fritas rústicas crocantes.",
                        price = 14500.0,
                        category = "Pollos y Parrilla",
                        isAvailable = true,
                        isSpecial = true,
                        estimatedMinutes = 25
                    ),
                    MenuItemEntity(
                        name = "1/2 Pollo al Spiedo c/ Ensalada Mixta",
                        description = "Medio pollo al spiedo recién dorado con ensalada de lechuga, tomate y cebolla.",
                        price = 8200.0,
                        category = "Pollos y Parrilla",
                        isAvailable = true,
                        estimatedMinutes = 20
                    ),
                    MenuItemEntity(
                        name = "Empanada Carne Cortada a Cuchillo",
                        description = "Empanada criolla horneada rellena de carne suave cortada a cuchillo, aceituna y huevo.",
                        price = 1200.0,
                        category = "Empanadas y Pizzas",
                        isAvailable = true,
                        estimatedMinutes = 15
                    ),
                    MenuItemEntity(
                        name = "Empanada de Pollo Jugoso",
                        description = "Empanada casera rellena de pechuga desmenuzada y pimientos sofritos.",
                        price = 1100.0,
                        category = "Empanadas y Pizzas",
                        isAvailable = true,
                        estimatedMinutes = 15
                    ),
                    MenuItemEntity(
                        name = "Empanada Jamón y Queso",
                        description = "Rellena de generoso queso mozzarella derretido y jamón cocido seleccionado.",
                        price = 1100.0,
                        category = "Empanadas y Pizzas",
                        isAvailable = true,
                        estimatedMinutes = 15
                    ),
                    MenuItemEntity(
                        name = "Milanesa Napolitana c/ Papas Fritas",
                        description = "Milanesa de tierno bife con salsa de tomate casera, jamón, mozzarella y orégano. ¡El especial del día!",
                        price = 9800.0,
                        category = "Platos Principales",
                        isAvailable = true,
                        isSpecial = true,
                        estimatedMinutes = 20
                    ),
                    MenuItemEntity(
                        name = "Matambre a la Pizza c/ Puré de Papas",
                        description = "Tiernísimo matambre de ternera a la parrilla cubierto con queso y salsa de la casa.",
                        price = 10500.0,
                        category = "Platos Principales",
                        isAvailable = true,
                        estimatedMinutes = 25
                    ),
                    MenuItemEntity(
                        name = "Porción Papas Fritas Provenzal",
                        description = "Papas fritas crocantes bañadas en ajo fresco y perejil picado.",
                        price = 3500.0,
                        category = "Guarniciones",
                        isAvailable = true,
                        estimatedMinutes = 15
                    ),
                    MenuItemEntity(
                        name = "Ensalada Rusa Especial",
                        description = "Papas, zanahoria, arvejas y mayonesa suave de la casa.",
                        price = 3200.0,
                        category = "Guarniciones",
                        isAvailable = true,
                        estimatedMinutes = 10
                    ),
                    MenuItemEntity(
                        name = "Super Combo Familiar Rotisería",
                        description = "1 Pollo al Spiedo entero + Porción Grande de Papas + 6 Empanadas a elección.",
                        price = 2100.0,
                        category = "Promos",
                        isAvailable = true,
                        isSpecial = true,
                        estimatedMinutes = 30
                    ),
                    MenuItemEntity(
                        name = "Gaseosa Coca-Cola 1.5L",
                        description = "Bebida refrescante familiar bien fría.",
                        price = 2800.0,
                        category = "Bebidas",
                        isAvailable = true,
                        estimatedMinutes = 5
                    )
                )
                menuDao.insertAll(initialMenu)
            }

            if (settingsDao.getSettingsSync() == null) {
                settingsDao.saveSettings(
                    BusinessSettingsEntity(
                        id = 1,
                        businessName = "El Faro",
                        subtitle = "Tu mejor elección",
                        logoUrl = "",
                        phoneWhatsApp = "5491122334455",
                        address = "Av. Corrientes 1234, CABA",
                        openingHours = "11:30 a 15:00 hs | 19:30 a 23:30 hs",
                        deliveryCost = 1500.0,
                        isOpen = true
                    )
                )
            }

            // Welcome initial message from Gemini AI Bot
            chatDao.insertMessage(
                ChatMessageEntity(
                    sender = "BOT",
                    text = "¡Hola! 👋 Bienvenido a **El Faro** 🍗 (Tu mejor elección). Soy tu asistente virtual de pedidos.\n\n¿En qué te puedo ayudar hoy? Podés pedirme ver el **menú del día**, hacer tu pedido o consultar las promociones especiales."
                )
            )

            // Seed 2 sample completed orders for instant analytics preview
            val now = System.currentTimeMillis()
            orderDao.insertOrder(
                OrderEntity(
                    customerName = "Santiago Gómez",
                    customerPhone = "11-4567-8901",
                    deliveryAddress = "Calle Florida 450 3B",
                    notes = "Timbre no funciona, llamar al llegar",
                    paymentMethod = "Mercado Pago",
                    totalAmount = 14500.0,
                    status = "READY",
                    createdAt = now - (30 * 60 * 1000), // 30 mins ago
                    itemsSummary = "1x Pollo al Spiedo entero c/ Papas Fritas ($14.500)"
                )
            )
            orderDao.insertOrder(
                OrderEntity(
                    customerName = "Valeria Rossi",
                    customerPhone = "11-9876-5432",
                    deliveryAddress = "Av. Santa Fe 2100 1A",
                    notes = "Poco picante por favor",
                    paymentMethod = "Efectivo",
                    totalAmount = 11000.0,
                    status = "DELIVERED",
                    createdAt = now - (120 * 60 * 1000), // 2 hours ago
                    itemsSummary = "6x Empanada Carne Cortada a Cuchillo ($7.200), 1x Gaseosa Coca-Cola 1.5L ($2.800), Ensalada Rusa ($3.200)"
                )
            )
        }
    }
}
