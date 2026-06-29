package com.example.deckphonephone.deck.application

import kotlin.math.roundToInt

data class OverlayPanelLayout(
    val widthPx: Int,
    val horizontalMarginPx: Int,
    val anchor: OverlayPanelAnchor,
)

enum class OverlayPanelAnchor {
    Left,
    Right,
}

object OverlayPanelLayoutPolicy {
    fun layout(
        screenWidthPx: Int,
        density: Float,
        overlayHandPreference: OverlayHandPreference,
    ): OverlayPanelLayout {
        val horizontalMarginPx = (OverlayHorizontalMarginDp * density).roundToInt()
        val maxPanelWidthPx = (OverlayMaxWidthDp * density).roundToInt()
        val availableWidth = (screenWidthPx - horizontalMarginPx * 2).coerceAtLeast(1)
        val fullWidth = availableWidth.coerceAtMost(maxPanelWidthPx)
        val widthPx = (fullWidth * OverlayHandedWidthNumerator / OverlayHandedWidthDenominator)
            .coerceAtLeast(1)

        return OverlayPanelLayout(
            widthPx = widthPx,
            horizontalMarginPx = horizontalMarginPx,
            anchor = overlayHandPreference.toAnchor(),
        )
    }

    private fun OverlayHandPreference.toAnchor(): OverlayPanelAnchor {
        return when (this) {
            OverlayHandPreference.Left -> OverlayPanelAnchor.Left
            OverlayHandPreference.Right -> OverlayPanelAnchor.Right
        }
    }

    private const val OverlayHorizontalMarginDp = 18
    private const val OverlayMaxWidthDp = 560
    private const val OverlayHandedWidthNumerator = 2
    private const val OverlayHandedWidthDenominator = 3
}
