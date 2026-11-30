// 역할: 조약돌 키캡 조형미(18dp 곡률, 2.5dp 볼드 테두리, 눌림 피드백)를 적용한 공용 카드 컴포넌트
package com.example.deckphonephone.deck.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.deck.domain.ActionCardOperation

@Composable
internal fun DeckCardSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color? = null,
    breathingGlow: Boolean = false,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        label = "deck-card-press-scale",
    )
    val baseContainerColor = containerColor ?: DeckUiColors.categoryCardContainer
    val resolvedContainerColor = if (isPressed && enabled) {
        DeckUiColors.cardPressedContainer
    } else {
        baseContainerColor
    }
    val isGlowVisible = breathingGlow && enabled
    val glowProgressState: State<Float>? = if (isGlowVisible) {
        val infiniteTransition = rememberInfiniteTransition(label = "deck-card-breathing-glow")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1200,
                    easing = FastOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "deck-card-breathing-glow-progress",
        )
    } else {
        null
    }
    val glowColor = DeckUiColors.cardGlow
    val cardBorder = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder)

    Box(
        modifier = modifier
            .heightIn(min = 72.dp)
            .graphicsLayer {
                val scale = scaleState.value
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val progress = glowProgressState?.value ?: return@drawBehind
                drawBreathingGlow(
                    color = glowColor,
                    progress = progress,
                    cornerRadiusPx = DeckUiColors.cardCornerRadius.toPx(),
                )
            }
            .alpha(if (enabled) 1f else 0.5f),
    ) {
        Card(
            onClick = onClick,
            enabled = true,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(DeckUiColors.cardCornerRadius),
            colors = CardDefaults.elevatedCardColors(
                containerColor = resolvedContainerColor,
                disabledContainerColor = resolvedContainerColor,
            ),
            elevation = CardDefaults.elevatedCardElevation(
                defaultElevation = 2.dp,
                pressedElevation = 1.dp,
                disabledElevation = 0.dp,
            ),
            border = cardBorder,
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val progress = glowProgressState?.value ?: return@drawBehind
                        drawInnerBreathingGlow(
                            color = glowColor,
                            progress = progress,
                            cornerRadiusPx = DeckUiColors.cardCornerRadius.toPx(),
                        )
                    },
            ) {
                content()
            }
        }
    }
}

private val GLOW_LAYERS = listOf(
    GlowLayer(spread = 13.dp, alpha = 0.015f),
    GlowLayer(spread = 10.5.dp, alpha = 0.035f),
    GlowLayer(spread = 8.dp, alpha = 0.065f),
    GlowLayer(spread = 6.dp, alpha = 0.110f),
    GlowLayer(spread = 4.dp, alpha = 0.170f),
    GlowLayer(spread = 2.5.dp, alpha = 0.250f),
    GlowLayer(spread = 1.dp, alpha = 0.350f),
)

private val INNER_GLOW_LAYERS = listOf(
    InnerGlowLayer(inset = 0.dp, width = 3.5.dp, alpha = 0.16f),
    InnerGlowLayer(inset = 2.dp, width = 2.5.dp, alpha = 0.09f),
    InnerGlowLayer(inset = 4.dp, width = 1.5.dp, alpha = 0.04f),
)

private fun DrawScope.drawBreathingGlow(
    color: Color,
    progress: Float,
    cornerRadiusPx: Float,
) {
    val breathAlpha = 0.65f + 0.35f * progress
    val breathSpread = 1.5.dp.toPx() * progress

    for (index in GLOW_LAYERS.indices) {
        val layer = GLOW_LAYERS[index]
        val spread = layer.spread.toPx() + breathSpread
        drawRoundRect(
            color = color.copy(alpha = layer.alpha * breathAlpha),
            topLeft = Offset(-spread, -spread),
            size = Size(
                width = size.width + spread * 2f,
                height = size.height + spread * 2f,
            ),
            cornerRadius = CornerRadius(
                x = cornerRadiusPx + spread,
                y = cornerRadiusPx + spread,
            ),
        )
    }
}

private fun DrawScope.drawInnerBreathingGlow(
    color: Color,
    progress: Float,
    cornerRadiusPx: Float,
) {
    val breathAlpha = 0.60f + 0.40f * progress
    val breathWidth = 1.dp.toPx() * progress

    for (index in INNER_GLOW_LAYERS.indices) {
        val layer = INNER_GLOW_LAYERS[index]
        val inset = layer.inset.toPx()
        val strokeWidth = layer.width.toPx() + breathWidth
        val rectOffset = inset + strokeWidth / 2f
        drawRoundRect(
            color = color.copy(alpha = layer.alpha * breathAlpha),
            topLeft = Offset(rectOffset, rectOffset),
            size = Size(
                width = size.width - rectOffset * 2f,
                height = size.height - rectOffset * 2f,
            ),
            cornerRadius = CornerRadius(
                x = (cornerRadiusPx - inset).coerceAtLeast(0f),
                y = (cornerRadiusPx - inset).coerceAtLeast(0f),
            ),
            style = Stroke(width = strokeWidth),
        )
    }
}

private data class GlowLayer(
    val spread: Dp,
    val alpha: Float,
)

private data class InnerGlowLayer(
    val inset: Dp,
    val width: Dp,
    val alpha: Float,
)

@Composable
internal fun DeckCardTextContent(
    title: String,
    label: String? = null,
    modifier: Modifier = Modifier,
    labelColor: Color? = null,
    badgeText: String? = null,
    titleMaxLines: Int = if (label.isNullOrBlank()) 3 else 2,
    labelMaxLines: Int = 1,
    contentPadding: Dp = 14.dp,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val resolvedLabelColor = labelColor ?: DeckUiColors.actionLabel
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = DeckUiColors.cardTitle,
            maxLines = titleMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
        DeckCardLabelRow(
            label = label,
            labelColor = resolvedLabelColor,
            badgeText = badgeText,
            labelMaxLines = labelMaxLines,
            leadingIcon = leadingIcon,
        )
    }
}

@Composable
private fun DeckCardLabelRow(
    label: String?,
    labelColor: Color,
    badgeText: String?,
    labelMaxLines: Int,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    if (label.isNullOrBlank() && leadingIcon == null && badgeText == null) {
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
                maxLines = labelMaxLines,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        } else if (badgeText != null) {
            Spacer(modifier = Modifier.weight(1f))
        }
        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = DeckUiColors.connectedBadgeContainer,
                border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
                modifier = Modifier.semantics { contentDescription = badgeText },
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(6.dp)) {
                        drawCircle(color = DeckUiColors.connectedLiveDot)
                    }
                }
            }
        }
    }
}


@Composable
internal fun DeckEmptyCard(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 92.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "deck-empty-card-press-scale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(DeckUiColors.cardCornerRadius),
        color = if (isPressed) DeckUiColors.cardPressedContainer else DeckUiColors.emptyCardContainer,
        border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                val scale = scaleState.value
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box(
            modifier = Modifier.padding(14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = DeckUiColors.emptyCardText,
            )
        }
    }
}

internal fun ActionCardOperation.deckLabel(): String {
    return when (this) {
        is ActionCardOperation.CopyText -> "문구"
        is ActionCardOperation.OpenUrl -> "웹사이트"
        is ActionCardOperation.BluetoothDevice -> "블루투스"
        is ActionCardOperation.LaunchApp -> "앱 실행"
        is ActionCardOperation.WirelessDebugging -> "무선 디버깅"
    }
}
