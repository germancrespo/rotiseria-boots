package com.example.rotiseria.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rotiseria.data.model.BusinessSettingsEntity
import com.example.rotiseria.data.repository.RotiseriaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: RotiseriaRepository) : ViewModel() {

    val settings: StateFlow<BusinessSettingsEntity?> = repository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BusinessSettingsEntity()
        )

    val totalOrdersCount: StateFlow<Int> = repository.totalOrdersCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun activateLicense(key: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.activateLicense(key)
            onResult(result)
        }
    }

    fun updateSettings(
        businessName: String,
        subtitle: String = "Tu mejor elección",
        logoUrl: String = "",
        phoneWhatsApp: String,
        address: String,
        openingHours: String,
        deliveryCost: Double,
        isOpen: Boolean,
        paymentMethods: String = "Efectivo, Mercado Pago, Transferencia Bancaria, Tarjeta, Cuenta DNI",
        paymentNotes: String = ""
    ) {
        viewModelScope.launch {
            val current = settings.value ?: BusinessSettingsEntity()
            val updated = current.copy(
                businessName = businessName.trim(),
                subtitle = subtitle.trim(),
                logoUrl = logoUrl.trim(),
                phoneWhatsApp = phoneWhatsApp.trim(),
                address = address.trim(),
                openingHours = openingHours.trim(),
                deliveryCost = deliveryCost,
                isOpen = isOpen,
                paymentMethods = paymentMethods.trim(),
                paymentNotes = paymentNotes.trim()
            )
            repository.saveSettings(updated)
        }
    }

    fun updateLogoUrl(logoUrl: String) {
        viewModelScope.launch {
            val current = settings.value ?: BusinessSettingsEntity()
            repository.saveSettings(current.copy(logoUrl = logoUrl.trim()))
        }
    }

    fun toggleStoreOpen(isOpen: Boolean) {
        viewModelScope.launch {
            val current = settings.value ?: BusinessSettingsEntity()
            repository.saveSettings(current.copy(isOpen = isOpen))
        }
    }
}

class SettingsViewModelFactory(private val repository: RotiseriaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
