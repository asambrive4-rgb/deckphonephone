package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.HomeSortItem

class ReorderHomeItemsUseCase(
    private val repository: DeckRepository,
) {
    suspend operator fun invoke(items: List<HomeSortItem>) {
        repository.reorderHomeItems(items)
    }
}
