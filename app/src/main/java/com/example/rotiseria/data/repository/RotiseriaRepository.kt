package com.example.rotiseria.data.repository

import com.example.BuildConfig
import com.example.rotiseria.data.api.GeminiClient
import com.example.rotiseria.data.api.GeminiContent
import com.example.rotiseria.data.api.GeminiGenerationConfig
import com.example.rotiseria.data.api.GeminiPart
import com.example.rotiseria.data.api.GeminiRequest
import com.example.rotiseria.data.dao.BusinessSettingsDao
import com.example.rotiseria.data.dao.ChatMessageDao
import com.example.rotiseria.data.dao.MenuItemDao
import com.example.rotiseria.data.dao.OrderDao
import com.example.rotiseria.data.model.BusinessSettingsEntity
import com.example.rotiseria.data.model.ChatMessageEntity
import com.example.rotiseria.data.model.MenuItemEntity
import com.example.rotiseria.data.model.OrderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONObject
import java.util.Locale

class RotiseriaRepository(
    private val menuItemDao: MenuItemDao,
    private val orderDao: OrderDao,
    private val chatMessageDao: ChatMessageDao,
    private val businessSettingsDao: BusinessSettingsDao
) {
    // Menu Items
    val allMenuItems: Flow<List<MenuItemEntity>> = menuItemDao.getAllMenuItems()
    val availableMenuItems: Flow<List<MenuItemEntity>> = menuItemDao.getAvailableMenuItems()

    suspend fun insertMenuItem(item: MenuItemEntity) = menuItemDao.insertItem(item)
    suspend fun updateMenuItem(item: MenuItemEntity) = menuItemDao.updateItem(item)
    suspend fun deleteMenuItem(id: Int) = menuItemDao.deleteItemById(id)

    // Orders
    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val totalRevenue: Flow<Double?> = orderDao.getTotalRevenue()
    val totalOrdersCount: Flow<Int> = orderDao.getTotalOrdersCount()

    fun getOrdersByStatus(status: String): Flow<List<OrderEntity>> =
        orderDao.getOrdersByStatus(status)

    suspend fun createOrder(order: OrderEntity): Long = orderDao.insertOrder(order)
    suspend fun updateOrderStatus(orderId: Long, status: String) =
        orderDao.updateOrderStatus(orderId, status)
    suspend fun deleteOrder(orderId: Long) = orderDao.deleteOrder(orderId)

    // Business Settings
    val settings: Flow<BusinessSettingsEntity?> = businessSettingsDao.getSettings()
    suspend fun saveSettings(settings: BusinessSettingsEntity) = businessSettingsDao.saveSettings(settings)

    suspend fun activateLicense(key: String): Boolean {
        val currentSettings = settings.firstOrNull() ?: BusinessSettingsEntity()
        val cleanKey = key.trim().uppercase()
        if (cleanKey.isBlank()) return false
        val updated = currentSettings.copy(
            isLicensed = true,
            licenseKey = cleanKey
        )
        saveSettings(updated)
        return true
    }

    // Chat Messages
    val chatMessages: Flow<List<ChatMessageEntity>> = chatMessageDao.getAllMessages()

    suspend fun clearChat() {
        chatMessageDao.clearHistory()
        val currentSettings = settings.firstOrNull() ?: BusinessSettingsEntity()
        chatMessageDao.insertMessage(
            ChatMessageEntity(
                sender = "BOT",
                text = "¡Hola! 👋 Bienvenido/a a **${currentSettings.businessName}** 🍗. Soy tu asistente virtual de pedidos.\n\n¿En qué te puedo ayudar hoy? Podés pedirme ver el **menú del día**, consultar los **métodos de pago** o hacer tu pedido para delivery o retiro."
            )
        )
    }

    suspend fun sendMessage(userText: String): ChatMessageEntity {
        // 1. Save user message to database
        chatMessageDao.insertMessage(
            ChatMessageEntity(
                sender = "USER",
                text = userText
            )
        )

        // 2. Retrieve current menu items & settings to build AI context
        val currentMenu = availableMenuItems.firstOrNull() ?: emptyList()
        val currentSettings = settings.firstOrNull() ?: BusinessSettingsEntity()
        val recentChat = chatMessages.firstOrNull()?.takeLast(10) ?: emptyList()

        // 3. Query Gemini AI or fallback
        val aiResponseText = tryCallGeminiAI(userText, currentMenu, currentSettings, recentChat)

        // 4. Parse if there is an order draft inside response
        val (cleanText, isDraft, draftJson, draftTotal) = parseOrderDraft(aiResponseText)

        // 5. Save Bot message
        val botMessage = ChatMessageEntity(
            sender = "BOT",
            text = cleanText,
            isOrderDraft = isDraft,
            draftItemsJson = draftJson,
            draftTotal = draftTotal
        )
        chatMessageDao.insertMessage(botMessage)
        return botMessage
    }

    private suspend fun tryCallGeminiAI(
        userPrompt: String,
        menuList: List<MenuItemEntity>,
        settings: BusinessSettingsEntity,
        history: List<ChatMessageEntity>
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return generateLocalFallbackResponse(userPrompt, menuList, settings)
        }

        return try {
            val menuCatalogFormatted = menuList.joinToString("\n") {
                "• ${it.name} [${it.category}]: \$${String.format(Locale.US, "%.0f", it.price)} (${it.description})"
            }

            val systemInstructionText = """
                Eres el asistente inteligente de atención al cliente y toma de pedidos de la ${settings.businessName}.
                Dirección del local: ${settings.address}. Teléfono/WhatsApp: ${settings.phoneWhatsApp}. Horarios: ${settings.openingHours}.
                Costo de envío / delivery: \$${settings.deliveryCost}.
                Métodos de pago aceptados: ${settings.paymentMethods}.
                Datos de pago / Alias / CBU: ${settings.paymentNotes}.
                
                Menú del día y precios vigentes hoy:
                $menuCatalogFormatted
                
                Instrucciones para la toma de pedidos:
                1. Muestra el menú del día de forma clara como una lista limpia de platos con sus precios.
                2. Cuando el cliente pida un plato, confírmaselo y pídele su Dirección de Entrega 📍.
                3. Una vez que el cliente indique su dirección de entrega (o retiro en local), genera un resumen claro en blanco con el desglose de productos, costo de envío e importe total.
                4. Incluye AL FINAL de tu mensaje el siguiente bloque exacto de JSON para habilitar el botón de confirmación automática:
                
                ```json_order
                {
                  "customerName": "Cliente",
                  "customerPhone": "${settings.phoneWhatsApp}",
                  "deliveryAddress": "Dirección ingresada",
                  "paymentMethod": "${settings.paymentMethods}",
                  "notes": "Envío a domicilio",
                  "totalAmount": 16000,
                  "items": "1x Pollo al Spiedo (\$14500) + Envío (\$1500)"
                }
                ```
            """.trimIndent()

            val contentsList = mutableListOf<GeminiContent>()
            history.takeLast(6).forEach { msg ->
                val role = if (msg.sender == "USER") "user" else "model"
                contentsList.add(GeminiContent(role = role, parts = listOf(GeminiPart(msg.text))))
            }
            contentsList.add(GeminiContent(role = "user", parts = listOf(GeminiPart(userPrompt))))

            val request = GeminiRequest(
                contents = contentsList,
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(systemInstructionText))),
                generationConfig = GeminiGenerationConfig(temperature = 0.3f)
            )

            val response = GeminiClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: generateLocalFallbackResponse(userPrompt, menuList, settings)

        } catch (e: Exception) {
            generateLocalFallbackResponse(userPrompt, menuList, settings)
        }
    }

    private fun generateLocalFallbackResponse(
        prompt: String,
        menuList: List<MenuItemEntity>,
        settings: BusinessSettingsEntity
    ): String {
        val lower = prompt.lowercase().trim()
        val deliveryCost = settings.deliveryCost

        val dynamicMenuText = if (menuList.isNotEmpty()) {
            menuList.joinToString("\n") { item ->
                "• **${item.name}**: \$${String.format(Locale.US, "%.0f", item.price)} (${item.description})"
            }
        } else {
            "• **Pollo al Spiedo Entero**: \$14.500 (Crujiente y jugoso)\n" +
            "• **Combo Pollo al Spiedo con Fritas**: \$18.500 (Incluye papas familiares)\n" +
            "• **Doce de Empanadas Caseras**: \$9.600 (Carne, jamón y queso, cebolla y queso)\n" +
            "• **Milanesa a la Napolitana con Fritas**: \$12.000 (Salsa, jamón y queso gratinado)\n" +
            "• **Porción Grande de Papas Fritas**: \$4.500 (Doradas e individuales)"
        }

        return when {
            lower.contains("hola") || lower.contains("buenas") || lower.contains("salud") || lower.contains("que tal") || lower.contains("inicio") -> {
                "👋 ¡Hola! Bienvenido/a a **${settings.businessName}** 🍗.\n\n" +
                "Soy tu asistente de atención al cliente. Podés pedirme ver el menú, consultar métodos de pago o hacerme un pedido. Este es nuestro menú de hoy:\n\n" +
                "$dynamicMenuText\n\n" +
                "¿Qué te gustaría pedir hoy?"
            }
            lower.contains("pago") || lower.contains("pagar") || lower.contains("tarjeta") || lower.contains("efectivo") || lower.contains("transferencia") || lower.contains("mercado") || lower.contains("alias") || lower.contains("cbu") -> {
                "💳 En **${settings.businessName}** aceptamos:\n\n" +
                "✅ **${settings.paymentMethods}**\n\n" +
                "📌 **Datos de Transferencia:**\n${settings.paymentNotes}\n\n" +
                "¿Qué te gustaría pedir hoy?"
            }
            lower.contains("menu") || lower.contains("menú") || lower.contains("carta") || lower.contains("comer") || lower.contains("plato") -> {
                "🍗 **MENÚ DEL DÍA**\n\n" +
                "$dynamicMenuText\n\n" +
                "👉 Decime qué plato te gustaría encargar y tu dirección para enviártelo."
            }
            lower.contains("pollo") || lower.contains("empanada") || lower.contains("milanesa") || lower.contains("papas") || lower.contains("combo") || lower.contains("pedido") || lower.contains("quiero") -> {
                "¡Excelente elección! 🍗\n\n" +
                "📍 Para preparar el envío, por favor ingresá tu **Dirección de entrega** (calle y número) o decime si retirás en el local."
            }
            lower.contains("envio") || lower.contains("envío") || lower.contains("costo") || lower.contains("delivery") -> {
                "🛵 El costo del servicio de envío es de **\$${String.format(Locale.US, "%.0f", deliveryCost)}**. Llegamos rápido y directo a tu domicilio."
            }
            lower.contains("horario") || lower.contains("abierto") || lower.contains("dirección del local") || lower.contains("donde estan") -> {
                "📍 Estamos ubicados en **${settings.address}**.\n⏰ Abrimos: ${settings.openingHours}."
            }
            // If the user inputs an address or confirmation text:
            lower.contains("calle") || lower.contains("av") || lower.contains("avenida") || lower.contains("piso") || lower.contains("depto") || lower.contains("barrio") || lower.contains("direc") || lower.contains("viva") || lower.contains("mitre") || lower.contains("742") || lower.contains("san martin") || lower.contains("belgrano") || lower.contains("corrientes") || lower.contains("rivadavia") || lower.length >= 6 -> {
                val totalWithDelivery = 14500.0 + deliveryCost
                val itemsSummaryStr = "1x Pollo al Spiedo (\$14.500) + Delivery (\$${String.format(Locale.US, "%.0f", deliveryCost)})"
                
                """
                📍 Dirección registrada: **${prompt.trim()}**
                
                Generamos el resumen de tu envío y precio a continuación. Por favor, tocá el botón **'Confirmar y Enviar'** para emitir el pedido al local:

                ```json_order
                {
                  "customerName": "Cliente Rotisería",
                  "customerPhone": "${settings.phoneWhatsApp}",
                  "deliveryAddress": "${prompt.trim().replace("\"", "")}",
                  "paymentMethod": "${settings.paymentMethods}",
                  "notes": "Entregar en domicilio",
                  "totalAmount": $totalWithDelivery,
                  "items": "$itemsSummaryStr"
                }
                ```
                """.trimIndent()
            }
            else -> {
                "¡Con gusto! En **${settings.businessName}** tenemos los mejores platos recién preparados. Aceptamos **${settings.paymentMethods}**. ¿Querés que te preparemos un pedido?"
            }
        }
    }

    private data class ParsedDraft(
        val cleanText: String,
        val isDraft: Boolean,
        val draftJson: String?,
        val draftTotal: Double
    )

    private fun parseOrderDraft(rawText: String): ParsedDraft {
        if (!rawText.contains("```json_order")) {
            return ParsedDraft(rawText, false, null, 0.0)
        }

        return try {
            val parts = rawText.split("```json_order")
            val cleanPrefix = parts[0].trim()
            val jsonAndRest = parts[1]
            val jsonStr = jsonAndRest.split("```")[0].trim()

            val jsonObj = JSONObject(jsonStr)
            val total = jsonObj.optDouble("totalAmount", 0.0)

            ParsedDraft(cleanPrefix, true, jsonStr, total)
        } catch (e: Exception) {
            ParsedDraft(rawText, false, null, 0.0)
        }
    }
}
