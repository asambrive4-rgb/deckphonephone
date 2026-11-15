package com.example.deckphonephone.deck.ui

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.DeckCategory

data class DeckOverlayUiState(
    val categories: List<DeckCategory> = emptyList(),
    val isCategoriesLoading: Boolean = true,
    val selectedCategoryId: Long? = null,
    val actionCards: List<ActionCard> = emptyList(),
    val rootActionCards: List<ActionCard> = emptyList(),
    val connectedActionCardIds: Set<Long> = emptySet(),
    val connectedBluetoothActionCardIds: Set<Long> = connectedActionCardIds,
    val isActionCardsLoading: Boolean = false,
    val message: String? = null,
) {
    val isReady: Boolean
        get() = !isCategoriesLoading

    val homeTiles: List<HomeOverlayTile>
        get() = buildHomeOverlayTiles(categories, rootActionCards)
}
