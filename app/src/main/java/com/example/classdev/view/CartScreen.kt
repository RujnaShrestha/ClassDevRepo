package com.example.classdev.view

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classdev.repo.CartRepoImpl
import com.example.classdev.viewmodel.CartViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CartScreen() {
    val cartViewModel = remember { CartViewModel(CartRepoImpl()) }
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(uid) {
        if (uid != null) cartViewModel.getCart(uid)
    }

    val cart = cartViewModel.cart.observeAsState(initial = emptyList())
    val cartList = cart.value.orEmpty()

    if (uid == null) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) { Text("Please login to see your cart.") }
        return
    }
    if (cartList.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) { Text("Your cart is empty.") }
        return
    }

    val toast = { _: Boolean, message: String ->
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(cartList, key = { it.productId }) { item ->
                CartItem(
                    name = item.pName,
                    price = item.pPrice,
                    quantity = item.quantity,
                    lineTotal = "%.2f".format(item.lineTotal()),
                    onMinus = { cartViewModel.updateQuantity(uid, item.productId, item.quantity - 1, toast) },
                    onPlus = { cartViewModel.updateQuantity(uid, item.productId, item.quantity + 1, toast) },
                    onRemove = { cartViewModel.removeFromCart(uid, item.productId, toast) }
                )
            }
        }

        // Bottom bar: total + clear
        Surface(shadowElevation = 8.dp, color = Color.White) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Total", fontSize = 13.sp, color = Color.Gray)
                    Text(
                        "Rs ${"%.2f".format(cartList.sumOf { it.lineTotal() })}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
                Button(
                    onClick = { cartViewModel.clearCart(uid, toast) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD500F9))
                ) {
                    Text("Clear cart")
                }
            }
        }
    }
}

@Composable
fun CartItem(
    name: String,
    price: String,
    quantity: Int,
    lineTotal: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top: name, price each, line total
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Rs $price each", fontSize = 13.sp, color = Color.Gray)
                }
                Text(
                    "Rs $lineTotal",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Bottom: quantity controls + remove
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = onMinus, modifier = Modifier.size(36.dp)) {
                    Text("-", fontSize = 18.sp)
                }
                Text(
                    "$quantity",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FilledTonalIconButton(onClick = onPlus, modifier = Modifier.size(36.dp)) {
                    Text("+", fontSize = 18.sp)
                }

                Spacer(Modifier.weight(1f))

                TextButton(onClick = onRemove) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Remove", color = Color(0xFFD32F2F))
                }
            }
        }
    }
}