package com.example.gjcookbook.data.model

data class ShoppingItem(
    val id: String,
    val name: String,
    val isBought: Boolean = false,
    val recipeId: String? = null,
    val recipeName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)
