package com.example.deckphonephone.deck.domain

data class ActionCard(
    val id: Long,
    val categoryId: Long? = null,
    val title: String,
    val description: String = "",
    val operation: ActionCardOperation,
    val isEnabled: Boolean = true,
    val orderIndex: Int = 0,
)
