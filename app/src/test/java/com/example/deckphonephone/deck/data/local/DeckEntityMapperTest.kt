package com.example.deckphonephone.deck.data.local

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeckEntityMapperTest {
    @Test
    fun `copy text operation is stored with copy text type`() {
        val entity = newActionCardEntity(
            categoryId = 1,
            title = "Reply",
            description = "",
            operation = ActionCardOperation.CopyText("hello"),
            isEnabled = true,
        )

        assertEquals("copy_text", entity.operationType)
        assertEquals("hello", entity.textValue)
    }

    @Test
    fun `legacy text paste operation is read as copy text`() {
        val entity = ActionCardEntity(
            id = 1,
            categoryId = 1,
            title = "Legacy",
            description = "",
            operationType = "text_paste",
            textValue = "hello",
            isEnabled = true,
        )

        assertEquals(ActionCardOperation.CopyText("hello"), entity.toDomain().operation)
    }

    @Test
    fun `bluetooth operation is stored with device fields`() {
        val entity = newActionCardEntity(
            categoryId = 1,
            title = "Buds",
            description = "",
            operation = ActionCardOperation.BluetoothDevice(
                deviceName = "Buds",
                deviceAddress = "AC:80:0A:20:CB:AF",
            ),
            isEnabled = true,
        )

        assertEquals("bluetooth_device", entity.operationType)
        assertEquals("Buds", entity.bluetoothDeviceName)
        assertEquals("AC:80:0A:20:CB:AF", entity.bluetoothDeviceAddress)
    }

    @Test
    fun `bluetooth operation is read from device fields`() {
        val entity = ActionCardEntity(
            id = 1,
            categoryId = 1,
            title = "Buds",
            description = "",
            operationType = "bluetooth_device",
            bluetoothDeviceName = "Buds",
            bluetoothDeviceAddress = "AC:80:0A:20:CB:AF",
            isEnabled = true,
        )

        assertEquals(
            ActionCardOperation.BluetoothDevice(
                deviceName = "Buds",
                deviceAddress = "AC:80:0A:20:CB:AF",
            ),
            entity.toDomain().operation,
        )
    }

    @Test
    fun `wireless debugging operation is stored with wireless_debugging type`() {
        val entity = newActionCardEntity(
            categoryId = 1,
            title = "Wireless Debugging",
            description = "",
            operation = ActionCardOperation.WirelessDebugging,
            isEnabled = true,
        )

        assertEquals("wireless_debugging", entity.operationType)
    }

    @Test
    fun `wireless debugging operation is read as WirelessDebugging`() {
        val entity = ActionCardEntity(
            id = 1,
            categoryId = 1,
            title = "Wireless Debugging",
            description = "",
            operationType = "wireless_debugging",
            isEnabled = true,
        )

        assertEquals(ActionCardOperation.WirelessDebugging, entity.toDomain().operation)
    }

    @Test
    fun `unknown operation type returns null via toDomainOrNull`() {
        val entity = ActionCardEntity(
            id = 9,
            categoryId = 1,
            title = "Future",
            description = "",
            operationType = "future_unknown_type",
            isEnabled = true,
        )

        assertNull(entity.toDomainOrNull())
    }

    @Test
    fun `toUpdatedEntity preserves id orderIndex createdAt and clears previous payload columns`() {
        val existing = ActionCardEntity(
            id = 5L,
            categoryId = 2L,
            title = "Old",
            description = "",
            operationType = OPERATION_COPY_TEXT,
            textValue = "old text",
            isEnabled = true,
            orderIndex = 7,
            createdAt = 123456L,
        )
        val updatedCard = ActionCard(
            id = 5L,
            categoryId = 2L,
            title = "New Web",
            operation = ActionCardOperation.OpenUrl("https://example.com"),
            isEnabled = false,
            orderIndex = 0,
        )

        val updatedEntity = updatedCard.toUpdatedEntity(existing)

        assertEquals(5L, updatedEntity.id)
        assertEquals(7, updatedEntity.orderIndex)
        assertEquals(123456L, updatedEntity.createdAt)
        assertEquals(OPERATION_OPEN_URL, updatedEntity.operationType)
        assertNull(updatedEntity.textValue)
        assertEquals("https://example.com", updatedEntity.urlValue)
        assertEquals(false, updatedEntity.isEnabled)
    }
}