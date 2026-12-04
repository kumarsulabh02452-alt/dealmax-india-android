
package com.dealmax.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject

private val Navy = Color(0xFF172554)
private val Orange = Color(0xFFFF8A00)
private val Background = Color(0xFFF5F6FA)
private val Green = Color(0xFF16834A)

data class Deal(
    val id: String,
    val name: String,
    val description: String,
    val price: String,
    val offer: String,
    val category: String,
    val seller: String,
    val sellerUrl: String
)

private val sampleDeals = listOf(
    Deal(
        "sample1", "Wireless Earbuds",
        "Wireless audio for everyday use",
        "₹999", "Sample listing", "Electronics",
        "Add your seller", ""
    ),
    Deal(
        "sample2", "Smart Watch",
        "Smart features and everyday tracking",
        "₹1,499", "Sample listing", "Electronics",
        "Add your seller", ""
    ),
    Deal(
        "sample3", "Backpack",
        "Everyday storage and travel",
        "₹799", "Sample listing", "Fashion",
        "Add your seller", ""
    ),
    Deal(
        "sample4", "Desk Lamp",
        "Lighting for your workspace",
        "₹599", "Sample listing", "Home",
        "Add your seller", ""
    )
)

private fun loadDeals(context: Context): List<Deal> {
    val prefs = context.getSharedPreferences("dealmax_data", Context.MODE_PRIVATE)
    val saved = prefs.getString("deals", null) ?: return sampleDeals

    return try {
        val array = JSONArray(saved)
        val result = mutableListOf<Deal>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                Deal(
                    id = obj.optString("id"),
                    name = obj.optString("name"),
                    description = obj.optString("description"),
                    price = obj.optString("price"),
                    offer = obj.optString("offer"),
                    category = obj.optString("category"),
                    seller = obj.optString("seller"),
                    sellerUrl = obj.optString("sellerUrl")
                )
            )
        }

        if (result.isEmpty()) sampleDeals else result
    } catch (_: Exception) {
        sampleDeals
    }
}

private fun saveDeals(context: Context, deals: List<Deal>) {
    val array = JSONArray()

    deals.forEach { deal ->
        val obj = JSONObject()
        obj.put("id", deal.id)
        obj.put("name", deal.name)
        obj.put("description", deal.description)
        obj.put("price", deal.price)
        obj.put("offer", deal.offer)
        obj.put("category", deal.category)
        obj.put("seller", deal.seller)
        obj.put("sellerUrl", deal.sellerUrl)
        array.put(obj)
    }

    context.getSharedPreferences("dealmax_data", Context.MODE_PRIVATE)
        .edit()
        .putString("deals", array.toString())
        .apply()
}

private fun loadWishlist(context: Context): List<String> {
    val prefs = context.getSharedPreferences("dealmax_data", Context.MODE_PRIVATE)
    val saved = prefs.getString("wishlist", null) ?: return emptyList()

    return try {
        val array = JSONArray(saved)
        List(array.length()) { index -> array.getString(index) }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveWishlist(context: Context, ids: List<String>) {
    val array = JSONArray()
    ids.forEach { array.put(it) }

    context.getSharedPreferences("dealmax_data", Context.MODE_PRIVATE)
        .edit()
        .putString("wishlist", array.toString())
        .apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                DealmaxApp()
            }
        }
    }
}

@Composable
fun DealmaxApp() {
    val context = LocalContext.current

    val deals = remember {
        mutableStateListOf<Deal>().apply {
            addAll(loadDeals(context))
        }
    }

    val wishlist = remember {
        mutableStateListOf<String>().apply {
            addAll(loadWishlist(context))
        }
    }

    var currentPage by remember { mutableStateOf("Home") }
    var selectedDeal by remember { mutableStateOf<Deal?>(null) }

    fun toggleWishlist(id: String) {
        if (wishlist.contains(id)) {
            wishlist.remove(id)
        } else {
            wishlist.add(id)
        }
        saveWishlist(context, wishlist.toList())
    }

    fun addDeal(deal: Deal) {
        deals.add(0, deal)
        saveDeals(context, deals.toList())
        currentPage = "Home"
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (selectedDeal == null && currentPage != "Add") {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = currentPage == "Home",
                        onClick = { currentPage = "Home" },
                        icon = { Text("⌂", fontSize = 22.sp) },
                        label = { Text("Home") }
                    )

                    NavigationBarItem(
                        selected = currentPage == "Wishlist",
                        onClick = { currentPage = "Wishlist" },
                        icon = { Text("♡", fontSize = 22.sp) },
                        label = { Text("Wishlist") }
                    )

                    NavigationBarItem(
                        selected = currentPage == "Account",
                        onClick = { currentPage = "Account" },
                        icon = { Text("◉", fontSize = 22.sp) },
                        label = { Text("Account") }
                    )
                }
            }
        }
    ) { padding ->

        if (selectedDeal != null) {
            ProductDetails(
                deal = selectedDeal!!,
                isSaved = wishlist.contains(selectedDeal!!.id),
                onBack = { selectedDeal = null },
                onWishlist = { toggleWishlist(selectedDeal!!.id) },
                onOpenSeller = {
                    val url = selectedDeal!!.sellerUrl
                    if (url.startsWith("https://") || url.startsWith("http://")) {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            )
                        } catch (_: Exception) {
                        }
                    }
                }
            )
        } else {
            when (currentPage) {
                "Home" -> HomeScreen(
                    deals = deals,
                    wishlist = wishlist,
                    onOpen = { selectedDeal = it },
                    onWishlist = { toggleWishlist(it) },
                    onAdd = { currentPage = "Add" },
                    modifier = Modifier.padding(padding)
                )

                "Wishlist" -> WishlistScreen(
                    deals = deals,
                    wishlist = wishlist,
                    onOpen = { selectedDeal = it },
                    onWishlist = { toggleWishlist(it) },
                    modifier = Modifier.padding(padding)
                )

                "Account" -> AccountScreen(
                    dealCount = deals.size,
                    wishlistCount = wishlist.size,
                    onAdd = { currentPage = "Add" },
                    modifier = Modifier.padding(padding)
                )

                "Add" -> AddDealScreen(
                    onBack = { currentPage = "Home" },
                    onSave = { addDeal(it) },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun AppHeader() {
    Column {
        Text(
            "DEALMAX",
            color = Navy,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "Discover. Compare. Save.",
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun HomeScreen(
    deals: List<Deal>,
    wishlist: List<String>,
    onOpen: (Deal) -> Unit,
    onWishlist: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }

    val categories = listOf(
        "All", "Electronics", "Fashion", "Beauty", "Home", "Other"
    )

    val filtered = deals.filter { deal ->
        val matchesSearch =
            deal.name.contains(search, ignoreCase = true) ||
            deal.description.contains(search, ignoreCase = true) ||
            deal.category.contains(search, ignoreCase = true)

        val matchesCategory =
            category == "All" || deal.category == category

        matchesSearch && matchesCategory
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppHeader()
                Text("🛍️", fontSize = 32.sp)
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Text(
                    "THE BEST DEALS,\nALL IN ONE PLACE.",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 31.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Discover products and manage your favourite listings.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    "Explore products ↓",
                    color = Orange,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search products and deals") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }

        item {
            Text(
                "Shop by category",
                color = Navy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Products",
                    color = Navy,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onAdd) {
                    Text("+ Add listing", color = Orange)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    "No matching products found.",
                    color = Color.Gray
                )
            }
        }

        items(filtered, key = { it.id }) { deal ->
            DealCard(
                deal = deal,
                isSaved = wishlist.contains(deal.id),
                onOpen = { onOpen(deal) },
                onWishlist = { onWishlist(deal.id) }
            )
        }

        item {
            Text(
                "Note: Sample listings are for demonstration. " +
                    "Prices and offers are not live marketplace data.",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun DealCard(
    deal: Deal,
    isSaved: Boolean,
    onOpen: () -> Unit,
    onWishlist: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .background(Background, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🛍️", fontSize = 32.sp)
            }

            Spacer(Modifier.width(13.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    deal.name,
                    color = Navy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Text(
                    deal.description,
                    color = Color.Gray,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    deal.price,
                    color = Navy,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )

                Text(
                    deal.offer,
                    color = Green,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                if (isSaved) "♥" else "♡",
                color = Orange,
                fontSize = 26.sp,
                modifier = Modifier
                    .clickable { onWishlist() }
                    .padding(5.dp)
            )
        }
    }
}

@Composable
fun WishlistScreen(
    deals: List<Deal>,
    wishlist: List<String>,
    onOpen: (Deal) -> Unit,
    onWishlist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val savedDeals = deals.filter { wishlist.contains(it.id) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Text(
                "My Wishlist",
                color = Navy,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Your saved products in one place.",
                color = Color.Gray
            )
        }

        if (savedDeals.isEmpty()) {
            item {
                Text(
                    "Your wishlist is empty. Save products using the heart icon.",
                    color = Color.Gray
                )
            }
        }

        items(savedDeals, key = { it.id }) { deal ->
            DealCard(
                deal = deal,
                isSaved = true,
                onOpen = { onOpen(deal) },
                onWishlist = { onWishlist(deal.id) }
            )
        }
    }
}

@Composable
fun ProductDetails(
    deal: Deal,
    isSaved: Boolean,
    onBack: () -> Unit,
    onWishlist: () -> Unit,
    onOpenSeller: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back", color = Navy)
        }

        Spacer(Modifier.height(15.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(Color.White, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🛍️", fontSize = 75.sp)
        }

        Spacer(Modifier.height(22.dp))

        Text(
            deal.name,
            color = Navy,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(deal.description, color = Color.Gray)

        Spacer(Modifier.height(18.dp))

        Text(
            deal.price,
            color = Navy,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            deal.offer,
            color = Green,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        Text("Category: ${deal.category}")
        Text("Seller: ${deal.seller}")

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = onWishlist,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) {
            Text(if (isSaved) "Remove from Wishlist" else "Add to Wishlist")
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onOpenSeller,
            enabled = deal.sellerUrl.startsWith("https://") ||
                deal.sellerUrl.startsWith("http://"),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Text("Visit Seller")
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "Prices and seller information are supplied by the listing creator. " +
                "Verify details with the seller before purchasing.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Composable
fun AddDealScreen(
    onBack: () -> Unit,
    onSave: (Deal) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var offer by remember { mutableStateOf("") }
    var seller by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electronics") }
    var error by remember { mutableStateOf("") }

    val categories = listOf(
        "Electronics", "Fashion", "Beauty", "Home", "Other"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back", color = Navy)
        }

        Text(
            "Add a Product",
            color = Navy,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Enter the product details and seller link.",
            color = Color.Gray
        )

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Price (e.g. ₹999)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = offer,
                        onValueChange = { offer = it },
                        label = { Text("Offer or label") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    Text("Category", fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.horizontalScroll(
                            rememberScrollState()
                        ),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach {
                            FilterChip(
                                selected = category == it,
                                onClick = { category = it },
                                label = { Text(it) }
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = seller,
                        onValueChange = { seller = it },
                        label = { Text("Seller name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Seller product URL (https://...)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                item {
                    if (error.isNotBlank()) {
                        Text(error, color = Color.Red, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            when {
                                name.isBlank() -> error = "Enter a product name."
                                price.isBlank() -> error = "Enter a product price."
                                seller.isBlank() -> error = "Enter the seller name."
                                url.isNotBlank() &&
                                    !url.startsWith("https://") &&
                                    !url.startsWith("http://") ->
                                    error = "Enter a valid URL starting with https://"
                                else -> {
                                    onSave(
                                        Deal(
                                            id = System.currentTimeMillis().toString(),
                                            name = name.trim(),
                                            description = description.trim(),
                                            price = price.trim(),
                                            offer = offer.ifBlank { "Listing" }.trim(),
                                            category = category,
                                            seller = seller.trim(),
                                            sellerUrl = url.trim()
                                        )
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Navy
                        )
                    ) {
                        Text("Save Product")
                    }
                }
            }
        }
    }
}

@Composable
fun AccountScreen(
    dealCount: Int,
    wishlistCount: Int,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "My Account",
            color = Navy,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Welcome to Dealmax.",
            color = Color.Gray
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Your listings", color = Color.Gray)
                Text(
                    dealCount.toString(),
                    color = Navy,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Wishlist items", color = Color.Gray)
                Text(
                    wishlistCount.toString(),
                    color = Navy,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Text("Add a Product")
        }

        Text(
            "Your listings and wishlist are currently stored locally " +
                "on this device. Cloud accounts and marketplace " +
                "integrations are not connected yet.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}
