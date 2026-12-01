package com.example.deckphonephone.deck.ui

import com.example.deckphonephone.deck.application.ActionCardConnectionMatcher
import com.example.deckphonephone.deck.application.ConnectedBluetoothDevice
import com.example.deckphonephone.deck.application.DeckUseCases
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.DeckCategory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart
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
    private var isWirelessDebuggingEnabled: Boolean = false

    private data class ObservedState(
        val categories: List<DeckCategory>,
        val rootActionCards: List<ActionCard>,
        val connectedBluetoothDevices: List<ConnectedBluetoothDevice>,
        val isWirelessDebuggingEnabled: Boolean,
    )

    init {
        scope.launch {
            combine(
                useCases.observeCategories(),
                useCases.observeRootActionCards(),
                useCases.observeConnectedBluetoothDevices()
                    .onStart { emit(emptyList()) }
                    .distinctUntilChanged(),
                useCases.observeWirelessDebuggingStatus()
                    .onStart { emit(false) }
                    .distinctUntilChanged(),
            ) { categories, rootCards, devices, isWirelessEnabled ->
                ObservedState(
                    categories = categories,
                    rootActionCards = rootCards,
                    connectedBluetoothDevices = devices,
                    isWirelessDebuggingEnabled = isWirelessEnabled,
                )
            }.collect { observed ->
                connectedBluetoothDevices = observed.connectedBluetoothDevices
                isWirelessDebuggingEnabled = observed.isWirelessDebuggingEnabled
                _uiState.update { state ->
                    val displayedCards = if (state.selectedCategoryId == null) {
                        observed.rootActionCards
                    } else {
                        state.actionCards
                    }
                    val ids = connectedActionCardIds(displayedCards)
                    state.copy(
                        categories = observed.categories,
                        rootActionCards = observed.rootActionCards,
                        isCategoriesLoading = false,
                        connectedActionCardIds = ids,
                        connectedBluetoothActionCardIds = ids,
                    )
                }
            }
        }
    }

    fun selectCategory(categoryId: Long) {
        _uiState.update {
            it.copy(
                actionCards = emptyList(),
                connectedActionCardIds = emptySet(),
                connectedBluetoothActionCardIds = emptySet(),
                isActionCardsLoading = true,
                message = null,
            )
        }

        cardsJob?.cancel()
        cardsJob = scope.launch {
            useCases.observeActionCards(categoryId).collect { actionCards ->
                val ids = connectedActionCardIds(actionCards)
                _uiState.update {
                    it.copy(
                        selectedCategoryId = categoryId,
                        actionCards = actionCards,
                        connectedActionCardIds = ids,
                        connectedBluetoothActionCardIds = ids,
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
            val ids = connectedActionCardIds(it.rootActionCards)
            it.copy(
                selectedCategoryId = null,
                connectedActionCardIds = ids,
                connectedBluetoothActionCardIds = ids,
                isActionCardsLoading = false,
                message = null,
            )
        }
    }

    private fun connectedActionCardIds(actionCards: List<ActionCard>): Set<Long> {
        return ActionCardConnectionMatcher.connectedActionCardIds(
            actionCards = actionCards,
            connectedBluetoothDevices = connectedBluetoothDevices,
            isWirelessDebuggingEnabled = isWirelessDebuggingEnabled,
        )
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(message = message) }
    }
}
