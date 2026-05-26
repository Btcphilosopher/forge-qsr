package com.example.data.model

enum class FoodCategory(val displayName: String, val iconName: String) {
    BURGERS("Burgers", "sports_bar"),
    FRIES("Fries", "grid_view"),
    WRAPS("Wraps", "wrap_text"),
    DRINKS("Drinks", "local_bar"),
    DESSERTS("Desserts", "cake"),
    BUNDLES("Meal Bundles", "shopping_bag")
}

data class CustomizationOption(
    val name: String,
    val price: Double,
    val category: String, // e.g. "Sauces", "Toppings", "Bun"
    val isSelected: Boolean = false
)

data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: FoodCategory,
    val calories: Int,
    val allergens: List<String>,
    val imageUrl: String,
    val isAvailable: Boolean = true,
    val customOptions: List<CustomizationOption> = emptyList()
)

data class Store(
    val id: String,
    val name: String,
    val address: String,
    val queueStatus: String, // "LOW WAIT", "MEDIUM LOAD", "PEAK SURGE"
    val prepTimeMinutes: Int,
    val isOnline: Boolean = true,
    val distanceKm: Double,
    val currentOrderCount: Int
)

data class Driver(
    val id: String,
    val name: String,
    val phone: String,
    val vehicle: String, // "E-Bike 102", "Drone Patrol", "Swift Rider"
    val latitude: Double,
    val longitude: Double,
    val etaMinutes: Int
)

data class LoyaltyReward(
    val id: String,
    val title: String,
    val pointsNeeded: Int,
    val description: String,
    val discountDescription: String,
    val isUnlocked: Boolean = false
)

enum class OrderState(val label: String, val description: String, val progress: Float) {
    RECEIVED("RECEIVED", "Order registered in POS master node", 0.15f),
    PREPARING("PREPARING", "Assembling industrial food components", 0.35f),
    COOKING("COOKING", "Thermal heat processing active", 0.60f),
    PACKING("PACKING", "Sanitary foil bagging and boxing", 0.80f),
    READY("READY TO COLLECT", "Thermal chute staging complete", 1.0f),
    DISPATCHED("DISPATCHED", "AeroSwift rider in delivery vector", 1.0f)
}
