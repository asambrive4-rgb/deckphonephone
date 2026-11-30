package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation

class UpdateLaunchAppActionCardUseCase(
    private val repository: DeckRepository,
) {
    suspend operator fun invoke(
        card: ActionCard,
        title: String,
        app: InstalledApp?,
    ): DeckResult<ActionCard> {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            return DeckResult.Failure(DeckError.ActionCardTitleBlank)
        }
        if (app == null) {
            return DeckResult.Failure(DeckError.InstalledAppNotSelected)
        }
        if (app.packageName.isBlank()) {
            return DeckResult.Failure(DeckError.InstalledAppPackageBlank)
        }

        return DeckResult.Success(
            repository.updateActionCard(
                card.copy(
                    title = trimmedTitle,
                    operation = ActionCardOperation.LaunchApp(
                        packageName = app.packageName,
                        appLabel = app.label.ifBlank { DEFAULT_APP_LABEL },
                    ),
                ),
            ),
        )
    }
}
