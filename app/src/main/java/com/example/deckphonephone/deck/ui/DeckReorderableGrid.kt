package com.example.deckphonephone.deck.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class ReorderableGridState<T>(
    val gridState: LazyGridState,
    initialItems: List<T> = emptyList(),
    private val scope: CoroutineScope,
    private val hapticFeedback: HapticFeedback,
    private val onReorder: (List<T>) -> Unit,
    private val canReorderItem: (index: Int, item: T) -> Boolean = { _, _ -> true },
) {
    var items by mutableStateOf<List<T>>(initialItems)
        private set

    var draggingItemIndex by mutableStateOf<Int?>(null)
        private set

    var dragOffset by mutableStateOf(Offset.Zero)
        private set

    private var initialItemOffset by mutableStateOf(IntOffset.Zero)
    private var initialItemSize by mutableStateOf(IntSize.Zero)

    fun updateItems(newItems: List<T>) {
        if (draggingItemIndex == null) {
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
        if (index in items.indices && canReorderItem(index, items[index])) {
            draggingItemIndex = index
            initialItemOffset = hitItem.offset
            initialItemSize = hitItem.size
            dragOffset = Offset.Zero
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun onDrag(dragAmount: Offset) {
        val currentIndex = draggingItemIndex ?: return
        dragOffset += dragAmount

        // Auto-scroll when near edges
        val viewportHeight = gridState.layoutInfo.viewportSize.height
        val currentTop = initialItemOffset.y + dragOffset.y
        val currentBottom = currentTop + initialItemSize.height
        if (currentTop < 50f) {
            scope.launch { gridState.scrollBy(-15f) }
        } else if (currentBottom > viewportHeight - 50f) {
            scope.launch { gridState.scrollBy(15f) }
        }

        // Check if dragged item overlaps another item center
        val draggedCenter = Offset(
            x = initialItemOffset.x + dragOffset.x + initialItemSize.width / 2f,
            y = initialItemOffset.y + dragOffset.y + initialItemSize.height / 2f,
        )

        val targetItem = gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.index != currentIndex &&
                item.index in items.indices &&
                canReorderItem(item.index, items[item.index]) &&
                draggedCenter.x in item.offset.x.toFloat()..(item.offset.x + item.size.width).toFloat() &&
                draggedCenter.y in item.offset.y.toFloat()..(item.offset.y + item.size.height).toFloat()
        }

        if (targetItem != null) {
            val targetIndex = targetItem.index
            val mutableList = items.toMutableList()
            val movedItem = mutableList.removeAt(currentIndex)
            mutableList.add(targetIndex, movedItem)
            items = mutableList

            // Compensate offset for swap
            val offsetDelta = targetItem.offset - initialItemOffset
            dragOffset -= Offset(offsetDelta.x.toFloat(), offsetDelta.y.toFloat())
            initialItemOffset = targetItem.offset
            initialItemSize = targetItem.size
            draggingItemIndex = targetIndex
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun onDragEnd() {
        val finalIndex = draggingItemIndex
        draggingItemIndex = null
        dragOffset = Offset.Zero
        if (finalIndex != null) {
            onReorder(items)
        }
    }

    fun onDragCancel() {
        draggingItemIndex = null
        dragOffset = Offset.Zero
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
    val state = remember(gridState) {
        ReorderableGridState(
            gridState = gridState,
            initialItems = items,
            scope = scope,
            hapticFeedback = hapticFeedback,
            onReorder = onReorder,
            canReorderItem = canReorderItem,
        )
    }

    if (state.draggingItemIndex == null && state.items != items) {
        state.updateItems(items)
    }

    LaunchedEffect(items) {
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
    val isDragging = state.draggingItemIndex == index
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.05f else 1f,
        label = "reorder-item-scale",
    )

    return if (isDragging) {
        this
            .zIndex(10f)
            .graphicsLayer {
                translationX = state.dragOffset.x
                translationY = state.dragOffset.y
                scaleX = scale
                scaleY = scale
                shadowElevation = 12.dp.toPx()
            }
    } else {
        this.zIndex(1f)
    }
}
