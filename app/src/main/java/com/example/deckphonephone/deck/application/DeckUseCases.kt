// 역할: 도메인 기능 실행을 위한 유스케이스 집합 컨테이너
package com.example.deckphonephone.deck.application

data class DeckUseCases(
    val createCategory: CreateCategoryUseCase,
    val observeCategories: ObserveCategoriesUseCase,
    val updateCategory: UpdateCategoryUseCase,
    val deleteCategory: DeleteCategoryUseCase,
    val createTextActionCard: CreateTextActionCardUseCase,
    val createWebActionCard: CreateWebActionCardUseCase,
    val createBluetoothDeviceActionCard: CreateBluetoothDeviceActionCardUseCase,
    val createLaunchAppActionCard: CreateLaunchAppActionCardUseCase,
    val createWirelessDebuggingActionCard: CreateWirelessDebuggingActionCardUseCase,
    val listPairedBluetoothDevices: ListPairedBluetoothDevicesUseCase,
    val listInstalledApps: ListInstalledAppsUseCase,
    val observeConnectedBluetoothDevices: ObserveConnectedBluetoothDevicesUseCase,
    val observeWirelessDebuggingStatus: ObserveWirelessDebuggingStatusUseCase,
    val observeActionCards: ObserveActionCardsUseCase,
    val observeRootActionCards: ObserveRootActionCardsUseCase,
    val updateTextActionCard: UpdateTextActionCardUseCase,
    val updateWebActionCard: UpdateWebActionCardUseCase,
    val updateBluetoothDeviceActionCard: UpdateBluetoothDeviceActionCardUseCase,
    val updateLaunchAppActionCard: UpdateLaunchAppActionCardUseCase,
    val updateWirelessDebuggingActionCard: UpdateWirelessDebuggingActionCardUseCase,
    val deleteActionCard: DeleteActionCardUseCase,
    val setActionCardEnabled: SetActionCardEnabledUseCase,
    val executeActionCard: ExecuteActionCardUseCase,
    val observeOverlayHandPreference: ObserveOverlayHandPreferenceUseCase,
    val setOverlayHandPreference: SetOverlayHandPreferenceUseCase,
    val reorderHomeItems: ReorderHomeItemsUseCase,
    val reorderActionCards: ReorderActionCardsUseCase,
)

