package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chefs")
data class ChefProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chefName: String,
    val kitchenName: String,
    val kitchenAddress: String,
    val specialty: String,
    val phone: String
)

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chefId: Int,
    val chefName: String,
    val kitchenName: String,
    val title: String,
    val description: String,
    val price: Double,
    val category: String, // "Appetizer", "Main Course", "Dessert", "Beverage"
    val emoji: String,
    val isAvailable: Boolean = true
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chefId: Int,
    val kitchenName: String,
    val kitchenAddress: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val deliveryType: String, // "DELIVERY" | "PICKUP"
    val itemsSummary: String, // e.g. "2x Gourmet Burger, 1x Truffle Fries"
    val totalAmount: Double,
    val status: String, // "PENDING" (Waiting for Chef), "PREPARING", "READY" (Ready for pickup/rider), "RIDER_ACCEPTED" (Rider accepted), "PICKED_UP" (On transit), "DELIVERED"
    val createdAt: Long = System.currentTimeMillis(),
    val riderId: Int? = null,
    val riderName: String? = null,
    val riderPhone: String? = null,
    val riderLat: Double = 0.0,
    val riderLng: Double = 0.0,
    val deliveryProgress: Float = 0.0f // 0.0 to 1.0
)
