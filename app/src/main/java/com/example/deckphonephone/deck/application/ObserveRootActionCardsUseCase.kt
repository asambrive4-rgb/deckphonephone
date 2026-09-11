package com.example.deckphonephone.deck.application

class ObserveRootActionCardsUseCase(
    private val repository: DeckRepository,
) {
    operator fun invoke() = repository.observeRootActionCards()
}