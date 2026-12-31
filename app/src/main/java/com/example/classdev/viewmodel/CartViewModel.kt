package com.example.classdev.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.classdev.model.CartModel
import com.example.classdev.model.ProductModel
import com.example.classdev.repo.CartRepo

class CartViewModel(val cartRepo: CartRepo) : ViewModel() {

    private val _cart = MutableLiveData<List<CartModel>?>()
    val cart: MutableLiveData<List<CartModel>?> get() = _cart

    fun addToCart(userId: String, product: ProductModel, callback: (Boolean, String) -> Unit) {
        cartRepo.addToCart(userId, product, callback)
    }

    fun updateQuantity(
        userId: String, productId: String, quantity: Int,
        callback: (Boolean, String) -> Unit
    ) {
        cartRepo.updateQuantity(userId, productId, quantity, callback)
    }

    fun removeFromCart(userId: String, productId: String, callback: (Boolean, String) -> Unit) {
        cartRepo.removeFromCart(userId, productId, callback)
    }

    fun clearCart(userId: String, callback: (Boolean, String) -> Unit) {
        cartRepo.clearCart(userId, callback)
    }

    fun getCart(userId: String) {
        cartRepo.getCart(userId) { _, _, items ->
            _cart.postValue(items)
        }
    }
}
