package com.example.data.repository

import com.example.data.db.ChefDao
import com.example.data.db.FoodItemDao
import com.example.data.db.OrderDao
import com.example.data.model.ChefProfile
import com.example.data.model.FoodItem
import com.example.data.model.Order
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val chefDao: ChefDao,
    private val foodItemDao: FoodItemDao,
    private val orderDao: OrderDao
) {
    // Chefs
    val allChefs: Flow<List<ChefProfile>> = chefDao.getAllChefs()
    
    suspend fun getChefById(id: Int): ChefProfile? = chefDao.getChefById(id)
    
    suspend fun registerChef(chef: ChefProfile): Long = chefDao.insertChef(chef)
    
    suspend fun deleteChef(chef: ChefProfile) = chefDao.deleteChef(chef)

    // Food Items
    val allFoodItems: Flow<List<FoodItem>> = foodItemDao.getAllFoodItems()
    
    fun getFoodItemsByChef(chefId: Int): Flow<List<FoodItem>> = foodItemDao.getFoodItemsByChef(chefId)
    
    suspend fun addFoodItem(item: FoodItem): Long = foodItemDao.insertFoodItem(item)
    
    suspend fun deleteFoodItemById(id: Int) = foodItemDao.deleteFoodItemById(id)

    // Orders
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()
    
    fun getOrdersByChef(chefId: Int): Flow<List<Order>> = orderDao.getOrdersByChef(chefId)
    
    fun getAvailableDeliveryOrders(): Flow<List<Order>> = orderDao.getAvailableDeliveryOrders()
    
    fun getOrdersByRider(riderId: Int): Flow<List<Order>> = orderDao.getOrdersByRider(riderId)
    
    fun getOrdersByCustomer(customerName: String): Flow<List<Order>> = orderDao.getOrdersByCustomer(customerName)
    
    suspend fun getOrderById(id: Int): Order? = orderDao.getOrderById(id)
    
    suspend fun placeOrder(order: Order): Long = orderDao.insertOrder(order)
    
    suspend fun updateOrder(order: Order) = orderDao.updateOrder(order)
}
