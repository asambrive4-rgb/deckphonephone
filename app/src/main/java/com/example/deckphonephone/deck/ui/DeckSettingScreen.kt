// 역할: Deck 설정 화면 레이아웃 및 카테고리/카드 관리 UI
package com.example.deckphonephone.deck.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.deck.application.InstalledApp
import com.example.deckphonephone.deck.application.OverlayHandPreference
import com.example.deckphonephone.deck.application.PairedBluetoothDevice
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.DeckCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckSettingScreen(
    uiState: DeckSettingUiState,
    snackbarHostState: SnackbarHostState,
    onCategoryNameChanged: (String) -> Unit,
    onCreateChoiceRequested: () -> Unit,
    onDismissCreateChoice: () -> Unit,
    onCreateCategoryRequested: () -> Unit,
    onDismissCreateCategory: () -> Unit,
    onCreateCategory: () -> Unit,
    onCategorySelected: (Long) -> Unit,
    onEditCategory: (DeckCategory) -> Unit,
    onDeleteCategory: (DeckCategory) -> Unit,
    onBack: () -> Unit,
    onActionCardTitleChanged: (String) -> Unit,
    onActionCardPayloadChanged: (String) -> Unit,
    onActionCardTypeChanged: (ActionCardType) -> Unit,
    onBluetoothDeviceSelected: (PairedBluetoothDevice) -> Unit,
    onInstalledAppSelected: (InstalledApp) -> Unit,
    onCreateActionCardRequested: () -> Unit,
    onDismissCreateActionCard: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onDismissAppSettings: () -> Unit,
    onOverlayRightHandedChanged: (Boolean) -> Unit,
    onCreateActionCard: () -> Unit,
    onActionCardClicked: (ActionCard) -> Unit,
    onEditActionCard: (ActionCard) -> Unit,
    onToggleActionCardEnabled: (ActionCard) -> Unit,
    onDeleteActionCard: (ActionCard) -> Unit,
    onReorderHomeTiles: (List<HomeOverlayTile>) -> Unit = {},
    onReorderActionCards: (List<ActionCard>) -> Unit = {},
    onEditingCategoryNameChanged: (String) -> Unit,
    onSaveCategoryEdit: () -> Unit,
    onDismissCategoryEdit: () -> Unit,
    onEditingActionCardTitleChanged: (String) -> Unit,
    onEditingActionCardPayloadChanged: (String) -> Unit,
    onEditingActionCardTypeChanged: (ActionCardType) -> Unit,
    onEditingBluetoothDeviceSelected: (PairedBluetoothDevice) -> Unit,
    onEditingInstalledAppSelected: (InstalledApp) -> Unit,
    onEditingActionCardEnabledChanged: (Boolean) -> Unit,
    onSaveActionCardEdit: () -> Unit,
    onDismissActionCardEdit: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    isNotificationAccessGranted: Boolean = false,
    onOpenNotificationAccessSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val selectedCategory = remember(uiState.categories, uiState.selectedCategoryId) {
        uiState.categories.firstOrNull { it.id == uiState.selectedCategoryId }
    }
    val homeTiles = remember(uiState.categories, uiState.rootActionCards) {
        uiState.homeTiles
    }
    val targetBackground = if (selectedCategory == null) {
        DeckUiColors.categoryScreenBackground
    } else {
        DeckUiColors.actionScreenBackground
    }
    val animatedBackground by animateColorAsState(
        targetValue = targetBackground,
        animationSpec = tween(durationMillis = 150),
        label = "setting-screen-background",
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = animatedBackground,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                DeckSnackbar(message = data.visuals.message)
            }
        },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = animatedBackground,
                    titleContentColor = DeckUiColors.headerTitle,
                    navigationIconContentColor = DeckUiColors.headerIcon,
                    actionIconContentColor = DeckUiColors.headerIcon,
                ),
                title = {
                    AnimatedContent(
                        targetState = selectedCategory?.name ?: "",
                        transitionSpec = {
                            fadeIn(animationSpec = tween(120)) togetherWith
                                fadeOut(animationSpec = tween(90))
                        },
                        label = "SettingTopBarTitleTransition",
                    ) { title ->
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    AnimatedVisibility(
                        visible = selectedCategory != null,
                        enter = fadeIn(animationSpec = tween(120)) + expandHorizontally(),
                        exit = fadeOut(animationSpec = tween(90)) + shrinkHorizontally(),
                    ) {
                        IconButton(onClick = onBack) {
                            BackArrowIcon()
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = if (selectedCategory == null) onCreateChoiceRequested else onCreateActionCardRequested,
                    ) {
                        AddIcon()
                    }
                    IconButton(onClick = onOpenAppSettings) {
                        SettingsGearIcon()
                    }
                },
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedCategory,
            contentKey = { it?.id },
            transitionSpec = {
                fadeIn(animationSpec = tween(120)) togetherWith
                    fadeOut(animationSpec = tween(90))
            },
            label = "SettingContentTransition",
            modifier = Modifier.padding(innerPadding),
        ) { category ->
            if (category == null) {
                HomeScreen(
                    tiles = homeTiles,
                    connectedActionCardIds = uiState.connectedActionCardIds,
                    onCreateChoiceRequested = onCreateChoiceRequested,
                    onCategorySelected = onCategorySelected,
                    onEditCategory = onEditCategory,
                    onDeleteCategory = onDeleteCategory,
                    onActionCardClicked = onActionCardClicked,
                    onEditActionCard = onEditActionCard,
                    onToggleActionCardEnabled = onToggleActionCardEnabled,
                    onDeleteActionCard = onDeleteActionCard,
                    onReorderHomeTiles = onReorderHomeTiles,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                CategoryDetailScreen(
                    actionCards = uiState.actionCards,
                    connectedActionCardIds = uiState.connectedActionCardIds,
                    onCreateActionCardRequested = onCreateActionCardRequested,
                    onActionCardClicked = onActionCardClicked,
                    onEditActionCard = onEditActionCard,
                    onToggleActionCardEnabled = onToggleActionCardEnabled,
                    onDeleteActionCard = onDeleteActionCard,
                    onReorderActionCards = onReorderActionCards,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    val createStep = when {
        uiState.isCreatingCategory -> CreateItemStep.Category
        uiState.isCreatingActionCard -> CreateItemStep.ActionCard
        uiState.isCreateChoiceOpen -> CreateItemStep.Choice
        else -> null
    }

    if (createStep != null) {
        CreateItemDialog(
            step = createStep,
            categoryName = uiState.categoryNameInput,
            onCategoryNameChanged = onCategoryNameChanged,
            actionCardTitle = uiState.actionCardTitleInput,
            actionCardPayload = uiState.actionCardPayloadInput,
            selectedActionCardType = uiState.selectedActionCardType,
            bluetoothDevices = uiState.pairedBluetoothDevices,
            selectedBluetoothDevice = uiState.selectedBluetoothDevice,
            isBluetoothDevicesLoading = uiState.isBluetoothDevicesLoading,
            installedApps = uiState.installedApps,
            selectedInstalledApp = uiState.selectedInstalledApp,
            isInstalledAppsLoading = uiState.isInstalledAppsLoading,
            isNotificationAccessGranted = isNotificationAccessGranted,
            onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
            onActionCardTitleChanged = onActionCardTitleChanged,
            onActionCardPayloadChanged = onActionCardPayloadChanged,
            onActionCardTypeChanged = onActionCardTypeChanged,
            onBluetoothDeviceSelected = onBluetoothDeviceSelected,
            onInstalledAppSelected = onInstalledAppSelected,
            onSelectCategoryStep = onCreateCategoryRequested,
            onSelectActionCardStep = onCreateActionCardRequested,
            onCreateCategory = onCreateCategory,
            onCreateActionCard = onCreateActionCard,
            onBackToChoice = if (selectedCategory == null && createStep != CreateItemStep.Choice) {
                onCreateChoiceRequested
            } else {
                null
            },
            onDismiss = when (createStep) {
                CreateItemStep.Choice -> onDismissCreateChoice
                CreateItemStep.Category -> onDismissCreateCategory
                CreateItemStep.ActionCard -> onDismissCreateActionCard
            },
        )
    }

    if (uiState.isAppSettingsOpen) {
        AppSettingsDialog(
            isRightHanded = uiState.overlayHandPreference == OverlayHandPreference.Right,
            onRightHandedChanged = onOverlayRightHandedChanged,
            isNotificationAccessGranted = isNotificationAccessGranted,
            onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
            onDismiss = onDismissAppSettings,
        )
    }

    uiState.editingCategory?.let { editState ->
        CategoryEditDialog(
            editState = editState,
            onNameChanged = onEditingCategoryNameChanged,
            onSave = onSaveCategoryEdit,
            onDismiss = onDismissCategoryEdit,
        )
    }

    uiState.editingActionCard?.let { editState ->
        ActionCardEditDialog(
            editState = editState,
            bluetoothDevices = uiState.pairedBluetoothDevices,
            isBluetoothDevicesLoading = uiState.isBluetoothDevicesLoading,
            installedApps = uiState.installedApps,
            isInstalledAppsLoading = uiState.isInstalledAppsLoading,
            isNotificationAccessGranted = isNotificationAccessGranted,
            onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
            onTitleChanged = onEditingActionCardTitleChanged,
            onPayloadChanged = onEditingActionCardPayloadChanged,
            onActionCardTypeChanged = onEditingActionCardTypeChanged,
            onBluetoothDeviceSelected = onEditingBluetoothDeviceSelected,
            onInstalledAppSelected = onEditingInstalledAppSelected,
            onEnabledChanged = onEditingActionCardEnabledChanged,
            onSave = onSaveActionCardEdit,
            onDismiss = onDismissActionCardEdit,
        )
    }

    uiState.deleteTarget?.let { target ->
        DeleteConfirmationDialog(
            target = target,
            onConfirm = onConfirmDelete,
            onDismiss = onDismissDelete,
        )
    }
}

@Composable
private fun HomeScreen(
    tiles: List<HomeOverlayTile>,
    connectedActionCardIds: Set<Long>,
    onCreateChoiceRequested: () -> Unit,
    onCategorySelected: (Long) -> Unit,
    onEditCategory: (DeckCategory) -> Unit,
    onDeleteCategory: (DeckCategory) -> Unit,
    onActionCardClicked: (ActionCard) -> Unit,
    onEditActionCard: (ActionCard) -> Unit,
    onToggleActionCardEnabled: (ActionCard) -> Unit,
    onDeleteActionCard: (ActionCard) -> Unit,
    onReorderHomeTiles: (List<HomeOverlayTile>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val reorderState = rememberReorderableGridState(
        gridState = gridState,
        items = tiles,
        onReorder = onReorderHomeTiles,
    )
    val isEmpty = tiles.isEmpty()

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 132.dp),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 40.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .reorderableGrid(reorderState),
    ) {
        itemsIndexed(
            items = reorderState.items,
            key = { _, tile -> tile.key },
            contentType = { _, tile -> tile::class },
        ) { index, tile ->
            Box(
                modifier = Modifier
                    .animateItem(fadeInSpec = null, fadeOutSpec = null)
                    .reorderableItem(reorderState, index),
            ) {
                when (tile) {
                    is HomeOverlayTile.CategoryTile -> {
                        CategoryCard(
                            category = tile.category,
                            onClick = { onCategorySelected(tile.category.id) },
                            onEdit = { onEditCategory(tile.category) },
                            onDelete = { onDeleteCategory(tile.category) },
                        )
                    }
                    is HomeOverlayTile.ActionCardTile -> {
                        ActionCardView(
                            card = tile.card,
                            isConnectedCard = tile.card.id in connectedActionCardIds,
                            onClick = onActionCardClicked,
                            onEdit = { onEditActionCard(tile.card) },
                            onToggleEnabled = { onToggleActionCardEnabled(tile.card) },
                            onDelete = { onDeleteActionCard(tile.card) },
                        )
                    }
                }
            }
        }
        item(key = "home_add_slot", contentType = "add_slot") {
            DeckEmptyCard(
                text = "+ 추가",
                onClick = onCreateChoiceRequested,
                modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null),
            )
        }
    }
}

@Composable
private fun CategoryDetailScreen(
    actionCards: List<ActionCard>,
    connectedActionCardIds: Set<Long>,
    onCreateActionCardRequested: () -> Unit,
    onActionCardClicked: (ActionCard) -> Unit,
    onEditActionCard: (ActionCard) -> Unit,
    onToggleActionCardEnabled: (ActionCard) -> Unit,
    onDeleteActionCard: (ActionCard) -> Unit,
    onReorderActionCards: (List<ActionCard>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val reorderState = rememberReorderableGridState(
        gridState = gridState,
        items = actionCards,
        onReorder = onReorderActionCards,
    )

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 132.dp),
        contentPadding = PaddingValues(start = 16.dp, top = 18.dp, end = 16.dp, bottom = 40.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .reorderableGrid(reorderState),
    ) {
        itemsIndexed(
            items = reorderState.items,
            key = { _, card -> card.id },
            contentType = { _, _ -> "action_card" },
        ) { index, card ->
            Box(
                modifier = Modifier
                    .animateItem(fadeInSpec = null, fadeOutSpec = null)
                    .reorderableItem(reorderState, index),
            ) {
                ActionCardView(
                    card = card,
                    isConnectedCard = card.id in connectedActionCardIds,
                    onClick = onActionCardClicked,
                    onEdit = { onEditActionCard(card) },
                    onToggleEnabled = { onToggleActionCardEnabled(card) },
                    onDelete = { onDeleteActionCard(card) },
                )
            }
        }
        item(key = "category_add_slot", contentType = "add_slot") {
            DeckEmptyCard(
                text = "+ 추가",
                onClick = onCreateActionCardRequested,
                modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null),
            )
        }
    }
}
