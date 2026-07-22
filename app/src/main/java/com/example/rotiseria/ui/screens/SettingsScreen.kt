package com.example.rotiseria.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import androidx.compose.material.icons.Icons
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rotiseria.ui.theme.GreenSuccess
import com.example.rotiseria.ui.theme.RedPrimary
import com.example.rotiseria.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val settingsState by viewModel.settings.collectAsStateWithLifecycle()
    val totalOrdersCount by viewModel.totalOrdersCount.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var businessName by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var logoUrl by remember { mutableStateOf("") }
    var phoneWhatsApp by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var openingHours by remember { mutableStateOf("") }
    var deliveryCostText by remember { mutableStateOf("") }
    var isOpen by remember { mutableStateOf(true) }
    var paymentMethods by remember { mutableStateOf("") }
    var paymentNotes by remember { mutableStateOf("") }
    var inputLicenseKey by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            logoUrl = it.toString()
        }
    }

    var showManualDialog by remember { mutableStateOf(false) }

    val manualText = """
=====================================================
  MANUAL DE USUARIO OFICIAL - SISTEMA PARA ROTISERÍAS
=====================================================

1. CONFIGURACIÓN DEL LOCAL Y WHATSAPP
• Nombre del Negocio: Nombre de la rotisería (ej: Pollo Dorado).
• Número de WhatsApp: Teléfono al que los clientes envían el pedido.
• Horarios y Dirección: Información que el Chatbot IA brinda al cliente.
• Costo de Delivery: Tarifa calculada automáticamente al enviar el pedido.

2. ATENCIÓN AL CLIENTE CON CHATBOT IA
• El cliente consulta precios, menú, dirección y realiza su pedido interactuando con el asistente.
• Al finalizar, presiona 'Confirmar y Enviar a WhatsApp' para enviar la comanda redactada directamente al teléfono del local.

3. PANEL DE COMANDAS Y ALERTA AUDITIVA
• Cada vez que ingresa un pedido nuevo, se emite un timbre de aviso sonoro.
• Secuencia de estados de cocina:
  1) PENDIENTE -> 'A Cocina'
  2) EN PREPARACIÓN -> 'A Listo'
  3) LISTO -> 'Entregado y Pagado'

4. CAJA DEL DÍA Y ARQUEO AUTOMÁTICO
• En la pestaña 'Caja & Ventas' se calcula en tiempo real el total vendido del día.
• Desglose automático entre Efectivo en Caja y Transferencias / Mercado Pago.

=====================================================
Documento preparado para Microsoft Word y Gestión Comercial.
=====================================================
""".trimIndent()

    LaunchedEffect(settingsState) {
        settingsState?.let { s ->
            businessName = s.businessName
            subtitle = s.subtitle
            logoUrl = s.logoUrl
            phoneWhatsApp = s.phoneWhatsApp
            address = s.address
            openingHours = s.openingHours
            deliveryCostText = s.deliveryCost.toString()
            isOpen = s.isOpen
            paymentMethods = s.paymentMethods
            paymentNotes = s.paymentNotes
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Storefront,
                contentDescription = "Configuración",
                tint = RedPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Configuración de la Rotisería",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        // Store Open / Closed Switch Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isOpen) GreenSuccess.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOpen) "🟢 LOCAL ABIERTO" else "🔴 LOCAL CERRADO",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isOpen) GreenSuccess else RedPrimary
                    )
                    Text(
                        text = if (isOpen) "El Chatbot procesará pedidos normalmente" else "El Chatbot informará que el local está cerrado",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = isOpen,
                    onCheckedChange = {
                        isOpen = it
                        viewModel.toggleStoreOpen(it)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = GreenSuccess),
                    modifier = Modifier.testTag("switch_store_is_open")
                )
            }
        }

        // Sound Notification Alert Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🔔 Alerta Sonora de Pedidos Nuevos",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cuando un cliente confirma un pedido, la app emitirá un timbre de aviso automático para que la cocina empiece a preparar el pedido inmediatamente.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        com.example.rotiseria.utils.SoundUtils.playNewOrderSound(context)
                        Toast.makeText(context, "🔊 Reproduciendo timbre de prueba...", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .testTag("button_test_sound")
                ) {
                    Text(
                        text = "🔊 Probar Timbre de Aviso de Pedido",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Manual de Usuario / Guía Comercial Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Manual de Usuario",
                        tint = RedPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "📖 Manual de Usuario y Guía para Word",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Consulte la guía completa de funcionamiento del sistema o cópiela/compartala directamente para abrirla en Microsoft Word.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showManualDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("button_open_manual")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Ver Manual",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ver Manual", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(manualText))
                            Toast.makeText(context, "📋 Manual copiado al portapapeles (listo para pegar en Word)", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("button_copy_manual")
                    ) {
                        Text("📋 Copiar p/ Word", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dialog showing full User Manual
        if (showManualDialog) {
            AlertDialog(
                onDismissRequest = { showManualDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Manual",
                            tint = RedPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Manual de Usuario Rotisería",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = manualText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(manualText))
                            Toast.makeText(context, "📋 Manual copiado al portapapeles. ¡Listo para pegar en Word!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary)
                    ) {
                        Text("📋 Copiar Texto para Word")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Manual de Usuario - Sistema Rotisería")
                            putExtra(Intent.EXTRA_TEXT, manualText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Compartir Manual de Usuario"))
                    }) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Compartir", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Compartir")
                    }
                }
            )
        }

        // Card de Licencia Comercial & Prueba Gratuita ($40.000 ARS)
        val isLicensed = settingsState?.isLicensed ?: false
        val trialMax = settingsState?.trialMaxOrders ?: 10
        val licenseKeyStr = settingsState?.licenseKey ?: ""

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isLicensed) GreenSuccess.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
            ),
            border = if (isLicensed) androidx.compose.foundation.BorderStroke(1.5.dp, GreenSuccess) else androidx.compose.foundation.BorderStroke(1.dp, RedPrimary.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🔑 Licencia Comercial & Estado",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        color = if (isLicensed) GreenSuccess else RedPrimary,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (isLicensed) "PRO ACTIVADO" else "PRUEBA 10 PEDIDOS",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (isLicensed) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Licencia Activa",
                            tint = GreenSuccess,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "✅ Licencia Comercial Activada (\$40.000 ARS)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GreenSuccess
                            )
                            Text(
                                text = "Uso comercial ilimitado. Clave de activación: ${if (licenseKeyStr.isBlank()) "FARO40K" else licenseKeyStr}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val progress = (totalOrdersCount.toFloat() / trialMax.toFloat()).coerceIn(0f, 1f)
                    val isTrialExpired = totalOrdersCount >= trialMax

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "⏱️ Pedidos de prueba procesados:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "$totalOrdersCount / $trialMax pedidos",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isTrialExpired) RedPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isTrialExpired) RedPrimary else RedPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        if (isTrialExpired) {
                            Surface(
                                color = RedPrimary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            ) {
                                Text(
                                    text = "⚠️ PRUEBA GRATUITA FINALIZADA ($totalOrdersCount/$trialMax). Para continuar recibiendo pedidos ilimitados, active la Licencia Comercial (\$40.000 ARS).",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RedPrimary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "💡 Esta versión de prueba permite procesar hasta 10 pedidos reales. Al vender la app al dueño por \$40.000 ARS, ingrese la clave para desbloquear de por vida.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Sección de Pago de Licencia / Transferencia MP desarrollador
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "💳 Datos de Transferencia Mercado Pago ($40.000 ARS):",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "• Alias MP: adios.audio.clave.mp\n• Concepto: Licencia Vitalicia App Rotisería",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RedPrimary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString("adios.audio.clave.mp"))
                                            Toast.makeText(context, "📋 Alias 'adios.audio.clave.mp' copiado", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.weight(1f).height(38.dp)
                                    ) {
                                        Text("Copiar Alias MP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            val message = "Hola, realicé la transferencia de \$40.000 ARS al alias adios.audio.clave.mp para activar la Licencia Comercial de mi Rotisería."
                                            val encodedMsg = java.net.URLEncoder.encode(message, "UTF-8")
                                            val uri = android.net.Uri.parse("https://api.whatsapp.com/send?text=$encodedMsg")
                                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                        modifier = Modifier.weight(1f).height(38.dp)
                                    ) {
                                        Text("Enviar Pago", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = inputLicenseKey,
                            onValueChange = { inputLicenseKey = it },
                            label = { Text("Clave de Activación Pro ($40.000)") },
                            placeholder = { Text("Ej: FARO40K") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("license_key_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val keyToUse = if (inputLicenseKey.isBlank()) "FARO40K" else inputLicenseKey.trim()
                                    viewModel.activateLicense(keyToUse) { success ->
                                        if (success) {
                                            Toast.makeText(context, "🎉 ¡Licencia Comercial activada con éxito!", Toast.LENGTH_LONG).show()
                                            inputLicenseKey = ""
                                        } else {
                                            Toast.makeText(context, "Error al activar la licencia", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("button_activate_license")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Activar",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Activar Licencia ($40.000)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    inputLicenseKey = "FARO40K"
                                },
                                modifier = Modifier.height(42.dp)
                            ) {
                                Text("Clave Demo", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Foto de Perfil / Logo Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🖼️ Foto de Perfil / Logo del Negocio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    if (logoUrl.isNotBlank()) {
                        AsyncImage(
                            model = logoUrl,
                            contentDescription = "Foto de perfil del negocio",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, RedPrimary, CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon),
                            contentDescription = "Logo por defecto",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, RedPrimary, CircleShape)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("button_pick_logo_image")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Cambiar Foto",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("📷 Seleccionar Foto", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (logoUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = { logoUrl = "" },
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("button_remove_logo_image")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Quitar",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quitar", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Form Fields
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Nombre del Negocio / Rotisería") },
                    placeholder = { Text("Ej: El Faro") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_business_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtítulo / Eslogan (debajo del nombre)") },
                    placeholder = { Text("Ej: Tu mejor elección") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_subtitle_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección del Local") },
                    placeholder = { Text("Ej: Av. San Martín 123") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_address_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                OutlinedTextField(
                    value = phoneWhatsApp,
                    onValueChange = { phoneWhatsApp = it },
                    label = { Text("Teléfono / WhatsApp para recibir comandas") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_phone_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                OutlinedTextField(
                    value = openingHours,
                    onValueChange = { openingHours = it },
                    label = { Text("Horarios de Atención") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_hours_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                OutlinedTextField(
                    value = deliveryCostText,
                    onValueChange = { deliveryCostText = it },
                    label = { Text("Costo de Envío / Delivery ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_delivery_cost_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                OutlinedTextField(
                    value = paymentMethods,
                    onValueChange = { paymentMethods = it },
                    label = { Text("Métodos de Pago Habilitados") },
                    placeholder = { Text("Ej: Efectivo, Mercado Pago, Transferencia, Tarjeta") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_payment_methods_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                OutlinedTextField(
                    value = paymentNotes,
                    onValueChange = { paymentNotes = it },
                    label = { Text("Datos de Transferencia / CBU / Alias MP") },
                    placeholder = { Text("Ej: Alias MP: EL.FARO.MP | CBU: 00000031000...") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_payment_notes_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RedPrimary)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val parsedCost = deliveryCostText.toDoubleOrNull() ?: 1500.0
                        viewModel.updateSettings(
                            businessName = businessName,
                            subtitle = subtitle,
                            logoUrl = logoUrl,
                            phoneWhatsApp = phoneWhatsApp,
                            address = address,
                            openingHours = openingHours,
                            deliveryCost = parsedCost,
                            isOpen = isOpen,
                            paymentMethods = paymentMethods,
                            paymentNotes = paymentNotes
                        )
                        Toast.makeText(context, "Configuración guardada correctamente", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Guardar"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Guardar Configuración", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
