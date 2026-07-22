package com.example.rotiseria.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rotiseria.data.model.ChatMessageEntity
import com.example.rotiseria.data.model.OrderEntity
import com.example.rotiseria.data.repository.RotiseriaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

class ChatViewModel(private val repository: RotiseriaRepository) : ViewModel() {

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun onInputTextChanged(newText: String) {
        _inputText.value = newText
    }

    fun sendMessage(textToSend: String? = null) {
        val message = (textToSend ?: _inputText.value).trim()
        if (message.isEmpty() || _isLoading.value) return

        _inputText.value = ""
        _isLoading.value = true

        viewModelScope.launch {
            try {
                repository.sendMessage(message)
            } catch (e: Exception) {
                // Handled gracefully in repo
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun confirmOrderFromDraft(context: Context, jsonStr: String, totalAmount: Double) {
        viewModelScope.launch {
            try {
                val settings = repository.settings.firstOrNull() ?: com.example.rotiseria.data.model.BusinessSettingsEntity()
                val totalOrders = repository.totalOrdersCount.firstOrNull() ?: 0
                val trialMax = settings.trialMaxOrders

                if (!settings.isLicensed && totalOrders >= trialMax) {
                    Toast.makeText(
                        context,
                        "⚠️ Prueba Gratuita Finalizada ($totalOrders/$trialMax pedidos realizados). Active la Licencia Pro ($40.000 ARS) en la sección Configuración.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val jsonObj = JSONObject(jsonStr)
                val customerName = jsonObj.optString("customerName", "Cliente Chatbot")
                val customerPhone = jsonObj.optString("customerPhone", "1100000000")
                val deliveryAddress = jsonObj.optString("deliveryAddress", "Retira en Local / A confirmar")
                val paymentMethod = jsonObj.optString("paymentMethod", "Efectivo")
                val notes = jsonObj.optString("notes", "")
                val items = jsonObj.optString("items", "Pedido desde Chatbot IA")

                val newOrder = OrderEntity(
                    customerName = customerName,
                    customerPhone = customerPhone,
                    deliveryAddress = deliveryAddress,
                    notes = notes,
                    paymentMethod = paymentMethod,
                    totalAmount = if (totalAmount > 0) totalAmount else jsonObj.optDouble("totalAmount", 10000.0),
                    status = "PENDING",
                    createdAt = System.currentTimeMillis(),
                    itemsSummary = items
                )

                val orderId = repository.createOrder(newOrder)

                // Play notification sound alert for new order
                com.example.rotiseria.utils.SoundUtils.playNewOrderSound(context)

                // Get settings for WhatsApp phone number
                val targetPhone = settings.phoneWhatsApp

                Toast.makeText(context, "¡Pedido #$orderId registrado exitosamente!", Toast.LENGTH_LONG).show()

                // Launch WhatsApp with formatted order message
                val whatsappMessage = """
                    🍗 *NUEVO PEDIDO DE ROTISERÍA #$orderId*
                    --------------------------------
                    👤 *Cliente:* $customerName
                    📞 *Teléfono:* $customerPhone
                    📍 *Dirección:* $deliveryAddress
                    💳 *Pago:* $paymentMethod
                    📝 *Notas:* ${if (notes.isEmpty()) "Ninguna" else notes}
                    
                    🛒 *Detalle:*
                    $items
                    
                    💰 *TOTAL:* \$${String.format("%,.0f", newOrder.totalAmount)}
                """.trimIndent()

                openWhatsApp(context, targetPhone, whatsappMessage)

            } catch (e: Exception) {
                Toast.makeText(context, "Error al confirmar pedido: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    private fun openWhatsApp(context: Context, phone: String, message: String) {
        try {
            val cleanPhone = phone.replace("+", "").replace("-", "").replace(" ", "")
            val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}

class ChatViewModelFactory(private val repository: RotiseriaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
