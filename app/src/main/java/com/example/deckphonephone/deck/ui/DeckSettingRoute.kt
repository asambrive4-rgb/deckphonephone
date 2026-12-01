// 역할: Deck 설정 화면의 상태 수집 및 권한/이벤트 라우팅 컴포저블
package com.example.deckphonephone.deck.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.deckphonephone.deck.platform.AndroidNotificationAccessGateway
import com.example.deckphonephone.deck.platform.rememberBluetoothConnectPermissionRequester
import kotlinx.coroutines.launch

@Composable
fun DeckSettingRoute(
    viewModel: DeckSettingViewModel,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    onBeforeOpenExternalSettings: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val latestBeforeOpenExternalSettings by rememberUpdatedState(onBeforeOpenExternalSettings)
    val notificationAccessGateway = remember(context) {
        AndroidNotificationAccessGateway(context)
    }
    var isNotificationAccessGranted by remember(notificationAccessGateway) {
        mutableStateOf(notificationAccessGateway.isNotificationAccessGranted())
    }
    val requestBluetoothPermissionOrLoadDevices = rememberBluetoothConnectPermissionRequester(
        onPermissionGranted = viewModel::loadPairedBluetoothDevices,
        onPermissionDenied = viewModel::bluetoothPermissionDenied,
    )

    LifecycleResumeEffect(notificationAccessGateway) {
        isNotificationAccessGranted = notificationAccessGateway.isNotificationAccessGranted()
        onPauseOrDispose {}
    }

    LaunchedEffect(
        uiState.isCreatingActionCard,
        uiState.selectedActionCardType,
        uiState.editingActionCard?.actionCardId,
        uiState.editingActionCard?.selectedActionCardType,
    ) {
        val createNeedsBluetooth = uiState.isCreatingActionCard && uiState.selectedActionCardType == ActionCardType.Bluetooth
        val editNeedsBluetooth = uiState.editingActionCard?.selectedActionCardType == ActionCardType.Bluetooth
        if (createNeedsBluetooth || editNeedsBluetooth) {
            requestBluetoothPermissionOrLoadDevices()
        }

        val createNeedsInstalledApps = uiState.isCreatingActionCard &&
            uiState.selectedActionCardType == ActionCardType.LaunchApp
        val editNeedsInstalledApps =
            uiState.editingActionCard?.selectedActionCardType == ActionCardType.LaunchApp
        if (createNeedsInstalledApps || editNeedsInstalledApps) {
            viewModel.loadInstalledApps()
        }
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    BackHandler {
        if (uiState.selectedCategoryId == null) {
            onExit()
        } else {
            viewModel.leaveCategory()
        }
    }

    if (uiState.isCategoriesLoading) {
        Surface(
            color = DeckUiColors.categoryScreenBackground,
            modifier = modifier.fillMaxSize(),
        ) {}
        return
    }

    val openNotificationAccessSettings = remember(
        context,
        notificationAccessGateway,
        coroutineScope,
        snackbarHostState,
    ) {
        {
            latestBeforeOpenExternalSettings()
            val opened = runCatching {
                context.startActivity(notificationAccessGateway.createPermissionSettingsIntent())
            }.recoverCatching { throwable ->
                if (throwable is ActivityNotFoundException || throwable is SecurityException) {
                    context.startActivity(notificationAccessGateway.createFallbackSettingsIntent())
                } else {
                    throw throwable
                }
            }.isSuccess
            if (!opened) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("알림 접근 설정 화면을 열지 못했습니다.")
                }
            }
        }
    }

    DeckSettingScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onCategoryNameChanged = viewModel::onCategoryNameChanged,
        onCreateChoiceRequested = viewModel::requestCreateChoice,
        onDismissCreateChoice = viewModel::dismissCreateChoice,
        onCreateCategoryRequested = viewModel::requestCreateCategory,
        onDismissCreateCategory = viewModel::dismissCreateCategory,
        onCreateCategory = viewModel::createCategory,
        onCategorySelected = viewModel::selectCategory,
        onEditCategory = viewModel::requestEditCategory,
        onDeleteCategory = viewModel::requestDeleteCategory,
        onBack = viewModel::leaveCategory,
        onActionCardTitleChanged = viewModel::onActionCardTitleChanged,
        onActionCardPayloadChanged = viewModel::onActionCardPayloadChanged,
        onActionCardTypeChanged = viewModel::onActionCardTypeChanged,
        onBluetoothDeviceSelected = viewModel::onBluetoothDeviceSelected,
        onInstalledAppSelected = viewModel::onInstalledAppSelected,
        onCreateActionCardRequested = viewModel::requestCreateActionCard,
        onDismissCreateActionCard = viewModel::dismissCreateActionCard,
        onOpenAppSettings = viewModel::requestAppSettings,
        onDismissAppSettings = viewModel::dismissAppSettings,
        onOverlayRightHandedChanged = viewModel::setOverlayRightHanded,
        onCreateActionCard = viewModel::createActionCard,
        onActionCardClicked = viewModel::executeActionCard,
        onEditActionCard = viewModel::requestEditActionCard,
        onToggleActionCardEnabled = viewModel::toggleActionCardEnabled,
        onDeleteActionCard = viewModel::requestDeleteActionCard,
        onReorderHomeTiles = viewModel::reorderHomeTiles,
        onReorderActionCards = viewModel::reorderActionCards,
        onEditingCategoryNameChanged = viewModel::onEditingCategoryNameChanged,
        onSaveCategoryEdit = viewModel::saveCategoryEdit,
        onDismissCategoryEdit = viewModel::dismissCategoryEdit,
        onEditingActionCardTitleChanged = viewModel::onEditingActionCardTitleChanged,
        onEditingActionCardPayloadChanged = viewModel::onEditingActionCardPayloadChanged,
        onEditingActionCardTypeChanged = viewModel::onEditingActionCardTypeChanged,
        onEditingBluetoothDeviceSelected = viewModel::onEditingBluetoothDeviceSelected,
        onEditingInstalledAppSelected = viewModel::onEditingInstalledAppSelected,
        onEditingActionCardEnabledChanged = viewModel::onEditingActionCardEnabledChanged,
        onSaveActionCardEdit = viewModel::saveActionCardEdit,
        onDismissActionCardEdit = viewModel::dismissActionCardEdit,
        onConfirmDelete = viewModel::confirmDelete,
        onDismissDelete = viewModel::dismissDeleteConfirmation,
        isNotificationAccessGranted = isNotificationAccessGranted,
        onOpenNotificationAccessSettings = openNotificationAccessSettings,
        modifier = modifier,
    )
}
