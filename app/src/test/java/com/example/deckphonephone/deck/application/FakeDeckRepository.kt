package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import com.example.deckphonephone.deck.domain.DeckCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeDeckRepository : DeckRepository {
    private val categories = MutableStateFlow<List<DeckCategory>>(emptyList())
    private val actionCards = MutableStateFlow<List<ActionCard>>(emptyList())
    private var nextCategoryId = 1L
    private var nextActionCardId = 1L

    override fun observeCategories(): Flow<List<DeckCategory>> = categories

    override fun observeActionCards(categoryId: Long): Flow<List<ActionCard>> {
        return actionCards.map { allCards -> allCards.filter { it.categoryId == categoryId } }
    }

    override fun observeRootActionCards(): Flow<List<ActionCard>> {
        return actionCards.map { allCards -> allCards.filter { it.categoryId == null } }
    }

    override suspend fun createCategory(
        name: String,
        description: String,
        isEnabled: Boolean,
    ): DeckCategory {
        val nextOrder = (categories.value.map { it.orderIndex } + actionCards.value.filter { it.categoryId == null }.map { it.orderIndex }).maxOrNull()?.plus(1) ?: 0
        val category = DeckCategory(
            id = nextCategoryId++,
            name = name,
            description = description,
            isEnabled = isEnabled,
            orderIndex = nextOrder,
        )
        categories.value = categories.value + category
        return category
    }

    override suspend fun createActionCard(
        categoryId: Long?,
        title: String,
        description: String,
        operation: ActionCardOperation,
        isEnabled: Boolean,
    ): ActionCard {
        val nextOrder = if (categoryId == null) {
            (categories.value.map { it.orderIndex } + actionCards.value.filter { it.categoryId == null }.map { it.orderIndex }).maxOrNull()?.plus(1) ?: 0
        } else {
            actionCards.value.filter { it.categoryId == categoryId }.maxOfOrNull { it.orderIndex }?.plus(1) ?: 0
        }
        val card = ActionCard(
            id = nextActionCardId++,
            categoryId = categoryId,
            title = title,
            description = description,
            operation = operation,
            isEnabled = isEnabled,
            orderIndex = nextOrder,
        )
        actionCards.value = actionCards.value + card
        return card
    }

    override suspend fun updateCategory(category: DeckCategory): DeckCategory {
        categories.value = categories.value.map { existing ->
            if (existing.id == category.id) category else existing
        }
        return category
    }

    override suspend fun deleteCategory(categoryId: Long) {
        categories.value = categories.value.filterNot { it.id == categoryId }
        actionCards.value = actionCards.value.filterNot { it.categoryId == categoryId }
    }

    override suspend fun updateActionCard(card: ActionCard): ActionCard {
        actionCards.value = actionCards.value.map { existing ->
            if (existing.id == card.id) card else existing
        }
        return card
    }

    override suspend fun deleteActionCard(actionCardId: Long) {
        actionCards.value = actionCards.value.filterNot { it.id == actionCardId }
    }

    override suspend fun reorderHomeItems(items: List<com.example.deckphonephone.deck.domain.HomeSortItem>) {
        val currentCategories = categories.value.associateBy { it.id }.toMutableMap()
        val currentCards = actionCards.value.associateBy { it.id }.toMutableMap()

        items.forEachIndexed { index, item ->
            when (item) {
                is com.example.deckphonephone.deck.domain.HomeSortItem.Category -> {
                    currentCategories[item.id]?.let {
                        currentCategories[item.id] = it.copy(orderIndex = index)
                    }
                }
                is com.example.deckphonephone.deck.domain.HomeSortItem.ActionCard -> {
                    currentCards[item.id]?.let {
                        currentCards[item.id] = it.copy(orderIndex = index)
                    }
                }
            }
        }

        categories.value = currentCategories.values.sortedBy { it.orderIndex }
        actionCards.value = currentCards.values.sortedBy { it.orderIndex }
    }

    override suspend fun reorderActionCards(cardIds: List<Long>) {
        val currentCards = actionCards.value.associateBy { it.id }.toMutableMap()
        cardIds.forEachIndexed { index, id ->
            currentCards[id]?.let {
                currentCards[id] = it.copy(orderIndex = index)
            }
        }
        actionCards.value = currentCards.values.sortedBy { it.orderIndex }
    }
}