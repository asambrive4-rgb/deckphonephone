package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import org.junit.Assert.assertEquals
import org.junit.Test

class BluetoothDeviceConnectionMatcherTest {
    @Test
    fun `bluetooth card is connected when device address matches`() {
        val card = bluetoothCard(address = "AC:80:0A:20:CB:AF")

        val ids = BluetoothDeviceConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(card),
            connectedBluetoothDevices = listOf(
                ConnectedBluetoothDevice(
                    name = "Other name",
                    address = "ac:80:0a:20:cb:af",
                ),
            ),
        )

        assertEquals(setOf(card.id), ids)
    }

    @Test
    fun `bluetooth card is connected when buds unit address differs but name matches`() {
        val card = bluetoothCard(
            name = "주상규 Buds3 Pro",
            address = "AC:80:0A:20:CB:AF",
        )

        val ids = BluetoothDeviceConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(card),
            connectedBluetoothDevices = listOf(
                ConnectedBluetoothDevice(
                    name = "LE-주상규 Buds3 Pro (R)",
                    address = "11:22:33:44:55:66",
                ),
            ),
        )

        assertEquals(setOf(card.id), ids)
    }

    @Test
    fun `short bluetooth names do not match by name`() {
        val card = bluetoothCard(name = "Buds", address = "AC:80:0A:20:CB:AF")

        val ids = BluetoothDeviceConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(card),
            connectedBluetoothDevices = listOf(
                ConnectedBluetoothDevice(
                    name = "Buds",
                    address = "11:22:33:44:55:66",
                ),
            ),
        )

        assertEquals(emptySet<Long>(), ids)
    }

    @Test
    fun `disabled bluetooth card is not connected`() {
        val card = bluetoothCard(address = "AC:80:0A:20:CB:AF").copy(isEnabled = false)

        val ids = BluetoothDeviceConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(card),
            connectedBluetoothDevices = listOf(
                ConnectedBluetoothDevice(
                    name = "Buds",
                    address = "AC:80:0A:20:CB:AF",
                ),
            ),
        )

        assertEquals(emptySet<Long>(), ids)
    }

    @Test
    fun `blank bluetooth addresses do not falsely match`() {
        val card = bluetoothCard(name = "A", address = "")

        val ids = BluetoothDeviceConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(card),
            connectedBluetoothDevices = listOf(
                ConnectedBluetoothDevice(
                    name = "B",
                    address = "",
                ),
            ),
        )

        assertEquals(emptySet<Long>(), ids)
    }

    private fun bluetoothCard(
        id: Long = 23L,
        name: String = "Buds3 Pro",
        address: String = "AC:80:0A:20:CB:AF",
    ): ActionCard {
        return ActionCard(
            id = id,
            categoryId = 1L,
            title = name,
            operation = ActionCardOperation.BluetoothDevice(
                deviceName = name,
                deviceAddress = address,
            ),
        )
    }
}
