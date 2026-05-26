package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.api.GeminiRetrofitClient
import com.example.data.db.*
import com.example.data.model.*
import com.example.data.repository.QsrRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface Screen {
    object Menu : Screen
    data class Details(val itemId: String) : Screen
    object Cart : Screen
    data class LiveTracking(val orderId: String) : Screen
    object Profile : Screen
    object Loyalty : Screen
    object StoreSelection : Screen
    object AdminConsole : Screen
    object KitchenMonitor : Screen
}

class QsrViewModel(application: Application) : AndroidViewModel(application) {

    // --- DATABASE & REPOSITORY LAUNCH ---
    private val database = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "aerobite_db"
    ).fallbackToDestructiveMigration().build()

    val repository = QsrRepository(
        database.cartDao(),
        database.orderDao(),
        database.loyaltyDao()
    )

    // --- VIEWMODEL MANAGED STATES ---

    private val _activeScreen = MutableStateFlow<Screen>(Screen.Menu)
    val activeScreen: StateFlow<Screen> = _activeScreen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _dietaryPreference = MutableStateFlow("All") // All, Vegan, High Protein, Gluten Free
    val dietaryPreference: StateFlow<String> = _dietaryPreference.asStateFlow()

    private val _aiRecommendation = MutableStateFlow<String>("")
    val aiRecommendation: StateFlow<String> = _aiRecommendation.asStateFlow()

    private val _isLoadingAi = MutableStateFlow(false)
    val isLoadingAi: StateFlow<Boolean> = _isLoadingAi.asStateFlow()

    // --- REPLAY CHANNELS ---
    val cartItems = repository.cartItems
    val allOrders = repository.allOrders
    val selectedStore = repository.selectedStore
    val loyaltyData = repository.loyaltyData
    val simulatedDriver = repository.simulatedDriver

    // --- STATE MACHINE RESOLVERS ---

    fun navigateTo(screen: Screen) {
        _activeScreen.value = screen
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateDietaryPreference(pref: String) {
        _dietaryPreference.value = pref
    }

    fun selectStore(store: Store) {
        viewModelScope.launch {
            repository.selectStore(store)
        }
    }

    // --- CART LOGICS ---

    fun addItemToCart(menuItem: MenuItem, quantity: Int, customizations: List<CustomizationOption>) {
        viewModelScope.launch {
            repository.addToCart(menuItem, quantity, customizations)
        }
    }

    fun updateCartQuantity(cartItemId: Int, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, newQty)
        }
    }

    fun removeFromCart(cartItemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
        }
    }

    fun clearCartItems() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // --- TRANSACTION & PLACEMENT LOGICS ---

    private val _lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
    val lastPlacedOrder: StateFlow<OrderEntity?> = _lastPlacedOrder.asStateFlow()

    fun handleCheckout(
        isDelivery: Boolean,
        address: String,
        paymentMethod: String,
        pointsUsed: Int,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val order = repository.checkout(isDelivery, address, paymentMethod, pointsUsed)
                _lastPlacedOrder.value = order
                onSuccess(order.id)
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    // --- AI POWERED COCHLEAR ENGINE ---

    fun fetchRecommendation() {
        viewModelScope.launch {
            _isLoadingAi.value = true
            val prefs = when (_dietaryPreference.value) {
                "Vegan" -> "strictly plant-based, no eggs, no dairy, low emissions"
                "High Protein" -> "ultra-high protein intake, double patties acceptable, maximum tissue repair focus"
                "Gluten Free" -> "no wheat, no barley, celiac compatible allergen profile"
                else -> "balanced dual-protein high-vis calorie rush"
            }
            
            val currentQueueSize = repository.stores.sumOf { it.currentOrderCount }
            val answer = GeminiRetrofitClient.requestSmartMeal(prefs, currentQueueSize)
            _aiRecommendation.value = answer
            _isLoadingAi.value = false
        }
    }

    // --- ADMINISTRATION CONTROL CODES ---

    fun updateOrderStateAdmin(orderId: String, status: String) {
        viewModelScope.launch {
            repository.adminUpdateOrderState(orderId, status)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllHistoricalOrders()
        }
    }
}
