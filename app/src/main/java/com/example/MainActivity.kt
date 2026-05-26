package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {

    private val viewModel: QsrViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Setup proper Edge to Edge safe areas
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val activeScreen by viewModel.activeScreen.collectAsState()
                val cartItems by viewModel.cartItems.collectAsState(initial = emptyList())
                val selectedStore by viewModel.selectedStore.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CyberMatteBlack),
                    topBar = {
                        // High-throughput operational portal links on very top header
                        TopOperationalToolbar(
                            activeScreen = activeScreen,
                            onNavigate = { viewModel.navigateTo(it) }
                        )
                    },
                    bottomBar = {
                        // Tactical navigation bar that accounts for navigationBars padding
                        ClientBottomNavigationBar(
                            activeScreen = activeScreen,
                            cartCount = cartItems.sumOf { it.quantity },
                            onNavigate = { viewModel.navigateTo(it) }
                        )
                    },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(CyberMatteBlack)
                    ) {
                        AnimatedContent(
                            targetState = activeScreen,
                            transitionSpec = {
                                fadeIn().togetherWith(fadeOut())
                            },
                            label = "screen_routing"
                        ) { screen ->
                            when (screen) {
                                is Screen.Menu -> MenuScreen(
                                    viewModel = viewModel,
                                    searchQuery = viewModel.searchQuery.collectAsState().value,
                                    dietaryPref = viewModel.dietaryPreference.collectAsState().value,
                                    menuItems = viewModel.repository.menuItems,
                                    selectedStore = selectedStore,
                                    onConfigureItem = { itemId ->
                                        viewModel.navigateTo(Screen.Details(itemId))
                                    },
                                    onCartClick = { viewModel.navigateTo(Screen.Cart) }
                                )

                                is Screen.Details -> DetailsScreen(
                                    viewModel = viewModel,
                                    itemId = screen.itemId,
                                    menuItems = viewModel.repository.menuItems,
                                    onBackToMenu = { viewModel.navigateTo(Screen.Menu) }
                                )

                                is Screen.Cart -> CartScreen(
                                    viewModel = viewModel,
                                    cartItems = cartItems,
                                    selectedStore = selectedStore,
                                    onCheckoutSuccess = { orderId ->
                                        viewModel.navigateTo(Screen.LiveTracking(orderId))
                                    }
                                )

                                is Screen.LiveTracking -> LiveTrackingScreen(
                                    viewModel = viewModel,
                                    orderId = screen.orderId,
                                    onBackToMenu = { viewModel.navigateTo(Screen.Menu) }
                                )

                                is Screen.StoreSelection -> StoreLocatorScreen(
                                    viewModel = viewModel,
                                    stores = viewModel.repository.stores,
                                    selectedStore = selectedStore,
                                    onBack = { viewModel.navigateTo(Screen.Menu) }
                                )

                                is Screen.Loyalty -> LoyaltyScreen(
                                    viewModel = viewModel,
                                    rewards = viewModel.repository.rewards,
                                    onBack = { viewModel.navigateTo(Screen.Menu) }
                                )

                                is Screen.Profile -> ProfileScreen(
                                    viewModel = viewModel,
                                    menuItems = viewModel.repository.menuItems,
                                    onBack = { viewModel.navigateTo(Screen.Menu) }
                                )

                                is Screen.AdminConsole -> AdminConsoleScreen(
                                    viewModel = viewModel,
                                    onBack = { viewModel.navigateTo(Screen.Menu) }
                                )

                                is Screen.KitchenMonitor -> KitchenMonitorScreen(
                                    viewModel = viewModel,
                                    onBack = { viewModel.navigateTo(Screen.Menu) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- UPPER OPERATIONS TOOLBAR ---
@Composable
fun TopOperationalToolbar(
    activeScreen: Screen,
    onNavigate: (Screen) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(Color.Black)
            .border(0.5.dp, CyberSteelMedium)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(NeonHighVisLime)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "SYSTEM NODE CONSOLE [ONLINE]",
                style = MaterialTheme.typography.labelSmall,
                color = NeonHighVisLime,
                fontSize = 9.sp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kitchen Monitor link
            Box(
                modifier = Modifier
                    .testTag("nav_kitchen_ops")
                    .border(
                        0.5.dp,
                        if (activeScreen is Screen.KitchenMonitor) NeonCyanSplash else CyberSteelLight.copy(alpha = 0.4f),
                        RoundedCornerShape(2.dp)
                    )
                    .background(if (activeScreen is Screen.KitchenMonitor) NeonCyanSplash.copy(alpha = 0.15f) else Color.Transparent)
                    .clickable { onNavigate(Screen.KitchenMonitor) }
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "KITCHEN OPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeScreen is Screen.KitchenMonitor) NeonCyanSplash else TextMutedGrey,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Admin Console link
            Box(
                modifier = Modifier
                    .testTag("nav_admin_console")
                    .border(
                        0.5.dp,
                        if (activeScreen is Screen.AdminConsole) NeonCoralAlert else CyberSteelLight.copy(alpha = 0.4f),
                        RoundedCornerShape(2.dp)
                    )
                    .background(if (activeScreen is Screen.AdminConsole) NeonCoralAlert.copy(alpha = 0.15f) else Color.Transparent)
                    .clickable { onNavigate(Screen.AdminConsole) }
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "RESTAURANT ADMIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activeScreen is Screen.AdminConsole) NeonCoralAlert else TextMutedGrey,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- TACTICAL BOTTOM NAVIGATION BAR ---
@Composable
fun ClientBottomNavigationBar(
    activeScreen: Screen,
    cartCount: Int,
    onNavigate: (Screen) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .navigationBarsPadding() // Accounts for gestures/soft pills
            .border(width = 1.dp, brush = Brush.verticalGradient(listOf(CyberSteelMedium, Color.Black)), shape = RoundedCornerShape(0.dp)),
        containerColor = CyberSteelDark,
        tonalElevation = 8.dp
    ) {
        val navItems = listOf(
            NavSpec("Menu", Screen.Menu, Icons.Default.Restaurant, "menu_tab"),
            NavSpec("Cart", Screen.Cart, Icons.Default.ShoppingCart, "cart_tab", badgeCount = cartCount),
            NavSpec("Stores", Screen.StoreSelection, Icons.Default.Map, "stores_tab"),
            NavSpec("Loyalty", Screen.Loyalty, Icons.Default.Grade, "loyalty_tab"),
            NavSpec("Profile", Screen.Profile, Icons.Default.Person, "profile_tab")
        )

        navItems.forEach { item ->
            val isSelected = when (item.screen) {
                is Screen.Menu -> activeScreen is Screen.Menu
                is Screen.Cart -> activeScreen is Screen.Cart
                is Screen.StoreSelection -> activeScreen is Screen.StoreSelection
                is Screen.Loyalty -> activeScreen is Screen.Loyalty
                is Screen.Profile -> activeScreen is Screen.Profile
                else -> false
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.screen) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (item.badgeCount > 0) {
                                Badge(
                                    containerColor = NeonCoralAlert,
                                    contentColor = Color.White
                                ) {
                                    Text(item.badgeCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isSelected) NeonHighVisLime else Color.White.copy(alpha = 0.5f)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) NeonHighVisLime else TextMutedGrey,
                        fontSize = 9.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = NeonHighVisLime.copy(alpha = 0.15f)
                ),
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}

// Specifications model for tab items
data class NavSpec(
    val label: String,
    val screen: Screen,
    val icon: ImageVector,
    val testTag: String,
    val badgeCount: Int = 0
)
