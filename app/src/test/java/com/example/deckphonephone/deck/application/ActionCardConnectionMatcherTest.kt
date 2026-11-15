// 역할: ActionCardConnectionMatcher의 블루투스 및 무선 디버깅 활성 연결 카드 ID 매칭 단위 테스트
package com.example.deckphonephone.deck.application

import com.example.deckphonephone.deck.domain.ActionCard
import com.example.deckphonephone.deck.domain.ActionCardOperation
import org.junit.Assert.assertEquals
import org.junit.Test

class ActionCardConnectionMatcherTest {

    @Test
    fun `wireless debugging card is recognized as connected when wireless debugging is enabled`() {
        val wirelessCard = wirelessDebuggingCard(id = 10L)
        val otherCard = textCard(id = 20L)

        val connectedIds = ActionCardConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(wirelessCard, otherCard),
            connectedBluetoothDevices = emptyList(),
            isWirelessDebuggingEnabled = true,
        )

        assertEquals(setOf(10L), connectedIds)
    }

    @Test
    fun `wireless debugging card is not connected when wireless debugging is disabled`() {
        val wirelessCard = wirelessDebuggingCard(id = 10L)

        val connectedIds = ActionCardConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(wirelessCard),
            connectedBluetoothDevices = emptyList(),
            isWirelessDebuggingEnabled = false,
        )

        assertEquals(emptySet<Long>(), connectedIds)
    }

    @Test
    fun `disabled wireless debugging card is not connected even when wireless debugging is enabled`() {
        val wirelessCard = wirelessDebuggingCard(id = 10L).copy(isEnabled = false)

        val connectedIds = ActionCardConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(wirelessCard),
            connectedBluetoothDevices = emptyList(),
            isWirelessDebuggingEnabled = true,
        )

        assertEquals(emptySet<Long>(), connectedIds)
    }

    @Test
    fun `both bluetooth and wireless debugging cards can be connected simultaneously`() {
        val bluetoothCard = bluetoothCard(id = 1L, address = "AA:BB:CC:DD:EE:FF")
        val wirelessCard = wirelessDebuggingCard(id = 2L)
        val textCard = textCard(id = 3L)

        val connectedIds = ActionCardConnectionMatcher.connectedActionCardIds(
            actionCards = listOf(bluetoothCard, wirelessCard, textCard),
            connectedBluetoothDevices = listOf(
                ConnectedBluetoothDevice(name = "Buds", address = "AA:BB:CC:DD:EE:FF"),
            ),
            isWirelessDebuggingEnabled = true,
        )

        assertEquals(setOf(1L, 2L), connectedIds)
    }

    private fun wirelessDebuggingCard(
        id: Long = 10L,
        title: String = "무선 디버깅",
    ): ActionCard {
        return ActionCard(
            id = id,
            categoryId = 1L,
            title = title,
            operation = ActionCardOperation.WirelessDebugging,
        )
    }

    private fun bluetoothCard(
        id: Long = 1L,
        name: String = "Buds",
        address: String = "AA:BB:CC:DD:EE:FF",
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

    private fun textCard(
        id: Long = 3L,
        title: String = "텍스트 복사",
    ): ActionCard {
        return ActionCard(
            id = id,
            categoryId = 1L,
            title = title,
            operation = ActionCardOperation.CopyText("Hello"),
        )
    }
}
