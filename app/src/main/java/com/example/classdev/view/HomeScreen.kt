package com.example.classdev.view

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.classdev.repo.CartRepoImpl
import com.example.classdev.repo.ProductRepoImpl
import com.example.classdev.viewmodel.CartViewModel
import com.example.classdev.viewmodel.ProductViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen() {
    val viewmodel = remember { ProductViewModel(ProductRepoImpl()) }
    val cartViewModel = remember { CartViewModel(CartRepoImpl()) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewmodel.getAllProduct()
    }

    val products = viewmodel.allProducts.observeAsState(initial = emptyList())
    val productList = products.value.orEmpty()

    if (productList.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No products yet. Tap + to add one.")
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(productList, key = { it.id }) { product ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (product.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.pName,
                            modifier = Modifier
                                .size(64.dp)
                                .padding(end = 12.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            product.pName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Rs ${product.pPrice}")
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
                    }) {
                        Text("Add to cart")
                    }
                }
            }
        }
    }
}
