package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChefProfile
import com.example.data.model.FoodItem
import com.example.data.model.Order
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.Persona
import java.text.NumberFormat
import kotlin.math.sin
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HearthBitesHomeScreen(viewModel: AppViewModel) {
    val currentPersona by viewModel.currentPersona.collectAsStateWithLifecycle()
    val activeChef by viewModel.activeChefProfile.collectAsStateWithLifecycle()
    val allChefs by viewModel.allChefs.collectAsStateWithLifecycle()
    val allFoodItems by viewModel.allFoodItems.collectAsStateWithLifecycle()
    val selectedBrowseChef by viewModel.selectedBrowseChef.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()

    // Dialog triggering states
    var showAddDishDialog by remember { mutableStateOf(false) }
    var showChefRegistrationDialog by remember { mutableStateOf(false) }
    var activeTabCustomer by remember { mutableStateOf(0) } // 0: Browse Cooks, 1: Active Trackers

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "🔥 HearthBites",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TangerinePrimary
                            )
                        )
                    }
                },
                actions = {
                    // Quick stats pill
                    if (cart.isNotEmpty() && currentPersona == Persona.CUSTOMER) {
                        Surface(
                            onClick = { activeTabCustomer = 0 }, // Open menu
                            color = TangerineLight,
                            shape = CircleShape,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("cart_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart Items", tint = TangerineDark, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "${cart.values.sum()} items",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = TangerineDark
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WarmSandBg
                )
            )
        },
        bottomBar = {
            // Role switcher dock
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = currentPersona == Persona.CUSTOMER,
                    onClick = { viewModel.switchPersona(Persona.CUSTOMER) },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "Customer Selection") },
                    label = { Text("Customer") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TangerinePrimary,
                        selectedTextColor = TangerinePrimary,
                        indicatorColor = TangerineLight
                    ),
                    modifier = Modifier.testTag("switch_to_customer")
                )
                NavigationBarItem(
                    selected = currentPersona == Persona.CHEF,
                    onClick = { viewModel.switchPersona(Persona.CHEF) },
                    icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = "Chef Selection") },
                    label = { Text("Home Chef") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ChefPurple,
                        selectedTextColor = ChefPurple,
                        indicatorColor = Color(0xFFE8E0F5)
                    ),
                    modifier = Modifier.testTag("switch_to_chef")
                )
                NavigationBarItem(
                    selected = currentPersona == Persona.RIDER,
                    onClick = { viewModel.switchPersona(Persona.RIDER) },
                    icon = { Icon(Icons.Default.TwoWheeler, contentDescription = "Rider Selection") },
                    label = { Text("Rider") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RiderNeonBlue,
                        selectedTextColor = RiderNeonBlue,
                        indicatorColor = Color(0xFFE0F7FF)
                    ),
                    modifier = Modifier.testTag("switch_to_rider")
                )
            }
        },
        containerColor = WarmSandBg,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(WarmSandBg)
        ) {
            // Dynamic Header Info per Persona
            PersonaBanner(currentPersona, activeChef, onRegisterClick = { showChefRegistrationDialog = true })

            // Main Content Area
            Box(modifier = Modifier.weight(1f)) {
                when (currentPersona) {
                    Persona.CUSTOMER -> CustomerDashboard(
                        viewModel = viewModel,
                        activeTab = activeTabCustomer,
                        onTabChange = { activeTabCustomer = it }
                    )
                    Persona.CHEF -> ChefDashboard(
                        viewModel = viewModel,
                        activeChef = activeChef,
                        onAddDishClick = { showAddDishDialog = true },
                        onRegisterClick = { showChefRegistrationDialog = true }
                    )
                    Persona.RIDER -> RiderDashboard(viewModel = viewModel)
                }
            }
        }
    }

    // Add Dish Dialog
    if (showAddDishDialog) {
        AddDishDialog(
            onDismiss = { showAddDishDialog = false },
            onAdd = { title, desc, price, category, emoji ->
                viewModel.addNewDish(title, desc, price, category, emoji)
                showAddDishDialog = false
            }
        )
    }

    // Chef Registration Dialog
    if (showChefRegistrationDialog) {
        ChefRegistrationDialog(
            currentName = viewModel.activeCustomerName.value,
            onDismiss = { showChefRegistrationDialog = false },
            onRegister = { name, kitchen, address, specialty, phone ->
                viewModel.registerChefProfile(name, kitchen, address, specialty, phone)
                showChefRegistrationDialog = false
            }
        )
    }
}

@Composable
fun PersonaBanner(
    persona: Persona,
    activeChef: ChefProfile?,
    onRegisterClick: () -> Unit
) {
    val title = when (persona) {
        Persona.CUSTOMER -> "Order Fresh Food from Local Home Kitchens"
        Persona.CHEF -> if (activeChef != null) "Manage ${activeChef.kitchenName}" else "Become a Local Home Chef"
        Persona.RIDER -> "Rider Terminal: Live Deliveries"
    }

    val subtitle = when (persona) {
        Persona.CUSTOMER -> "Support neighborhood chefs cooking family recipes with love."
        Persona.CHEF -> if (activeChef != null) "Chefs specialty: ${activeChef.specialty} • ${activeChef.kitchenAddress}" else "Share your cooking passion and start earning from home today."
        Persona.RIDER -> "Claim food orders, track coordinates, and earn on pickup."
    }

    val bannerColor = when (persona) {
        Persona.CUSTOMER -> TangerinePrimary
        Persona.CHEF -> ChefPurple
        Persona.RIDER -> DarkGrayText
    }

    val tag = when (persona) {
        Persona.CUSTOMER -> "Customer"
        Persona.CHEF -> "Home Chef"
        Persona.RIDER -> "Delivery Rider"
    }

    Surface(
        color = bannerColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("persona_banner")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        tag.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                
                if (persona == Persona.CHEF && activeChef == null) {
                    TextButton(
                        onClick = onRegisterClick,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Register icon", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Register My Kitchen", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                title,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ================= CUSTOMER PORTAL =================

@Composable
fun CustomerDashboard(
    viewModel: AppViewModel,
    activeTab: Int,
    onTabChange: (Int) -> Unit
) {
    val allChefs by viewModel.allChefs.collectAsStateWithLifecycle()
    val selectedBrowseChef by viewModel.selectedBrowseChef.collectAsStateWithLifecycle()
    val activeOrders by viewModel.customerOrdersStream().collectAsStateWithLifecycle(emptyList())

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = Color.White,
            contentColor = TangerinePrimary
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { onTabChange(0) },
                text = { Text("Home Kitchens", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tab_browse_kitchens")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { onTabChange(1) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Active Trackers", fontWeight = FontWeight.Bold)
                        val activeCount = activeOrders.count { it.status != "DELIVERED" }
                        if (activeCount > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Badge(containerColor = TangerinePrimary) {
                                Text("$activeCount", color = Color.White)
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("tab_order_trackers")
            )
        }

        when (activeTab) {
            0 -> {
                if (selectedBrowseChef != null) {
                    BrowseChefMenuScreen(
                        viewModel = viewModel,
                        chef = selectedBrowseChef!!,
                        onOrderPlaced = { onTabChange(1) }
                    )
                } else {
                    BrowseKitchensListScreen(chefs = allChefs, onSelectChef = { viewModel.selectBrowseChef(it) })
                }
            }
            1 -> {
                OrderTrackingListScreen(orders = activeOrders)
            }
        }
    }
}

@Composable
fun BrowseKitchensListScreen(
    chefs: List<ChefProfile>,
    onSelectChef: (ChefProfile) -> Unit
) {
    if (chefs.isEmpty()) {
        EmptyStateView(
            icon = Icons.Default.Kitchen,
            message = "No registered kitchens at this moment.",
            subtext = "Switch to 'Home Chef' mode to register your own food kitchen and sell delicious dishes!"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().testTag("kitchens_list")
        ) {
            item {
                Text(
                    "Select a Kitchen to Browse Menu & Order",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = LightGraySubText
                )
            }
            items(chefs) { chef ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChef(chef) }
                        .testTag("kitchen_card_${chef.id}"),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                chef.kitchenName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = DarkGrayText
                            )
                            Card(
                                colors = CardDefaults.cardColors(containerColor = TangerineLight),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    chef.specialty,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TangerineDark,
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 10.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = "Location", tint = LightGraySubText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(chef.kitchenAddress, fontSize = 13.sp, color = DarkGrayText)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = "Phone", tint = LightGraySubText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(chef.phone, fontSize = 13.sp, color = LightGraySubText)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                "View Menu",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TangerinePrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = "Arrow Menu", tint = TangerinePrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrowseChefMenuScreen(
    viewModel: AppViewModel,
    chef: ChefProfile,
    onOrderPlaced: () -> Unit
) {
    val dishes by viewModel.allFoodItems.collectAsStateWithLifecycle()
    val chefDishes = dishes.filter { it.chefId == chef.id }
    val cart by viewModel.cart.collectAsStateWithLifecycle()

    var showCartSummarySheet by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().testTag("chef_menu_screen")) {
        // Back toolbar
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(0.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.selectBrowseChef(null) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back to Kitchens list")
                }
                Column {
                    Text(chef.kitchenName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Specialty: ${chef.specialty}", fontSize = 11.sp, color = LightGraySubText)
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (chefDishes.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.DinnerDining,
                    message = "No dishes available from this chef.",
                    subtext = "Ask chef ${chef.chefName} directly to add customizable home food menu items."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(chefDishes) { dish ->
                        val qty = cart[dish] ?: 0
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(TangerineLight.copy(alpha = 0.4f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(dish.emoji, fontSize = 32.sp)
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dish.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(dish.description, fontSize = 12.sp, color = LightGraySubText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        NumberFormat.getCurrencyInstance().format(dish.price),
                                        fontWeight = FontWeight.Bold,
                                        color = TangerinePrimary,
                                        fontSize = 14.sp
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (qty > 0) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            IconButton(
                                                onClick = { viewModel.removeFromCart(dish) },
                                                modifier = Modifier.size(28.dp).background(TangerineLight, CircleShape)
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Decrease qty", tint = TangerineDark, modifier = Modifier.size(16.dp))
                                            }
                                            Text("$qty", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            IconButton(
                                                onClick = { viewModel.addToCart(dish) },
                                                modifier = Modifier.size(28.dp).background(TangerinePrimary, CircleShape)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Increase qty", tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    } else {
                                        Button(
                                            onClick = { viewModel.addToCart(dish) },
                                            colors = ButtonDefaults.buttonColors(containerColor = TangerinePrimary),
                                            shape = RoundedCornerShape(16.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp).testTag("add_item_btn_${dish.id}")
                                        ) {
                                            Text("ADD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Cart Bottom Floating Sheet Trigger Bar
            if (cart.isNotEmpty()) {
                Surface(
                    color = TangerineDark,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clickable { showCartSummarySheet = true }
                        .testTag("floating_cart_bar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val quantitySum = cart.values.sum()
                            Text(
                                "$quantitySum item${if (quantitySum > 1) "s" else ""} in Cart",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            val totalSum = cart.map { (item, qty) -> item.price * qty }.sum()
                            Text(
                                "Total: ${NumberFormat.getCurrencyInstance().format(totalSum)}",
                                color = TangerineLight,
                                fontSize = 12.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("View Cart", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ShoppingBasket, contentDescription = "View basket", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Modal Cart Dialog Sheet
    if (showCartSummarySheet && cart.isNotEmpty()) {
        CartCheckoutDialog(
            cart = cart,
            kitchenName = chef.kitchenName,
            onDismiss = { showCartSummarySheet = false },
            onRemove = { viewModel.removeFromCart(it) },
            onAdd = { viewModel.addToCart(it) },
            onPlaceOrder = { deliveryType, customerName, customerPhone, customerAddress ->
                viewModel.checkoutCart(deliveryType, customerName, customerPhone, customerAddress)
                showCartSummarySheet = false
                onOrderPlaced()
            }
        )
    }
}

@Composable
fun CartCheckoutDialog(
    cart: Map<FoodItem, Int>,
    kitchenName: String,
    onDismiss: () -> Unit,
    onRemove: (FoodItem) -> Unit,
    onAdd: (FoodItem) -> Unit,
    onPlaceOrder: (String, String, String, String) -> Unit
) {
    var deliveryMode by remember { mutableStateOf("DELIVERY") } // DELIVERY or PICKUP
    var cName by remember { mutableStateOf("") }
    var cPhone by remember { mutableStateOf("") }
    var cAddress by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(4.dp)
                .testTag("cart_checkout_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Title
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("Place Your Order", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkGrayText)
                        Text("From: $kitchenName", style = MaterialTheme.typography.bodySmall, color = LightGraySubText)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss basket")
                    }
                }

                // Scrollable cart items list
                Box(modifier = Modifier.heightIn(max = 120.dp)) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(cart.toList()) { (item, qty) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(WarmSandBg, RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.emoji, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                    Text(NumberFormat.getCurrencyInstance().format(item.price), fontSize = 11.sp, color = LightGraySubText)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IconButton(
                                        onClick = { onRemove(item) },
                                        modifier = Modifier.size(24.dp).background(Color.White, CircleShape)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "decrease qty", modifier = Modifier.size(14.dp))
                                    }
                                    Text("$qty", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    IconButton(
                                        onClick = { onAdd(item) },
                                        modifier = Modifier.size(24.dp).background(TangerineLight, CircleShape)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "increase qty", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Divider(color = SurfaceLine)

                // Select Pickup vs Delivery
                Column {
                    Text("Fulfillment Type", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DarkGrayText)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { deliveryMode = "DELIVERY" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("delivery_toggle_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (deliveryMode == "DELIVERY") TangerinePrimary else WarmSandBg,
                                contentColor = if (deliveryMode == "DELIVERY") Color.White else DarkGrayText
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            Icon(Icons.Default.TwoWheeler, contentDescription = "Delivery Option", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delivery", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { deliveryMode = "PICKUP" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pickup_toggle_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (deliveryMode == "PICKUP") TangerinePrimary else WarmSandBg,
                                contentColor = if (deliveryMode == "PICKUP") Color.White else DarkGrayText
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = "Pickup Option", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Self Pickup", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Customer Direct Order Form (Direct input, no registration required!)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Your Information (No signup required!)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TangerinePrimary
                    )
                    OutlinedTextField(
                        value = cName,
                        onValueChange = { cName = it },
                        label = { Text("Your Head Name") },
                        placeholder = { Text("e.g. John Doe") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_name_field"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cPhone,
                        onValueChange = { cPhone = it },
                        label = { Text("Contact Phone") },
                        placeholder = { Text("e.g. (555) 123-4567") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_phone_field"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cAddress,
                        onValueChange = { cAddress = it },
                        label = { Text(if (deliveryMode == "DELIVERY") "Delivery Destination Address" else "Self Pickup Contact Note / Address") },
                        placeholder = { Text(if (deliveryMode == "DELIVERY") "e.g. 505 Magnolia Ave, Apt 1A" else "e.g. Will meet chef inside lobby") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_field"),
                        maxLines = 2
                    )
                }

                // Billing info
                val subtotal = cart.map { (item, qty) -> item.price * qty }.sum()
                val feeValue = if (deliveryMode == "DELIVERY") 3.49 else 0.00
                val grandTotal = subtotal + feeValue

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Subtotal", fontSize = 12.sp, color = LightGraySubText)
                        Text(NumberFormat.getCurrencyInstance().format(subtotal), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    if (deliveryMode == "DELIVERY") {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Courier Delivery Fee", fontSize = 12.sp, color = LightGraySubText)
                            Text(NumberFormat.getCurrencyInstance().format(feeValue), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Text("Total Amount", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(NumberFormat.getCurrencyInstance().format(grandTotal), fontWeight = FontWeight.Bold, color = TangerinePrimary, fontSize = 14.sp)
                    }
                }

                // Place Order Action Button with simple inline empty validation
                val isFormValid = cName.isNotBlank() && cPhone.isNotBlank() && cAddress.isNotBlank()
                Button(
                    onClick = {
                        if (isFormValid) {
                            onPlaceOrder(deliveryMode, cName, cPhone, cAddress)
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("place_order_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TangerinePrimary,
                        disabledContainerColor = Color.LightGray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("PLACE KITCHEN ORDER", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun OrderTrackingListScreen(orders: List<Order>) {
    if (orders.isEmpty()) {
        EmptyStateView(
            icon = Icons.Default.ReceiptLong,
            message = "No order history yet.",
            subtext = "Place a food order in 'Home Kitchens' tab and track your fresh meal in real-time!"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().testTag("trackers_list")
        ) {
            items(orders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    "Order #${order.id}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = DarkGrayText
                                )
                                Text("From: ${order.kitchenName}", fontSize = 12.sp, color = LightGraySubText)
                            }

                            OrderStatusChip(order.status)
                        }

                        Divider(color = SurfaceLine, modifier = Modifier.padding(vertical = 12.dp))

                        // Items list
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Restaurant, contentDescription = "dishes brief", tint = LightGraySubText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                order.itemsSummary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                NumberFormat.getCurrencyInstance().format(order.totalAmount),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TangerinePrimary
                            )
                        }

                        // Courier assignment info
                        if (order.status != "PENDING" && order.status != "PREPARING" && order.status != "READY") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountCircle, contentDescription = "Rider profile", tint = LightGraySubText, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Assigned Rider: ${order.riderName ?: "Logan"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkGrayText
                                )
                            }
                        }

                        // Live simulated Map route tracking! Only shows if state is PICKED_UP
                        if (order.status == "PICKED_UP") {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                "Live Rider Transit Coordinates: (${formatCoordinateDouble(order.riderLat)}, ${formatCoordinateDouble(order.riderLng)})",
                                fontSize = 10.sp,
                                color = TangerineDark,
                                fontWeight = FontWeight.Medium,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            // Beautiful interactive canvas tracking block
                            SimulatedLiveMapTracker(progress = order.deliveryProgress)
                        }
                    }
                }
            }
        }
    }
}

// ================= SIMULATED CANVAS MAP PATH COMPONENT =================
@Composable
fun SimulatedLiveMapTracker(progress: Float) {
    val transition = rememberInfiniteTransition(label = "map_anim")
    val dotAnimation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dots"
    )

    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF212121)), // Dark slate theme map
            shape = RoundedCornerShape(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val paddingX = 40.dp.toPx()
                    val paddingY = 25.dp.toPx()
                    
                    val mapWidth = size.width
                    val mapHeight = size.height

                    val startPoint = Offset(paddingX, mapHeight / 2)
                    val endPoint = Offset(mapWidth - paddingX, mapHeight / 2)

                    // Draw map grid streets (background)
                    val gridColor = Color(0xFF303030)
                    drawRect(
                        color = gridColor,
                        topLeft = Offset(0f, 0f),
                        size = Size(mapWidth, mapHeight)
                    )

                    // Draw background road lines (Grid)
                    for (i in 0..mapWidth.toInt() step 120) {
                        drawLine(
                            color = Color(0xFF2B2B2B),
                            start = Offset(i.toFloat(), 0f),
                            end = Offset(i.toFloat(), mapHeight),
                            strokeWidth = 2f
                        )
                    }
                    for (i in 0..mapHeight.toInt() step 60) {
                        drawLine(
                            color = Color(0xFF2B2B2B),
                            start = Offset(0f, i.toFloat()),
                            end = Offset(mapWidth, i.toFloat()),
                            strokeWidth = 2f
                        )
                    }

                    // Draw scenic winding route path (simulating a road)
                    val pathRoad = androidx.compose.ui.graphics.Path().apply {
                        moveTo(startPoint.x, startPoint.y)
                        // A nice soft wiggle bezier road curve
                        cubicTo(
                            startPoint.x + (endPoint.x - startPoint.x) * 0.33f,
                            startPoint.y - 40f,
                            startPoint.x + (endPoint.x - startPoint.x) * 0.66f,
                            startPoint.y + 40f,
                            endPoint.x,
                            endPoint.y
                        )
                    }

                    // Main road outline
                    drawPath(
                        path = pathRoad,
                        color = Color(0xFF424242),
                        style = Stroke(width = 16f)
                    )

                    // Road center dashed line
                    drawPath(
                        path = pathRoad,
                        color = Color(0xFFFFEB3B), // Yellow center line
                        style = Stroke(
                            width = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), dotAnimation)
                        )
                    )

                    // Draw destination circle (Customer House)
                    drawCircle(
                        color = TangerinePrimary,
                        radius = 16f,
                        center = endPoint
                    )

                    // Draw source circle (Chef Kitchen)
                    drawCircle(
                        color = ChefPurple,
                        radius = 16f,
                        center = startPoint
                    )

                    // Calculate Rider's current simulated position on the path curve
                    val riderX = startPoint.x + progress * (endPoint.x - startPoint.x)
                    val progressYOffset = sin(progress * Math.PI.toFloat()) * -30f // matching the cubics
                    val riderY = startPoint.y + progressYOffset

                    // Draw simulated active rider indicator
                    drawCircle(
                        color = Color(0xFF00E5FF), // Cyber Neon
                        radius = 14f,
                        center = Offset(riderX, riderY)
                    )

                    // Draw inner tracking core
                    drawCircle(
                        color = Color.White,
                        radius = 6f,
                        center = Offset(riderX, riderY)
                    )
                }

                // Anchors visual overlays (Floating Text tags on Map)
                Text(
                    "🍳 Kitchen Base",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 24.dp, top = 46.dp)
                )

                Text(
                    "🏡 Home Delivery",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 20.dp, top = 46.dp)
                )

                Text(
                    "🚴 SIMULATED RIDER (LIVE)",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00E5FF),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                )
            }
        }

        // Travel Progress bar details
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val percentage = (progress * 100).toInt()
            Text(
                "En route to destination...",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = LightGraySubText
            )
            Text(
                "$percentage% completed",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = TangerinePrimary
            )
        }
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .height(4.dp),
            color = TangerinePrimary,
            trackColor = SurfaceLine
        )
    }
}


// ================= CODE FOR HOME CHEF ROLE =================

@Composable
fun ChefDashboard(
    viewModel: AppViewModel,
    activeChef: ChefProfile?,
    onAddDishClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    if (activeChef == null) {
        ChefOnboardingScreen(onRegisterClick = onRegisterClick)
    } else {
        ChefPortalWorkSpace(
            viewModel = viewModel,
            activeChef = activeChef,
            onAddDishClick = onAddDishClick
        )
    }
}

@Composable
fun ChefOnboardingScreen(onRegisterClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(0xFFE8E0F5), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🍳", fontSize = 48.sp)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Share Your Homemade Recipes",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DarkGrayText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Become an independent Home Chef. Register your personal kitchen, select custom food menus, add delicious recipes with cute emojis, and local customers can order delivery or pickup seamlessly!",
            fontSize = 13.sp,
            color = LightGraySubText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(48.dp)
                .testTag("onboard_register_chef_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = ChefPurple),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.AddHomeWork, contentDescription = "Home business icon")
            Spacer(modifier = Modifier.width(8.dp))
            Text("REGISTER HOME KITCHEN", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun ChefPortalWorkSpace(
    viewModel: AppViewModel,
    activeChef: ChefProfile,
    onAddDishClick: () -> Unit
) {
    val chefDishes by viewModel.chefDishesStream().collectAsStateWithLifecycle(emptyList())
    val chefOrders by viewModel.chefOrdersStream().collectAsStateWithLifecycle(emptyList())

    var workspaceTab by remember { mutableStateOf(0) } // 0: Live Orders, 1: Menu List

    Column(modifier = Modifier.fillMaxSize().testTag("chef_workspace")) {
        TabRow(
            selectedTabIndex = workspaceTab,
            containerColor = Color.White,
            contentColor = ChefPurple
        ) {
            Tab(
                selected = workspaceTab == 0,
                onClick = { workspaceTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Active Orders", fontWeight = FontWeight.Bold)
                        val badgeCount = chefOrders.count { it.status != "DELIVERED" }
                        if (badgeCount > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Badge(containerColor = ChefPurple) {
                                Text("$badgeCount", color = Color.White)
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("tab_chef_orders")
            )
            Tab(
                selected = workspaceTab == 1,
                onClick = { workspaceTab = 1 },
                text = { Text("My Menu", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("tab_chef_menu")
            )
        }

        when (workspaceTab) {
            0 -> {
                ChefIncomingOrdersScreen(orders = chefOrders, onAccept = { viewModel.acceptOrderChef(it) }, onReady = { viewModel.readyOrderChef(it) })
            }
            1 -> {
                ChefDishesListScreen(dishes = chefDishes, onRemove = { viewModel.removeDish(it) }, onAddClick = onAddDishClick)
            }
        }
    }
}

@Composable
fun ChefIncomingOrdersScreen(
    orders: List<Order>,
    onAccept: (Order) -> Unit,
    onReady: (Order) -> Unit
) {
    if (orders.isEmpty()) {
        EmptyStateView(
            icon = Icons.Default.AllInbox,
            message = "No incoming orders yet.",
            subtext = "Once customers add your homemade recipes to basket, incoming local requests will populate here instantly!"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().testTag("chef_orders_list")
        ) {
            items(orders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("Order ID: #${order.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Customer: ${order.customerName}", fontSize = 12.sp, color = LightGraySubText)
                            }
                            OrderStatusChip(status = order.status)
                        }

                        Divider(color = SurfaceLine, modifier = Modifier.padding(vertical = 12.dp))

                        // Items list Brief
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DinnerDining, contentDescription = "Order Summary Icon", tint = LightGraySubText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                order.itemsSummary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkGrayText,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = "Client direction", tint = LightGraySubText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${order.deliveryType}: ${order.deliveryAddress}",
                                fontSize = 11.sp,
                                color = LightGraySubText
                            )
                        }

                        // Order actions triggers
                        when (order.status) {
                            "PENDING" -> {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { onAccept(order) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChefPurple),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("chef_accept_btn_${order.id}")
                                ) {
                                    Text("ACCEPT & START COOKING", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            "PREPARING" -> {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { onReady(order) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ActiveGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("chef_ready_btn_${order.id}")
                                ) {
                                    Text("MARK AS PREPARED / READY", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            "READY" -> {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.HourglassEmpty, contentDescription = "Waiting courier icon", tint = AmberAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (order.deliveryType == "DELIVERY") "Package ready. Dispatching local delivery rider..." else "Package ready. Waiting for Customer self-pickup.",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberAccent
                                    )
                                }
                            }
                            else -> {
                                // For Courier updates & transit status info
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Checked courier status icon", tint = ActiveGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Assigned rider Logan holds this package (${order.status}).",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ActiveGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChefDishesListScreen(
    dishes: List<FoodItem>,
    onRemove: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().testTag("chef_dishes_screen")) {
        if (dishes.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.NoFood,
                message = "Your kitchen menu is empty.",
                subtext = "Click the '+' Floating Action Button below to showcase your homemade recipes!"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(dishes) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(Color(0xFFF1EDF8), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.emoji, fontSize = 28.sp)
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(item.description, fontSize = 11.sp, color = LightGraySubText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        NumberFormat.getCurrencyInstance().format(item.price),
                                        fontWeight = FontWeight.Bold,
                                        color = ChefPurple,
                                        fontSize = 13.sp
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8E0F5)),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            item.category,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ChefPurple,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onRemove(item.id) },
                                modifier = Modifier.testTag("remove_dish_${item.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "remove recipe item", tint = Color.Red.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        }

        // Add Floating Action Button to Add Dish
        FloatingActionButton(
            onClick = onAddClick,
            containerColor = ChefPurple,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_dish_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "add recipe model floating button", modifier = Modifier.size(24.dp))
        }
    }
}


// ================= CODE FOR DELIVERY RIDERS =================

@Composable
fun RiderDashboard(viewModel: AppViewModel) {
    val availableOrders by viewModel.availableDeliveryOrdersStream().collectAsStateWithLifecycle(emptyList())
    val myActiveDeliveries by viewModel.riderOrdersStream().collectAsStateWithLifecycle(emptyList())

    var activeRiderTab by remember { mutableStateOf(0) } // 0: Available Jobs, 1: My Deliveries

    Column(modifier = Modifier.fillMaxSize().testTag("rider_dashboard")) {
        TabRow(
            selectedTabIndex = activeRiderTab,
            containerColor = Color.White,
            contentColor = RiderNeonBlue
        ) {
            Tab(
                selected = activeRiderTab == 0,
                onClick = { activeRiderTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Pool Jobs", fontWeight = FontWeight.Bold)
                        if (availableOrders.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Badge(containerColor = RiderNeonBlue) {
                                Text("${availableOrders.size}", color = Color.White)
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("tab_rider_pool")
            )
            Tab(
                selected = activeRiderTab == 1,
                onClick = { activeRiderTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("My Assigned", fontWeight = FontWeight.Bold)
                        val badgeSize = myActiveDeliveries.count { it.status != "DELIVERED" }
                        if (badgeSize > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Badge(containerColor = RiderNeonBlue) {
                                Text("$badgeSize", color = Color.White)
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("tab_rider_assigned")
            )
        }

        when (activeRiderTab) {
            0 -> {
                RiderPoolJobsScreen(available = availableOrders, onAccept = { viewModel.acceptDeliveryRider(it) })
            }
            1 -> {
                RiderMyDeliveriesScreen(
                    activeDeliveries = myActiveDeliveries,
                    onPickUp = { viewModel.riderPickUpOrder(it) }
                )
            }
        }
    }
}

@Composable
fun RiderPoolJobsScreen(
    available: List<Order>,
    onAccept: (Order) -> Unit
) {
    if (available.isEmpty()) {
        EmptyStateView(
            icon = Icons.Default.Moped,
            message = "No deliveries ready in pool.",
            subtext = "Waiting for home chefs to cook dishes and mark them as READY. Check back shortly!"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().testTag("rider_pool_list")
        ) {
            items(available) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    "Ready order #${order.id}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text("Kitchen: ${order.kitchenName}", fontSize = 12.sp, color = LightGraySubText)
                            }

                            Text(
                                NumberFormat.getCurrencyInstance().format(3.49),
                                fontWeight = FontWeight.Bold,
                                color = RiderNeonBlue,
                                fontSize = 15.sp
                            )
                        }

                        Divider(color = SurfaceLine, modifier = Modifier.padding(vertical = 12.dp))

                        // Addresses pickup dropoff
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Store, contentDescription = "pickup point location label icon", tint = ChefPurple, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("PICKUP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ChefPurple)
                                    Text(order.kitchenAddress, fontSize = 12.sp, color = DarkGrayText)
                                }
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Home, contentDescription = "destination delivery address position icon", tint = TangerinePrimary, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("DROP OFF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TangerinePrimary)
                                    Text(order.deliveryAddress, fontSize = 12.sp, color = DarkGrayText)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { onAccept(order) },
                            colors = ButtonDefaults.buttonColors(containerColor = RiderNeonBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("rider_claim_btn_${order.id}")
                        ) {
                            Text("CLAIM DISPATCH JOB", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RiderMyDeliveriesScreen(
    activeDeliveries: List<Order>,
    onPickUp: (Order) -> Unit
) {
    val incomplete = activeDeliveries.filter { it.status != "DELIVERED" }

    if (incomplete.isEmpty()) {
        EmptyStateView(
            icon = Icons.Default.FactCheck,
            message = "No active routes selected.",
            subtext = "Browse 'Pool Jobs' tab, select an available cooked food listing to claim, and start delivering!"
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().testTag("rider_my_routes_list")
        ) {
            items(incomplete) { route ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("Delivery Cargo #${route.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Food Details: ${route.itemsSummary}", fontSize = 11.sp, color = LightGraySubText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OrderStatusChip(route.status)
                        }

                        Divider(color = SurfaceLine, modifier = Modifier.padding(vertical = 12.dp))

                        // Cargo instructions
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Storefront, contentDescription = "kitchen pickup address logo descriptor icon", tint = ChefPurple, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("FROM: ${route.kitchenName}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ChefPurple)
                                    Text(route.kitchenAddress, fontSize = 12.sp, color = DarkGrayText)
                                }
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Navigation, contentDescription = "client navigation address destination", tint = TangerinePrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("TO: ${route.customerName}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TangerinePrimary)
                                    Text(route.deliveryAddress, fontSize = 12.sp, color = DarkGrayText)
                                }
                            }
                        }

                        // Rider actions
                        when (route.status) {
                            "RIDER_ACCEPTED" -> {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { onPickUp(route) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RiderNeonBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("rider_pickup_btn_${route.id}")
                                ) {
                                    Text("CONFIRM CARGO PICKED UP", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            "PICKED_UP" -> {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    "Simulating GPS Driving Route Tracker...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = RiderNeonBlue
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = route.deliveryProgress,
                                    modifier = Modifier.fillMaxWidth(),
                                    color = RiderNeonBlue
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Coordinates: (${formatCoordinateDouble(route.riderLat)}, ${formatCoordinateDouble(route.riderLng)})",
                                        fontSize = 10.sp,
                                        color = DarkGrayText
                                    )
                                    Text(
                                        "${(route.deliveryProgress * 100).toInt()}% Travelled",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = RiderNeonBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= DIALOGS AND HELPER WIDGETS =================

@Composable
fun OrderStatusChip(status: String) {
    val (bg, text, label) = when (status) {
        "PENDING" -> Triple(TangerineLight, TangerineDark, "PENDING")
        "PREPARING" -> Triple(Color(0xFFE8E0F5), ChefPurple, "PREPARING")
        "READY" -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), "READY")
        "RIDER_ACCEPTED" -> Triple(Color(0xFFE0F7FF), RiderNeonBlue, "RIDER PICKING UP")
        "PICKED_UP" -> Triple(Color(0xFFFFF9C4), Color(0xFFF57F17), "EN-ROUTE")
        "DELIVERED" -> Triple(Color(0xFFE8F5E9), ActiveGreen, "DELIVERED 👍")
        else -> Triple(Color.LightGray, Color.DarkGray, status)
    }

    Surface(
        color = bg,
        shape = CircleShape
    ) {
        Text(
            label.uppercase(),
            color = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).testTag("status_chip_$status")
        )
    }
}

@Composable
fun EmptyStateView(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    subtext: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = "info list placeholder representation",
            modifier = Modifier.size(64.dp),
            tint = LightGraySubText.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            message,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = DarkGrayText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            subtext,
            fontSize = 12.sp,
            color = LightGraySubText,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Composable
fun AddDishDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Double, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Main Course") }
    var emoji by remember { mutableStateOf("🍔") }

    val categories = listOf("Appetizer", "Main Course", "Dessert", "Beverage")
    val emojis = listOf("🍔", "🍝", "🍕", "🥗", "🌮", "🍢", "🍰", "🍩", "🥤", "🍜", "🍛")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("add_dish_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Homemade Food Item", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "close recipe dialog popup")
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Dish Title (e.g. Handmade Ravioli)") },
                    modifier = Modifier.fillMaxWidth().testTag("dish_title_field")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Ingredients/Story description") },
                    modifier = Modifier.fillMaxWidth().testTag("dish_desc_field"),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (USD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("dish_price_field")
                )

                // Category chooser
                Column {
                    Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                // Emoji chooser
                Column {
                    Text("Pick Food Icon Emoji", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        items(emojis) { em ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        width = if (emoji == em) 2.dp else 1.dp,
                                        color = if (emoji == em) ChefPurple else Color.LightGray,
                                        shape = CircleShape
                                    )
                                    .clickable { emoji = em },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(em, fontSize = 18.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val price = priceStr.toDoubleOrNull() ?: 10.00
                        if (title.isNotBlank()) {
                            onAdd(title, description, price, category, emoji)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChefPurple),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_dish_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ADD DISH TO MENU", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ChefRegistrationDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onRegister: (String, String, String, String, String) -> Unit
) {
    var chefName by remember { mutableStateOf(currentName) }
    var kitchenName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("120 Ginger Street, Downtown SF") }
    var specialty by remember { mutableStateOf("Fresh Artisan Pastas") }
    var phone by remember { mutableStateOf("(555) 234-5678") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("chef_register_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Register Your Home Kitchen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "close dialog registration")
                    }
                }

                OutlinedTextField(
                    value = chefName,
                    onValueChange = { chefName = it },
                    label = { Text("Chef Name") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_chef_name")
                )

                OutlinedTextField(
                    value = kitchenName,
                    onValueChange = { kitchenName = it },
                    label = { Text("Kitchen Name (e.g. Papa's Tacos)") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_kitchen_name")
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Kitchen Address") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_address")
                )

                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it },
                    label = { Text("Cuisine Specialty (e.g. Vegan, Mexican)") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_specialty")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Public Phone Number") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone")
                )

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (kitchenName.isNotBlank() && chefName.isNotBlank()) {
                            onRegister(chefName, kitchenName, address, specialty, phone)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChefPurple),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_chef_registration"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CREATE CHEF BUSINESS", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

private fun formatCoordinateDouble(value: Double): String {
    return try {
        String.format(Locale.US, "%.5f", value)
    } catch (e: Exception) {
        val rounded = (value * 100000.0).toLong() / 100000.0
        rounded.toString()
    }
}
