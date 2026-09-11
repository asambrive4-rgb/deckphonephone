package com.example.deckphonephone.deck.domain

sealed interface HomeSortItem {
    val id: Long

    data class Category(override val id: Long) : HomeSortItem
    data class ActionCard(override val id: Long) : HomeSortItem
}
