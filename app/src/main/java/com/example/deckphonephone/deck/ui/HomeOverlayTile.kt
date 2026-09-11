package com.example.deckphonephone.deck.ui

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.DeckCategory

sealed interface HomeOverlayTile {
    val key: String
    val orderIndex: Int

    data class CategoryTile(val category: DeckCategory) : HomeOverlayTile {
        override val key: String get() = "category_${category.id}"
        override val orderIndex: Int get() = category.orderIndex
    }

    data class ActionCardTile(val card: ActionCard) : HomeOverlayTile {
        override val key: String get() = "action_card_${card.id}"
        override val orderIndex: Int get() = card.orderIndex
    }
}

fun HomeOverlayTile.toSortItem(): com.example.deckphonephone.deck.domain.HomeSortItem {
    return when (this) {
        is HomeOverlayTile.CategoryTile -> com.example.deckphonephone.deck.domain.HomeSortItem.Category(category.id)
        is HomeOverlayTile.ActionCardTile -> com.example.deckphonephone.deck.domain.HomeSortItem.ActionCard(card.id)
    }
}

internal fun buildHomeOverlayTiles(
    categories: List<DeckCategory>,
    rootActionCards: List<ActionCard>,
): List<HomeOverlayTile> {
    val tiles = categories.map { HomeOverlayTile.CategoryTile(it) } +
        rootActionCards.map { HomeOverlayTile.ActionCardTile(it) }
    return tiles.sortedBy { it.orderIndex }
}