package com.example.classdev.model

// One line in the user's cart: stored at carts/{userId}/{productId}
data class CartModel(
    var productId: String = "",
    var pName: String = "",
    var pPrice: String = "",
    var quantity: Int = 1,
) {
    // "Rs 20" -> 20.0
    fun unitPrice(): Double =
        pPrice.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0

    fun lineTotal(): Double = unitPrice() * quantity
}
