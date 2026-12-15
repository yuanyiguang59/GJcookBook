package com.example.gjcookbook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.gjcookbook.data.model.ShoppingItem

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isBought: Boolean,
    val recipeId: String?,
    val recipeName: String?,
    val createdAt: Long,
)

fun ShoppingItemEntity.toModel(): ShoppingItem = ShoppingItem(
    id = id,
    name = name,
    isBought = isBought,
    recipeId = recipeId,
    recipeName = recipeName,
    createdAt = createdAt,
)

fun ShoppingItem.toEntity(): ShoppingItemEntity = ShoppingItemEntity(
    id = id,
    name = name,
    isBought = isBought,
    recipeId = recipeId,
    recipeName = recipeName,
    createdAt = createdAt,
)
