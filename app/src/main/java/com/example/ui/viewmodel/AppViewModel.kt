package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.ChefProfile
import com.example.data.model.FoodItem
import com.example.data.model.Order
import com.example.data.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.sin

enum class Persona {
    CHEF, CUSTOMER, RIDER
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(
        database.chefDao(),
        database.foodItemDao(),
        database.orderDao()
    )

    // Selection States
    val _currentPersona = MutableStateFlow(Persona.CUSTOMER)
    val currentPersona: StateFlow<Persona> = _currentPersona.asStateFlow()

    // Active Profiles
    val _activeChefProfile = MutableStateFlow<ChefProfile?>(null)
    val activeChefProfile: StateFlow<ChefProfile?> = _activeChefProfile.asStateFlow()

    val _activeCustomerName = MutableStateFlow("Emily (Hungry Local)")
    val activeCustomerName: StateFlow<String> = _activeCustomerName.asStateFlow()
    
    val activeCustomerAddress = MutableStateFlow("415 Pine Street, Apt 3B")
    val activeCustomerPhone = MutableStateFlow("(555) 901-2345")

    val activeRiderName = MutableStateFlow("Rider Logan")
    val activeRiderPhone = MutableStateFlow("(555) 777-8888")
    val activeRiderId = MutableStateFlow(99)

    // Data lists from Room
    val allChefs: StateFlow<List<ChefProfile>> = repository.allChefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFoodItems: StateFlow<List<FoodItem>> = repository.allFoodItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Cart
    private val _cart = MutableStateFlow<Map<FoodItem, Int>>(emptyMap())
    val cart: StateFlow<Map<FoodItem, Int>> = _cart.asStateFlow()

    // Selected Chef for browsing items in Customer mode
    val _selectedBrowseChef = MutableStateFlow<ChefProfile?>(null)
    val selectedBrowseChef: StateFlow<ChefProfile?> = _selectedBrowseChef.asStateFlow()

    // Tracking active simulations
    private val simulationJobs = mutableMapOf<Int, Job>()

    init {
        // Hydrate database with delicious default options on first-start
        viewModelScope.launch {
            repository.allChefs.first().let { chefs ->
                if (chefs.isEmpty()) {
                    presetDatabase()
                } else {
                    // Default active chef to the first one for testing convenience
                    _activeChefProfile.value = chefs.firstOrNull()
                }
            }
        }

        // Start checking for active orders that need simulated live-tracking resumed on reboot
        resumeSimulations()
    }

    private suspend fun presetDatabase() {
        val chef1Id = repository.registerChef(
            ChefProfile(
                chefName = "Mama Maria",
                kitchenName = "Mama Mia's Pasta & Pizzas",
                kitchenAddress = "105 Garlic Way, North End",
                specialty = "Italian Homestyle",
                phone = "(555) 123-4567"
            )
        ).toInt()

        repository.addFoodItem(
            FoodItem(
                chefId = chef1Id,
                chefName = "Mama Maria",
                kitchenName = "Mama Mia's Pasta & Pizzas",
                title = "Gourmet Beef Lasagna",
                description = "Slow-baked layers of handmade egg pasta, seasoned beef, bubbly cheese, and rich marinara sauce.",
                price = 15.50,
                category = "Main Course",
                emoji = "🍝"
            )
        )

        repository.addFoodItem(
            FoodItem(
                chefId = chef1Id,
                chefName = "Mama Maria",
                kitchenName = "Mama Mia's Pasta & Pizzas",
                title = "Espresso Tiramisu",
                description = "Classic dessert made with espresso-soaked ladyfingers, velvety mascarpone cream, and dusted cocoa.",
                price = 7.00,
                category = "Dessert",
                emoji = "🍰"
            )
        )

        val chef2Id = repository.registerChef(
            ChefProfile(
                chefName = "Chef Omar",
                kitchenName = "Halal Grill House",
                kitchenAddress = "209 Pepper Drive, Heights",
                specialty = "Middle Eastern Barbecue",
                phone = "(555) 987-6543"
            )
        ).toInt()

        repository.addFoodItem(
            FoodItem(
                chefId = chef2Id,
                chefName = "Chef Omar",
                kitchenName = "Halal Grill House",
                title = "Charcoal Beef Shish Kebab",
                description = "Tender beef cubes marinated in garlic herbs, skewered with onions and peppers, grilled over charcoal.",
                price = 18.00,
                category = "Main Course",
                emoji = "🍢"
            )
        )

        repository.addFoodItem(
            FoodItem(
                chefId = chef2Id,
                chefName = "Chef Omar",
                kitchenName = "Halal Grill House",
                title = "Creamy Hummus & Pita",
                description = "Silky chickpea tahini paste whipped with lemon juice, and virgin olive oil. Served with freshly baked pita bread.",
                price = 8.50,
                category = "Appetizer",
                emoji = "🧆"
            )
        )

        val chef3Id = repository.registerChef(
            ChefProfile(
                chefName = "Sushi Master Ken",
                kitchenName = "Zen Garden Sushi",
                kitchenAddress = "300 Sakura Avenue, Downtown",
                specialty = "Japanese Delicacies",
                phone = "(555) 456-7890"
            )
        ).toInt()

        repository.addFoodItem(
            FoodItem(
                chefId = chef3Id,
                chefName = "Sushi Master Ken",
                kitchenName = "Zen Garden Sushi",
                title = "Premium Salmon Combo (12pcs)",
                description = "Hand-formed nigiri, sashimi, and Philadelphia rolls made with fresh-catched local salmon and avocado.",
                price = 22.00,
                category = "Main Course",
                emoji = "🍣"
            )
        )

        // Set the active testing chef profile to Mama Maria
        val freshlyLoadedChefs = repository.allChefs.first()
        _activeChefProfile.value = freshlyLoadedChefs.firstOrNull()
    }

    private fun resumeSimulations() {
        viewModelScope.launch {
            try {
                val initialOrders = repository.allOrders.first()
                initialOrders.forEach { order ->
                    if (order.status == "PICKED_UP" && !simulationJobs.containsKey(order.id)) {
                        startRiderSimulation(order)
                    }
                }
            } catch (e: Exception) {
                // Ignore empty or uninitialized flow on startup
            }
        }
    }

    // Role Actions
    fun switchPersona(persona: Persona) {
        _currentPersona.value = persona
    }

    fun selectChef(chef: ChefProfile) {
        _activeChefProfile.value = chef
    }

    fun selectBrowseChef(chef: ChefProfile?) {
        _selectedBrowseChef.value = chef
        // Clear cart if switching kitchens to avoid inter-kitchen conflicts
        _cart.value = emptyMap()
    }

    // Cart Actions
    fun addToCart(item: FoodItem) {
        val currentCart = _cart.value.toMutableMap()
        currentCart[item] = (currentCart[item] ?: 0) + 1
        _cart.value = currentCart
    }

    fun removeFromCart(item: FoodItem) {
        val currentCart = _cart.value.toMutableMap()
        val count = currentCart[item] ?: 0
        if (count > 1) {
            currentCart[item] = count - 1
        } else {
            currentCart.remove(item)
        }
        _cart.value = currentCart
    }

    fun clearCart() {
        _cart.value = emptyMap()
    }

    // Chef Operations
    fun registerChefProfile(name: String, kitchen: String, address: String, specialty: String, phone: String) {
        viewModelScope.launch {
            val chef = ChefProfile(
                chefName = name,
                kitchenName = kitchen,
                kitchenAddress = address,
                specialty = specialty,
                phone = phone
            )
            val newId = repository.registerChef(chef).toInt()
            _activeChefProfile.value = chef.copy(id = newId)
        }
    }

    fun addNewDish(title: String, description: String, price: Double, category: String, emoji: String) {
        val chef = _activeChefProfile.value ?: return
        viewModelScope.launch {
            repository.addFoodItem(
                FoodItem(
                    chefId = chef.id,
                    chefName = chef.chefName,
                    kitchenName = chef.kitchenName,
                    title = title,
                    description = description,
                    price = price,
                    category = category,
                    emoji = emoji
                )
            )
        }
    }

    fun removeDish(id: Int) {
        viewModelScope.launch {
            repository.deleteFoodItemById(id)
        }
    }

    // Customer Actions
    fun checkoutCart(deliveryType: String, name: String, phone: String, address: String) {
        val cartItems = _cart.value
        val chef = _selectedBrowseChef.value
        if (cartItems.isEmpty() || chef == null) return

        val summary = cartItems.map { (item, qty) -> "${qty}x ${item.title}" }.joinToString(", ")
        val total = cartItems.map { (item, qty) -> item.price * qty }.sum()

        viewModelScope.launch {
            val order = Order(
                chefId = chef.id,
                kitchenName = chef.kitchenName,
                kitchenAddress = chef.kitchenAddress,
                customerName = name.trim().ifEmpty { "Emily (Hungry Local)" },
                customerPhone = phone.trim().ifEmpty { "(555) 901-2345" },
                deliveryAddress = address.trim().ifEmpty { "415 Pine Street, Apt 3B" },
                deliveryType = deliveryType,
                itemsSummary = summary,
                totalAmount = total,
                status = "PENDING"
            )
            repository.placeOrder(order)
            
            // Save state for session continuity
            _activeCustomerName.value = name.trim().ifEmpty { "Emily (Hungry Local)" }
            activeCustomerPhone.value = phone.trim().ifEmpty { "(555) 901-2345" }
            activeCustomerAddress.value = address.trim().ifEmpty { "415 Pine Street, Apt 3B" }

            // Clear cart & selection
            _cart.value = emptyMap()
            _selectedBrowseChef.value = null
        }
    }

    // Order/Status Transitions
    fun acceptOrderChef(order: Order) {
        viewModelScope.launch {
            repository.updateOrder(order.copy(status = "PREPARING"))
        }
    }

    fun readyOrderChef(order: Order) {
        viewModelScope.launch {
            // If the chef makes it ready, customer gets notified
            repository.updateOrder(order.copy(status = "READY"))
        }
    }

    fun acceptDeliveryRider(order: Order) {
        viewModelScope.launch {
            val updated = order.copy(
                status = "RIDER_ACCEPTED",
                riderId = activeRiderId.value,
                riderName = activeRiderName.value,
                riderPhone = activeRiderPhone.value,
                // Preset starting location at kitchen coordinates (SF Center base)
                riderLat = 37.7749,
                riderLng = -122.4194
            )
            repository.updateOrder(updated)
        }
    }

    fun riderPickUpOrder(order: Order) {
        viewModelScope.launch {
            val updated = order.copy(
                status = "PICKED_UP",
                deliveryProgress = 0.0f
            )
            repository.updateOrder(updated)
            // Start real-time simulation immediately!
            startRiderSimulation(updated)
        }
    }

    private fun startRiderSimulation(order: Order) {
        // Cancel existing job if running
        simulationJobs[order.id]?.cancel()

        val job = viewModelScope.launch {
            val startLat = 37.7749 // Kitchen Base
            val startLng = -122.4194

            // Destination has a slight identifier-based offset for scenic route variety
            val indexOffset = (order.id % 5) * 0.0025
            val endLat = 37.7849 + indexOffset
            val endLng = -122.4094 - indexOffset

            var progress = 0.0f
            while (progress < 1.0f) {
                delay(2000) // Travel tick: updates every 2 seconds
                progress += 0.1f
                if (progress > 1.0f) progress = 1.0f

                // Interpolate Coordinates with a tiny wiggle curve to look like real street turning!
                val curveWiggle = sin(progress * Math.PI.toFloat() * 3) * 0.0006
                val currentLat = startLat + progress * (endLat - startLat) + curveWiggle
                val currentLng = startLng + progress * (endLng - startLng) + curveWiggle

                val status = if (progress >= 1.0f) "DELIVERED" else "PICKED_UP"

                val freshOrder = repository.getOrderById(order.id) ?: break
                
                // If it was modified somewhere else to be canceled, stop
                if (freshOrder.status != "PICKED_UP") {
                    break
                }

                val simulatedUpdate = freshOrder.copy(
                    riderLat = currentLat,
                    riderLng = currentLng,
                    deliveryProgress = progress,
                    status = status
                )
                repository.updateOrder(simulatedUpdate)
                
                if (status == "DELIVERED") {
                    break
                }
            }
            simulationJobs.remove(order.id)
        }
        simulationJobs[order.id] = job
    }

    // Dynamic Flow streams for specific filters
    fun customerOrdersStream(): Flow<List<Order>> {
        return _activeCustomerName.flatMapLatest { name ->
            repository.allOrders.map { orders ->
                orders.filter { it.customerName == name }
            }
        }
    }

    fun chefOrdersStream(): Flow<List<Order>> {
        return _activeChefProfile.flatMapLatest { chef ->
            if (chef == null) flowOf(emptyList())
            else repository.getOrdersByChef(chef.id)
        }
    }

    fun chefDishesStream(): Flow<List<FoodItem>> {
        return _activeChefProfile.flatMapLatest { chef ->
            if (chef == null) flowOf(emptyList())
            else repository.getFoodItemsByChef(chef.id)
        }
    }

    fun riderOrdersStream(): Flow<List<Order>> {
        return repository.getOrdersByRider(activeRiderId.value)
    }

    fun availableDeliveryOrdersStream(): Flow<List<Order>> {
        return repository.getAvailableDeliveryOrders()
    }

    override fun onCleared() {
        super.onCleared()
        simulationJobs.values.forEach { it.cancel() }
    }
}
