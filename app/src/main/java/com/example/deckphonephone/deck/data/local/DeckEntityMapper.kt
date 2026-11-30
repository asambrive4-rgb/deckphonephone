package com.example.deckphonephone.deck.data.local

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import com.example.deckphonephone.deck.domain.DeckCategory

internal const val OPERATION_COPY_TEXT = "copy_text"
// 레거시 DB 호환용(초기 버전에서 저장된 text_paste 타입을 copy_text로 읽음)
private const val OPERATION_TEXT_PASTE = "text_paste"
internal const val OPERATION_OPEN_URL = "open_url"
internal const val OPERATION_BLUETOOTH_DEVICE = "bluetooth_device"
internal const val OPERATION_LAUNCH_APP = "launch_app"
internal const val OPERATION_WIRELESS_DEBUGGING = "wireless_debugging"

fun CategoryEntity.toDomain() = DeckCategory(
    id = id,
    name = name,
    description = description,
    isEnabled = isEnabled,
    orderIndex = orderIndex,
)

fun ActionCardEntity.toDomainOrNull(): ActionCard? {
    val operation = when (operationType) {
        OPERATION_COPY_TEXT,
        OPERATION_TEXT_PASTE -> ActionCardOperation.CopyText(textValue.orEmpty())

        OPERATION_OPEN_URL -> ActionCardOperation.OpenUrl(urlValue.orEmpty())

        OPERATION_BLUETOOTH_DEVICE -> ActionCardOperation.BluetoothDevice(
            deviceName = bluetoothDeviceName.orEmpty(),
            deviceAddress = bluetoothDeviceAddress.orEmpty(),
        )

        OPERATION_LAUNCH_APP -> ActionCardOperation.LaunchApp(
            packageName = appPackageName.orEmpty(),
            appLabel = appLabel.orEmpty(),
        )

        OPERATION_WIRELESS_DEBUGGING -> ActionCardOperation.WirelessDebugging

        else -> return null
    }
    return ActionCard(
        id = id,
        categoryId = categoryId,
        title = title,
        description = description,
        operation = operation,
        isEnabled = isEnabled,
        orderIndex = orderIndex,
    )
}

fun ActionCardEntity.toDomain(): ActionCard {
    return toDomainOrNull() ?: error("Unknown card operation type: $operationType")
}

fun newCategoryEntity(
    name: String,
    description: String,
    isEnabled: Boolean,
    orderIndex: Int = 0,
) = CategoryEntity(
    name = name,
    description = description,
    isEnabled = isEnabled,
    orderIndex = orderIndex,
)

fun newActionCardEntity(
    categoryId: Long?,
    title: String,
    description: String,
    operation: ActionCardOperation,
    isEnabled: Boolean,
    orderIndex: Int = 0,
) = when (operation) {
    is ActionCardOperation.CopyText -> ActionCardEntity(
        categoryId = categoryId,
        title = title,
        description = description,
        operationType = OPERATION_COPY_TEXT,
        textValue = operation.text,
        isEnabled = isEnabled,
        orderIndex = orderIndex,
    )

    is ActionCardOperation.OpenUrl -> ActionCardEntity(
        categoryId = categoryId,
        title = title,
        description = description,
        operationType = OPERATION_OPEN_URL,
        urlValue = operation.url,
        isEnabled = isEnabled,
        orderIndex = orderIndex,
    )

    is ActionCardOperation.BluetoothDevice -> ActionCardEntity(
        categoryId = categoryId,
        title = title,
        description = description,
        operationType = OPERATION_BLUETOOTH_DEVICE,
        bluetoothDeviceName = operation.deviceName,
        bluetoothDeviceAddress = operation.deviceAddress,
        isEnabled = isEnabled,
        orderIndex = orderIndex,
    )

    is ActionCardOperation.LaunchApp -> ActionCardEntity(
        categoryId = categoryId,
        title = title,
        description = description,
        operationType = OPERATION_LAUNCH_APP,
        appPackageName = operation.packageName,
        appLabel = operation.appLabel,
        isEnabled = isEnabled,
        orderIndex = orderIndex,
    )

    is ActionCardOperation.WirelessDebugging -> ActionCardEntity(
        categoryId = categoryId,
        title = title,
        description = description,
        operationType = OPERATION_WIRELESS_DEBUGGING,
        isEnabled = isEnabled,
        orderIndex = orderIndex,
    )
}

internal fun ActionCard.toUpdatedEntity(existing: ActionCardEntity): ActionCardEntity {
    return newActionCardEntity(
        categoryId = categoryId,
        title = title,
        description = description,
        operation = operation,
        isEnabled = isEnabled,
        orderIndex = existing.orderIndex,
    ).copy(
        id = existing.id,
        createdAt = existing.createdAt,
    )
}
