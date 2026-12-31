package com.example.classdev.repo

import com.example.classdev.model.ProductModel

interface ProductRepo {
//    {
//     "success":false/true,
//     "message":"user updated",

//    }


    //database
    fun addProduct( model: ProductModel,
        callback: (Boolean, String) -> Unit
    )

    fun editProduct(
        productId: String, model: ProductModel,
        callback: (Boolean, String) -> Unit
    )
    fun deleteProduct(productId: String,
                   callback: (Boolean, String) -> Unit)
    fun getProductById(
        id: String,
        callback: (Boolean, String, ProductModel?) -> Unit
    )
    fun getAllProduct(callback: (Boolean,
                              String,List<ProductModel>?) -> Unit)

    fun updateProduct(productId: String, data: MutableMap<String, Any?>, callback: (Boolean, String) -> Unit)

}
