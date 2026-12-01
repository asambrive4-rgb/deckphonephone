package com.example.deckphonephone.deck.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
class ReorderableGridState<T>(
    val gridState: LazyGridState,
    initialItems: List<T> = emptyList(),
    private val scope: CoroutineScope,
    private val hapticFeedback: HapticFeedback,
    private val autoScrollEdgePx: Float,
    private val autoScrollStepPx: Float,
    private val getOnReorder: () -> (List<T>) -> Unit,
    private val getCanReorderItem: () -> (index: Int, item: T) -> Boolean,
) {
    var items by mutableStateOf(initialItems)
        private set

    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    var dragOffset by mutableStateOf(Offset.Zero)
        private set

    private var committedItems: List<T> = initialItems
    private var pendingCommittedItems: List<T>? = null
    private var hasSwappedDuringDrag = false
    private var autoScrollJob: Job? = null
    private var initialItemOffset by mutableStateOf(IntOffset.Zero)
    private var initialItemSize by mutableStateOf(IntSize.Zero)

    fun updateItems(newItems: List<T>) {
        committedItems = newItems
        if (draggingItemIndex != null) return

        val pending = pendingCommittedItems
        if (pending != null) {
            if (newItems == pending) {
                pendingCommittedItems = null
                items = newItems
            } else if (newItems.size != pending.size) {
                pendingCommittedItems = null
                items = newItems
            }
            return
        }

        if (items != newItems) {
            items = newItems
        }
    }

    fun onDragStart(hitOffset: Offset) {
        val visibleItems = gridState.layoutInfo.visibleItemsInfo
        val hitItem = visibleItems.firstOrNull { item ->
            hitOffset.x in item.offset.x.toFloat()..(item.offset.x + item.size.width).toFloat() &&
                hitOffset.y in item.offset.y.toFloat()..(item.offset.y + item.size.height).toFloat()
        } ?: return

        val index = hitItem.index
        val canReorder = getCanReorderItem()
        if (index in items.indices && canReorder(index, items[index])) {
            draggingItemIndex = index
            hasSwappedDuringDrag = false
            pendingCommittedItems = null
            initialItemOffset = hitItem.offset
            initialItemSize = hitItem.size
            dragOffset = Offset.Zero
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun onDrag(dragAmount: Offset) {
        val currentIndex = draggingItemIndex ?: return
        dragOffset += dragAmount

        val viewportHeight = gridState.layoutInfo.viewportSize.height
        val currentTop = initialItemOffset.y + dragOffset.y
        val currentBottom = currentTop + initialItemSize.height
        if (currentTop < autoScrollEdgePx) {
            if (autoScrollJob?.isActive != true) {
                autoScrollJob = scope.launch { gridState.scrollBy(-autoScrollStepPx) }
            }
        } else if (currentBottom > viewportHeight - autoScrollEdgePx) {
            if (autoScrollJob?.isActive != true) {
                autoScrollJob = scope.launch { gridState.scrollBy(autoScrollStepPx) }
            }
        }

        val draggedCenter = Offset(
            x = initialItemOffset.x + dragOffset.x + initialItemSize.width / 2f,
            y = initialItemOffset.y + dragOffset.y + initialItemSize.height / 2f,
        )

        val canReorder = getCanReorderItem()
        val targetItem = gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.index != currentIndex &&
                item.index in items.indices &&
                canReorder(item.index, items[item.index]) &&
                draggedCenter.x in item.offset.x.toFloat()..(item.offset.x + item.size.width).toFloat() &&
                draggedCenter.y in item.offset.y.toFloat()..(item.offset.y + item.size.height).toFloat()
        }

        if (targetItem != null) {
            val targetIndex = targetItem.index
            val mutableList = items.toMutableList()
            val movedItem = mutableList.removeAt(currentIndex)
            mutableList.add(targetIndex, movedItem)
            items = mutableList
            hasSwappedDuringDrag = true

            val offsetDelta = targetItem.offset - initialItemOffset
            dragOffset -= Offset(offsetDelta.x.toFloat(), offsetDelta.y.toFloat())
            initialItemOffset = targetItem.offset
            initialItemSize = targetItem.size
            draggingItemIndex = targetIndex
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun onDragEnd() {
        autoScrollJob?.cancel()
        autoScrollJob = null
        val finalIndex = draggingItemIndex
        val didSwap = hasSwappedDuringDrag
        draggingItemIndex = null
        dragOffset = Offset.Zero
        hasSwappedDuringDrag = false
        if (finalIndex != null && didSwap) {
            pendingCommittedItems = items
            getOnReorder()(items)
        }
    }

    fun onDragCancel() {
        autoScrollJob?.cancel()
        autoScrollJob = null
        draggingItemIndex = null
        dragOffset = Offset.Zero
        hasSwappedDuringDrag = false
        pendingCommittedItems = null
        items = committedItems
    }
}

@Composable
fun <T> rememberReorderableGridState(
    gridState: LazyGridState,
    items: List<T>,
    onReorder: (List<T>) -> Unit,
    canReorderItem: (index: Int, item: T) -> Boolean = { _, _ -> true },
): ReorderableGridState<T> {
    val scope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    val density = LocalDensity.current
    val autoScrollEdgePx = with(density) { 48.dp.toPx() }
    val autoScrollStepPx = with(density) { 12.dp.toPx() }
    val latestOnReorder by rememberUpdatedState(onReorder)
    val latestCanReorderItem by rememberUpdatedState(canReorderItem)

    val state = remember(gridState, autoScrollEdgePx, autoScrollStepPx) {
        ReorderableGridState(
            gridState = gridState,
            initialItems = items,
            scope = scope,
            hapticFeedback = hapticFeedback,
            autoScrollEdgePx = autoScrollEdgePx,
            autoScrollStepPx = autoScrollStepPx,
            getOnReorder = { latestOnReorder },
            getCanReorderItem = { latestCanReorderItem },
        )
    }

    LaunchedEffect(state, items) {
        state.updateItems(items)
    }

    return state
}

fun <T> Modifier.reorderableGrid(state: ReorderableGridState<T>): Modifier {
    return this.pointerInput(state) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset -> state.onDragStart(offset) },
            onDrag = { change, dragAmount ->
                change.consume()
                state.onDrag(dragAmount)
            },
            onDragEnd = { state.onDragEnd() },
            onDragCancel = { state.onDragCancel() },
        )
    }
}

@Composable
fun <T> Modifier.reorderableItem(
    state: ReorderableGridState<T>,
    index: Int,
): Modifier {
    val isDragging by remember(state, index) {
        derivedStateOf { state.draggingItemIndex == index }
    }
    val scaleState = animateFloatAsState(
        targetValue = if (isDragging) 1.05f else 1f,
        label = "reorder-item-scale",
    )

    return this
        .zIndex(if (isDragging) 10f else 1f)
        .graphicsLayer {
            val scale = scaleState.value
            if (isDragging) {
                translationX = state.dragOffset.x
                translationY = state.dragOffset.y
                shadowElevation = 12.dp.toPx()
            }
            scaleX = scale
            scaleY = scale
        }
}
