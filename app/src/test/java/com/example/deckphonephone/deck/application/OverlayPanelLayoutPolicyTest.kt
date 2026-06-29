package com.example.deckphonephone.deck.application

import org.junit.Assert.assertEquals
import org.junit.Test

class OverlayPanelLayoutPolicyTest {
    @Test
    fun `left hand preference anchors panel left`() {
        val layout = OverlayPanelLayoutPolicy.layout(
            screenWidthPx = 1200,
            density = 1f,
            overlayHandPreference = OverlayHandPreference.Left,
        )

        assertEquals(OverlayPanelAnchor.Left, layout.anchor)
    }

    @Test
    fun `right hand preference anchors panel right`() {
        val layout = OverlayPanelLayoutPolicy.layout(
            screenWidthPx = 1200,
            density = 1f,
            overlayHandPreference = OverlayHandPreference.Right,
        )

        assertEquals(OverlayPanelAnchor.Right, layout.anchor)
    }

    @Test
    fun `panel width uses margin max width and handed ratio`() {
        val layout = OverlayPanelLayoutPolicy.layout(
            screenWidthPx = 1200,
            density = 2f,
            overlayHandPreference = OverlayHandPreference.Right,
        )

        assertEquals(36, layout.horizontalMarginPx)
        assertEquals(746, layout.widthPx)
    }

    @Test
    fun `very narrow screen keeps panel width positive`() {
        val layout = OverlayPanelLayoutPolicy.layout(
            screenWidthPx = 20,
            density = 2f,
            overlayHandPreference = OverlayHandPreference.Right,
        )

        assertEquals(1, layout.widthPx)
    }
}
