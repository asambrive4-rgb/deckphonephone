package com.example.deckphonephone.deck.data.local

import com.example.deckphonephone.deck.application.DeckRepository
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import com.example.deckphonephone.deck.domain.DeckCategory
import com.example.deckphonephone.deck.domain.HomeSortItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class RoomDeckRepository(
    private val dao: DeckDao,
) : DeckRepository {
    override fun observeCategories(): Flow<List<DeckCategory>> {
        return dao.observeCategories()
            .map { categories -> categories.map { it.toDomain() } }
            .distinctUntilChanged()
    }

    override fun observeActionCards(categoryId: Long): Flow<List<ActionCard>> {
        return dao.observeActionCards(categoryId)
            .map { actionCards -> actionCards.mapNotNull { it.toDomainOrNull() } }
            .distinctUntilChanged()
    }

    override fun observeRootActionCards(): Flow<List<ActionCard>> {
        return dao.observeRootActionCards()
            .map { actionCards -> actionCards.mapNotNull { it.toDomainOrNull() } }
            .distinctUntilChanged()
    }

    override suspend fun createCategory(
        name: String,
        description: String,
        isEnabled: Boolean,
    ): DeckCategory {
        return dao.insertCategoryAtEnd(
            newCategoryEntity(
                name = name,
                description = description,
                isEnabled = isEnabled,
            ),
        ).toDomain()
    }

    override suspend fun createActionCard(
        categoryId: Long?,
        title: String,
        description: String,
        operation: ActionCardOperation,
        isEnabled: Boolean,
    ): ActionCard {
        return dao.insertActionCardAtEnd(
            newActionCardEntity(
                categoryId = categoryId,
                title = title,
                description = description,
                operation = operation,
                isEnabled = isEnabled,
            ),
        ).toDomain()
    }

    override suspend fun updateCategory(category: DeckCategory): DeckCategory {
        return dao.updateCategoryAtomic(
            id = category.id,
            name = category.name,
            description = category.description,
            isEnabled = category.isEnabled,
        ).toDomain()
    }

    override suspend fun deleteCategory(categoryId: Long) {
        dao.deleteCategory(categoryId)
    }

    override suspend fun updateActionCard(card: ActionCard): ActionCard {
        return dao.updateActionCardAtomic(card.id) { existing ->
            card.toUpdatedEntity(existing)
        }.toDomain()
    }

    override suspend fun deleteActionCard(actionCardId: Long) {
        dao.deleteActionCard(actionCardId)
    }

    override suspend fun reorderHomeItems(items: List<HomeSortItem>) {
        val categoryOrders = mutableListOf<Pair<Long, Int>>()
        val actionCardOrders = mutableListOf<Pair<Long, Int>>()
        items.forEachIndexed { index, item ->
            when (item) {
                is HomeSortItem.Category -> categoryOrders += item.id to index
                is HomeSortItem.ActionCard -> actionCardOrders += item.id to index
            }
        }
        dao.reorderHomeItemsAtomic(
            categoryOrders = categoryOrders,
            actionCardOrders = actionCardOrders,
        )
    }

    override suspend fun reorderActionCards(cardIds: List<Long>) {
        dao.reorderActionCardsAtomic(cardIds)
    }
}
