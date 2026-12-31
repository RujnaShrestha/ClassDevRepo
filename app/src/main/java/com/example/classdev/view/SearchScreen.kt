package com.example.classdev.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.classdev.repo.CartRepoImpl
import com.example.classdev.repo.ProductRepoImpl
import com.example.classdev.viewmodel.CartViewModel
import com.example.classdev.viewmodel.ProductViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SearchScreen() {
    val productViewModel = remember { ProductViewModel(ProductRepoImpl()) }
    val cartViewModel = remember { CartViewModel(CartRepoImpl()) }
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { productViewModel.getAllProduct() }

    val products = productViewModel.allProducts.observeAsState(initial = emptyList())
    val results = products.value.orEmpty().filter {
        query.isNotBlank() && (
                it.pName.contains(query.trim(), ignoreCase = true) ||
                        it.pDesc.contains(query.trim(), ignoreCase = true)
                )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search products") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        )

        if (query.isBlank()) {
            Text("Type a product name to search.", modifier = Modifier.padding(16.dp))
        } else if (results.isEmpty()) {
            Text("No products found.", modifier = Modifier.padding(16.dp))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(results, key = { it.id }) { product ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    product.pName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(product.pPrice)
                                if (product.pDesc.isNotBlank()) Text(product.pDesc)
                            }
                            ElevatedButton(onClick = {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid
                                if (uid == null) {
                                    Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
                                } else {
                                    cartViewModel.addToCart(uid, product) { _, message ->
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }) { Text("Add to cart") }
                        }
                    }
                }
            }
        }
    }
}

