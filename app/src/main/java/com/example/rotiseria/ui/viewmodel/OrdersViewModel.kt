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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrdersViewModel(private val repository: RotiseriaRepository) : ViewModel() {

    private val _selectedStatus = MutableStateFlow("TODOS")
    val selectedStatus: StateFlow<String> = _selectedStatus.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val statusTabs = listOf("TODOS", "PENDING", "PREPARING", "READY", "DELIVERED", "CANCELLED")

    val orders: StateFlow<List<OrderEntity>> = combine(
        repository.allOrders,
        _selectedStatus,
        _searchQuery
    ) { allOrders, statusFilter, query ->
        allOrders.filter { order ->
            val matchesStatus = (statusFilter == "TODOS" || order.status == statusFilter)
            val matchesQuery = query.isBlank() ||
                    order.customerName.contains(query, ignoreCase = true) ||
                    order.deliveryAddress.contains(query, ignoreCase = true) ||
                    order.customerPhone.contains(query, ignoreCase = true) ||
                    order.id.toString().contains(query)
            matchesStatus && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onStatusTabSelected(status: String) {
        _selectedStatus.value = status
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun advanceOrderStatus(order: OrderEntity) {
        val nextStatus = when (order.status) {
            "PENDING" -> "PREPARING"
            "PREPARING" -> "READY"
            "READY" -> "DELIVERED"
            else -> "DELIVERED"
        }
        viewModelScope.launch {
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

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
        }
    }

    fun notifyCustomerWhatsApp(context: Context, order: OrderEntity) {
        try {
            val statusMessage = when (order.status) {
                "PREPARING" -> "👨‍🍳 ¡Hola ${order.customerName}! Tu pedido #${order.id} en nuestra Rotisería ya se está preparando en la cocina."
                "READY" -> "🛵 ¡Hola ${order.customerName}! Tu pedido #${order.id} está LISTO para ser enviado a ${order.deliveryAddress}."
                "DELIVERED" -> "😋 ¡Hola ${order.customerName}! Tu pedido #${order.id} ha sido entregado. ¡Que lo disfrutes mucho! Gracias por elegirnos."
                else -> "👋 ¡Hola ${order.customerName}! Te contactamos por tu pedido #${order.id} en la Rotisería."
            }

            val cleanPhone = order.customerPhone.replace("+", "").replace("-", "").replace(" ", "")
            val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(statusMessage)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}

class OrdersViewModelFactory(private val repository: RotiseriaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrdersViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OrdersViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
