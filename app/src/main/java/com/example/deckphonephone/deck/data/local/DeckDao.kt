package com.example.deckphonephone.deck.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DeckDao {
    @Query("SELECT * FROM categories ORDER BY order_index ASC, id ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM action_cards WHERE category_id = :categoryId ORDER BY order_index ASC, id ASC")
    fun observeActionCards(categoryId: Long): Flow<List<ActionCardEntity>>

    @Query("SELECT * FROM action_cards WHERE category_id IS NULL ORDER BY order_index ASC, id ASC")
    fun observeRootActionCards(): Flow<List<ActionCardEntity>>

    @Insert
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert
    suspend fun insertActionCard(card: ActionCardEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Update
    suspend fun updateActionCard(card: ActionCardEntity)

    @Query("UPDATE categories SET order_index = :orderIndex WHERE id = :id")
    suspend fun updateCategoryOrder(id: Long, orderIndex: Int)

    @Query("UPDATE action_cards SET order_index = :orderIndex WHERE id = :id")
    suspend fun updateActionCardOrder(id: Long, orderIndex: Int)

    @Query("SELECT MAX(order_index) FROM categories")
    suspend fun getMaxCategoryOrderIndex(): Int?

    @Query("SELECT MAX(order_index) FROM action_cards WHERE category_id = :categoryId")
    suspend fun getMaxActionCardOrderIndex(categoryId: Long): Int?

    @Query("SELECT MAX(order_index) FROM action_cards WHERE category_id IS NULL")
    suspend fun getMaxRootActionCardOrderIndex(): Int?

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategory(id: Long)

    @Query("DELETE FROM action_cards WHERE id = :id")
    suspend fun deleteActionCard(id: Long)

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: Long): CategoryEntity?

    @Query("SELECT * FROM action_cards WHERE id = :id")
    suspend fun getActionCard(id: Long): ActionCardEntity?

    @Transaction
    suspend fun insertCategoryAtEnd(category: CategoryEntity): CategoryEntity {
        val maxCategoryOrder = getMaxCategoryOrderIndex() ?: -1
        val maxRootOrder = getMaxRootActionCardOrderIndex() ?: -1
        val nextOrder = maxOf(maxCategoryOrder, maxRootOrder) + 1
        val entity = category.copy(orderIndex = nextOrder)
        val id = insertCategory(entity)
        return entity.copy(id = id)
    }

    @Transaction
    suspend fun insertActionCardAtEnd(card: ActionCardEntity): ActionCardEntity {
        val categoryId = card.categoryId
        val nextOrder = if (categoryId == null) {
            val maxCategoryOrder = getMaxCategoryOrderIndex() ?: -1
            val maxRootOrder = getMaxRootActionCardOrderIndex() ?: -1
            maxOf(maxCategoryOrder, maxRootOrder) + 1
        } else {
            (getMaxActionCardOrderIndex(categoryId) ?: -1) + 1
        }
        val entity = card.copy(orderIndex = nextOrder)
        val id = insertActionCard(entity)
        return entity.copy(id = id)
    }

    @Transaction
    suspend fun updateCategoryAtomic(
        id: Long,
        name: String,
        description: String,
        isEnabled: Boolean,
    ): CategoryEntity {
        val existing = requireNotNull(getCategory(id)) {
            "Category was not found: $id"
        }
        val updated = existing.copy(
            name = name,
            description = description,
            isEnabled = isEnabled,
        )
        updateCategory(updated)
        return updated
    }

    @Transaction
    suspend fun updateActionCardAtomic(
        id: Long,
        transform: (ActionCardEntity) -> ActionCardEntity,
    ): ActionCardEntity {
        val existing = requireNotNull(getActionCard(id)) {
            "Action card was not found: $id"
        }
        val updated = transform(existing)
        updateActionCard(updated)
        return updated
    }

    @Transaction
    suspend fun reorderHomeItemsAtomic(
        categoryOrders: List<Pair<Long, Int>>,
        actionCardOrders: List<Pair<Long, Int>>,
    ) {
        categoryOrders.forEach { (id, orderIndex) ->
            updateCategoryOrder(id, orderIndex)
        }
        actionCardOrders.forEach { (id, orderIndex) ->
            updateActionCardOrder(id, orderIndex)
        }
    }

    @Transaction
    suspend fun reorderActionCardsAtomic(cardIds: List<Long>) {
        cardIds.forEachIndexed { index, id ->
            updateActionCardOrder(id, index)
        }
    }
}
