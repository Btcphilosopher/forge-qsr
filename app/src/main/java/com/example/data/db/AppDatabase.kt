package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.data.util.JsonUtil

// --- 1. ROOM ENTITIES ---

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val menuItemId: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val imageUrl: String,
    val category: String,
    val customizationsJson: String // Serialized List<CustomizationOption> via JsonUtil
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String, // e.g. "AB-4021"
    val timestamp: Long,
    val itemsJson: String, // Serialized List<CartItemEntity> via JsonUtil
    val totalPrice: Double,
    val status: String, // RECEIVED, PREPARING, COOKING, PACKING, READY, DISPATCHED
    val storeName: String,
    val isDelivery: Boolean,
    val deliveryAddressOrSeat: String,
    val prepTimeRemaining: Int, // in minutes
    val loyaltyPointsEarned: Int,
    val driverId: String? = null
)

@Entity(tableName = "loyalty_data")
data class LoyaltyEntity(
    @PrimaryKey val id: Int = 1,
    val pointsBalance: Int,
    val totalSpend: Double,
    val weeklyStreak: Int,
    val ordersThisWeek: Int
)

// --- 2. ROOM TYPE CONVERTERS ---

class Converters {
    @TypeConverter
    fun fromStringList(value: String): List<String> {
        return value.split(",").filter { it.isNotEmpty() }
    }

    @TypeConverter
    fun toStringList(list: List<String>): String {
        return list.joinToString(",")
    }
}

// --- 3. DAOs ---

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY id ASC")
    fun getCartItems(): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity)

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteCartItem(id: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrderById(orderId: String): OrderEntity?

    @Query("UPDATE orders SET status = :status, prepTimeRemaining = :remainingTime WHERE id = :orderId")
    suspend fun updateOrderState(orderId: String, status: String, remainingTime: Int)

    @Query("DELETE FROM orders")
    suspend fun clearAllOrders()
}

@Dao
interface LoyaltyDao {
    @Query("SELECT * FROM loyalty_data WHERE id = 1")
    fun getLoyalty(): Flow<LoyaltyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLoyalty(loyalty: LoyaltyEntity)
}

// --- 4. DATABASE EXTENSION ---

@Database(
    entities = [CartItemEntity::class, OrderEntity::class, LoyaltyEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun loyaltyDao(): LoyaltyDao
}
