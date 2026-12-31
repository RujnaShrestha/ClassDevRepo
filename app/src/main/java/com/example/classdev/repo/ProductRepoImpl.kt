package com.example.classdev.repo

import com.example.classdev.repo.ProductRepo
import com.example.classdev.model.ProductModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProductRepoImpl : ProductRepo {
    val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    val ref: DatabaseReference =
        database.getReference("products")

    override fun addProduct(
        model: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        val newId = ref.push().key.toString()
        model.id = newId
        ref.child(newId).setValue(model)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "product added successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun editProduct(
        productId: String,
        model: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(productId).updateChildren(model.toMap())
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "product updated successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun updateProduct(
        productId: String,
        data: MutableMap<String, Any?>,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(productId).updateChildren(data)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "product updated successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun deleteProduct(
        productId: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(productId).removeValue()
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "product deleted successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun getProductById(
        id: String,
        callback: (Boolean, String, ProductModel?) -> Unit
    ) {
        ref.child(id).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val product = snapshot.getValue(ProductModel::class.java)
                    if (product != null) {
                        callback(true, "data fetched", product)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun getAllProduct(callback: (Boolean, String, List<ProductModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allProduct = mutableListOf<ProductModel>()
                    for (data in snapshot.children) {
                        val product = data.getValue(ProductModel::class.java)
                        if (product != null) {
                            allProduct.add(product)
                        }
                    }
                    callback(true, "fetched", allProduct)
                } else {
                    // after deleting the last product, show an empty list
                    callback(true, "no products", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }
}