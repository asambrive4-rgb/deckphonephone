// 역할: Deck UI 컴포넌트 시맨틱 컬러 및 레이아웃 치수 토큰 제공
package com.example.deckphonephone.deck.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.ui.theme.BibataAccent
import com.example.deckphonephone.ui.theme.BibataAppBackground
import com.example.deckphonephone.ui.theme.BibataBackgroundEmpty
import com.example.deckphonephone.ui.theme.BibataBorder
import com.example.deckphonephone.ui.theme.BibataSurface
import com.example.deckphonephone.ui.theme.BibataSurfaceMuted
import com.example.deckphonephone.ui.theme.BibataSurfaceSoft
import com.example.deckphonephone.ui.theme.BibataTextAction
import com.example.deckphonephone.ui.theme.BibataTextMuted
import com.example.deckphonephone.ui.theme.BibataTextPrimary
import com.example.deckphonephone.ui.theme.BibataTextSecondary

internal object DeckUiColors {
    val categoryScreenBackground: Color = BibataAppBackground
    val actionScreenBackground: Color = BibataSurfaceSoft
    val categoryCardContainer: Color = BibataSurfaceSoft
    val actionCardContainer: Color = BibataSurface
    val cardPressedContainer: Color = BibataSurfaceMuted
    val emptyCardContainer: Color = BibataBackgroundEmpty
    val cardBorder: Color = BibataBorder
    val cardTitle: Color = BibataTextPrimary
    val categoryLabel: Color = BibataTextSecondary
    val actionLabel: Color = BibataTextAction
    val disabledActionLabel: Color = BibataTextMuted
    val emptyCardText: Color = BibataTextSecondary
    val connectedBadgeContainer: Color = BibataAccent
    val connectedBadgeContent: Color = BibataTextPrimary
    val connectedLiveDot: Color = Color(0xFF16A34A)
    val cardGlow: Color = Color(0xFF7FA3C9)
    val headerTitle: Color = BibataTextPrimary
    val headerIcon: Color = BibataTextPrimary

    val cardBorderWidth = 2.5.dp
    val cardCornerRadius = 18.dp
    val cardShape = RoundedCornerShape(cardCornerRadius)
    val cardBorderStroke = BorderStroke(cardBorderWidth, cardBorder)
}
