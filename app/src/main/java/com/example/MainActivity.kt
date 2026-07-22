package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import android.widget.Toast
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.IconButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.rotiseria.data.db.RotiseriaDatabase
import com.example.rotiseria.data.repository.RotiseriaRepository
import com.example.rotiseria.ui.screens.AnalyticsScreen
import com.example.rotiseria.ui.screens.ChatScreen
import com.example.rotiseria.ui.screens.MenuScreen
import com.example.rotiseria.ui.screens.OrdersScreen
import com.example.rotiseria.ui.screens.SettingsScreen
import com.example.rotiseria.ui.theme.GreenSuccess
import com.example.rotiseria.ui.theme.RedPrimary
import com.example.rotiseria.ui.theme.RotiseriaTheme
import com.example.rotiseria.ui.viewmodel.AnalyticsViewModel
import com.example.rotiseria.ui.viewmodel.AnalyticsViewModelFactory
import com.example.rotiseria.ui.viewmodel.ChatViewModel
import com.example.rotiseria.ui.viewmodel.ChatViewModelFactory
import com.example.rotiseria.ui.viewmodel.MenuViewModel
import com.example.rotiseria.ui.viewmodel.MenuViewModelFactory
import com.example.rotiseria.ui.viewmodel.OrdersViewModel
import com.example.rotiseria.ui.viewmodel.OrdersViewModelFactory
import com.example.rotiseria.ui.viewmodel.SettingsViewModel
import com.example.rotiseria.ui.viewmodel.SettingsViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var repository: RotiseriaRepository

    private val chatViewModel: ChatViewModel by viewModels { ChatViewModelFactory(repository) }
    private val menuViewModel: MenuViewModel by viewModels { MenuViewModelFactory(repository) }
    private val ordersViewModel: OrdersViewModel by viewModels { OrdersViewModelFactory(repository) }
    private val analyticsViewModel: AnalyticsViewModel by viewModels { AnalyticsViewModelFactory(repository) }
    private val settingsViewModel: SettingsViewModel by viewModels { SettingsViewModelFactory(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = RotiseriaDatabase.getDatabase(this)
        repository = RotiseriaRepository(
            menuItemDao = database.menuItemDao(),
            orderDao = database.orderDao(),
            chatMessageDao = database.chatMessageDao(),
            businessSettingsDao = database.businessSettingsDao()
        )

        setContent {
            RotiseriaTheme {
                MainAppScreen(
                    chatViewModel = chatViewModel,
                    menuViewModel = menuViewModel,
                    ordersViewModel = ordersViewModel,
                    analyticsViewModel = analyticsViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    chatViewModel: ChatViewModel,
    menuViewModel: MenuViewModel,
    ordersViewModel: OrdersViewModel,
    analyticsViewModel: AnalyticsViewModel,
    settingsViewModel: SettingsViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var negocioSubTab by remember { mutableIntStateOf(0) } // 0 = Stats, 1 = Config

    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val orders by ordersViewModel.orders.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val pendingCount = orders.count { it.status == "PENDING" || it.status == "PREPARING" }
    val businessName = settings?.businessName ?: "El Faro"
    val subtitle = settings?.subtitle ?: "Tu mejor elección"
    val logoUrl = settings?.logoUrl ?: ""
    val isOpen = settings?.isOpen ?: true

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (logoUrl.isNotBlank()) {
                            AsyncImage(
                                model = logoUrl,
                                contentDescription = "Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon),
                                contentDescription = "Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = businessName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (isOpen) GreenSuccess else Color.Red,
                                    shape = CircleShape,
                                    modifier = Modifier.size(7.dp)
                                ) {}
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isOpen) "Local Abierto" else "Cerrado",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            com.example.rotiseria.utils.SoundUtils.playNewOrderSound(context)
                            selectedTab = 1
                            Toast.makeText(context, "🔔 Campana de Comandas: $pendingCount pedidos pendientes", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("top_app_bar_bell_button")
                    ) {
                        if (pendingCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = Color(0xFFFFD700),
                                        contentColor = Color.Black
                                    ) {
                                        Text("$pendingCount", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Campana de Pedidos",
                                    tint = Color.White
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Campana de Pedidos",
                                tint = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RedPrimary,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "Chatbot"
                        )
                    },
                    label = { Text("Chatbot IA") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RedPrimary,
                        selectedTextColor = RedPrimary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_chat")
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        if (pendingCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = RedPrimary,
                                        contentColor = Color.White
                                    ) {
                                        Text("$pendingCount")
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ReceiptLong,
                                    contentDescription = "Comandas"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = "Comandas"
                            )
                        }
                    },
                    label = { Text("Comandas") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RedPrimary,
                        selectedTextColor = RedPrimary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_orders")
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = "Menú"
                        )
                    },
                    label = { Text("Menú") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RedPrimary,
                        selectedTextColor = RedPrimary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_menu")
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = "Negocio"
                        )
                    },
                    label = { Text("Negocio") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RedPrimary,
                        selectedTextColor = RedPrimary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_business")
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> ChatScreen(viewModel = chatViewModel, settingsViewModel = settingsViewModel)
                1 -> OrdersScreen(viewModel = ordersViewModel)
                2 -> MenuScreen(viewModel = menuViewModel)
                3 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Sub Tab Switcher for Negocio (Balance vs Config)
                        TabRow(
                            selectedTabIndex = negocioSubTab,
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = RedPrimary
                        ) {
                            Tab(
                                selected = negocioSubTab == 0,
                                onClick = { negocioSubTab = 0 },
                                text = { Text("💰 Caja & Ventas") },
                                modifier = Modifier.testTag("subtab_balance")
                            )
                            Tab(
                                selected = negocioSubTab == 1,
                                onClick = { negocioSubTab = 1 },
                                text = { Text("⚙️ Configuración") },
                                modifier = Modifier.testTag("subtab_config")
                            )
                        }

                        when (negocioSubTab) {
                            0 -> AnalyticsScreen(viewModel = analyticsViewModel)
                            1 -> SettingsScreen(viewModel = settingsViewModel)
                        }
                    }
                }
            }
        }
    }
}
