// 역할: 설정 화면 카테고리 카드 및 액션 카드 뷰 컴포넌트
package com.example.deckphonephone.deck.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.DeckCategory

@Composable
internal fun CategoryCard(
    category: DeckCategory,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    DeckCardSurface(
        onClick = onClick,
        modifier = Modifier.height(92.dp),
        containerColor = DeckUiColors.categoryCardContainer,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            DeckCardTextContent(
                title = category.name,
                leadingIcon = { CategoryFolderIcon(tint = DeckUiColors.categoryLabel) },
                modifier = Modifier.padding(end = 40.dp),
            )
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { menuExpanded = true }) {
                    MoreVertIcon(
                        tint = DeckUiColors.cardBorder,
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    containerColor = com.example.deckphonephone.ui.theme.BibataSurface,
                    border = androidx.compose.foundation.BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
                    shadowElevation = 8.dp,
                ) {
                    DropdownMenuItem(
                        leadingIcon = {
                            EditPencilIcon(
                                tint = com.example.deckphonephone.ui.theme.BibataTextPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        text = {
                            Text(
                                text = "수정",
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                color = com.example.deckphonephone.ui.theme.BibataTextPrimary,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "삭제",
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                color = com.example.deckphonephone.ui.theme.BibataError,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun ActionCardView(
    card: ActionCard,
    isConnectedBluetoothCard: Boolean,
    onClick: (ActionCard) -> Unit,
    onEdit: () -> Unit,
    onToggleEnabled: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    DeckCardSurface(
        onClick = { onClick(card) },
        modifier = Modifier.height(92.dp),
        enabled = card.isEnabled,
        containerColor = DeckUiColors.actionCardContainer,
        breathingGlow = isConnectedBluetoothCard,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            DeckCardTextContent(
                title = card.title,
                badgeText = if (isConnectedBluetoothCard) "연결됨" else null,
                leadingIcon = {
                    ActionCardTypeIcon(
                        operation = card.operation,
                        isEnabled = card.isEnabled,
                    )
                },
                modifier = Modifier.padding(end = 40.dp),
            )
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { menuExpanded = true }) {
                    MoreVertIcon(
                        tint = DeckUiColors.cardBorder,
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    containerColor = com.example.deckphonephone.ui.theme.BibataSurface,
                    border = androidx.compose.foundation.BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
                    shadowElevation = 8.dp,
                ) {
                    DropdownMenuItem(
                        leadingIcon = {
                            EditPencilIcon(
                                tint = com.example.deckphonephone.ui.theme.BibataTextPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        text = {
                            Text(
                                text = "수정",
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                color = com.example.deckphonephone.ui.theme.BibataTextPrimary,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (card.isEnabled) "비활성화" else "활성화",
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                color = com.example.deckphonephone.ui.theme.BibataTextPrimary,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleEnabled()
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "삭제",
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                color = com.example.deckphonephone.ui.theme.BibataError,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}
