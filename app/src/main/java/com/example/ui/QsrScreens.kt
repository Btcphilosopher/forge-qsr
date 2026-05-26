package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.CartItemEntity
import com.example.data.db.LoyaltyEntity
import com.example.data.model.*
import com.example.data.util.JsonUtil
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// --- GLOWING BUTTON COMPONENT FOR THEME ---
@Composable
fun CyberButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = NeonHighVisLime,
        contentColor = DarkOnNeonPrimary
    ),
    icon: ImageVector? = null,
    testTag: String = "cyber_button"
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .testTag(testTag)
            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(2.dp),
                ambientColor = NeonHighVisLime,
                spotColor = NeonHighVisLime
            ),
        shape = RoundedCornerShape(2.dp),
        colors = colors,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// --- SUB-TELEMETRY HEADER STROKE BAR ---
@Composable
fun TelemetryBanner(storeName: String, queueStatus: String, prepTime: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberSteelDark)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(CyberSteelMedium, Color.Black)),
                shape = RoundedCornerShape(0.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        if (queueStatus == "PEAK SURGE") NeonCoralAlert.copy(alpha = alphaAnim)
                        else NeonHighVisLime.copy(alpha = alphaAnim)
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = storeName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextWhiteHighContrast
            )
        }
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "LOAD STATUS: ",
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedGrey
            )
            Text(
                text = queueStatus,
                style = MaterialTheme.typography.labelSmall,
                color = if (queueStatus == "PEAK SURGE") NeonCoralAlert else NeonCyanSplash,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "EST_PREP: ",
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedGrey
            )
            Text(
                text = "$prepTime MIN",
                style = MaterialTheme.typography.labelSmall,
                color = NeonHighVisLime,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// --- 1. 🍔 MENU SCREEN ---
@Composable
fun MenuScreen(
    viewModel: QsrViewModel,
    searchQuery: String,
    dietaryPref: String,
    menuItems: List<MenuItem>,
    selectedStore: Store,
    onConfigureItem: (String) -> Unit,
    onCartClick: () -> Unit
) {
    val aiRecommend by viewModel.aiRecommendation.collectAsState()
    val isLoadingAi by viewModel.isLoadingAi.collectAsState()
    val scrollState = rememberScrollState()

    val filteredItems = menuItems.filter { item ->
        val matchesSearch = item.name.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true)
        val matchesDiet = when (dietaryPref) {
            "Vegan" -> item.allergens.none { it.equals("Dairy", true) || it.equals("Eggs", true) || it.equals("Meat", true) } && item.id.contains("synth")
            "High Protein" -> item.calories >= 450
            "Gluten Free" -> !item.allergens.contains("Gluten")
            else -> true
        }
        matchesSearch && matchesDiet
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
    ) {
        TelemetryBanner(selectedStore.name, selectedStore.queueStatus, selectedStore.prepTimeMinutes)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AEROBITE / QSR-OS",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyanSplash
                    )
                    Text(
                        text = "CONVEYOR SELECTION",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextWhiteHighContrast
                    )
                }
                
                val cartCount = viewModel.cartItems.collectAsState(initial = emptyList()).value.sumOf { it.quantity }
                IconButton(
                    onClick = onCartClick,
                    modifier = Modifier
                        .testTag("cart_indicator")
                        .size(48.dp)
                        .background(CyberSteelDark, CircleShape)
                        .border(1.dp, NeonHighVisLime.copy(alpha = 0.5f), CircleShape)
                ) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(
                                    containerColor = NeonCoralAlert,
                                    contentColor = Color.White
                                ) {
                                    Text(cartCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Cart Menu",
                            tint = NeonHighVisLime
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("FILTER FEED SPECIFICATIONS...", color = TextMutedGrey) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_menu_input")
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CyberSteelDark,
                    unfocusedContainerColor = CyberSteelDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = NeonCyanSplash,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyanSplash) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf("All", "Vegan", "High Protein", "Gluten Free")
                for (filter in filters) {
                    val isSelected = dietaryPref == filter
                    Box(
                        modifier = Modifier
                            .testTag("filter_chip_$filter")
                            .border(
                                1.dp,
                                if (isSelected) NeonHighVisLime else CyberSteelMedium,
                                RoundedCornerShape(2.dp)
                            )
                            .background(if (isSelected) NeonHighVisLime.copy(alpha = 0.15f) else CyberSteelDark)
                            .clickable { viewModel.updateDietaryPreference(filter) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = filter.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) NeonHighVisLime else TextWhiteHighContrast
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSteelDark)
                    .border(1.dp, NeonCyanSplash.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, "AI icon", tint = NeonCyanSplash, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AEROBITE INTEL-ENGINE",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyanSplash,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(NeonCyanSplash.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "REAL-TIME SUGGESTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyanSplash,
                                fontSize = 9.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (isLoadingAi) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = NeonCyanSplash,
                            trackColor = CyberSteelMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Querying model 'gemini-3.5-flash' on restaurant load factor...",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedGrey
                        )
                    } else if (aiRecommend.isNotEmpty()) {
                        val finalRecommendation = if (aiRecommend == "MOCK_FAIL_NO_KEY") {
                            "Steel Torque Combo: Ironclad Double Beef Burger paired with Nitro Cold Brew Coffee. Optimized for a 12-minute digestion-to-productivity cycle during peak Canary Wharf loads."
                        } else aiRecommend

                        Text(
                            text = finalRecommendation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextWhiteHighContrast,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        CyberButton(
                            onClick = {
                                val target = menuItems.find { it.id == "burger_iron" }
                                if (target != null) {
                                    onConfigureItem(target.id)
                                }
                            },
                            text = "Instant Configure Intake",
                            icon = Icons.Default.FlashOn,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyanSplash,
                                contentColor = CyberMatteBlack
                            ),
                            testTag = "ai_configure_btn"
                        )
                    } else {
                        Text(
                            text = "Request AI meal pairing dynamically matched with your diet parameter & current kitchen delay timers.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedGrey,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        CyberButton(
                            onClick = { viewModel.fetchRecommendation() },
                            text = "Synthesize Meal Recommendation",
                            icon = Icons.Default.AutoAwesome,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyanSplash,
                                contentColor = CyberMatteBlack
                            ),
                            testTag = "synthesize_meal_btn"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SYSTEM FEED INPUTS",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Info, null, tint = CyberSteelLight, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "NO MATCHING FEED SECTIONS",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMutedGrey
                        )
                    }
                }
            } else {
                for (item in filteredItems) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                            .testTag("food_card_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = CyberSteelDark),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name.uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextWhiteHighContrast,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMutedGrey,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(CyberSteelMedium)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${item.calories} KCAL",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontSize = 9.sp
                                            )
                                        }
                                        if (item.allergens.isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .background(NeonCoralAlert.copy(alpha = 0.1f))
                                                    .border(0.5.dp, NeonCoralAlert.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "ALLERGY: ${item.allergens.joinToString(", ").uppercase()}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = NeonCoralAlert,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.width(16.dp))

                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .background(CyberSteelMedium, RoundedCornerShape(2.dp))
                                        .border(1.dp, NeonCyanSplash.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                                        .drawBehind {
                                            val step = 10.dp.toPx()
                                            for (x in 0 until (size.width / step).toInt()) {
                                                drawLine(
                                                    color = Color.White.copy(alpha = 0.05f),
                                                    start = Offset(x * step, 0f),
                                                    end = Offset(x * step, size.height)
                                                )
                                            }
                                            for (y in 0 until (size.height / step).toInt()) {
                                                drawLine(
                                                    color = Color.White.copy(alpha = 0.05f),
                                                    start = Offset(0f, y * step),
                                                    end = Offset(size.width, y * step)
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val fallbackIcon = when (item.category) {
                                        FoodCategory.BURGERS -> Icons.Default.SportsBar
                                        FoodCategory.FRIES -> Icons.Default.GridView
                                        FoodCategory.WRAPS -> Icons.Default.WrapText
                                        FoodCategory.DRINKS -> Icons.Default.LocalBar
                                        FoodCategory.DESSERTS -> Icons.Default.Cake
                                        FoodCategory.BUNDLES -> Icons.Default.ShoppingBag
                                    }
                                    Icon(
                                        imageVector = fallbackIcon,
                                        contentDescription = item.name,
                                        tint = NeonCyanSplash,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            Divider(color = CyberSteelMedium)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CyberSteelMedium.copy(alpha = 0.3f))
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "£${String.format(Locale.US, "%.2f", item.price)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 18.sp,
                                    color = NeonHighVisLime
                                )

                                CyberButton(
                                    onClick = { onConfigureItem(item.id) },
                                    text = "CONFIGURE",
                                    icon = Icons.Default.Settings,
                                    testTag = "configure_btn_${item.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 2. 🛠️ CUSTOMISATION ENGINE (DETAILS SCREEN) ---
@Composable
fun DetailsScreen(
    viewModel: QsrViewModel,
    itemId: String,
    menuItems: List<MenuItem>,
    onBackToMenu: () -> Unit
) {
    val menuItem = menuItems.find { it.id == itemId }
    if (menuItem == null) {
        onBackToMenu()
        return
    }

    val optionsList = remember(itemId) {
        menuItem.customOptions.map { it.copy() }.toMutableStateList()
    }
    
    var quantity by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSteelDark)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onBackToMenu() }
            ) {
                Icon(Icons.Default.ArrowBack, "back", tint = NeonHighVisLime)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "CONVEYOR RETURN",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonHighVisLime
                )
            }
            Text(
                "SYSTEM DETAILS ID: ${menuItem.id.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedGrey
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(CyberSteelDark)
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                    .drawBehind {
                        drawLine(
                            color = NeonHighVisLime.copy(alpha = 0.15f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = NeonHighVisLime.copy(alpha = 0.15f),
                            start = Offset(size.width, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 3f
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val catIcon = when (menuItem.category) {
                        FoodCategory.BURGERS -> Icons.Default.SportsBar
                        FoodCategory.FRIES -> Icons.Default.GridView
                        FoodCategory.WRAPS -> Icons.Default.WrapText
                        FoodCategory.DRINKS -> Icons.Default.LocalBar
                        FoodCategory.DESSERTS -> Icons.Default.Cake
                        FoodCategory.BUNDLES -> Icons.Default.ShoppingBag
                    }
                    Icon(catIcon, null, tint = NeonHighVisLime, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SCHEMATIC BREADBOARD CHASSIS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = menuItem.name.uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = TextWhiteHighContrast
            )
            Text(
                text = "CAL: ${menuItem.calories} KCAL // ALLERGEN CONSTRAINTS: ${if (menuItem.allergens.isEmpty()) "NONE" else menuItem.allergens.joinToString(", ").uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyanSplash
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = menuItem.description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhiteHighContrast
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "INDUSTRIAL CONFIG DETAILS",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (optionsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSteelDark)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "THIS ITEM FLUID ELEMENT IS STANDARDIZED. NO CUSTOM CHUTES.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedGrey
                    )
                }
            } else {
                optionsList.forEachIndexed { sIdx, option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(CyberSteelDark)
                            .border(0.5.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                            .clickable {
                                optionsList[sIdx] = option.copy(isSelected = !option.isSelected)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = option.isSelected,
                                onCheckedChange = { checked ->
                                    optionsList[sIdx] = option.copy(isSelected = checked ?: false)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = NeonHighVisLime,
                                    uncheckedColor = CyberSteelMedium,
                                    checkmarkColor = DarkOnNeonPrimary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = option.name.uppercase(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextWhiteHighContrast,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = option.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMutedGrey,
                                    fontSize = 9.sp
                                )
                            }
                        }
                        
                        Text(
                            text = if (option.price > 0) "+£${String.format(Locale.US, "%.2f", option.price)}" else "FREE",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (option.isSelected) NeonHighVisLime else TextMutedGrey
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSteelDark)
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DISPATCH COUNT",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextWhiteHighContrast
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (quantity > 1) quantity-- },
                        modifier = Modifier
                            .testTag("qty_minus")
                            .background(CyberSteelMedium, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Remove, "-", tint = Color.White)
                    }

                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = NeonHighVisLime,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    IconButton(
                        onClick = { quantity++ },
                        modifier = Modifier
                            .testTag("qty_plus")
                            .background(CyberSteelMedium, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Add, "+", tint = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val calculatedBasePrice = menuItem.price
            val extrasSum = optionsList.filter { it.isSelected }.sumOf { it.price }
            val unitPriceCalculated = calculatedBasePrice + extrasSum
            val finalPriceAndQuantity = unitPriceCalculated * quantity

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "METRIC SUM TOTAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedGrey
                    )
                    Text(
                        "£${String.format(Locale.US, "%.2f", finalPriceAndQuantity)}",
                        style = MaterialTheme.typography.displayMedium,
                        color = NeonCyanSplash,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                CyberButton(
                    onClick = {
                        viewModel.addItemToCart(menuItem, quantity, optionsList)
                        onBackToMenu()
                    },
                    text = "STAGE TO CONVEYOR",
                    icon = Icons.Default.Done,
                    modifier = Modifier.widthIn(min = 200.dp),
                    testTag = "stage_to_cart_btn"
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

// --- 3. 🛒 CART + CHECKOUT FLOW ---
@Composable
fun CartScreen(
    viewModel: QsrViewModel,
    cartItems: List<CartItemEntity>,
    selectedStore: Store,
    onCheckoutSuccess: (String) -> Unit
) {
    var isDelivery by remember { mutableStateOf(false) }
    var deliveryAddress by remember { mutableStateOf("") }
    var pointsToUseText by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf("CREDIT_CARD") }

    val loyaltyData by viewModel.loyaltyData.collectAsState(
        initial = LoyaltyEntity(pointsBalance = 240, totalSpend = 112.50, weeklyStreak = 4, ordersThisWeek = 3)
    )

    val cartSumTotal = cartItems.sumOf { it.price * it.quantity }
    val enteredPointsToRedeem = pointsToUseText.toIntOrNull() ?: 0
    val validPointsToRedeem = remember(enteredPointsToRedeem, loyaltyData.pointsBalance) {
        enteredPointsToRedeem.coerceIn(0, loyaltyData.pointsBalance)
    }
    val discountMoney = validPointsToRedeem * 0.05
    val finalSumCheckout = (cartSumTotal - discountMoney).coerceAtLeast(0.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
            .verticalScroll(rememberScrollState())
    ) {
        TelemetryBanner(selectedStore.name, selectedStore.queueStatus, selectedStore.prepTimeMinutes)

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "OPERATIONAL BUCKET",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyanSplash
            )
            Text(
                text = "CONVEYOR STAGING",
                style = MaterialTheme.typography.displayMedium,
                color = TextWhiteHighContrast
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ShoppingBag, null, tint = CyberSteelLight, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "STAGING CONVEYOR EMPTY",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextMutedGrey
                        )
                        Text(
                            text = "Awaiting food component feeds in menu selection",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedGrey
                        )
                    }
                }
            } else {
                for (item in cartItems) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                        colors = CardDefaults.cardColors(containerColor = CyberSteelDark),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name.uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextWhiteHighContrast,
                                        fontWeight = FontWeight.Bold
                                    )
                                    
                                    val dec = if (item.customizationsJson.isNotEmpty()) {
                                        val opts = JsonUtil.stringToCustomizationList(item.customizationsJson)
                                        opts.joinToString(", ") { it.name.uppercase() }
                                    } else ""

                                    if (dec.isNotEmpty()) {
                                        Text(
                                            text = "ADDITIONAL CHANNELS: $dec",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyanSplash,
                                            fontSize = 9.sp,
                                            lineHeight = 12.sp
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "UNIT CHARGE: £${String.format(Locale.US, "%.2f", item.price)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMutedGrey
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.removeFromCart(item.id) },
                                    modifier = Modifier.testTag("delete_${item.id}")
                                ) {
                                    Icon(Icons.Default.Delete, "Delete", tint = NeonCoralAlert)
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 8.dp), color = CyberSteelMedium)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewModel.updateCartQuantity(item.id, item.quantity - 1) },
                                        modifier = Modifier
                                            .testTag("qty_dec_${item.id}")
                                            .background(CyberSteelMedium, CircleShape)
                                            .size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, "-", tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                    Text(
                                        text = item.quantity.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NeonHighVisLime,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                    IconButton(
                                        onClick = { viewModel.updateCartQuantity(item.id, item.quantity + 1) },
                                        modifier = Modifier
                                            .testTag("qty_inc_${item.id}")
                                            .background(CyberSteelMedium, CircleShape)
                                            .size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Add, "+", tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }

                                Text(
                                    text = "£${String.format(Locale.US, "%.2f", item.price * item.quantity)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextWhiteHighContrast,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .background(CyberSteelDark)
                        .border(1.dp, NeonHighVisLime.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Recommend, null, tint = NeonHighVisLime, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "CONVEYER OPTIMIZATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonHighVisLime
                                )
                            }
                            Text(
                                "Add plant-derived friction-less Donuts (+£3.89)? Highly optimized calorie stack.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextWhiteHighContrast
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val donutItem = viewModel.repository.menuItems.find { it.id == "dessert_cronut" }
                                if (donutItem != null) {
                                    viewModel.addItemToCart(donutItem, 1, emptyList())
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonHighVisLime, contentColor = DarkOnNeonPrimary),
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier.testTag("upsell_add_btn")
                        ) {
                            Text("+ ADD", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DISPATCH AND DELIVERY VECTORS",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMutedGrey
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .testTag("vector_pickup")
                            .weight(1f)
                            .background(if (!isDelivery) NeonCyanSplash.copy(alpha = 0.1f) else CyberSteelDark)
                            .border(1.dp, if (!isDelivery) NeonCyanSplash else CyberSteelMedium, RoundedCornerShape(2.dp))
                            .clickable { isDelivery = false }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Store, "pickup", tint = if (!isDelivery) NeonCyanSplash else Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("KIOSK PICKUP", style = MaterialTheme.typography.labelSmall, color = if (!isDelivery) NeonCyanSplash else Color.White)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .testTag("vector_delivery")
                            .weight(1f)
                            .background(if (isDelivery) NeonCyanSplash.copy(alpha = 0.1f) else CyberSteelDark)
                            .border(1.dp, if (isDelivery) NeonCyanSplash else CyberSteelMedium, RoundedCornerShape(2.dp))
                            .clickable { isDelivery = true }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.DirectionsBike, "delivery", tint = if (isDelivery) NeonCyanSplash else Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("DRONE DISPATCH", style = MaterialTheme.typography.labelSmall, color = if (isDelivery) NeonCyanSplash else Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isDelivery) {
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        placeholder = { Text("ENTER GPS COORDINATES / LONDON SECTOR SEAT...", color = TextMutedGrey) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gps_address_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CyberSteelDark,
                            unfocusedContainerColor = CyberSteelDark,
                            focusedBorderColor = NeonCyanSplash,
                            unfocusedBorderColor = CyberSteelMedium,
                            focusedTextColor = Color.White
                        )
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberSteelDark)
                            .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "STAGING BRANCH: ${selectedStore.name.uppercase()} // COLLECT FROM OUTPASS SLIDE #7",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonHighVisLime
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSteelDark)
                        .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REWARDS BALANCE: ${loyaltyData.pointsBalance} PTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiquidGoldGlow
                        )
                        Text(
                            text = "Exchange points? (1 pt = £0.05 discount)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextWhiteHighContrast
                        )
                    }
                    OutlinedTextField(
                        value = pointsToUseText,
                        onValueChange = { pointsToUseText = it },
                        placeholder = { Text("0", color = TextMutedGrey) },
                        modifier = Modifier
                            .width(80.dp)
                            .testTag("loyalty_exchange_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LiquidGoldGlow,
                            unfocusedBorderColor = CyberSteelMedium,
                            focusedTextColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "CRYPTOGRAPHIC OR TOKEN PAYMENT",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMutedGrey
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val payments = listOf("CREDIT_CARD" to Icons.Default.CreditCard, "GOOGLE_PAY" to Icons.Default.Smartphone, "BITCOIN" to Icons.Default.CurrencyBitcoin)
                    for ((payMode, icon) in payments) {
                        val active = selectedPayment == payMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) LiquidGoldGlow.copy(alpha = 0.1f) else CyberSteelDark)
                                .border(1.dp, if (active) LiquidGoldGlow else CyberSteelMedium, RoundedCornerShape(2.dp))
                                .clickable { selectedPayment = payMode }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, null, tint = if (active) LiquidGoldGlow else Color.White)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(payMode.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = if (active) LiquidGoldGlow else Color.White, fontSize = 9.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("BUCKET LIST CHARGE", style = MaterialTheme.typography.bodyMedium, color = TextMutedGrey)
                    Text("£${String.format(Locale.US, "%.2f", cartSumTotal)}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
                if (discountMoney > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("REWARD EXCHANCE DOCKS", style = MaterialTheme.typography.bodyMedium, color = LiquidGoldGlow)
                        Text("-£${String.format(Locale.US, "%.2f", discountMoney)}", style = MaterialTheme.typography.bodyMedium, color = LiquidGoldGlow)
                    }
                }
                Divider(modifier = Modifier.padding(vertical = 12.dp), color = CyberSteelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("DISPATCH TOTAL SUM", style = MaterialTheme.typography.titleLarge, color = TextWhiteHighContrast)
                    Text(
                        text = "£${String.format(Locale.US, "%.2f", finalSumCheckout)}",
                        style = MaterialTheme.typography.displayMedium,
                        color = NeonCyanSplash,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                CyberButton(
                    onClick = {
                        viewModel.handleCheckout(
                            isDelivery = isDelivery,
                            address = if (isDelivery) deliveryAddress else "Self-Staging Chute #3",
                            paymentMethod = selectedPayment,
                            pointsUsed = validPointsToRedeem,
                            onSuccess = { orderId ->
                                onCheckoutSuccess(orderId)
                            }
                        )
                    },
                    text = "TRANSMIT ORDER DISPATCH",
                    icon = Icons.Default.Send,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonHighVisLime, contentColor = DarkOnNeonPrimary),
                    testTag = "checkout_transmit_btn"
                )

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

// --- 4. 🚴 LIVE ORDER TRACKING ---
@Composable
fun LiveTrackingScreen(
    viewModel: QsrViewModel,
    orderId: String,
    onBackToMenu: () -> Unit
) {
    val orders by viewModel.allOrders.collectAsState(initial = emptyList())
    val activeOrder = orders.find { it.id == orderId }
    val simulatedDriver by viewModel.simulatedDriver.collectAsState()

    if (activeOrder == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CyberMatteBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("DISPATCH NODE NOT FOUND ($orderId)", style = MaterialTheme.typography.labelLarge, color = NeonCoralAlert)
                Spacer(modifier = Modifier.height(12.dp))
                CyberButton(onClick = onBackToMenu, text = "Return to Core Selection")
            }
        }
        return
    }

    val currentEnum = try {
        OrderState.valueOf(activeOrder.status)
    } catch (e: Exception) {
        if (activeOrder.status.contains("COLLECT")) OrderState.READY else OrderState.RECEIVED
    }

    val stateList = OrderState.values()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSteelDark)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackToMenu) {
                Icon(Icons.Default.Close, null, tint = NeonHighVisLime)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "DISPATCH RADAR // ID: ${activeOrder.id}",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyanSplash
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonHighVisLime, RoundedCornerShape(2.dp))
                    .testTag("tracking_header_card"),
                colors = CardDefaults.cardColors(containerColor = CyberSteelDark),
                shape = RoundedCornerShape(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TELEMETRY CHANNEL FLOW", style = MaterialTheme.typography.labelSmall, color = TextMutedGrey)
                            Text(
                                text = currentEnum.label,
                                style = MaterialTheme.typography.displayMedium,
                                color = NeonHighVisLime,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(NeonHighVisLime.copy(alpha = 0.15f))
                                .border(1.dp, NeonHighVisLime, RoundedCornerShape(2.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (activeOrder.prepTimeRemaining > 0) "${activeOrder.prepTimeRemaining} MIN ETA" else "READY",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonHighVisLime
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "POS Node Description: ${currentEnum.description}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhiteHighContrast
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "PRODUCTION LINE CONVEYOR MATRIX",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSteelDark)
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                    .padding(16.dp)
            ) {
                stateList.forEachIndexed { idx, state ->
                    val isPast = idx < currentEnum.ordinal
                    val isCurrent = idx == currentEnum.ordinal

                    val nodeColor = when {
                        isPast -> NeonHighVisLime
                        isCurrent -> NeonCyanSplash
                        else -> CyberSteelMedium
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(nodeColor)
                                .border(
                                    width = 2.dp,
                                    color = if (isCurrent) Color.White else Color.Transparent,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPast) {
                                Icon(Icons.Default.Check, null, tint = DarkOnNeonPrimary, modifier = Modifier.size(14.dp))
                            } else {
                                Text(
                                    text = (idx + 1).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) DarkOnNeonPrimary else TextMutedGrey,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = state.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) NeonCyanSplash else (if (isPast) NeonHighVisLime else TextMutedGrey),
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                            if (isCurrent) {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    color = NeonCyanSplash,
                                    trackColor = CyberSteelMedium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (activeOrder.isDelivery && currentEnum == OrderState.DISPATCHED) {
                Text(
                    text = "AEROSWIFT DRONE RADAR FEED",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMutedGrey,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NeonCyanSplash, RoundedCornerShape(2.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SatelliteAlt, null, tint = NeonCyanSplash, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = simulatedDriver?.vehicle ?: "DRONE ACTIVE SCAN...",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextWhiteHighContrast,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "PILOT ID: ${simulatedDriver?.name ?: "Drone Node 401"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMutedGrey
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .background(NeonCyanSplash.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${simulatedDriver?.etaMinutes ?: 4}M ETA",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyanSplash
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(Color.Black)
                                .border(0.5.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                                .drawBehind {
                                    drawCircle(
                                        color = NeonCyanSplash.copy(alpha = 0.15f),
                                        radius = size.height / 1f,
                                        center = Offset(size.width / 2, size.height / 2),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                                    )
                                    drawCircle(
                                        color = NeonCyanSplash.copy(alpha = 0.1f),
                                        radius = size.height / 2f,
                                        center = Offset(size.width / 2, size.height / 2),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                                    )
                                    drawLine(
                                        color = CyberSteelMedium,
                                        start = Offset(0f, size.height / 2),
                                        end = Offset(size.width, size.height / 2)
                                    )
                                    drawLine(
                                        color = CyberSteelMedium,
                                        start = Offset(size.width / 2, 0f),
                                        end = Offset(size.width / 2, size.height)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            val pulseAnim = rememberInfiniteTransition("driver_pulse")
                            val driverGlowSize by pulseAnim.animateFloat(
                                initialValue = 8f,
                                targetValue = 20f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(800, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "driver_pulse"
                            )

                            Box(
                                modifier = Modifier
                                    .size(driverGlowSize.dp)
                                    .background(NeonCyanSplash.copy(alpha = 0.3f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Navigation,
                                    contentDescription = "drone pos",
                                    tint = NeonCyanSplash,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "ESTIMATED TELEMETRY: POS AT SEC 4, COORD [${String.format(Locale.US, "%.5f", simulatedDriver?.latitude ?: 51.5074)}, ${String.format(Locale.US, "%.5f", simulatedDriver?.longitude ?: -0.1278)}]",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedGrey
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DISPATCH COMPONENT RECEIPT",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "METRICATION SUM: £${String.format(Locale.US, "%.2f", activeOrder.totalPrice)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonHighVisLime
                    )
                    Text(
                        text = "EARNED SYSTEM REWARD CREDITS: +${activeOrder.loyaltyPointsEarned} PTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = LiquidGoldGlow
                    )
                    Text(
                        text = "DESTINATION SECTOR NODE: ${activeOrder.deliveryAddressOrSeat.uppercase()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhiteHighContrast,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

// --- 5. 🏪 STORE LOCATOR SYSTEM ---
@Composable
fun StoreLocatorScreen(
    viewModel: QsrViewModel,
    stores: List<Store>,
    selectedStore: Store,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSteelDark)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = NeonHighVisLime) }
            Spacer(modifier = Modifier.width(8.dp))
            Text("STORE CHASSIS Docks", style = MaterialTheme.typography.displayMedium, color = TextWhiteHighContrast)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "SELECT NEAREST TERMINAL FOR STAGING COMPONENT SPEED",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            for (store in stores) {
                val isSelected = selectedStore.id == store.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .border(
                            1.dp,
                            if (isSelected) NeonHighVisLime else CyberSteelMedium,
                            RoundedCornerShape(2.dp)
                        )
                        .clickable { viewModel.selectStore(store) }
                        .testTag("store_card_${store.id}"),
                    colors = CardDefaults.cardColors(containerColor = CyberSteelDark),
                    shape = RoundedCornerShape(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = store.name.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextWhiteHighContrast,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (store.queueStatus == "PEAK SURGE") NeonCoralAlert.copy(alpha = 0.15f)
                                        else NeonHighVisLime.copy(alpha = 0.15f)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = store.queueStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (store.queueStatus == "PEAK SURGE") NeonCoralAlert else NeonHighVisLime
                                )
                            }
                        }

                        Text(
                            text = store.address,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedGrey,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = CyberSteelMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row {
                                Icon(Icons.Default.LocationOn, null, tint = NeonCyanSplash, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${store.distanceKm} KM VECTOR DIST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyanSplash
                                )
                            }

                            Row {
                                Text("EST PREP: ", style = MaterialTheme.typography.labelSmall, color = TextMutedGrey)
                                Text("${store.prepTimeMinutes} MIN", style = MaterialTheme.typography.labelSmall, color = NeonHighVisLime, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 6. 🧾 LOYALTY + REWARDS SYSTEM ---
@Composable
fun LoyaltyScreen(
    viewModel: QsrViewModel,
    rewards: List<LoyaltyReward>,
    onBack: () -> Unit
) {
    val loyaltyData by viewModel.loyaltyData.collectAsState(
        initial = LoyaltyEntity(pointsBalance = 240, totalSpend = 112.50, weeklyStreak = 4, ordersThisWeek = 3)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSteelDark)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = NeonHighVisLime) }
            Spacer(modifier = Modifier.width(8.dp))
            Text("LOYALTY DOCKS", style = MaterialTheme.typography.displayMedium, color = TextWhiteHighContrast)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSteelDark)
                    .border(1.dp, LiquidGoldGlow, RoundedCornerShape(2.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Stars, null, tint = LiquidGoldGlow, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "SYSTEM ACCREDITATION BALANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedGrey
                    )
                    Text(
                        text = "${loyaltyData.pointsBalance} PTS",
                        style = MaterialTheme.typography.displayLarge,
                        color = LiquidGoldGlow,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "VALUED DISPATCH STREAK VALUE: £${String.format(Locale.US, "%.2f", loyaltyData.pointsBalance * 0.05)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyanSplash
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "WEEKLY RELIABILITY DISPATCH STREAKS",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "COMMERCE SPEED STREAKS: ${loyaltyData.weeklyStreak} WEEKS",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextWhiteHighContrast,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Lunches consumed inside current operational cycle: ${loyaltyData.ordersThisWeek}/5 this week",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMutedGrey
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { (loyaltyData.ordersThisWeek / 5f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = LiquidGoldGlow,
                        trackColor = CyberSteelMedium,
                        strokeCap = StrokeCap.Round
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Earn streak rewards of +100 bonus points upon completion",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "ACCREDITATION REDEMPTION TERMINAL",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey
            )
            Spacer(modifier = Modifier.height(8.dp))

            for (reward in rewards) {
                val isAfford = loyaltyData.pointsBalance >= reward.pointsNeeded
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .border(
                            1.dp,
                            if (isAfford) LiquidGoldGlow else CyberSteelMedium,
                            RoundedCornerShape(2.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reward.title.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isAfford) LiquidGoldGlow else TextWhiteHighContrast,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = reward.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMutedGrey
                            )
                            Text(
                                text = "REQUIREMENT COST: ${reward.pointsNeeded} PTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAfford) LiquidGoldGlow else TextMutedGrey,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(if (isAfford) LiquidGoldGlow.copy(alpha = 0.15f) else CyberSteelMedium)
                                .border(1.dp, if (isAfford) LiquidGoldGlow else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isAfford) "UNLOCKABLE" else "LOCKED",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAfford) LiquidGoldGlow else TextMutedGrey
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- 7. BAR CUSTOMER PROFILE SYSTEM ---
@Composable
fun ProfileScreen(
    viewModel: QsrViewModel,
    menuItems: List<MenuItem>,
    onBack: () -> Unit
) {
    val loyaltyData by viewModel.loyaltyData.collectAsState(
        initial = LoyaltyEntity(pointsBalance = 240, totalSpend = 112.50, weeklyStreak = 4, ordersThisWeek = 3)
    )

    val ordersList by viewModel.allOrders.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSteelDark)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = NeonHighVisLime) }
            Spacer(modifier = Modifier.width(8.dp))
            Text("PILOT DOSSIER PROFILE", style = MaterialTheme.typography.displayMedium, color = TextWhiteHighContrast)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("AEROBITE PILOT ACCESS", style = MaterialTheme.typography.labelSmall, color = NeonCyanSplash)
                            Text("TOM@AHYX.ORG", style = MaterialTheme.typography.titleLarge, color = TextWhiteHighContrast, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .background(NeonCyanSplash.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("SECTOR PILOT", style = MaterialTheme.typography.labelSmall, color = NeonCyanSplash)
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CyberSteelMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TOTAL LIFETIME INTAKES", style = MaterialTheme.typography.labelSmall, color = TextMutedGrey)
                            Text("£${String.format(Locale.US, "%.2f", loyaltyData.totalSpend)}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("TOTAL ACCUMULATED POINTS", style = MaterialTheme.typography.labelSmall, color = TextMutedGrey)
                            Text("${loyaltyData.pointsBalance} PTS", style = MaterialTheme.typography.titleMedium, color = LiquidGoldGlow)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "THE REPEAT REGULAR INTAKE",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey
            )
            Spacer(modifier = Modifier.height(8.dp))

            val prevOrder = ordersList.firstOrNull()
            if (prevOrder != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NeonHighVisLime, RoundedCornerShape(2.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "PREVIOUS INT-CHAS: #${prevOrder.id}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonHighVisLime
                        )
                        Text(
                            text = "A complete stack of item configuration is staged in Pos Node memory. Tap re-stage below to instantly replace cart elements.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextWhiteHighContrast
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        CyberButton(
                            onClick = {
                                viewModel.clearCartItems()
                                val target = menuItems.find { it.id == "burger_iron" }
                                if (target != null) {
                                    viewModel.addItemToCart(target, 1, target.customOptions)
                                }
                            },
                            text = "ONE-TAP RE-STAGE TO BUCKET",
                            icon = Icons.Default.Autorenew,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "reorder_regular_btn"
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSteelDark)
                        .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                        .padding(24.dp)
                ) {
                    Text(
                        "No history order records registered on current workspace node.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMutedGrey,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "COMMERCE HISTORICAL RECEIPTS",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (ordersList.isEmpty()) {
                Text(
                    "Receipt queue empty.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMutedGrey,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                for (order in ordersList) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                        colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RECEIPT #${order.id}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyanSplash
                                )
                                Text(
                                    text = order.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonHighVisLime
                                )
                            }
                            Text(
                                text = "STAGED TIME: ${SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(order.timestamp))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedGrey
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DISPATCH MODE: ${if (order.isDelivery) "DRONE" else "KIOSK"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextWhiteHighContrast
                                )
                                Text(
                                    text = "£${String.format(Locale.US, "%.2f", order.totalPrice)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonHighVisLime
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 8. 📊 ADMIN + RESTAURANT DASHBOARD ---
@Composable
fun AdminConsoleScreen(
    viewModel: QsrViewModel,
    onBack: () -> Unit
) {
    val ordersList by viewModel.allOrders.collectAsState(initial = emptyList())
    val loyaltyData by viewModel.loyaltyData.collectAsState(
        initial = LoyaltyEntity(pointsBalance = 240, totalSpend = 112.50, weeklyStreak = 4, ordersThisWeek = 3)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSteelDark)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = NeonHighVisLime) }
            Spacer(modifier = Modifier.width(8.dp))
            Text("ADMIN OPERATIONS NODE", style = MaterialTheme.typography.displayMedium, color = TextWhiteHighContrast)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "RESTAURANT PROFITABILITY AND LINE DELAY ANALYSIS",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyanSplash,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("TOTAL POS DISPATCHES", style = MaterialTheme.typography.labelSmall, color = TextMutedGrey)
                        Text("${ordersList.size}", style = MaterialTheme.typography.displayMedium, color = NeonHighVisLime, fontWeight = FontWeight.ExtraBold)
                    }
                }
                
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("SIMULATED CASH GAIN", style = MaterialTheme.typography.labelSmall, color = TextMutedGrey)
                        Text(
                            text = "£${String.format(Locale.US, "%.2f", ordersList.sumOf { it.totalPrice })}",
                            style = MaterialTheme.typography.displayMedium,
                            color = NeonHighVisLime,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PEAK CONVEYER CAPACITY LOAD CHUTES",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color.Black)
                    .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text("LINE EFFICIENCY: CONSTANT 98.7% // CHUTE 4 SECURED", style = MaterialTheme.typography.labelSmall, color = NeonCyanSplash)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val heights = listOf(0.2f, 0.4f, 0.85f, 0.95f, 0.65f, 0.3f, 0.15f)
                        val slots = listOf("08:00", "11:00", "13:00", "15:00", "18:00", "20:00", "22:00")
                        heights.forEachIndexed { i, height ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .fillMaxHeight(height)
                                        .background(NeonHighVisLime)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(slots[i], style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = TextMutedGrey)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SIMULAR SPACE ADJUSTMENTS",
                style = MaterialTheme.typography.labelLarge,
                color = TextMutedGrey
            )
            Spacer(modifier = Modifier.height(8.dp))

            CyberButton(
                onClick = { viewModel.clearHistory() },
                text = "CLEAR ALL HISTORICAL POS LOGS",
                icon = Icons.Default.DeleteForever,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCoralAlert, contentColor = Color.White),
                testTag = "admin_clear_history"
            )

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

// --- 9. 🍳 KITCHEN OPERATIONS MONITOR PANEL ---
@Composable
fun KitchenMonitorScreen(
    viewModel: QsrViewModel,
    onBack: () -> Unit
) {
    val ordersList by viewModel.allOrders.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberMatteBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSteelDark)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = NeonHighVisLime) }
                Spacer(modifier = Modifier.width(8.dp))
                Text("KITCHEN CONVEYER MATRIX", style = MaterialTheme.typography.displayMedium, color = TextWhiteHighContrast)
            }
            Box(
                modifier = Modifier
                    .background(NeonHighVisLime.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                val pending = ordersList.filter { it.status != "READY" && it.status != "DELIVERED" && it.status != "DISPATCHED" }.size
                Text("PENDING FEEDS: $pending", style = MaterialTheme.typography.labelLarge, color = NeonHighVisLime)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val nonDelivered = ordersList.filter { it.status != "DELIVERED" }
            if (nonDelivered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("KITCHEN QUEUE TRANQUIL // NO PENDING CHASSIS COMPONENT FEEDS", style = MaterialTheme.typography.labelMedium, color = TextMutedGrey)
                    }
                }
            } else {
                items(nonDelivered) { order ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberSteelMedium, RoundedCornerShape(2.dp))
                            .testTag("kitchen_order_card_${order.id}"),
                        colors = CardDefaults.cardColors(containerColor = CyberSteelDark)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "ORDER ID: ${order.id}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextWhiteHighContrast,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "DISPATCH TYPE: ${if (order.isDelivery) "DRONE DISPATCH" else "SELF-COLLECT CHUTE"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyanSplash
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(NeonHighVisLime.copy(alpha = 0.15f))
                                        .border(1.dp, NeonHighVisLime, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = order.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonHighVisLime
                                    )
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = CyberSteelMedium)

                            Text(
                                text = "STAGED COMPONENTS:",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedGrey
                            )
                            
                            val cartItemsList = try {
                                JsonUtil.stringToCartItemList(order.itemsJson)
                            } catch (e: Exception) {
                                emptyList()
                            }

                            // Standard Kotlin for loop inside Compose container avoids type alias Lambda compile context issues
                            for (cItem in cartItemsList) {
                                val extras = if (cItem.customizationsJson.isNotEmpty()) {
                                    try {
                                        val opts = JsonUtil.stringToCustomizationList(cItem.customizationsJson)
                                        " [+ " + opts.joinToString(", ") { it.name.uppercase() } + "]"
                                    } catch (e: Exception) {
                                        ""
                                    }
                                } else ""
                                Text(
                                    text = "  ⤇ ${cItem.quantity}x ${cItem.name.uppercase()}$extras",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "STATION MANIPULATION CONTROLS:",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMutedGrey,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val states = listOf(OrderState.PREPARING, OrderState.COOKING, OrderState.PACKING, OrderState.READY)
                                for (st in states) {
                                    val isCurrent = order.status == st.name
                                    Button(
                                        onClick = { viewModel.updateOrderStateAdmin(order.id, st.name) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isCurrent) NeonCyanSplash else CyberSteelMedium,
                                            contentColor = if (isCurrent) DarkOnNeonPrimary else Color.White
                                        ),
                                        shape = RoundedCornerShape(2.dp),
                                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)
                                    ) {
                                        Text(st.name, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
