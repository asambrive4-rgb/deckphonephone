// 역할: Deck 설정 화면 UI 상태 모델
package com.example.deckphonephone.deck.ui

import com.example.deckphonephone.deck.application.InstalledApp
import com.example.deckphonephone.deck.application.OverlayHandPreference
import com.example.deckphonephone.deck.application.PairedBluetoothDevice
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.DeckCategory

data class DeckSettingUiState(
    val categories: List<DeckCategory> = emptyList(),
    val isCategoriesLoading: Boolean = true,
    val selectedCategoryId: Long? = null,
    val actionCards: List<ActionCard> = emptyList(),
    val rootActionCards: List<ActionCard> = emptyList(),
    val isActionCardsLoading: Boolean = false,
    val isCreateChoiceOpen: Boolean = false,
    val categoryNameInput: String = "",
    val isCreatingCategory: Boolean = false,
    val actionCardTitleInput: String = "",
    val actionCardPayloadInput: String = "",
    val selectedActionCardType: ActionCardType = ActionCardType.Text,
    val selectedBluetoothDevice: PairedBluetoothDevice? = null,
    val pairedBluetoothDevices: List<PairedBluetoothDevice> = emptyList(),
    val selectedInstalledApp: InstalledApp? = null,
    val installedApps: List<InstalledApp> = emptyList(),
    val isInstalledAppsLoading: Boolean = false,
    val connectedActionCardIds: Set<Long> = emptySet(),
    val connectedBluetoothActionCardIds: Set<Long> = connectedActionCardIds,
    val isBluetoothDevicesLoading: Boolean = false,
    val isCreatingActionCard: Boolean = false,
    val overlayHandPreference: OverlayHandPreference = OverlayHandPreference.Right,
    val isAppSettingsOpen: Boolean = false,
    val editingCategory: CategoryEditState? = null,
    val editingActionCard: ActionCardEditState? = null,
    val deleteTarget: DeleteTarget? = null,
    val message: String? = null,
) {
    val homeTiles: List<HomeOverlayTile>
        get() = buildHomeOverlayTiles(categories, rootActionCards)
}

data class CategoryEditState(
    val categoryId: Long,
    val name: String,
)

data class ActionCardEditState(
    val actionCardId: Long,
    val title: String,
    val payload: String,
    val selectedActionCardType: ActionCardType,
    val selectedBluetoothDevice: PairedBluetoothDevice?,
    val isEnabled: Boolean,
    val selectedInstalledApp: InstalledApp? = null,
)

enum class ActionCardType {
    Text,
    Web,
    Bluetooth,
    LaunchApp,
    WirelessDebugging,
}

sealed interface DeleteTarget {
    data class Category(val category: DeckCategory) : DeleteTarget
    data class ActionCard(
        val actionCard: com.example.deckphonephone.deck.domain.ActionCard,
    ) : DeleteTarget
}
