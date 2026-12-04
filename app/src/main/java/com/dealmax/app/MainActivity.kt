package com.dealmax.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF172554)
private val Orange = Color(0xFFFF8A00)
private val Background = Color(0xFFF5F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DealmaxHome()
            }
        }
    }
}

data class Deal(
    val name: String,
    val description: String,
    val price: String,
    val offer: String
)

@Composable
fun DealmaxHome() {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf(
        "All", "Electronics", "Fashion", "Beauty", "Home"
    )

    val deals = listOf(
        Deal("Wireless Earbuds", "Great sound, everyday comfort", "₹999", "30% OFF"),
        Deal("Smart Watch", "Stay connected and active", "₹1,499", "25% OFF"),
        Deal("Backpack", "Everyday style and storage", "₹799", "20% OFF"),
        Deal("Desk Lamp", "Brighten up your workspace", "₹599", "15% OFF")
    )

    val filteredDeals = deals.filter {
        it.name.contains(search, ignoreCase = true) ||
        it.description.contains(search, ignoreCase = true)
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Text("⌂", fontSize = 22.sp) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Text("♡", fontSize = 22.sp) },
                    label = { Text("Wishlist") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Text("◉", fontSize = 22.sp) },
                    label = { Text("Account") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 32.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Find offers worth shopping for.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Explore deals →",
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
                    leadingIcon = { Text("⌕", fontSize = 24.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            item {
                Text(
                    "Shop by category",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category, fontSize = 11.sp) }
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
                        "Featured deals",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )
                    Text("See all", color = Orange, fontSize = 13.sp)
                }
            }

            items(filteredDeals) { deal ->
                DealCard(deal)
            }

            if (filteredDeals.isEmpty()) {
                item {
                    Text(
                        "No matching deals found.",
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun DealCard(deal: Deal) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(Background, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🛍️", fontSize = 34.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    deal.name,
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                    fontSize = 16.sp
                )
                Text(
                    deal.description,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    deal.price,
                    color = Navy,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    deal.offer,
                    color = Color(0xFF16834A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                Text("♡", color = Orange, fontSize = 25.sp)
            }
        }
    }
}
