// 역할: 오버레이 패널 화면 및 조약돌 키캡 그리드 UI 렌더링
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.DeckCategory

@Composable
fun DeckOverlayScreen(
    viewModel: DeckOverlayViewModel,
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    DeckOverlayScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onCategorySelected = viewModel::selectCategory,
        onBack = viewModel::goBack,
        onClose = viewModel::close,
        onActionCardClicked = viewModel::executeActionCard,
        onReorderHomeTiles = viewModel::reorderHomeTiles,
        onReorderActionCards = viewModel::reorderActionCards,
        onSettingsClicked = onSettingsClicked,
        modifier = modifier,
    )
}

@Composable
private fun DeckOverlayScreenContent(
    uiState: DeckOverlayUiState,
    snackbarHostState: SnackbarHostState,
    onCategorySelected: (Long) -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onActionCardClicked: (ActionCard) -> Unit,
    onReorderHomeTiles: (List<HomeOverlayTile>) -> Unit,
    onReorderActionCards: (List<ActionCard>) -> Unit,
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedCategory = remember(uiState.categories, uiState.selectedCategoryId) {
        uiState.categories.firstOrNull { it.id == uiState.selectedCategoryId }
    }
    val homeTiles = remember(uiState.categories, uiState.rootActionCards) {
        uiState.homeTiles
    }
    val isCategoryOpen = selectedCategory != null
    val targetOverlayColor = if (isCategoryOpen) {
        DeckUiColors.actionScreenBackground
    } else {
        DeckUiColors.categoryScreenBackground
    }
    val animatedOverlayColor by animateColorAsState(
        targetValue = targetOverlayColor.copy(alpha = 0.96f),
        animationSpec = tween(durationMillis = 150),
        label = "overlay-panel-color",
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = DeckUiColors.cardShape,
            color = animatedOverlayColor,
            tonalElevation = if (isCategoryOpen) 8.dp else 6.dp,
            shadowElevation = if (isCategoryOpen) 14.dp else 10.dp,
            border = DeckUiColors.cardBorderStroke,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp, max = 560.dp),
        ) {
            Box {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                ) {
                    OverlayHeader(
                        title = selectedCategory?.name ?: "",
                        canGoBack = selectedCategory != null,
                        onBack = onBack,
                        onSettingsClicked = onSettingsClicked,
                        onClose = onClose,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    AnimatedContent(
                        targetState = selectedCategory,
                        contentKey = { it?.id },
                        transitionSpec = {
                            fadeIn(animationSpec = tween(120)) togetherWith
                                fadeOut(animationSpec = tween(90))
                        },
                        label = "OverlayContentTransition",
                    ) { targetCategory ->
                        if (targetCategory == null) {
                            HomeOverlayGrid(
                                tiles = homeTiles,
                                connectedActionCardIds = uiState.connectedActionCardIds,
                                onCategorySelected = onCategorySelected,
                                onActionCardClicked = onActionCardClicked,
                                onReorderHomeTiles = onReorderHomeTiles,
                                onEmptyClicked = onSettingsClicked,
                            )
                        } else {
                            ActionCardGrid(
                                actionCards = uiState.actionCards,
                                connectedActionCardIds = uiState.connectedActionCardIds,
                                onActionCardClicked = onActionCardClicked,
                                onReorderActionCards = onReorderActionCards,
                                onEmptyClicked = onSettingsClicked,
                            )
                        }
                    }
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp),
                ) { data ->
                    DeckSnackbar(message = data.visuals.message)
                }
            }
        }
    }
}

@Composable
private fun OverlayHeader(
    title: String,
    canGoBack: Boolean,
    onBack: () -> Unit,
    onSettingsClicked: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(
            visible = canGoBack,
            enter = fadeIn(animationSpec = tween(120)) + expandHorizontally(),
            exit = fadeOut(animationSpec = tween(90)) + shrinkHorizontally(),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = "뒤로 가기" },
            ) {
                BackArrowIcon(
                    tint = DeckUiColors.headerIcon,
                )
            }
        }
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                fadeIn(animationSpec = tween(120)) togetherWith
                    fadeOut(animationSpec = tween(90))
            },
            label = "OverlayHeaderTitleTransition",
            modifier = Modifier.weight(1f),
        ) { targetTitle ->
            Text(
                text = targetTitle,
                style = MaterialTheme.typography.titleMedium,
                color = DeckUiColors.headerTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(
            onClick = onSettingsClicked,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "설정" },
        ) {
            SettingsGearIcon(
                tint = DeckUiColors.headerIcon,
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "닫기" },
        ) {
            CloseIcon(
                tint = DeckUiColors.headerIcon,
            )
        }
    }
}

@Composable
private fun HomeOverlayGrid(
    tiles: List<HomeOverlayTile>,
    connectedActionCardIds: Set<Long>,
    onCategorySelected: (Long) -> Unit,
    onActionCardClicked: (ActionCard) -> Unit,
    onReorderHomeTiles: (List<HomeOverlayTile>) -> Unit,
    onEmptyClicked: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val reorderState = rememberReorderableGridState(
        gridState = gridState,
        items = tiles,
        onReorder = onReorderHomeTiles,
    )

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 88.dp),
        contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .heightIn(max = 474.dp)
            .reorderableGrid(reorderState),
    ) {
        if (tiles.isEmpty()) {
            item(
                key = "home_empty_slot",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "empty_slot",
            ) {
                DeckEmptyCard(
                    text = "+ 카테고리 추가",
                    onClick = onEmptyClicked,
                )
            }
        }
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
                        OverlayCategoryCard(
                            category = tile.category,
                            onClick = { onCategorySelected(tile.category.id) },
                        )
                    }
                    is HomeOverlayTile.ActionCardTile -> {
                        OverlayActionCard(
                            card = tile.card,
                            isConnectedCard = tile.card.id in connectedActionCardIds,
                            onClick = onActionCardClicked,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionCardGrid(
    actionCards: List<ActionCard>,
    connectedActionCardIds: Set<Long>,
    onActionCardClicked: (ActionCard) -> Unit,
    onReorderActionCards: (List<ActionCard>) -> Unit,
    onEmptyClicked: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val reorderState = rememberReorderableGridState(
        gridState = gridState,
        items = actionCards,
        onReorder = onReorderActionCards,
    )

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 88.dp),
        contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .heightIn(max = 474.dp)
            .reorderableGrid(reorderState),
    ) {
        if (actionCards.isEmpty()) {
            item(
                key = "category_empty_slot",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "empty_slot",
            ) {
                DeckEmptyCard(
                    text = "+ 액션 카드 추가",
                    onClick = onEmptyClicked,
                )
            }
        }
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
                OverlayActionCard(
                    card = card,
                    isConnectedCard = card.id in connectedActionCardIds,
                    onClick = onActionCardClicked,
                )
            }
        }
    }
}

@Composable
private fun OverlayCategoryCard(
    category: DeckCategory,
    onClick: () -> Unit,
) {
    DeckCardSurface(
        onClick = onClick,
        modifier = Modifier.height(92.dp),
        containerColor = DeckUiColors.categoryCardContainer,
    ) {
        DeckCardTextContent(
            title = category.name,
            leadingIcon = { CategoryFolderIcon(tint = DeckUiColors.categoryLabel) },
            contentPadding = 10.dp,
        )
    }
}

@Composable
private fun OverlayActionCard(
    card: ActionCard,
    isConnectedCard: Boolean,
    onClick: (ActionCard) -> Unit,
) {
    DeckCardSurface(
        onClick = { onClick(card) },
        modifier = Modifier.height(92.dp),
        enabled = card.isEnabled,
        containerColor = DeckUiColors.actionCardContainer,
        breathingGlow = isConnectedCard,
    ) {
        DeckCardTextContent(
            title = card.title,
            badgeText = if (isConnectedCard) "연결됨" else null,
            leadingIcon = {
                ActionCardTypeIcon(
                    operation = card.operation,
                    isEnabled = card.isEnabled,
                )
            },
            contentPadding = 10.dp,
        )
    }
}
