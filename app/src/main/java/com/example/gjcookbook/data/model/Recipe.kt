package com.example.gjcookbook.data.model

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
}

data class Recipe(
    val id: String,
    val title: String,
    val summary: String,
    val cookTimeMinutes: Int,
    val difficulty: Difficulty,
    /** ARGB color used as cover placeholder until an image library is added. */
    val coverColor: Int,
    val ingredients: List<String>,
    val steps: List<String>,
)
