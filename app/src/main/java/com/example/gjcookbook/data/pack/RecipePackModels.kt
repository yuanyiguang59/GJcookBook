package com.example.gjcookbook.data.pack

import com.example.gjcookbook.data.model.Recipe

data class RecipePack(
    val format: String = FORMAT,
    val version: Int = VERSION,
    val exportedAt: Long,
    val exporter: String,
    val recipes: List<PackedRecipe>,
) {
    companion object {
        const val FORMAT = "gjcookbook-pack"
        const val VERSION = 1
        const val JSON_ENTRY = "recipes.json"
        const val IMAGE_DIR = "images/"
    }
}

data class PackedRecipe(
    val recipe: Recipe,
    val imageBytes: List<ByteArray> = emptyList(),
)

data class ImportPlan(
    val upserts: List<Recipe>,
    val skippedIds: List<String>,
)

data class ImportResult(
    val imported: Int,
    val skipped: Int,
    val message: String,
)
