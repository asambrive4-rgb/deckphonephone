// 역할: 의존성 주입 및 앱 전역 UseCase 컨테이너
package com.example.deckphonephone

import android.content.Context
import com.example.deckphonephone.deck.application.CreateBluetoothDeviceActionCardUseCase
import com.example.deckphonephone.deck.application.CreateCategoryUseCase
import com.example.deckphonephone.deck.application.CreateLaunchAppActionCardUseCase
import com.example.deckphonephone.deck.application.ListInstalledAppsUseCase
import com.example.deckphonephone.deck.application.UpdateLaunchAppActionCardUseCase
import com.example.deckphonephone.deck.platform.AndroidInstalledAppsAdapter
import com.example.deckphonephone.deck.platform.AndroidLaunchInstalledAppAdapter
import com.example.deckphonephone.deck.application.CreateTextActionCardUseCase
import com.example.deckphonephone.deck.application.CreateWebActionCardUseCase
import com.example.deckphonephone.deck.application.CreateWirelessDebuggingActionCardUseCase
import com.example.deckphonephone.deck.application.DeckUseCases
import com.example.deckphonephone.deck.application.DeleteActionCardUseCase
import com.example.deckphonephone.deck.application.DeleteCategoryUseCase
import com.example.deckphonephone.deck.application.ExecuteActionCardUseCase
import com.example.deckphonephone.deck.application.ListPairedBluetoothDevicesUseCase
import com.example.deckphonephone.deck.application.ObserveConnectedBluetoothDevicesUseCase
import com.example.deckphonephone.deck.application.ObserveWirelessDebuggingStatusUseCase
import com.example.deckphonephone.deck.application.ObserveActionCardsUseCase
import com.example.deckphonephone.deck.application.ObserveRootActionCardsUseCase
import com.example.deckphonephone.deck.application.ObserveCategoriesUseCase
import com.example.deckphonephone.deck.application.ObserveOverlayHandPreferenceUseCase
import com.example.deckphonephone.deck.application.ReorderActionCardsUseCase
import com.example.deckphonephone.deck.application.ReorderHomeItemsUseCase
import com.example.deckphonephone.deck.application.SetActionCardEnabledUseCase
import com.example.deckphonephone.deck.application.SetOverlayHandPreferenceUseCase
import com.example.deckphonephone.deck.application.UpdateBluetoothDeviceActionCardUseCase
import com.example.deckphonephone.deck.application.UpdateCategoryUseCase
import com.example.deckphonephone.deck.application.UpdateTextActionCardUseCase
import com.example.deckphonephone.deck.application.UpdateWebActionCardUseCase
import com.example.deckphonephone.deck.application.UpdateWirelessDebuggingActionCardUseCase
import com.example.deckphonephone.deck.data.local.DeckDatabase
import com.example.deckphonephone.deck.data.local.RoomDeckRepository
import com.example.deckphonephone.deck.data.local.SharedPreferencesAppPreferenceRepository
import com.example.deckphonephone.deck.platform.AndroidBluetoothDeviceActionAdapter
import com.example.deckphonephone.deck.platform.AndroidClipboardCopyTextAdapter
import com.example.deckphonephone.deck.platform.AndroidConnectedBluetoothDevicesAdapter
import com.example.deckphonephone.deck.platform.AndroidOpenUrlAdapter
import com.example.deckphonephone.deck.platform.AndroidPairedBluetoothDevicesAdapter
import com.example.deckphonephone.deck.platform.AndroidWirelessDebuggingSettingsAdapter
import com.example.deckphonephone.deck.platform.AndroidWirelessDebuggingStatusAdapter

class DeckAppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = DeckDatabase.get(appContext)
    private val repository = RoomDeckRepository(database.deckDao())
    private val appPreferenceRepository = SharedPreferencesAppPreferenceRepository(appContext)
    private val openUrlAdapter = AndroidOpenUrlAdapter(appContext)
    private val copyTextAdapter = AndroidClipboardCopyTextAdapter(appContext)
    private val pairedBluetoothDevicesAdapter = AndroidPairedBluetoothDevicesAdapter(appContext)
    private val connectedBluetoothDevicesAdapter = AndroidConnectedBluetoothDevicesAdapter(appContext)
    private val bluetoothDeviceActionAdapter = AndroidBluetoothDeviceActionAdapter(appContext)
    private val installedAppsAdapter = AndroidInstalledAppsAdapter(appContext)
    private val launchInstalledAppAdapter = AndroidLaunchInstalledAppAdapter(appContext)
    private val wirelessDebuggingSettingsAdapter = AndroidWirelessDebuggingSettingsAdapter(appContext)
    private val wirelessDebuggingStatusAdapter = AndroidWirelessDebuggingStatusAdapter(appContext)

    val useCases = DeckUseCases(
        createCategory = CreateCategoryUseCase(repository),
        observeCategories = ObserveCategoriesUseCase(repository),
        updateCategory = UpdateCategoryUseCase(repository),
        deleteCategory = DeleteCategoryUseCase(repository),
        createTextActionCard = CreateTextActionCardUseCase(repository),
        createWebActionCard = CreateWebActionCardUseCase(repository),
        createBluetoothDeviceActionCard = CreateBluetoothDeviceActionCardUseCase(repository),
        createLaunchAppActionCard = CreateLaunchAppActionCardUseCase(repository),
        createWirelessDebuggingActionCard = CreateWirelessDebuggingActionCardUseCase(repository),
        listPairedBluetoothDevices = ListPairedBluetoothDevicesUseCase(pairedBluetoothDevicesAdapter),
        listInstalledApps = ListInstalledAppsUseCase(installedAppsAdapter),
        observeConnectedBluetoothDevices = ObserveConnectedBluetoothDevicesUseCase(
            connectedBluetoothDevicesAdapter,
        ),
        observeWirelessDebuggingStatus = ObserveWirelessDebuggingStatusUseCase(
            wirelessDebuggingStatusAdapter,
        ),
        observeActionCards = ObserveActionCardsUseCase(repository),
        observeRootActionCards = ObserveRootActionCardsUseCase(repository),
        updateTextActionCard = UpdateTextActionCardUseCase(repository),
        updateWebActionCard = UpdateWebActionCardUseCase(repository),
        updateBluetoothDeviceActionCard = UpdateBluetoothDeviceActionCardUseCase(repository),
        updateLaunchAppActionCard = UpdateLaunchAppActionCardUseCase(repository),
        updateWirelessDebuggingActionCard = UpdateWirelessDebuggingActionCardUseCase(repository),
        deleteActionCard = DeleteActionCardUseCase(repository),
        setActionCardEnabled = SetActionCardEnabledUseCase(repository),
        executeActionCard = ExecuteActionCardUseCase(
            openUrlPort = openUrlAdapter,
            copyTextPort = copyTextAdapter,
            bluetoothDeviceActionPort = bluetoothDeviceActionAdapter,
            launchInstalledAppPort = launchInstalledAppAdapter,
            wirelessDebuggingSettingsPort = wirelessDebuggingSettingsAdapter,
        ),
        observeOverlayHandPreference = ObserveOverlayHandPreferenceUseCase(appPreferenceRepository),
        setOverlayHandPreference = SetOverlayHandPreferenceUseCase(appPreferenceRepository),
        reorderHomeItems = ReorderHomeItemsUseCase(repository),
        reorderActionCards = ReorderActionCardsUseCase(repository),
    )

    companion object {
        @Volatile
        private var instance: DeckAppContainer? = null

        fun getInstance(context: Context): DeckAppContainer {
            return instance ?: synchronized(this) {
                instance ?: DeckAppContainer(context.applicationContext).also { instance = it }
            }
        }
    }
}
