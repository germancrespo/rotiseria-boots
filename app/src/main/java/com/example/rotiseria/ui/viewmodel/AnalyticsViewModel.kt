package com.example.rotiseria.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rotiseria.data.model.OrderEntity
import com.example.rotiseria.data.repository.RotiseriaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.Calendar

class AnalyticsViewModel(private val repository: RotiseriaRepository) : ViewModel() {

    private fun isToday(timestamp: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp }
        val cal2 = Calendar.getInstance()
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    val totalRevenue: StateFlow<Double> = repository.totalRevenue
        .map { it ?: 0.0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val totalOrdersCount: StateFlow<Int> = repository.totalOrdersCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val averageOrderValue: StateFlow<Double> = repository.allOrders
        .map { orders ->
            val validOrders = orders.filter { it.status != "CANCELLED" }
            if (validOrders.isEmpty()) 0.0 else validOrders.sumOf { it.totalAmount } / validOrders.size
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val todayOrders = repository.allOrders.map { orders ->
        orders.filter { isToday(it.createdAt) && it.status != "CANCELLED" }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val todayRevenue: StateFlow<Double> = todayOrders.map { orders ->
        orders.sumOf { it.totalAmount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val todayCash: StateFlow<Double> = todayOrders.map { orders ->
        orders.filter { it.paymentMethod.contains("Efectivo", ignoreCase = true) }
            .sumOf { it.totalAmount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val todayDigital: StateFlow<Double> = todayOrders.map { orders ->
        orders.filter { !it.paymentMethod.contains("Efectivo", ignoreCase = true) }
            .sumOf { it.totalAmount }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    val todayDeliveredCount: StateFlow<Int> = todayOrders.map { orders ->
        orders.count { it.status == "DELIVERED" }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        viewModelScope.launch {
            val nextStatus = when (order.status) {
                "PENDING" -> "PREPARING"
                "PREPARING" -> "READY"
                "READY" -> "DELIVERED"
                else -> order.status
            }
            repository.updateOrderStatus(order.id, nextStatus)
        }
    }

    fun markOrderCompleted(order: OrderEntity) {
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, "DELIVERED")
        }
    }

    fun cancelOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.updateOrderStatus(order.id, "CANCELLED")
        }
    }

    fun notifyCustomerWhatsApp(context: Context, order: OrderEntity) {
        viewModelScope.launch {
            val cleanPhone = order.customerPhone.replace("[^0-9]".toRegex(), "")
            val targetPhone = if (cleanPhone.startsWith("54")) cleanPhone else "549$cleanPhone"
            val message = "Hola ${order.customerName}, te escribimos de Rotisería El Faro con respecto a tu pedido #${order.id}."
            val encodedMessage = URLEncoder.encode(message, "UTF-8")
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$targetPhone&text=$encodedMessage")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class AnalyticsViewModelFactory(private val repository: RotiseriaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnalyticsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnalyticsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
