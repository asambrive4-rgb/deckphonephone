package com.example.deckphonephone.deck.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.deck.application.DeckColorTheme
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
    onCreateActionCardRequested: () -> Unit,
    onDismissCreateActionCard: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onDismissAppSettings: () -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit,
    onColorThemeChanged: (DeckColorTheme) -> Unit,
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
    onEditingActionCardEnabledChanged: (Boolean) -> Unit,
    onSaveActionCardEdit: () -> Unit,
    onDismissActionCardEdit: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedCategory = uiState.categories.firstOrNull { it.id == uiState.selectedCategoryId }
    val screenBackground = if (selectedCategory == null) {
        DeckUiColors.categoryScreenBackground
    } else {
        DeckUiColors.actionScreenBackground
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = screenBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = screenBackground,
                    titleContentColor = DeckUiColors.headerTitle,
                    navigationIconContentColor = DeckUiColors.headerIcon,
                    actionIconContentColor = DeckUiColors.headerIcon,
                ),
                title = {
                    Text(
                        text = selectedCategory?.name ?: "",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    if (selectedCategory != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "뒤로",
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenAppSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "앱 설정",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = if (selectedCategory == null) onCreateChoiceRequested else onCreateActionCardRequested,
                icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = null) },
                text = { Text(if (selectedCategory == null) "항목 추가" else "액션 카드 추가") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { innerPadding ->
        if (selectedCategory == null) {
            HomeScreen(
                tiles = uiState.homeTiles,
                connectedBluetoothActionCardIds = uiState.connectedBluetoothActionCardIds,
                onCreateChoiceRequested = onCreateChoiceRequested,
                onCategorySelected = onCategorySelected,
                onEditCategory = onEditCategory,
                onDeleteCategory = onDeleteCategory,
                onActionCardClicked = onActionCardClicked,
                onEditActionCard = onEditActionCard,
                onToggleActionCardEnabled = onToggleActionCardEnabled,
                onDeleteActionCard = onDeleteActionCard,
                onReorderHomeTiles = onReorderHomeTiles,
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            CategoryDetailScreen(
                actionCards = uiState.actionCards,
                connectedBluetoothActionCardIds = uiState.connectedBluetoothActionCardIds,
                onCreateActionCardRequested = onCreateActionCardRequested,
                onActionCardClicked = onActionCardClicked,
                onEditActionCard = onEditActionCard,
                onToggleActionCardEnabled = onToggleActionCardEnabled,
                onDeleteActionCard = onDeleteActionCard,
                onReorderActionCards = onReorderActionCards,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }

    if (uiState.isCreateChoiceOpen) {
        CreateChoiceSheet(
            onCreateCategory = onCreateCategoryRequested,
            onCreateActionCard = onCreateActionCardRequested,
            onDismiss = onDismissCreateChoice,
        )
    }

    if (uiState.isAppSettingsOpen) {
        AppSettingsDialog(
            isDarkTheme = uiState.isDarkTheme,
            colorTheme = uiState.colorTheme,
            isRightHanded = uiState.overlayHandPreference == OverlayHandPreference.Right,
            onDarkThemeChanged = onDarkThemeChanged,
            onColorThemeChanged = onColorThemeChanged,
            onRightHandedChanged = onOverlayRightHandedChanged,
            onDismiss = onDismissAppSettings,
        )
    }

    if (uiState.isCreatingCategory) {
        CreateCategorySheet(
            name = uiState.categoryNameInput,
            onNameChanged = onCategoryNameChanged,
            onSave = onCreateCategory,
            onDismiss = onDismissCreateCategory,
        )
    }

    if (uiState.isCreatingActionCard) {
        CreateActionCardSheet(
            title = uiState.actionCardTitleInput,
            payload = uiState.actionCardPayloadInput,
            selectedActionCardType = uiState.selectedActionCardType,
            bluetoothDevices = uiState.pairedBluetoothDevices,
            selectedBluetoothDevice = uiState.selectedBluetoothDevice,
            isBluetoothDevicesLoading = uiState.isBluetoothDevicesLoading,
            onTitleChanged = onActionCardTitleChanged,
            onPayloadChanged = onActionCardPayloadChanged,
            onActionCardTypeChanged = onActionCardTypeChanged,
            onBluetoothDeviceSelected = onBluetoothDeviceSelected,
            onSave = onCreateActionCard,
            onDismiss = onDismissCreateActionCard,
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
            onTitleChanged = onEditingActionCardTitleChanged,
            onPayloadChanged = onEditingActionCardPayloadChanged,
            onActionCardTypeChanged = onEditingActionCardTypeChanged,
            onBluetoothDeviceSelected = onEditingBluetoothDeviceSelected,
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
    connectedBluetoothActionCardIds: Set<Long>,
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
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .reorderableGrid(reorderState),
    ) {
        if (isEmpty) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                DeckEmptyCard(
                    text = "+ 항목 추가",
                    onClick = onCreateChoiceRequested,
                )
            }
        }
        itemsIndexed(reorderState.items, key = { _, tile -> tile.key }) { index, tile ->
            Box(
                modifier = Modifier
                    .animateItem()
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
                            isConnectedBluetoothCard = tile.card.id in connectedBluetoothActionCardIds,
                            onClick = onActionCardClicked,
                            onEdit = { onEditActionCard(tile.card) },
                            onToggleEnabled = { onToggleActionCardEnabled(tile.card) },
                            onDelete = { onDeleteActionCard(tile.card) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateChoiceSheet(
    onCreateCategory: () -> Unit,
    onCreateActionCard: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "항목 추가",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "홈에 추가할 항목의 종류를 선택하세요.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    onDismiss()
                    onCreateCategory()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("카테고리 만들기")
            }
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onCreateActionCard()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("홈에 바로가기 카드 만들기")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CategoryDetailScreen(
    actionCards: List<ActionCard>,
    connectedBluetoothActionCardIds: Set<Long>,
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
    val isEmpty = actionCards.isEmpty()

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 132.dp),
        contentPadding = PaddingValues(start = 16.dp, top = 18.dp, end = 16.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .reorderableGrid(reorderState),
    ) {
        if (isEmpty) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                DeckEmptyCard(
                    text = "+ 액션 카드 추가",
                    onClick = onCreateActionCardRequested,
                )
            }
        }
        itemsIndexed(reorderState.items, key = { _, card -> card.id }) { index, card ->
            Box(
                modifier = Modifier
                    .animateItem()
                    .reorderableItem(reorderState, index),
            ) {
                ActionCardView(
                    card = card,
                    isConnectedBluetoothCard = card.id in connectedBluetoothActionCardIds,
                    onClick = onActionCardClicked,
                    onEdit = { onEditActionCard(card) },
                    onToggleEnabled = { onToggleActionCardEnabled(card) },
                    onDelete = { onDeleteActionCard(card) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateCategorySheet(
    name: String,
    onNameChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        modifier = Modifier.imePadding(),
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "카테고리 추가",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = name,
                onValueChange = onNameChanged,
                label = { Text("카테고리 이름") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("카테고리 추가")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateActionCardSheet(
    title: String,
    payload: String,
    selectedActionCardType: ActionCardType,
    bluetoothDevices: List<PairedBluetoothDevice>,
    selectedBluetoothDevice: PairedBluetoothDevice?,
    isBluetoothDevicesLoading: Boolean,
    onTitleChanged: (String) -> Unit,
    onPayloadChanged: (String) -> Unit,
    onActionCardTypeChanged: (ActionCardType) -> Unit,
    onBluetoothDeviceSelected: (PairedBluetoothDevice) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        modifier = Modifier.imePadding(),
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "액션 카드 추가",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChanged,
                label = { Text("슬롯 이름") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            ActionCardTypeChips(
                selectedActionCardType = selectedActionCardType,
                onActionCardTypeChanged = onActionCardTypeChanged,
            )
            if (selectedActionCardType == ActionCardType.Bluetooth) {
                BluetoothDeviceSelector(
                    devices = bluetoothDevices,
                    selectedDevice = selectedBluetoothDevice,
                    isLoading = isBluetoothDevicesLoading,
                    onDeviceSelected = onBluetoothDeviceSelected,
                )
            } else if (selectedActionCardType == ActionCardType.WirelessDebugging) {
                Text(
                    text = "카드를 탭하면 무선 디버깅 설정 화면으로 이동합니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            } else {
                OutlinedTextField(
                    value = payload,
                    onValueChange = onPayloadChanged,
                    label = { Text(selectedActionCardType.payloadLabel()) },
                    minLines = if (selectedActionCardType == ActionCardType.Text) 3 else 1,
                    keyboardOptions = if (selectedActionCardType == ActionCardType.Web) {
                        KeyboardOptions(keyboardType = KeyboardType.Uri)
                    } else {
                        KeyboardOptions.Default
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("액션 카드 추가")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun ActionCardType.payloadLabel(): String {
    return when (this) {
        ActionCardType.Text -> "복사할 문구"
        ActionCardType.Web -> "열 웹페이지 주소"
        ActionCardType.Bluetooth -> "블루투스 기기"
        ActionCardType.WirelessDebugging -> "무선 디버깅"
    }
}
