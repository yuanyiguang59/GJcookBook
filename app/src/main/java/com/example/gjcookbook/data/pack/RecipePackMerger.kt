package com.example.gjcookbook.data.pack

import com.example.gjcookbook.data.model.Recipe

object RecipePackMerger {
    /**
     * Import merge:
     * - Never delete local recipes.
     * - Never overwrite or delete recipes whose owner is not the incoming recipe owner.
     * - Same-id recipes with the same owner are overwritten by the later import.
     * - Incoming recipes must belong to the pack exporter.
     * - Seed recipes are never overwritten.
     * - Local favorite flag is kept on overwrite.
     */
    fun plan(
        local: List<Recipe>,
        incoming: List<Recipe>,
        exporter: String,
        currentUser: String,
    ): ImportPlan {
        val localById = local.associateBy { it.id }
        val upserts = mutableListOf<Recipe>()
        val skipped = mutableListOf<String>()

        incoming.forEach { packed ->
            if (!packed.isUserCreated || packed.ownerId.isBlank() || packed.ownerId != exporter) {
                skipped += packed.id
                return@forEach
            }
            val existing = localById[packed.id]
            if (existing == null) {
                upserts += packed.copy(isFavorite = false)
                return@forEach
            }
            if (!existing.isUserCreated) {
                skipped += packed.id
                return@forEach
            }
            if (existing.ownerId.isNotBlank() && existing.ownerId != packed.ownerId) {
                skipped += packed.id
                return@forEach
            }
            if (existing.ownerId.isBlank() && packed.ownerId != currentUser) {
                skipped += packed.id
                return@forEach
            }
            upserts += packed.copy(isFavorite = existing.isFavorite)
        }
        return ImportPlan(upserts = upserts, skippedIds = skipped)
    }
}
