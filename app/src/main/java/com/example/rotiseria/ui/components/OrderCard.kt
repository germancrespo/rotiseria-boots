package com.example.rotiseria.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rotiseria.data.model.OrderEntity
import com.example.rotiseria.ui.theme.BlueContainer
import com.example.rotiseria.ui.theme.BluePreparing
import com.example.rotiseria.ui.theme.GreenContainer
import com.example.rotiseria.ui.theme.GreenSuccess
import com.example.rotiseria.ui.theme.OrangeContainer
import com.example.rotiseria.ui.theme.OrangePending
import com.example.rotiseria.ui.theme.RedPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderCard(
    order: OrderEntity,
    onAdvanceStatus: () -> Unit,
    onCancelOrder: () -> Unit,
    onContactCustomerWhatsApp: () -> Unit,
    onMarkCompleted: () -> Unit = {},
    onDeleteOrder: (() -> Unit)? = null
) {
    val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    val formattedTime = dateFormat.format(Date(order.createdAt))
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "🗑️ Eliminar Comanda #${order.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas eliminar permanentemente el pedido de '${order.customerName}' (\$${String.format("%,.0f", order.totalAmount)})? Esta acción no se puede deshacer.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteOrder?.invoke()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                ) {
                    Text("Eliminar Pedido", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    val (statusLabel, statusBg, statusFg) = when (order.status) {
        "PENDING" -> Triple("PENDIENTE", OrangeContainer, OrangePending)
        "PREPARING" -> Triple("EN COCINA", BlueContainer, BluePreparing)
        "READY" -> Triple("EN CAMINO / LISTO", GreenContainer, GreenSuccess)
        "DELIVERED" -> Triple("✅ ENTREGADO Y PAGADO", GreenContainer, GreenSuccess)
        "CANCELLED" -> Triple("CANCELADO", Color(0xFFFFEBEE), Color(0xFFC62828))
        else -> Triple(order.status, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 12.dp)
            .testTag("order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: ID, Time, Status Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "COMANDA #${order.id}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Hora",
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = formattedTime,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = statusLabel,
                        color = statusFg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Customer Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Cliente",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = order.customerName,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "(${order.customerPhone})",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Dirección",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = order.deliveryAddress,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (order.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📝 Nota: ${order.notes}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = OrangePending
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Order Items Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(10.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = "Items",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Detalle de platos:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = order.itemsSummary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer: Total & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pago: ${order.paymentMethod}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "\$${String.format("%,.0f", order.totalAmount)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = GreenSuccess
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDeleteOrder != null) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("delete_order_${order.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar comanda",
                                tint = RedPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = onContactCustomerWhatsApp,
                        modifier = Modifier.testTag("whatsapp_order_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Contactar WhatsApp",
                            tint = GreenSuccess
                        )
                    }

                    if (order.status != "DELIVERED" && order.status != "CANCELLED") {
                        IconButton(
                            onClick = onCancelOrder,
                            modifier = Modifier.testTag("cancel_order_${order.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Cancelar comanda",
                                tint = Color.Red.copy(alpha = 0.7f)
                            )
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        if (order.status == "PENDING" || order.status == "PREPARING") {
                            IconButton(
                                onClick = onMarkCompleted,
                                modifier = Modifier.testTag("complete_order_${order.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Marcar como Completado",
                                    tint = GreenSuccess
                                )
                            }

                            Spacer(modifier = Modifier.width(2.dp))
                        }

                        Button(
                            onClick = onAdvanceStatus,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when (order.status) {
                                    "PENDING" -> BluePreparing
                                    "PREPARING" -> GreenSuccess
                                    else -> GreenSuccess
                                }
                            ),
                            modifier = Modifier.testTag("advance_order_${order.id}")
                        ) {
                            Text(
                                text = when (order.status) {
                                    "PENDING" -> "A Cocina"
                                    "PREPARING" -> "A Listo"
                                    "READY" -> "✅ Pedido Entregado y Pagado"
                                    else -> "Avanzar"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (order.status != "READY") {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "Siguiente estado",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
