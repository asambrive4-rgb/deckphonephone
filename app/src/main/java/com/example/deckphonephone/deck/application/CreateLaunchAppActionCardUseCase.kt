package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation

class CreateLaunchAppActionCardUseCase(
    private val repository: DeckRepository,
) {
    suspend operator fun invoke(
        categoryId: Long?,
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

        val card = repository.createActionCard(
            categoryId = categoryId,
            title = trimmedTitle,
            operation = ActionCardOperation.LaunchApp(
                packageName = app.packageName,
                appLabel = app.label.ifBlank { DEFAULT_APP_LABEL },
            ),
        )
        return DeckResult.Success(card)
    }
}

internal const val DEFAULT_APP_LABEL = "이름 없는 앱"
