// 역할: Bibata-Warm-Ivory 조약돌 키캡 테마를 적용한 공용 UI 컴포넌트(버튼, 입력창, 다이얼로그, 칩, 스위치, 스낵바)
package com.example.deckphonephone.deck.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.deckphonephone.ui.theme.BibataAccent
import com.example.deckphonephone.ui.theme.BibataAccentPressed
import com.example.deckphonephone.ui.theme.BibataAppBackground
import com.example.deckphonephone.ui.theme.BibataBorder
import com.example.deckphonephone.ui.theme.BibataError
import com.example.deckphonephone.ui.theme.BibataSurface
import com.example.deckphonephone.ui.theme.BibataSurfaceMuted
import com.example.deckphonephone.ui.theme.BibataSurfaceSoft
import com.example.deckphonephone.ui.theme.BibataTextMuted
import com.example.deckphonephone.ui.theme.BibataTextPrimary
import com.example.deckphonephone.ui.theme.BibataTextSecondary

enum class DeckButtonVariant {
    Primary,
    Secondary,
    Ghost,
    Danger,
}

@Composable
fun DeckButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: DeckButtonVariant = DeckButtonVariant.Primary,
    leadingIcon: (@Composable () -> Unit)? = null,
    minHeight: Dp = 48.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "deck-button-press-scale",
    )

    val (containerColor, contentColor) = when (variant) {
        DeckButtonVariant.Primary -> {
            val bg = if (isPressed && enabled) Color(0xFF38332E) else BibataBorder
            bg to BibataSurface
        }
        DeckButtonVariant.Secondary -> {
            val bg = if (isPressed && enabled) BibataSurfaceMuted else BibataSurface
            bg to BibataTextPrimary
        }
        DeckButtonVariant.Ghost -> {
            val bg = if (isPressed && enabled) BibataSurfaceMuted else BibataSurface
            bg to BibataTextSecondary
        }
        DeckButtonVariant.Danger -> {
            val bg = if (isPressed && enabled) BibataSurfaceMuted else Color(0xFFFADED7)
            bg to BibataError
        }
    }

    val shape = RoundedCornerShape(14.dp)
    val border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder)

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .widthIn(min = 76.dp)
            .heightIn(min = minHeight)
            .alpha(if (enabled) 1f else 0.5f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun DeckFloatingActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "deck-fab-press-scale",
    )

    val shape = RoundedCornerShape(16.dp)
    val containerColor = if (isPressed) Color(0xFF38332E) else BibataBorder
    val contentColor = BibataSurface

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
        shadowElevation = 8.dp,
        tonalElevation = 4.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = 50.dp),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    icon()
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                )
            }
        }
    }
}

@Composable
fun DeckTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val shape = RoundedCornerShape(14.dp)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it, fontWeight = FontWeight.SemiBold) } },
        placeholder = placeholder?.let { { Text(it, color = BibataTextMuted) } },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = BibataTextPrimary,
            unfocusedTextColor = BibataTextPrimary,
            focusedContainerColor = BibataSurface,
            unfocusedContainerColor = BibataSurface,
            cursorColor = BibataTextPrimary,
            focusedBorderColor = BibataBorder,
            unfocusedBorderColor = BibataBorder,
            focusedLabelColor = BibataTextPrimary,
            unfocusedLabelColor = BibataTextSecondary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    titleLeadingIcon: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isVisible = true
    }
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.92f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow,
        ),
        label = "deck-dialog-scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "deck-dialog-alpha",
    )

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(DeckUiColors.cardCornerRadius),
            color = BibataSurface,
            border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
            shadowElevation = 14.dp,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (titleLeadingIcon != null) {
                        titleLeadingIcon()
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = BibataTextPrimary,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                ) {
                    content()
                }

                if (confirmButton != null || dismissButton != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (dismissButton != null) {
                            dismissButton()
                        }
                        if (confirmButton != null) {
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeckChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "deck-chip-press-scale",
    )

    val shape = RoundedCornerShape(12.dp)
    val containerColor = if (selected) {
        if (isPressed) Color(0xFFD6CFC5) else Color(0xFFE2DDD5)
    } else {
        if (isPressed) BibataSurfaceMuted else BibataSurface
    }
    val contentColor = if (selected) BibataTextPrimary else BibataTextSecondary
    val borderColor = if (selected) BibataBorder else Color(0xFFB5ADA4)
    val borderWidth = if (selected) 2.5.dp else 1.5.dp

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = 44.dp),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun DeckSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = BibataSurface,
            checkedTrackColor = BibataBorder,
            checkedBorderColor = BibataBorder,
            uncheckedThumbColor = BibataTextSecondary,
            uncheckedTrackColor = BibataSurfaceMuted,
            uncheckedBorderColor = BibataBorder,
        ),
        modifier = modifier,
    )
}

@Composable
fun DeckSnackbar(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BibataSurface,
        border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = BibataTextPrimary,
            )
        }
    }
}
