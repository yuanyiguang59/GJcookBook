package com.example.gjcookbook.data.model

data class Recipe(
    val id: String,
    val title: String,
    val cookTimeMinutes: Int,
    val tags: List<String>,
    /** Image refs: "res:<drawableName>" or absolute file path. */
    val imageRefs: List<String>,
    val ingredients: List<String>,
    val steps: List<String>,
    val isFavorite: Boolean = false,
    val isUserCreated: Boolean = false,
    val coverColor: Long = 0xFFD7CCC8,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val ownerId: String = "",
) {
    fun canModify(currentUser: String?): Boolean {
        if (!isUserCreated) return true
        if (currentUser.isNullOrBlank()) return false
        return ownerId.isBlank() || ownerId == currentUser
    }
}
