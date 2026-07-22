package com.example.rotiseria.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_settings")
data class BusinessSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "El Faro",
    val subtitle: String = "Tu mejor elección",
    val logoUrl: String = "",
    val phoneWhatsApp: String = "5491122334455",
    val address: String = "Av. Corrientes 1234, CABA",
    val openingHours: String = "11:30 a 15:00 hs | 19:30 a 23:30 hs",
    val deliveryCost: Double = 1500.0,
    val isOpen: Boolean = true,
    val paymentMethods: String = "Efectivo, Mercado Pago, Transferencia Bancaria, Tarjeta de Débito/Crédito, Cuenta DNI",
    val paymentNotes: String = "Alias MP: EL.FARO.MP | CBU: 0000003100088273619283 (Titular: Rotisería El Faro)",
    val isLicensed: Boolean = false,
    val trialMaxOrders: Int = 10,
    val licenseKey: String = ""
)
