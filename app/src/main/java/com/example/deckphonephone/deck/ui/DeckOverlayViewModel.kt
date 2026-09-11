package com.example.deckphonephone.deck.ui

import com.example.deckphonephone.deck.application.BluetoothDeviceConnectionMatcher
import com.example.deckphonephone.deck.application.ConnectedBluetoothDevice
import com.example.deckphonephone.deck.application.DeckUseCases
import com.example.deckphonephone.deck.domain.ActionCard
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeckOverlayViewModel(
    private val useCases: DeckUseCases,
    private val onFinished: () -> Unit,
    private val onTransientMessage: (String) -> Unit,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val _uiState = MutableStateFlow(DeckOverlayUiState())
    val uiState = _uiState.asStateFlow()

    private var cardsJob: Job? = null
    private var connectedBluetoothDevices: List<ConnectedBluetoothDevice> = emptyList()

    init {
        scope.launch {
            combine(
                useCases.observeCategories(),
                useCases.observeRootActionCards(),
            ) { categories, rootCards ->
                categories to rootCards
            }.collect { (categories, rootCards) ->
                _uiState.update { state ->
                    val displayedCards = if (state.selectedCategoryId == null) rootCards else state.actionCards
                    state.copy(
                        categories = categories,
                        rootActionCards = rootCards,
                        isCategoriesLoading = false,
                        connectedBluetoothActionCardIds = connectedBluetoothActionCardIds(displayedCards),
                    )
                }
            }
        }
        scope.launch {
            useCases.observeConnectedBluetoothDevices().collect { devices ->
                connectedBluetoothDevices = devices
                _uiState.update { state ->
                    val displayedCards = if (state.selectedCategoryId == null) state.rootActionCards else state.actionCards
                    state.copy(
                        connectedBluetoothActionCardIds = connectedBluetoothActionCardIds(displayedCards),
                    )
                }
            }
        }
    }

    fun selectCategory(categoryId: Long) {
        _uiState.update {
            it.copy(
                actionCards = emptyList(),
                connectedBluetoothActionCardIds = emptySet(),
                isActionCardsLoading = true,
                message = null,
            )
        }

        cardsJob?.cancel()
        cardsJob = scope.launch {
            useCases.observeActionCards(categoryId).collect { actionCards ->
                _uiState.update {
                    it.copy(
                        selectedCategoryId = categoryId,
                        actionCards = actionCards,
                        connectedBluetoothActionCardIds = connectedBluetoothActionCardIds(actionCards),
                        isActionCardsLoading = false,
                    )
                }
            }
        }
    }

    fun goBack() {
        if (_uiState.value.selectedCategoryId == null) {
            onFinished()
        } else {
            leaveCategory()
        }
    }

    fun close() {
        onFinished()
    }

    fun reorderHomeTiles(tiles: List<HomeOverlayTile>) {
        val sortItems = tiles.map { it.toSortItem() }
        scope.launch {
            useCases.reorderHomeItems(sortItems)
        }
    }

    fun reorderActionCards(cards: List<ActionCard>) {
        val cardIds = cards.map { it.id }
        scope.launch {
            useCases.reorderActionCards(cardIds)
        }
    }

    fun executeActionCard(card: ActionCard) {
        scope.launch {
            val feedback = useCases.executeActionCard(card).toOverlayExecutionFeedback()
            feedback.message?.let { message ->
                if (feedback.isTransientMessage) {
                    onTransientMessage(message)
                } else {
                    showMessage(message)
                }
            }
            if (feedback.shouldFinish) {
                onFinished()
            }
        }
    }

    fun messageShown() {
        _uiState.update { it.copy(message = null) }
    }

    fun clear() {
        cardsJob?.cancel()
        scope.cancel()
    }

    private fun leaveCategory() {
        cardsJob?.cancel()
        cardsJob = null
        _uiState.update {
            it.copy(
                selectedCategoryId = null,
                actionCards = emptyList(),
                connectedBluetoothActionCardIds = connectedBluetoothActionCardIds(it.rootActionCards),
                isActionCardsLoading = false,
                message = null,
            )
        }
    }

    private fun connectedBluetoothActionCardIds(actionCards: List<ActionCard>): Set<Long> {
        return BluetoothDeviceConnectionMatcher.connectedActionCardIds(
            actionCards = actionCards,
            connectedBluetoothDevices = connectedBluetoothDevices,
        )
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }
}
