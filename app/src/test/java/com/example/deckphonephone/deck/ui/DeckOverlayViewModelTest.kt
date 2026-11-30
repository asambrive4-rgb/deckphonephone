// 역할: Deck 오버레이 패널 뷰모델의 상태 전환 및 액션 실행 단위 테스트
package com.example.deckphonephone.deck.ui

import com.example.deckphonephone.deck.application.BluetoothDeviceActionPort
import com.example.deckphonephone.deck.application.BluetoothDeviceActionResult
import com.example.deckphonephone.deck.application.ConnectedBluetoothDevice
import com.example.deckphonephone.deck.application.ConnectedBluetoothDevicesPort
import com.example.deckphonephone.deck.application.CopyTextPort
import com.example.deckphonephone.deck.application.CopyTextResult
import com.example.deckphonephone.deck.application.CreateBluetoothDeviceActionCardUseCase
import com.example.deckphonephone.deck.application.CreateCategoryUseCase
import com.example.deckphonephone.deck.application.CreateTextActionCardUseCase
import com.example.deckphonephone.deck.application.CreateWebActionCardUseCase
import com.example.deckphonephone.deck.application.CreateWirelessDebuggingActionCardUseCase
import com.example.deckphonephone.deck.application.AppPreferenceRepository
import com.example.deckphonephone.deck.application.DeckRepository
import com.example.deckphonephone.deck.application.DeckUseCases
import com.example.deckphonephone.deck.application.DeleteActionCardUseCase
import com.example.deckphonephone.deck.application.DeleteCategoryUseCase
import com.example.deckphonephone.deck.application.ExecuteActionCardUseCase
import com.example.deckphonephone.deck.application.ListPairedBluetoothDevicesUseCase
import com.example.deckphonephone.deck.application.ObserveActionCardsUseCase
import com.example.deckphonephone.deck.application.ObserveCategoriesUseCase
import com.example.deckphonephone.deck.application.ObserveConnectedBluetoothDevicesUseCase
import com.example.deckphonephone.deck.application.ObserveWirelessDebuggingStatusUseCase
import com.example.deckphonephone.deck.application.WirelessDebuggingStatusPort
import com.example.deckphonephone.deck.application.ObserveOverlayHandPreferenceUseCase
import com.example.deckphonephone.deck.application.ObserveRootActionCardsUseCase
import com.example.deckphonephone.deck.application.OpenUrlPort
import com.example.deckphonephone.deck.application.OverlayHandPreference
import com.example.deckphonephone.deck.application.OpenUrlResult
import com.example.deckphonephone.deck.application.PairedBluetoothDevicesPort
import com.example.deckphonephone.deck.application.PairedBluetoothDevicesResult
import com.example.deckphonephone.deck.application.SetActionCardEnabledUseCase
import com.example.deckphonephone.deck.application.SetOverlayHandPreferenceUseCase
import com.example.deckphonephone.deck.application.UpdateBluetoothDeviceActionCardUseCase
import com.example.deckphonephone.deck.application.UpdateCategoryUseCase
import com.example.deckphonephone.deck.application.UpdateTextActionCardUseCase
import com.example.deckphonephone.deck.application.UpdateWebActionCardUseCase
import com.example.deckphonephone.deck.application.UpdateWirelessDebuggingActionCardUseCase
import com.example.deckphonephone.deck.application.WirelessDebuggingSettingsPort
import com.example.deckphonephone.deck.application.WirelessDebuggingSettingsResult
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import com.example.deckphonephone.deck.domain.DeckCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeckOverlayViewModelTest {
    @Test
    fun `selecting category keeps category screen until actionCards are emitted`() {
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flow { awaitCancellation() },
            ).toUseCases(),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.selectCategory(1L)

        val state = viewModel.uiState.value
        assertEquals(null, state.selectedCategoryId)
        assertTrue(state.isActionCardsLoading)
        assertEquals(emptyList<ActionCard>(), state.actionCards)

        viewModel.clear()
    }

    @Test
    fun `selecting category enters card screen when actionCards are emitted`() {
        val card = ActionCard(
            id = 10L,
            categoryId = 1L,
            title = "복사 슬롯",
            operation = ActionCardOperation.CopyText("hello"),
        )
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(listOf(card)),
            ).toUseCases(),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.selectCategory(1L)

        val state = viewModel.uiState.value
        assertEquals(1L, state.selectedCategoryId)
        assertEquals(false, state.isActionCardsLoading)
        assertEquals(listOf(card), state.actionCards)

        viewModel.clear()
    }

    @Test
    fun `leaving category resets selectedCategoryId but preserves actionCards during transition`() {
        val card = ActionCard(
            id = 10L,
            categoryId = 1L,
            title = "복사 슬롯",
            operation = ActionCardOperation.CopyText("hello"),
        )
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(listOf(card)),
            ).toUseCases(),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.selectCategory(1L)
        assertEquals(1L, viewModel.uiState.value.selectedCategoryId)
        assertEquals(listOf(card), viewModel.uiState.value.actionCards)

        viewModel.goBack()

        val state = viewModel.uiState.value
        assertEquals(null, state.selectedCategoryId)
        assertEquals(listOf(card), state.actionCards)
        assertEquals(false, state.isActionCardsLoading)

        viewModel.clear()
    }

    @Test
    fun `opening web card finishes overlay without message`() {
        var finishCount = 0
        val transientMessages = mutableListOf<String>()
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(emptyList()),
            ).toUseCases(),
            onFinished = { finishCount += 1 },
            onTransientMessage = transientMessages::add,
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.executeActionCard(webCard())

        assertEquals(1, finishCount)
        assertEquals(emptyList<String>(), transientMessages)
        assertEquals(null, viewModel.uiState.value.message)

        viewModel.clear()
    }

    @Test
    fun `copying text card shows transient message and finishes overlay`() {
        var finishCount = 0
        val transientMessages = mutableListOf<String>()
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(emptyList()),
            ).toUseCases(),
            onFinished = { finishCount += 1 },
            onTransientMessage = transientMessages::add,
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.executeActionCard(textCard())

        assertEquals(1, finishCount)
        assertEquals(listOf("복사했습니다"), transientMessages)
        assertEquals(null, viewModel.uiState.value.message)

        viewModel.clear()
    }

    @Test
    fun `starting bluetooth automation shows transient message and finishes overlay`() {
        var finishCount = 0
        val transientMessages = mutableListOf<String>()
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(emptyList()),
            ).toUseCases(),
            onFinished = { finishCount += 1 },
            onTransientMessage = transientMessages::add,
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.executeActionCard(bluetoothCard())

        assertEquals(1, finishCount)
        assertEquals(listOf("Bluetooth 설정에서 Buds을 찾는 중입니다."), transientMessages)
        assertEquals(null, viewModel.uiState.value.message)

        viewModel.clear()
    }

    @Test
    fun `connected bluetooth action card ids are exposed in overlay state`() {
        val card = bluetoothCard()
        val firstDevice = ConnectedBluetoothDevice(
            name = "Other name",
            address = "AC:80:0A:20:CB:AF",
        )
        val secondDevice = ConnectedBluetoothDevice(
            name = "Other name",
            address = "11:22:33:44:55:66",
        )
        val connectedDevices = MutableStateFlow(listOf(firstDevice))
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(listOf(card)),
            ).toUseCases(connectedDevices),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.selectCategory(1L)

        assertEquals(
            setOf(card.id),
            viewModel.uiState.value.connectedBluetoothActionCardIds,
        )

        connectedDevices.value = listOf(secondDevice)

        assertEquals(
            emptySet<Long>(),
            viewModel.uiState.value.connectedBluetoothActionCardIds,
        )

        viewModel.clear()
    }

    
    @Test
    fun `wireless debugging action card is recognized in connectedActionCardIds when wireless debugging is enabled`() {
        val wirelessCard = ActionCard(
            id = 77L,
            categoryId = 1L,
            title = "무선 디버깅",
            operation = ActionCardOperation.WirelessDebugging,
        )
        val wirelessStatusFlow = MutableStateFlow(false)
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(listOf(wirelessCard)),
            ).toUseCases(wirelessDebuggingStatusFlow = wirelessStatusFlow),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        viewModel.selectCategory(1L)

        assertEquals(emptySet<Long>(), viewModel.uiState.value.connectedActionCardIds)
        assertEquals(emptySet<Long>(), viewModel.uiState.value.connectedBluetoothActionCardIds)

        wirelessStatusFlow.value = true

        assertEquals(setOf(wirelessCard.id), viewModel.uiState.value.connectedActionCardIds)
        assertEquals(setOf(wirelessCard.id), viewModel.uiState.value.connectedBluetoothActionCardIds)

        viewModel.clear()
    }

    @Test
    fun `home screen contains both categories and action cards in homeTiles`() {
        val card = textCard()
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(emptyList()),
                rootActionCardsFlow = flowOf(listOf(card)),
            ).toUseCases(),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        val state = viewModel.uiState.value
        assertEquals(null, state.selectedCategoryId)
        assertEquals(1, state.categories.size)
        assertEquals(listOf(card), state.rootActionCards)

        val tiles = state.homeTiles
        assertEquals(2, tiles.size)
        assertTrue(tiles[0] is HomeOverlayTile.CategoryTile)
        assertEquals(1L, (tiles[0] as HomeOverlayTile.CategoryTile).category.id)
        assertTrue(tiles[1] is HomeOverlayTile.ActionCardTile)
        assertEquals(card.id, (tiles[1] as HomeOverlayTile.ActionCardTile).card.id)

        viewModel.clear()
    }

    @Test
    fun `executing action card from home screen finishes overlay`() {
        var finished = false
        val card = textCard()
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(emptyList()),
                rootActionCardsFlow = flowOf(listOf(card)),
            ).toUseCases(),
            onFinished = { finished = true },
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        assertEquals(null, viewModel.uiState.value.selectedCategoryId)
        viewModel.executeActionCard(card)

        assertTrue(finished)
        viewModel.clear()
    }

    @Test
    fun `connected bluetooth action card on home screen is recognized in connectedBluetoothActionCardIds`() {
        val card = bluetoothCard()
        val connectedDevice = ConnectedBluetoothDevice(
            name = "Buds",
            address = "AC:80:0A:20:CB:AF",
        )
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(emptyList()),
                rootActionCardsFlow = flowOf(listOf(card)),
            ).toUseCases(
                connectedDevicesFlow = flowOf(listOf(connectedDevice)),
            ),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        assertEquals(null, viewModel.uiState.value.selectedCategoryId)
        assertEquals(
            setOf(card.id),
            viewModel.uiState.value.connectedBluetoothActionCardIds,
        )

        viewModel.clear()
    }

    @Test
    fun `returning from category to home restores bluetooth connection state for home tiles`() {
        val homeCard = bluetoothCard()
        val categoryCard = textCard()
        val connectedDevice = ConnectedBluetoothDevice(
            name = "Buds",
            address = "AC:80:0A:20:CB:AF",
        )
        val viewModel = DeckOverlayViewModel(
            useCases = FakeDeckRepository(
                actionCardsFlow = flowOf(listOf(categoryCard)),
                rootActionCardsFlow = flowOf(listOf(homeCard)),
            ).toUseCases(
                connectedDevicesFlow = flowOf(listOf(connectedDevice)),
            ),
            onFinished = {},
            onTransientMessage = {},
            dispatcher = Dispatchers.Unconfined,
        )

        // 홈 화면에서 블루투스 카드 연결 감지
        assertEquals(setOf(homeCard.id), viewModel.uiState.value.connectedBluetoothActionCardIds)

        // 카테고리 진입: 카테고리 내부 카드(textCard)는 블루투스 카드가 아니므로 연결 ID 비어있음
        viewModel.selectCategory(1L)
        assertEquals(emptySet<Long>(), viewModel.uiState.value.connectedBluetoothActionCardIds)

        // 뒤로가기(홈 복귀): 홈 타일의 블루투스 연결 ID 복원됨
        viewModel.goBack()
        assertEquals(null, viewModel.uiState.value.selectedCategoryId)
        assertEquals(setOf(homeCard.id), viewModel.uiState.value.connectedBluetoothActionCardIds)

        viewModel.clear()
    }
}

private fun webCard() = ActionCard(
    id = 20L,
    categoryId = 1L,
    title = "Web",
    operation = ActionCardOperation.OpenUrl("https://example.com"),
)

private fun textCard() = ActionCard(
    id = 21L,
    categoryId = 1L,
    title = "Copy",
    operation = ActionCardOperation.CopyText("hello"),
)

private fun bluetoothCard() = ActionCard(
    id = 22L,
    categoryId = 1L,
    title = "Buds",
    operation = ActionCardOperation.BluetoothDevice(
        deviceName = "Buds",
        deviceAddress = "AC:80:0A:20:CB:AF",
    ),
)

private class FakeDeckRepository(
    private val actionCardsFlow: Flow<List<ActionCard>>,
    private val rootActionCardsFlow: Flow<List<ActionCard>> = flowOf(emptyList()),
) : DeckRepository {
    override fun observeCategories(): Flow<List<DeckCategory>> {
        return flowOf(
            listOf(
                DeckCategory(
                    id = 1L,
                    name = "자주 쓰는 슬롯",
                ),
            ),
        )
    }

    override fun observeActionCards(categoryId: Long): Flow<List<ActionCard>> {
        return actionCardsFlow
    }

    override fun observeRootActionCards(): Flow<List<ActionCard>> {
        return rootActionCardsFlow
    }

    override suspend fun createCategory(
        name: String,
        description: String,
        isEnabled: Boolean,
    ): DeckCategory = error("Not used")

    override suspend fun createActionCard(
        categoryId: Long?,
        title: String,
        description: String,
        operation: ActionCardOperation,
        isEnabled: Boolean,
    ): ActionCard = error("Not used")

    override suspend fun updateCategory(category: DeckCategory): DeckCategory = error("Not used")

    override suspend fun deleteCategory(categoryId: Long) = error("Not used")

    override suspend fun updateActionCard(card: ActionCard): ActionCard = error("Not used")

    override suspend fun deleteActionCard(actionCardId: Long) = error("Not used")

    override suspend fun reorderHomeItems(items: List<com.example.deckphonephone.deck.domain.HomeSortItem>) = error("Not used")

    override suspend fun reorderActionCards(cardIds: List<Long>) = error("Not used")
}

private class FakeAppPreferenceRepository : AppPreferenceRepository {
    private val handPreference = MutableStateFlow(OverlayHandPreference.Right)

    override val overlayHandPreference: StateFlow<OverlayHandPreference> = handPreference

    override suspend fun setOverlayHandPreference(overlayHandPreference: OverlayHandPreference) {
        handPreference.value = overlayHandPreference
    }
}

private fun DeckRepository.toUseCases(
    connectedDevicesFlow: Flow<List<ConnectedBluetoothDevice>> = flowOf(emptyList()),
    wirelessDebuggingStatusFlow: Flow<Boolean> = flowOf(false),
): DeckUseCases {
    val appPreferenceRepository = FakeAppPreferenceRepository()

    return DeckUseCases(
        createCategory = CreateCategoryUseCase(this),
        observeCategories = ObserveCategoriesUseCase(this),
        updateCategory = UpdateCategoryUseCase(this),
        deleteCategory = DeleteCategoryUseCase(this),
        createTextActionCard = CreateTextActionCardUseCase(this),
        createWebActionCard = CreateWebActionCardUseCase(this),
        createBluetoothDeviceActionCard = CreateBluetoothDeviceActionCardUseCase(this),
        createWirelessDebuggingActionCard = CreateWirelessDebuggingActionCardUseCase(this),
        listPairedBluetoothDevices = ListPairedBluetoothDevicesUseCase(EmptyPairedBluetoothDevicesPort),
        observeConnectedBluetoothDevices = ObserveConnectedBluetoothDevicesUseCase(
            FakeConnectedBluetoothDevicesPort(connectedDevicesFlow),
        ),
        observeWirelessDebuggingStatus = ObserveWirelessDebuggingStatusUseCase(
            FakeWirelessDebuggingStatusPort(wirelessDebuggingStatusFlow),
        ),
        observeActionCards = ObserveActionCardsUseCase(this),
        observeRootActionCards = ObserveRootActionCardsUseCase(this),
        updateTextActionCard = UpdateTextActionCardUseCase(this),
        updateWebActionCard = UpdateWebActionCardUseCase(this),
        updateBluetoothDeviceActionCard = UpdateBluetoothDeviceActionCardUseCase(this),
        updateWirelessDebuggingActionCard = UpdateWirelessDebuggingActionCardUseCase(this),
        createLaunchAppActionCard = com.example.deckphonephone.deck.application.CreateLaunchAppActionCardUseCase(this),
        listInstalledApps = com.example.deckphonephone.deck.application.ListInstalledAppsUseCase(EmptyInstalledAppsPort),
        updateLaunchAppActionCard = com.example.deckphonephone.deck.application.UpdateLaunchAppActionCardUseCase(this),
        deleteActionCard = DeleteActionCardUseCase(this),
        setActionCardEnabled = SetActionCardEnabledUseCase(this),
        executeActionCard = ExecuteActionCardUseCase(
            openUrlPort = AlwaysSuccessfulOpenUrlPort,
            copyTextPort = AlwaysSuccessfulCopyTextPort,
            bluetoothDeviceActionPort = AlwaysSuccessfulBluetoothDeviceActionPort,
            wirelessDebuggingSettingsPort = AlwaysSuccessfulWirelessDebuggingSettingsPort,
            launchInstalledAppPort = AlwaysSuccessfulLaunchInstalledAppPort,
        ),
        observeOverlayHandPreference = ObserveOverlayHandPreferenceUseCase(appPreferenceRepository),
        setOverlayHandPreference = SetOverlayHandPreferenceUseCase(appPreferenceRepository),
        reorderHomeItems = com.example.deckphonephone.deck.application.ReorderHomeItemsUseCase(this),
        reorderActionCards = com.example.deckphonephone.deck.application.ReorderActionCardsUseCase(this),
    )
}

private class FakeConnectedBluetoothDevicesPort(
    private val connectedDevicesFlow: Flow<List<ConnectedBluetoothDevice>>,
) : ConnectedBluetoothDevicesPort {
    override fun observeConnectedBluetoothDevices(): Flow<List<ConnectedBluetoothDevice>> {
        return connectedDevicesFlow
    }
}

private object EmptyPairedBluetoothDevicesPort : PairedBluetoothDevicesPort {
    override suspend fun listPairedBluetoothDevices(): PairedBluetoothDevicesResult {
        return PairedBluetoothDevicesResult.Success(emptyList())
    }
}

private object AlwaysSuccessfulOpenUrlPort : OpenUrlPort {
    override suspend fun openUrl(url: String): OpenUrlResult = OpenUrlResult.Success
}

private object AlwaysSuccessfulCopyTextPort : CopyTextPort {
    override suspend fun copyText(text: String): CopyTextResult = CopyTextResult.Success
}

private object AlwaysSuccessfulBluetoothDeviceActionPort : BluetoothDeviceActionPort {
    override suspend fun startBluetoothDeviceAction(
        deviceName: String,
        deviceAddress: String,
    ): BluetoothDeviceActionResult = BluetoothDeviceActionResult.Started
}

private object AlwaysSuccessfulWirelessDebuggingSettingsPort : WirelessDebuggingSettingsPort {
    override suspend fun openWirelessDebuggingSettings(): WirelessDebuggingSettingsResult =
        WirelessDebuggingSettingsResult.Success
}

private class FakeWirelessDebuggingStatusPort(
    private val statusFlow: Flow<Boolean>,
) : WirelessDebuggingStatusPort {
    override fun observeWirelessDebuggingStatus(): Flow<Boolean> = statusFlow
}

private object EmptyInstalledAppsPort : com.example.deckphonephone.deck.application.InstalledAppsPort {
    override suspend fun listInstalledApps(): com.example.deckphonephone.deck.application.InstalledAppsResult {
        return com.example.deckphonephone.deck.application.InstalledAppsResult.Success(emptyList())
    }
}

private object AlwaysSuccessfulLaunchInstalledAppPort : com.example.deckphonephone.deck.application.LaunchInstalledAppPort {
    override suspend fun launchInstalledApp(packageName: String): com.example.deckphonephone.deck.application.LaunchInstalledAppResult {
        return com.example.deckphonephone.deck.application.LaunchInstalledAppResult.Success
    }
}
