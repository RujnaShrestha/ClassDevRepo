package com.example.classdev.model

import com.google.firebase.database.PropertyName

data class ProductModel(
    var id: String = "",
    var pName: String = "",
    var pPrice: String = "",
    // explicit name so reads, writes and edits all use the same key in the database
    @get:PropertyName("pDesc") @set:PropertyName("pDesc")
    var pDesc: String = "",
    var imageUrl: String = "",
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "pName" to pName,
            "pPrice" to pPrice,
            "pDesc" to pDesc,
            "imageUrl" to imageUrl,
        )
    }
}
