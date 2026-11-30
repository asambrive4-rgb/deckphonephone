// 역할: 설정 화면 다이얼로그(앱 설정, 카테고리/카드 수정, 삭제 확인) 컴포넌트
package com.example.deckphonephone.deck.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.deckphonephone.deck.application.InstalledApp
import com.example.deckphonephone.deck.application.PairedBluetoothDevice
import com.example.deckphonephone.ui.theme.BibataSurface
import com.example.deckphonephone.ui.theme.BibataSurfaceSoft
import com.example.deckphonephone.ui.theme.BibataTextPrimary
import com.example.deckphonephone.ui.theme.BibataTextSecondary

@Composable
internal fun AppSettingsDialog(
    isRightHanded: Boolean,
    onRightHandedChanged: (Boolean) -> Unit,
    isNotificationAccessGranted: Boolean = false,
    onOpenNotificationAccessSettings: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    DeckDialog(
        onDismissRequest = onDismiss,
        title = "앱 설정",
        confirmButton = {
            DeckButton(
                text = "닫기",
                onClick = onDismiss,
                variant = DeckButtonVariant.Secondary,
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppSettingsSwitchRow(
                title = "어느 손?",
                description = if (isRightHanded) "오른손 잡이용" else "왼손잡이용",
                checked = isRightHanded,
                onCheckedChange = onRightHandedChanged,
            )
            AppSettingsActionRow(
                title = "알림 접근 권한",
                description = if (isNotificationAccessGranted) {
                    "허용됨 · 실제 무선 ADB 연결 시 불빛 표시"
                } else {
                    "필요함 · 실제 무선 ADB 연결 감지를 위해 허용해 주세요"
                },
                buttonText = if (isNotificationAccessGranted) "설정" else "허용",
                buttonVariant = if (isNotificationAccessGranted) {
                    DeckButtonVariant.Secondary
                } else {
                    DeckButtonVariant.Primary
                },
                onActionClick = onOpenNotificationAccessSettings,
            )
        }
    }
}

@Composable
private fun AppSettingsActionRow(
    title: String,
    description: String,
    buttonText: String,
    buttonVariant: DeckButtonVariant,
    onActionClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = BibataTextPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = BibataTextSecondary,
            )
        }
        DeckButton(
            text = buttonText,
            onClick = onActionClick,
            variant = buttonVariant,
            minHeight = 40.dp,
        )
    }
}

@Composable
private fun AppSettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = BibataTextPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = BibataTextSecondary,
            )
        }
        DeckSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
internal fun CategoryEditDialog(
    editState: CategoryEditState,
    onNameChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    DeckDialog(
        onDismissRequest = onDismiss,
        title = "카테고리 수정",
        titleLeadingIcon = {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BibataSurfaceSoft,
                border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CategoryFolderIcon(
                        modifier = Modifier.size(18.dp, 14.dp),
                        tint = DeckUiColors.categoryLabel,
                    )
                }
            }
        },
        confirmButton = {
            DeckButton(
                text = "저장",
                onClick = onSave,
                variant = DeckButtonVariant.Primary,
            )
        },
        dismissButton = {
            DeckButton(
                text = "취소",
                onClick = onDismiss,
                variant = DeckButtonVariant.Ghost,
            )
        },
    ) {
        DeckTextField(
            value = editState.name,
            onValueChange = onNameChanged,
            label = "카테고리 이름",
            singleLine = true,
        )
    }
}

@Composable
internal fun ActionCardEditDialog(
    editState: ActionCardEditState,
    bluetoothDevices: List<PairedBluetoothDevice>,
    isBluetoothDevicesLoading: Boolean,
    installedApps: List<InstalledApp>,
    isInstalledAppsLoading: Boolean,
    isNotificationAccessGranted: Boolean = false,
    onOpenNotificationAccessSettings: () -> Unit = {},
    onTitleChanged: (String) -> Unit,
    onPayloadChanged: (String) -> Unit,
    onActionCardTypeChanged: (ActionCardType) -> Unit,
    onBluetoothDeviceSelected: (PairedBluetoothDevice) -> Unit,
    onInstalledAppSelected: (InstalledApp) -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    DeckDialog(
        onDismissRequest = onDismiss,
        title = "액션 카드 수정",
        titleLeadingIcon = {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BibataSurfaceSoft,
                border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ActionCardTypeIcon(
                        type = editState.selectedActionCardType,
                        modifier = Modifier.size(20.dp),
                        tint = BibataTextPrimary,
                    )
                }
            }
        },
        confirmButton = {
            DeckButton(
                text = "저장",
                onClick = onSave,
                variant = DeckButtonVariant.Primary,
            )
        },
        dismissButton = {
            DeckButton(
                text = "취소",
                onClick = onDismiss,
                variant = DeckButtonVariant.Ghost,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DeckTextField(
                value = editState.title,
                onValueChange = onTitleChanged,
                label = "슬롯 이름",
                singleLine = true,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "동작 유형",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = BibataTextSecondary,
                )
                ActionCardTypeChips(
                    selectedActionCardType = editState.selectedActionCardType,
                    onActionCardTypeChanged = onActionCardTypeChanged,
                )
            }
            if (editState.selectedActionCardType == ActionCardType.Bluetooth) {
                BluetoothDeviceSelector(
                    devices = bluetoothDevices,
                    selectedDevice = editState.selectedBluetoothDevice,
                    isLoading = isBluetoothDevicesLoading,
                    onDeviceSelected = onBluetoothDeviceSelected,
                )
            } else if (editState.selectedActionCardType == ActionCardType.LaunchApp) {
                InstalledAppSelector(
                    apps = installedApps,
                    selectedApp = editState.selectedInstalledApp,
                    isLoading = isInstalledAppsLoading,
                    onAppSelected = onInstalledAppSelected,
                )
            } else if (editState.selectedActionCardType == ActionCardType.WirelessDebugging) {
                WirelessDebuggingInfoBox(
                    isNotificationAccessGranted = isNotificationAccessGranted,
                    onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
                )
            } else {
                DeckTextField(
                    value = editState.payload,
                    onValueChange = onPayloadChanged,
                    label = editState.selectedActionCardType.payloadLabel(),
                    minLines = if (editState.selectedActionCardType == ActionCardType.Text) 3 else 1,
                    keyboardOptions = if (editState.selectedActionCardType == ActionCardType.Web) {
                        KeyboardOptions(keyboardType = KeyboardType.Uri)
                    } else {
                        KeyboardOptions.Default
                    },
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BibataSurfaceSoft,
                border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "카드 활성화",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = BibataTextPrimary,
                        )
                        Text(
                            text = if (editState.isEnabled) "탭하여 동작을 실행할 수 있습니다" else "카드가 비활성화되어 동작하지 않습니다",
                            style = MaterialTheme.typography.labelSmall,
                            color = BibataTextSecondary,
                        )
                    }
                    DeckSwitch(
                        checked = editState.isEnabled,
                        onCheckedChange = onEnabledChanged,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DeleteConfirmationDialog(
    target: DeleteTarget,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val targetName = when (target) {
        is DeleteTarget.Category -> target.category.name
        is DeleteTarget.ActionCard -> target.actionCard.title
    }
    val targetLabel = when (target) {
        is DeleteTarget.Category -> "카테고리"
        is DeleteTarget.ActionCard -> "액션 카드"
    }

    DeckDialog(
        onDismissRequest = onDismiss,
        title = "$targetLabel 삭제",
        confirmButton = {
            DeckButton(
                text = "삭제",
                onClick = onConfirm,
                variant = DeckButtonVariant.Danger,
            )
        },
        dismissButton = {
            DeckButton(
                text = "취소",
                onClick = onDismiss,
                variant = DeckButtonVariant.Ghost,
            )
        },
    ) {
        Text(
            text = "${targetName}을 삭제할까요?",
            style = MaterialTheme.typography.bodyLarge,
            color = BibataTextPrimary,
        )
    }
}

@Composable
internal fun ActionCardTypeChips(
    selectedActionCardType: ActionCardType,
    onActionCardTypeChanged: (ActionCardType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DeckChip(
                selected = selectedActionCardType == ActionCardType.Text,
                onClick = { onActionCardTypeChanged(ActionCardType.Text) },
                label = ActionCardType.Text.label(),
                leadingIcon = {
                    ActionCardTypeIcon(
                        type = ActionCardType.Text,
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.weight(1f),
            )
            DeckChip(
                selected = selectedActionCardType == ActionCardType.Web,
                onClick = { onActionCardTypeChanged(ActionCardType.Web) },
                label = ActionCardType.Web.label(),
                leadingIcon = {
                    ActionCardTypeIcon(
                        type = ActionCardType.Web,
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DeckChip(
                selected = selectedActionCardType == ActionCardType.Bluetooth,
                onClick = { onActionCardTypeChanged(ActionCardType.Bluetooth) },
                label = ActionCardType.Bluetooth.label(),
                leadingIcon = {
                    ActionCardTypeIcon(
                        type = ActionCardType.Bluetooth,
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.weight(1f),
            )
            DeckChip(
                selected = selectedActionCardType == ActionCardType.LaunchApp,
                onClick = { onActionCardTypeChanged(ActionCardType.LaunchApp) },
                label = ActionCardType.LaunchApp.label(),
                leadingIcon = {
                    ActionCardTypeIcon(
                        type = ActionCardType.LaunchApp,
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DeckChip(
                selected = selectedActionCardType == ActionCardType.WirelessDebugging,
                onClick = { onActionCardTypeChanged(ActionCardType.WirelessDebugging) },
                label = ActionCardType.WirelessDebugging.label(),
                leadingIcon = {
                    ActionCardTypeIcon(
                        type = ActionCardType.WirelessDebugging,
                        modifier = Modifier.size(18.dp),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

internal fun ActionCardType.label(): String {
    return when (this) {
        ActionCardType.Text -> "문구"
        ActionCardType.Web -> "웹"
        ActionCardType.Bluetooth -> "블루투스"
        ActionCardType.LaunchApp -> "앱 실행"
        ActionCardType.WirelessDebugging -> "무선 디버깅"
    }
}

private fun ActionCardType.payloadLabel(): String {
    return when (this) {
        ActionCardType.Text -> "복사할 문구"
        ActionCardType.Web -> "열 웹페이지 주소"
        ActionCardType.Bluetooth -> "블루투스 기기"
        ActionCardType.LaunchApp -> "실행할 앱"
        ActionCardType.WirelessDebugging -> "무선 디버깅"
    }
}

enum class CreateItemStep {
    Choice,
    Category,
    ActionCard,
}

@Composable
internal fun CreateItemDialog(
    step: CreateItemStep,
    categoryName: String,
    onCategoryNameChanged: (String) -> Unit,
    actionCardTitle: String,
    actionCardPayload: String,
    selectedActionCardType: ActionCardType,
    bluetoothDevices: List<PairedBluetoothDevice>,
    selectedBluetoothDevice: PairedBluetoothDevice?,
    isBluetoothDevicesLoading: Boolean,
    selectedInstalledApp: InstalledApp?,
    installedApps: List<InstalledApp>,
    isInstalledAppsLoading: Boolean,
    isNotificationAccessGranted: Boolean = false,
    onOpenNotificationAccessSettings: () -> Unit = {},
    onActionCardTitleChanged: (String) -> Unit,
    onActionCardPayloadChanged: (String) -> Unit,
    onActionCardTypeChanged: (ActionCardType) -> Unit,
    onBluetoothDeviceSelected: (PairedBluetoothDevice) -> Unit,
    onInstalledAppSelected: (InstalledApp) -> Unit,
    onSelectCategoryStep: () -> Unit,
    onSelectActionCardStep: () -> Unit,
    onCreateCategory: () -> Unit,
    onCreateActionCard: () -> Unit,
    onBackToChoice: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val title = when (step) {
        CreateItemStep.Choice -> "항목 추가"
        CreateItemStep.Category -> "카테고리 추가"
        CreateItemStep.ActionCard -> "액션 카드 추가"
    }

    val titleLeadingIcon: (@Composable () -> Unit)? = when (step) {
        CreateItemStep.Choice -> null
        CreateItemStep.Category -> {
            {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BibataSurfaceSoft,
                    border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CategoryFolderIcon(
                            modifier = Modifier.size(18.dp, 14.dp),
                            tint = DeckUiColors.categoryLabel,
                        )
                    }
                }
            }
        }
        CreateItemStep.ActionCard -> {
            {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BibataSurfaceSoft,
                    border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ActionCardTypeIcon(
                            type = selectedActionCardType,
                            modifier = Modifier.size(20.dp),
                            tint = BibataTextPrimary,
                        )
                    }
                }
            }
        }
    }

    val confirmButton: (@Composable () -> Unit)? = when (step) {
        CreateItemStep.Choice -> null
        CreateItemStep.Category -> {
            {
                DeckButton(
                    text = "추가",
                    onClick = onCreateCategory,
                    variant = DeckButtonVariant.Primary,
                )
            }
        }
        CreateItemStep.ActionCard -> {
            {
                DeckButton(
                    text = "추가",
                    onClick = onCreateActionCard,
                    variant = DeckButtonVariant.Primary,
                )
            }
        }
    }

    val dismissButton: (@Composable () -> Unit) = {
        if (step != CreateItemStep.Choice && onBackToChoice != null) {
            DeckButton(
                text = "뒤로",
                onClick = onBackToChoice,
                variant = DeckButtonVariant.Ghost,
            )
        } else {
            DeckButton(
                text = if (step == CreateItemStep.Choice) "닫기" else "취소",
                onClick = onDismiss,
                variant = DeckButtonVariant.Ghost,
            )
        }
    }

    DeckDialog(
        onDismissRequest = onDismiss,
        title = title,
        titleLeadingIcon = titleLeadingIcon,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (fadeIn(animationSpec = tween(120)) + slideInHorizontally { width -> width / 3 }) togetherWith
                    (fadeOut(animationSpec = tween(90)) + slideOutHorizontally { width -> -width / 3 })
            },
            label = "create-item-step-transition",
        ) { targetStep ->
            when (targetStep) {
                CreateItemStep.Choice -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "홈에 추가할 항목의 종류를 선택하세요.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BibataTextSecondary,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                        CreateChoiceCard(
                            title = "카테고리 만들기",
                            description = "액션 카드를 모아둘 폴더를 만듭니다",
                            icon = {
                                CategoryFolderIcon(
                                    modifier = Modifier.size(20.dp, 16.dp),
                                    tint = DeckUiColors.categoryLabel,
                                )
                            },
                            onClick = onSelectCategoryStep,
                        )
                        CreateChoiceCard(
                            title = "홈에 바로가기 카드 만들기",
                            description = "홈 화면에서 바로 실행할 수 있는 카드",
                            icon = {
                                ActionCardTypeIcon(
                                    type = ActionCardType.Text,
                                    modifier = Modifier.size(20.dp),
                                    tint = BibataTextPrimary,
                                )
                            },
                            onClick = onSelectActionCardStep,
                        )
                    }
                }
                CreateItemStep.Category -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        DeckTextField(
                            value = categoryName,
                            onValueChange = onCategoryNameChanged,
                            label = "카테고리 이름",
                            singleLine = true,
                        )
                    }
                }
                CreateItemStep.ActionCard -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        DeckTextField(
                            value = actionCardTitle,
                            onValueChange = onActionCardTitleChanged,
                            label = "슬롯 이름",
                            singleLine = true,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "동작 유형",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = BibataTextSecondary,
                            )
                            ActionCardTypeChips(
                                selectedActionCardType = selectedActionCardType,
                                onActionCardTypeChanged = onActionCardTypeChanged,
                            )
                        }
                        if (selectedActionCardType == ActionCardType.Bluetooth) {
                            BluetoothDeviceSelector(
                                devices = bluetoothDevices,
                                selectedDevice = selectedBluetoothDevice,
                                isLoading = isBluetoothDevicesLoading,
                                onDeviceSelected = onBluetoothDeviceSelected,
                            )
                        } else if (selectedActionCardType == ActionCardType.LaunchApp) {
                            InstalledAppSelector(
                                apps = installedApps,
                                selectedApp = selectedInstalledApp,
                                isLoading = isInstalledAppsLoading,
                                onAppSelected = onInstalledAppSelected,
                            )
                        } else if (selectedActionCardType == ActionCardType.WirelessDebugging) {
                            WirelessDebuggingInfoBox(
                                isNotificationAccessGranted = isNotificationAccessGranted,
                                onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
                            )
                        } else {
                            DeckTextField(
                                value = actionCardPayload,
                                onValueChange = onActionCardPayloadChanged,
                                label = selectedActionCardType.payloadLabel(),
                                minLines = if (selectedActionCardType == ActionCardType.Text) 3 else 1,
                                keyboardOptions = if (selectedActionCardType == ActionCardType.Web) {
                                    KeyboardOptions(keyboardType = KeyboardType.Uri)
                                } else {
                                    KeyboardOptions.Default
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateChoiceCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "deck-choice-card-press-scale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(DeckUiColors.cardCornerRadius),
        color = if (isPressed) DeckUiColors.cardPressedContainer else BibataSurfaceSoft,
        border = BorderStroke(DeckUiColors.cardBorderWidth, DeckUiColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BibataSurface,
                border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    icon()
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = BibataTextPrimary,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = BibataTextSecondary,
                )
            }
        }
    }
}

@Composable
private fun WirelessDebuggingInfoBox(
    isNotificationAccessGranted: Boolean,
    onOpenNotificationAccessSettings: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DeckUiColors.emptyCardContainer,
        border = BorderStroke(1.5.dp, DeckUiColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "카드를 탭하면 무선 디버깅 설정 화면으로 이동합니다.",
                style = MaterialTheme.typography.bodyMedium,
                color = BibataTextSecondary,
            )
            if (!isNotificationAccessGranted) {
                Text(
                    text = "실제 ADB 연결 시 카드 불빛을 켜려면 알림 접근 권한이 필요합니다.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BibataTextSecondary,
                )
                DeckButton(
                    text = "알림 접근 권한 설정",
                    onClick = onOpenNotificationAccessSettings,
                    variant = DeckButtonVariant.Secondary,
                    minHeight = 40.dp,
                )
            }
        }
    }
}


