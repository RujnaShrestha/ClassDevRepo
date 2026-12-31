package com.example.classdev.repo

import com.example.classdev.model.CartModel
import com.example.classdev.model.ProductModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class CartRepoImpl : CartRepo {
    private val ref: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("carts")

    override fun addToCart(
        userId: String,
        product: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        val itemRef = ref.child(userId).child(product.id)
        itemRef.get().addOnCompleteListener { read ->
            if (!read.isSuccessful) {
                callback(false, "${read.exception?.message}")
                return@addOnCompleteListener
            }
            val existing = read.result?.getValue(CartModel::class.java)
            val item = CartModel(
                productId = product.id,
                pName = product.pName,
                pPrice = product.pPrice,
                quantity = (existing?.quantity ?: 0) + 1
            )
            itemRef.setValue(item).addOnCompleteListener {
                if (it.isSuccessful) callback(true, "Added to cart")
                else callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun updateQuantity(
        userId: String,
        productId: String,
        quantity: Int,
        callback: (Boolean, String) -> Unit
    ) {
        if (quantity <= 0) {
            removeFromCart(userId, productId, callback)
            return
        }
        ref.child(userId).child(productId).child("quantity").setValue(quantity)
            .addOnCompleteListener {
                if (it.isSuccessful) callback(true, "Cart updated")
                else callback(false, "${it.exception?.message}")
            }
    }

    override fun removeFromCart(
        userId: String,
        productId: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).child(productId).removeValue().addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Removed from cart")
            else callback(false, "${it.exception?.message}")
        }
    }

    override fun clearCart(userId: String, callback: (Boolean, String) -> Unit) {
        ref.child(userId).removeValue().addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Cart cleared")
            else callback(false, "${it.exception?.message}")
        }
    }

    override fun getCart(
        userId: String,
        callback: (Boolean, String, List<CartModel>?) -> Unit
    ) {
        ref.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = mutableListOf<CartModel>()
                for (child in snapshot.children) {
                    child.getValue(CartModel::class.java)?.let { items.add(it) }
                }
                callback(true, "cart fetched", items)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }
}
