package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCardOperation
import com.example.deckphonephone.deck.domain.HomeSortItem
import com.example.deckphonephone.deck.ui.buildHomeOverlayTiles
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ReorderUseCaseTest {
    @Test
    fun `reordering home items updates orderIndex and sorted tiles`() = runBlocking {
        val repo = FakeDeckRepository()
        val reorderHomeItems = ReorderHomeItemsUseCase(repo)

        val cat1 = repo.createCategory(name = "Cat 1")
        val cat2 = repo.createCategory(name = "Cat 2")
        val card1 = repo.createActionCard(
            categoryId = null,
            title = "Card 1",
            operation = ActionCardOperation.CopyText("1"),
        )

        // Initial state: Cat 1 (0), Cat 2 (1), Card 1 (2)
        val initialTiles = buildHomeOverlayTiles(
            categories = repo.observeCategories().first(),
            rootActionCards = repo.observeRootActionCards().first(),
        )
        assertEquals("category_${cat1.id}", initialTiles[0].key)
        assertEquals("category_${cat2.id}", initialTiles[1].key)
        assertEquals("action_card_${card1.id}", initialTiles[2].key)

        // Reorder: Move Card 1 to first, Cat 2 second, Cat 1 last
        val newOrder = listOf(
            HomeSortItem.ActionCard(card1.id),
            HomeSortItem.Category(cat2.id),
            HomeSortItem.Category(cat1.id),
        )
        reorderHomeItems(newOrder)

        val reorderedTiles = buildHomeOverlayTiles(
            categories = repo.observeCategories().first(),
            rootActionCards = repo.observeRootActionCards().first(),
        )

        assertEquals("action_card_${card1.id}", reorderedTiles[0].key)
        assertEquals("category_${cat2.id}", reorderedTiles[1].key)
        assertEquals("category_${cat1.id}", reorderedTiles[2].key)
    }

    @Test
    fun `reordering category action cards updates card order`() = runBlocking {
        val repo = FakeDeckRepository()
        val reorderCards = ReorderActionCardsUseCase(repo)

        val cat = repo.createCategory(name = "Cat")
        val card1 = repo.createActionCard(
            categoryId = cat.id,
            title = "A",
            operation = ActionCardOperation.CopyText("A"),
        )
        val card2 = repo.createActionCard(
            categoryId = cat.id,
            title = "B",
            operation = ActionCardOperation.CopyText("B"),
        )

        val initialCards = repo.observeActionCards(cat.id).first()
        assertEquals(listOf(card1.id, card2.id), initialCards.map { it.id })

        reorderCards(listOf(card2.id, card1.id))

        val reorderedCards = repo.observeActionCards(cat.id).first()
        assertEquals(listOf(card2.id, card1.id), reorderedCards.map { it.id })
    }
}
