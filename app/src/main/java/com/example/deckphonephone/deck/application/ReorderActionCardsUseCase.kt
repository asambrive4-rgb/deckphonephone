package com.example.deckphonephone.deck.application

class ReorderActionCardsUseCase(
    private val repository: DeckRepository,
) {
    suspend operator fun invoke(cardIds: List<Long>) {
        repository.reorderActionCards(cardIds)
    }
}
