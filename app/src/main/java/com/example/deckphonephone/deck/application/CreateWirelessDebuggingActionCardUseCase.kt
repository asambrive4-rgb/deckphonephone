package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation

class CreateWirelessDebuggingActionCardUseCase(
    private val repository: DeckRepository,
) {
    suspend operator fun invoke(
        categoryId: Long?,
        title: String,
    ): DeckResult<ActionCard> {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            return DeckResult.Failure(DeckError.ActionCardTitleBlank)
        }

        val card = repository.createActionCard(
            categoryId = categoryId,
            title = trimmedTitle,
            operation = ActionCardOperation.WirelessDebugging,
        )
        return DeckResult.Success(card)
    }
}
