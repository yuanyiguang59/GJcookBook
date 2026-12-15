package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.local.ShoppingDao
import com.example.gjcookbook.data.local.toEntity
import com.example.gjcookbook.data.local.toModel
import com.example.gjcookbook.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

interface ShoppingRepository {
    fun observeItems(): Flow<List<ShoppingItem>>
    suspend fun addItems(
        names: List<String>,
        recipeId: String? = null,
        recipeName: String? = null,
    )
    suspend fun setBought(id: String, bought: Boolean)
    suspend fun delete(id: String)
    suspend fun clearBought()
}

class RoomShoppingRepository(
    private val dao: ShoppingDao,
) : ShoppingRepository {
    override fun observeItems(): Flow<List<ShoppingItem>> =
        dao.observeAll().map { list -> list.map { it.toModel() } }

    override suspend fun addItems(
        names: List<String>,
        recipeId: String?,
        recipeName: String?,
    ) {
        val now = System.currentTimeMillis()
        val trimmedRecipeName = recipeName?.trim()?.takeIf { it.isNotEmpty() }
        val items = names.map { it.trim() }.filter { it.isNotEmpty() }.map { name ->
            ShoppingItem(
                id = UUID.randomUUID().toString(),
                name = name,
                recipeId = recipeId,
                recipeName = trimmedRecipeName,
                createdAt = now,
            ).toEntity()
        }
        if (items.isNotEmpty()) dao.upsertAll(items)
    }

    override suspend fun setBought(id: String, bought: Boolean) {
        dao.setBought(id, bought)
    }

    override suspend fun delete(id: String) {
        dao.deleteById(id)
    }

    override suspend fun clearBought() {
        dao.clearBought()
    }
}

class FakeShoppingRepository(
    initial: List<ShoppingItem> = emptyList(),
) : ShoppingRepository {
    private val items = MutableStateFlow(initial)

    override fun observeItems(): Flow<List<ShoppingItem>> = items

    override suspend fun addItems(
        names: List<String>,
        recipeId: String?,
        recipeName: String?,
    ) {
        val now = System.currentTimeMillis()
        val trimmedRecipeName = recipeName?.trim()?.takeIf { it.isNotEmpty() }
        val added = names.map { it.trim() }.filter { it.isNotEmpty() }.map { name ->
            ShoppingItem(
                id = UUID.randomUUID().toString(),
                name = name,
                recipeId = recipeId,
                recipeName = trimmedRecipeName,
                createdAt = now,
            )
        }
        items.update { it + added }
    }

    override suspend fun setBought(id: String, bought: Boolean) {
        items.update { list -> list.map { if (it.id == id) it.copy(isBought = bought) else it } }
    }

    override suspend fun delete(id: String) {
        items.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun clearBought() {
        items.update { list -> list.filterNot { it.isBought } }
    }
}
