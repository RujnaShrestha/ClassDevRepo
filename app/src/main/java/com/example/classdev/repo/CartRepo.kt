package com.example.classdev.repo

import com.example.classdev.model.CartModel
import com.example.classdev.model.ProductModel

interface CartRepo {
    // adds the product, or increases quantity by 1 if it is already in the cart
    fun addToCart(userId: String, product: ProductModel, callback: (Boolean, String) -> Unit)

    // quantity <= 0 removes the item
    fun updateQuantity(userId: String, productId: String, quantity: Int, callback: (Boolean, String) -> Unit)

    fun removeFromCart(userId: String, productId: String, callback: (Boolean, String) -> Unit)

    fun clearCart(userId: String, callback: (Boolean, String) -> Unit)

    // live listener; also fires with an empty list when the cart becomes empty
    fun getCart(userId: String, callback: (Boolean, String, List<CartModel>?) -> Unit)
}
