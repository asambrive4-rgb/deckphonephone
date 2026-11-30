package com.example.deckphonephone.deck.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.ui.theme.BibataAccent
import com.example.deckphonephone.ui.theme.BibataAppBackground
import com.example.deckphonephone.ui.theme.BibataBorder
import com.example.deckphonephone.ui.theme.BibataSurface
import com.example.deckphonephone.ui.theme.BibataTextPrimary
import com.example.deckphonephone.ui.theme.BibataTextSecondary

@Composable
fun DeckOverlayPermissionScreen(
    onOpenPermissionSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    Surface(
        color = BibataAppBackground,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(DeckUiColors.cardCornerRadius),
                color = BibataSurface,
                border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
                shadowElevation = 12.dp,
                tonalElevation = 6.dp,
                modifier = Modifier.widthIn(max = 400.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 테마 아이콘 뱃지 (미니 오버레이 패널 메타포)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BibataAccent,
                        border = BorderStroke(2.dp, BibataBorder),
                        modifier = Modifier.size(54.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            MiniOverlayGraphic(tint = BibataTextPrimary)
                        }
                    }

                    Text(
                        text = "오버레이 권한이 필요합니다",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = BibataTextPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = "Deck 실행 패널을 다른 앱 위에 띄우려면 Android 설정에서 '다른 앱 위에 표시' 권한을 허용해야 합니다. 권한을 켠 뒤 돌아오면 오버레이를 바로 열게요.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Normal,
                        color = BibataTextSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    DeckButton(
                        text = "권한 설정 열기",
                        onClick = onOpenPermissionSettings,
                        variant = DeckButtonVariant.Primary,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    DeckButton(
                        text = "닫기",
                        onClick = onClose,
                        variant = DeckButtonVariant.Ghost,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniOverlayGraphic(
    modifier: Modifier = Modifier,
    tint: Color = BibataTextPrimary,
) {
    Canvas(modifier = modifier.size(width = 28.dp, height = 22.dp)) {
        val stroke = 2.dp.toPx()
        val halfStroke = stroke / 2f
        val corner = 3.dp.toPx()
        // 오버레이 윈도우 프레임
        drawRoundRect(
            color = tint,
            topLeft = Offset(halfStroke, halfStroke),
            size = Size(size.width - stroke, size.height - stroke),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = stroke),
        )
        // 상단 타이틀바 구분선
        drawLine(
            color = tint,
            start = Offset(halfStroke, size.height * 0.36f),
            end = Offset(size.width - halfStroke, size.height * 0.36f),
            strokeWidth = stroke,
        )
        // 내부 버튼 도트
        drawCircle(
            color = tint,
            radius = 1.5.dp.toPx(),
            center = Offset(size.width * 0.22f, size.height * 0.18f),
        )
    }
}

