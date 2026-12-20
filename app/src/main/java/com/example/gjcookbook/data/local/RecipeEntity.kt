package com.example.gjcookbook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.gjcookbook.data.model.Recipe

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val cookTimeMinutes: Int,
    val tags: List<String>,
    val imageRefs: List<String>,
    val ingredients: List<String>,
    val steps: List<String>,
    val isFavorite: Boolean,
    val isUserCreated: Boolean,
    val coverColor: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val ownerId: String = "",
)

fun RecipeEntity.toModel(): Recipe = Recipe(
    id = id,
    title = title,
    cookTimeMinutes = cookTimeMinutes,
    tags = tags,
    imageRefs = imageRefs,
    ingredients = ingredients,
    steps = steps,
    isFavorite = isFavorite,
    isUserCreated = isUserCreated,
    coverColor = coverColor,
    createdAt = createdAt,
    updatedAt = updatedAt,
    ownerId = ownerId,
)

fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
    id = id,
    title = title,
    cookTimeMinutes = cookTimeMinutes,
    tags = tags,
    imageRefs = imageRefs,
    ingredients = ingredients,
    steps = steps,
    isFavorite = isFavorite,
    isUserCreated = isUserCreated,
    coverColor = coverColor,
    createdAt = createdAt,
    updatedAt = updatedAt,
    ownerId = ownerId,
)
