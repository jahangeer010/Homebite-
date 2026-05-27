package com.example.data.db

import androidx.room.*
import com.example.data.model.ChefProfile
import com.example.data.model.FoodItem
import com.example.data.model.Order
import kotlinx.coroutines.flow.Flow

@Dao
interface ChefDao {
    @Query("SELECT * FROM chefs ORDER BY kitchenName ASC")
    fun getAllChefs(): Flow<List<ChefProfile>>

    @Query("SELECT * FROM chefs WHERE id = :id LIMIT 1")
    suspend fun getChefById(id: Int): ChefProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChef(chef: ChefProfile): Long

    @Delete
    suspend fun deleteChef(chef: ChefProfile)
}

@Dao
interface FoodItemDao {
    @Query("SELECT * FROM food_items ORDER BY title ASC")
    fun getAllFoodItems(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE chefId = :chefId")
    fun getFoodItemsByChef(chefId: Int): Flow<List<FoodItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(item: FoodItem): Long

    @Query("DELETE FROM food_items WHERE id = :id")
    suspend fun deleteFoodItemById(id: Int)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE chefId = :chefId ORDER BY createdAt DESC")
    fun getOrdersByChef(chefId: Int): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE status = 'READY' AND deliveryType = 'DELIVERY' ORDER BY createdAt DESC")
    fun getAvailableDeliveryOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE riderId = :riderId ORDER BY createdAt DESC")
    fun getOrdersByRider(riderId: Int): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Int): Order?

    @Query("SELECT * FROM orders WHERE customerName = :customerName ORDER BY createdAt DESC LIMIT 10")
    fun getOrdersByCustomer(customerName: String): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order): Long

    @Update
    suspend fun updateOrder(order: Order)
}
