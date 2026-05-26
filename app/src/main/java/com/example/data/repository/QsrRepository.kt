package com.example.data.repository

import com.example.data.db.*
import com.example.data.model.*
import com.example.data.util.JsonUtil
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.random.Random

class QsrRepository(
    private val cartDao: CartDao,
    private val orderDao: OrderDao,
    private val loyaltyDao: LoyaltyDao
) {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // --- STATIC DATA ---

    val menuItems = listOf(
        MenuItem(
            id = "burger_iron",
            name = "Ironclad Double Beef",
            description = "Double premium aged beef, dual sheets of high-melt cheddar, industrial neon-pickle relish, toasted brioche bun, and signature Iron-Sauce.",
            price = 8.99,
            category = FoodCategory.BURGERS,
            calories = 720,
            allergens = listOf("Gluten", "Dairy", "Mustard"),
            imageUrl = "burger_iron",
            customOptions = listOf(
                CustomizationOption("Double Beef", 2.50, "Toppings"),
                CustomizationOption("Extra Cheddar", 0.80, "Toppings"),
                CustomizationOption("No Onions", 0.00, "Toppings"),
                CustomizationOption("Gluten-Free Bun", 0.80, "Bun"),
                CustomizationOption("Lettuce Wrap Style", 0.00, "Bun"),
                CustomizationOption("Iron-Sauce Extra", 0.00, "Sauces"),
                CustomizationOption("Electric AI Mustard", 0.00, "Sauces")
            )
        ),
        MenuItem(
            id = "burger_synth",
            name = "Synth-Protein Classic",
            description = "Crispy plant-based protein patty, fresh leaf lettuce, heirloom tomato, cyber ketchup, and high-tensile vegan garlic mayo.",
            price = 7.99,
            category = FoodCategory.BURGERS,
            calories = 510,
            allergens = listOf("Gluten", "Soy"),
            imageUrl = "burger_synth",
            customOptions = listOf(
                CustomizationOption("Extra Patty", 2.00, "Toppings"),
                CustomizationOption("No Onions", 0.00, "Toppings"),
                CustomizationOption("Spicy Jalapeños", 0.50, "Toppings"),
                CustomizationOption("Charcoal Glow Bun", 0.50, "Bun"),
                CustomizationOption("Hot Lava Dust Spice", 0.30, "Sauces")
            )
        ),
        MenuItem(
            id = "fries_sector7",
            name = "Sector 7 Rosemary Fries",
            description = "Pristine, double-fried skin-on potatoes dusted with premium rosemary leaf particles, cyber-smoked salt, and neon garlic spray.",
            price = 3.49,
            category = FoodCategory.FRIES,
            calories = 340,
            allergens = emptyList(),
            imageUrl = "fries_sector7",
            customOptions = listOf(
                CustomizationOption("Upgrade to Giant Size", 1.00, "Upgrades"),
                CustomizationOption("Felt Cheese Drizzle", 0.80, "Toppings"),
                CustomizationOption("Cyber Ketchup Pot", 0.00, "Sauces"),
                CustomizationOption("Hot Lava Gravy Cup", 0.60, "Sauces")
            )
        ),
        MenuItem(
            id = "fries_lava",
            name = "Lava Melt Fries",
            description = "Fries loaded with hyper-molten cheddar, caramelized onion relish, crispy bacon bits, and electric pepper splash.",
            price = 4.99,
            category = FoodCategory.FRIES,
            calories = 580,
            allergens = listOf("Dairy"),
            imageUrl = "fries_lava",
            customOptions = listOf(
                CustomizationOption("Extra Loaded Cheese", 1.00, "Toppings"),
                CustomizationOption("Add Chive Specs", 0.00, "Toppings")
            )
        ),
        MenuItem(
            id = "wrap_cyber",
            name = "Cyberwrap Protein Fuel",
            description = "Grilled free-range chicken breast, heavy avocado mash, iron-dressing, leaf spinach, and tomato folded inside a high-vis wheat warp.",
            price = 7.49,
            category = FoodCategory.WRAPS,
            calories = 450,
            allergens = listOf("Gluten"),
            imageUrl = "wrap_cyber",
            customOptions = listOf(
                CustomizationOption("Double Chicken", 2.20, "Toppings"),
                CustomizationOption("Pepper Jack Cheese", 0.60, "Toppings"),
                CustomizationOption("Sriracha Infusion", 0.00, "Sauces")
            )
        ),
        MenuItem(
            id = "drink_neon",
            name = "Neon Shake (Electrolime)",
            description = "High-vis creamy lime and vanilla thick-shake topped with cracking pop-candy bits that dissolve with kinetic fizz.",
            price = 4.29,
            category = FoodCategory.DRINKS,
            calories = 410,
            allergens = listOf("Dairy"),
            imageUrl = "drink_neon",
            customOptions = listOf(
                CustomizationOption("Soy-Milk Blend", 0.40, "Upgrades"),
                CustomizationOption("Extra Fizz Candy", 0.30, "Toppings")
            )
        ),
        MenuItem(
            id = "drink_nitro",
            name = "Nitro Cold Brew Fuel",
            description = "Direct-infused pressurized espresso, served ice cold with cascading micro-bubbles for instant mechanical alertness.",
            price = 3.99,
            category = FoodCategory.DRINKS,
            calories = 5,
            allergens = emptyList(),
            imageUrl = "drink_nitro",
            customOptions = listOf(
                CustomizationOption("Vanilla Cyber-Syrup", 0.40, "Sauces"),
                CustomizationOption("Oat Foam Float", 0.50, "Upgrades")
            )
        ),
        MenuItem(
            id = "dessert_cronut",
            name = "Frictionless Cronut",
            description = "Multi-layered hybrid pastry glazed in electric pink sugar-shell. Engineered for zero chewing resistance.",
            price = 3.89,
            category = FoodCategory.DESSERTS,
            calories = 380,
            allergens = listOf("Gluten", "Dairy", "Eggs"),
            imageUrl = "dessert_cronut",
            customOptions = emptyList()
        ),
        MenuItem(
            id = "bundle_speed",
            name = "Speed-Of-Service Feast",
            description = "The ultimate high-throughput bundle. Includes Ironclad Double Beef Burger, Sector 7 Fries, choice of Neon Shake, and a complimentary Cronut.",
            price = 14.49,
            category = FoodCategory.BUNDLES,
            calories = 1250,
            allergens = listOf("Gluten", "Dairy", "Eggs", "Mustard"),
            imageUrl = "bundle_speed",
            customOptions = listOf(
                CustomizationOption("Gigantic Upgrade (All)", 2.00, "Upgrades"),
                CustomizationOption("Substitute Nitro Brew", 0.00, "Upgrades")
            )
        )
    )

    val stores = listOf(
        Store("st_canary", "AeroBite Canary Wharf", "Platform E, Cabot Square, London", "LOW WAIT", 8, true, 0.4, 3),
        Store("st_shoreditch", "AeroBite Shoreditch Hub", "Silicon Yard, Great Eastern St, London", "PEAK SURGE", 18, true, 2.1, 14),
        Store("st_soho", "AeroBite Soho Kiosk", "Neon Passage, Wardour St, London", "MEDIUM LOAD", 12, true, 3.8, 8),
        Store("st_city", "AeroBite City Terminal", "Fenchurch Concourse, London", "LOW WAIT", 6, true, 1.2, 2)
    )

    val rewards = listOf(
        LoyaltyReward("rw_shake", "Free Neon Shake", 150, "Thick popping-candy infused electrolime shake.", "Free shake voucher (150 pts)", false),
        LoyaltyReward("rw_burger", "Free Ironclad Burger", 400, "Our flagship double beef patty master-plate.", "Free burger voucher (400 pts)", false),
        LoyaltyReward("rw_feast", "Free Speed Feast Bundle", 800, "Premium complete operating meal pack.", "Free complete meal (800 pts)", false)
    )

    // --- REPLAY/SIMULATION FLOWS FOR DRIVER TELEMETRY ---

    private val _simulatedDriver = MutableStateFlow<Driver?>(null)
    val simulatedDriver: StateFlow<Driver?> = _simulatedDriver.asStateFlow()

    // --- SELECTION STATES FOR LOCAL STORES ---

    private val _selectedStore = MutableStateFlow(stores[0])
    val selectedStore: StateFlow<Store> = _selectedStore.asStateFlow()

    fun selectStore(store: Store) {
        _selectedStore.value = store
    }

    // --- DATABASE FLOWS ---

    val cartItems: Flow<List<CartItemEntity>> = cartDao.getCartItems()
    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val loyaltyData: Flow<LoyaltyEntity> = loyaltyDao.getLoyalty()
        .map { it ?: LoyaltyEntity(pointsBalance = 240, totalSpend = 112.50, weeklyStreak = 4, ordersThisWeek = 3) }

    // --- CART MANIPULATION ---

    suspend fun addToCart(menuItem: MenuItem, quantity: Int, customizations: List<CustomizationOption>) = withContext(Dispatchers.IO) {
        val finalUnitPrice = menuItem.price + customizations.filter { it.isSelected }.sumOf { it.price }
        val item = CartItemEntity(
            menuItemId = menuItem.id,
            name = menuItem.name,
            price = finalUnitPrice,
            quantity = quantity,
            imageUrl = menuItem.imageUrl,
            category = menuItem.category.name,
            customizationsJson = JsonUtil.customizationListToString(customizations.filter { it.isSelected })
        )
        cartDao.insertCartItem(item)
    }

    suspend fun updateCartQuantity(cartItemId: Int, newQty: Int) = withContext(Dispatchers.IO) {
        if (newQty <= 0) {
            cartDao.deleteCartItem(cartItemId)
        } else {
            val list = cartDao.getCartItems().first()
            val existing = list.find { it.id == cartItemId }
            if (existing != null) {
                cartDao.insertCartItem(existing.copy(quantity = newQty))
            }
        }
    }

    suspend fun removeFromCart(cartItemId: Int) = withContext(Dispatchers.IO) {
        cartDao.deleteCartItem(cartItemId)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        cartDao.clearCart()
    }

    // --- CHECKOUT & LINETIME KITCHEN PIPELINE SIMULATOR ---

    suspend fun checkout(
        isDelivery: Boolean,
        addressSearch: String,
        selectedPaymentMethod: String,
        discountPointsToUse: Int = 0
    ): OrderEntity = withContext(Dispatchers.IO) {
        val currentCart = cartDao.getCartItems().first()
        require(currentCart.isNotEmpty()) { "Cart is empty" }

        val currentLoyalty = loyaltyData.first()
        val cartTotal = currentCart.sumOf { it.price * it.quantity }
        val finalPrice = (cartTotal - (discountPointsToUse * 0.05)).coerceAtLeast(0.0)

        val earnedPoints = (finalPrice * 10).toInt()
        val newLoyalty = LoyaltyEntity(
            pointsBalance = (currentLoyalty.pointsBalance - discountPointsToUse + earnedPoints).coerceAtLeast(0),
            totalSpend = currentLoyalty.totalSpend + finalPrice,
            weeklyStreak = if (currentLoyalty.ordersThisWeek >= 4) currentLoyalty.weeklyStreak + 1 else currentLoyalty.weeklyStreak,
            ordersThisWeek = currentLoyalty.ordersThisWeek + 1
        )
        loyaltyDao.saveLoyalty(newLoyalty)

        val orderNum = Random.nextInt(1000, 9999)
        val orderId = "AB-$orderNum"
        
        val order = OrderEntity(
            id = orderId,
            timestamp = System.currentTimeMillis(),
            itemsJson = JsonUtil.cartItemListToString(currentCart),
            totalPrice = finalPrice,
            status = OrderState.RECEIVED.name,
            storeName = _selectedStore.value.name,
            isDelivery = isDelivery,
            deliveryAddressOrSeat = if (addressSearch.isEmpty()) (if (isDelivery) "Zone 4, Sector B" else "Self-Staging Chute #3") else addressSearch,
            prepTimeRemaining = _selectedStore.value.prepTimeMinutes,
            loyaltyPointsEarned = earnedPoints,
            driverId = if (isDelivery) "driver_drone_${Random.nextInt(500)}" else null
        )

        orderDao.insertOrder(order)
        cartDao.clearCart()

        // Launch simulation thread to mimic production conveyor updates!
        triggerKitchenSimulation(orderId, isDelivery)

        return@withContext order
    }

    private fun triggerKitchenSimulation(orderId: String, isDelivery: Boolean) {
        scope.launch {
            val timeline = if (isDelivery) {
                listOf(
                    Pair(OrderState.RECEIVED, 5000L),
                    Pair(OrderState.PREPARING, 8000L),
                    Pair(OrderState.COOKING, 10000L),
                    Pair(OrderState.PACKING, 6000L),
                    Pair(OrderState.READY, 4000L),
                    Pair(OrderState.DISPATCHED, 12000L)
                )
            } else {
                listOf(
                    Pair(OrderState.RECEIVED, 4000L),
                    Pair(OrderState.PREPARING, 6000L),
                    Pair(OrderState.COOKING, 8000L),
                    Pair(OrderState.PACKING, 5000L),
                    Pair(OrderState.READY, 3000L)
                )
            }

            var minutesLeft = if (isDelivery) _selectedStore.value.prepTimeMinutes + 5 else _selectedStore.value.prepTimeMinutes

            for (step in timeline) {
                delay(step.second)
                val state = step.first
                minutesLeft = (minutesLeft - (minutesLeft / (timeline.size - timeline.indexOf(step)))).coerceAtLeast(1)
                
                orderDao.updateOrderState(orderId, state.name, if (state == OrderState.READY || state == OrderState.DISPATCHED) 0 else minutesLeft)

                if (state == OrderState.DISPATCHED && isDelivery) {
                    simulateDriverDispatch()
                }
            }
        }
    }

    private fun simulateDriverDispatch() {
        scope.launch {
            val vehicles = listOf("Drone AeroX-4", "AeroSwift E-Bike", "Drone Patrol S-20", "Swift Moto R-8")
            var lat = 51.5074
            var lon = -0.1278
            for (i in 1..5) {
                delay(4000L)
                lat += (Random.nextDouble() - 0.5) * 0.005
                lon += (Random.nextDouble() - 0.5) * 0.005
                _simulatedDriver.value = Driver(
                    id = "dr_098",
                    name = "Rider #109 (Conforming)",
                    phone = "+44 7700 900077",
                    vehicle = vehicles.random(),
                    latitude = lat,
                    longitude = lon,
                    etaMinutes = 5 - i
                )
            }
        }
    }

    // --- MANUAL RESTAURANT / KITCHEN ADMISTATIVE ACTIONS ---

    suspend fun adminUpdateOrderState(orderId: String, newState: String) = withContext(Dispatchers.IO) {
        val target = orderDao.getOrderById(orderId)
        if (target != null) {
            val remMinutes = if (newState == OrderState.READY.name || newState == OrderState.DISPATCHED.name) 0 else 5
            orderDao.insertOrder(target.copy(status = newState, prepTimeRemaining = remMinutes))
        }
    }

    suspend fun clearAllHistoricalOrders() = withContext(Dispatchers.IO) {
        orderDao.clearAllOrders()
    }
}
