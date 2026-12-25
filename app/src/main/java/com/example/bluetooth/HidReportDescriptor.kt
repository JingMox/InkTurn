package com.example.bluetooth

import com.example.model.HidChannel
import com.example.model.HidKeyAction

/**
 * Standard USB HID 1.11 composite descriptor exposing:
 * - Report ID 0x01: Standard 8-byte Keyboard (modifiers + reserved + 6-key array)
 * - Report ID 0x02: 1-byte Consumer Control bitfield (Vol+, Vol-, Mute, Play/Pause, Next, Prev)
 */
object HidReportDescriptor {

    val COMPOSITE_DESCRIPTOR: ByteArray = byteArrayOf(
        // === Keyboard Collection (Report ID 1) ===
        0x05.toByte(), 0x01.toByte(), // Usage Page (Generic Desktop)
        0x09.toByte(), 0x06.toByte(), // Usage (Keyboard)
        0xA1.toByte(), 0x01.toByte(), // Collection (Application)
        0x85.toByte(), 0x01.toByte(), //   Report ID (1)
        0x05.toByte(), 0x07.toByte(), //   Usage Page (Keyboard/Keypad)
        0x19.toByte(), 0xE0.toByte(), //   Usage Minimum (Left Control)
        0x29.toByte(), 0xE7.toByte(), //   Usage Maximum (Right GUI)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(), //   Logical Maximum (1)
        0x75.toByte(), 0x01.toByte(), //   Report Size (1)
        0x95.toByte(), 0x08.toByte(), //   Report Count (8)
        0x81.toByte(), 0x02.toByte(), //   Input (Data, Variable, Absolute) - Modifier byte
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x81.toByte(), 0x01.toByte(), //   Input (Constant) - Reserved byte
        0x95.toByte(), 0x06.toByte(), //   Report Count (6)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x65.toByte(), //   Logical Maximum (101)
        0x05.toByte(), 0x07.toByte(), //   Usage Page (Keyboard/Keypad)
        0x19.toByte(), 0x00.toByte(), //   Usage Minimum (0)
        0x29.toByte(), 0x65.toByte(), //   Usage Maximum (101)
        0x81.toByte(), 0x00.toByte(), //   Input (Data, Array) - 6 keycodes
        0xC0.toByte(),                // End Collection

        // === Consumer Control Collection (Report ID 2) ===
        0x05.toByte(), 0x0C.toByte(), // Usage Page (Consumer)
        0x09.toByte(), 0x01.toByte(), // Usage (Consumer Control)
        0xA1.toByte(), 0x01.toByte(), // Collection (Application)
        0x85.toByte(), 0x02.toByte(), //   Report ID (2)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(), //   Logical Maximum (1)
        0x75.toByte(), 0x01.toByte(), //   Report Size (1)
        0x95.toByte(), 0x06.toByte(), //   Report Count (6)
        0x09.toByte(), 0xE9.toByte(), //   Usage (Volume Increment)  -> bit 0 (0x01)
        0x09.toByte(), 0xEA.toByte(), //   Usage (Volume Decrement)  -> bit 1 (0x02)
        0x09.toByte(), 0xE2.toByte(), //   Usage (Mute)              -> bit 2 (0x04)
        0x09.toByte(), 0xCD.toByte(), //   Usage (Play/Pause)        -> bit 3 (0x08)
        0x09.toByte(), 0xB5.toByte(), //   Usage (Scan Next Track)   -> bit 4 (0x10)
        0x09.toByte(), 0xB6.toByte(), //   Usage (Scan Previous)     -> bit 5 (0x20)
        0x81.toByte(), 0x02.toByte(), //   Input (Data, Variable, Absolute)
        0x75.toByte(), 0x02.toByte(), //   Report Size (2)
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x81.toByte(), 0x01.toByte(), //   Input (Constant) - 2 padding bits
        0xC0.toByte(),                // End Collection
    )

    fun buildKeyDownReport(action: HidKeyAction): Pair<Int, ByteArray> {
        return when (action.channel) {
            HidChannel.KEYBOARD -> {
                action.channel.reportId to byteArrayOf(
                    0x00, 0x00, action.code, 0x00, 0x00, 0x00, 0x00, 0x00
                )
            }
            HidChannel.CONSUMER -> {
                action.channel.reportId to byteArrayOf(action.code)
            }
        }
    }

    fun buildKeyUpReport(channel: HidChannel): Pair<Int, ByteArray> {
        return when (channel) {
            HidChannel.KEYBOARD -> channel.reportId to ByteArray(8)
            HidChannel.CONSUMER -> channel.reportId to ByteArray(1)
        }
    }

    fun formatHex(bytes: ByteArray): String {
        return bytes.joinToString(" ") { b ->
            String.format("%02X", b.toInt() and 0xFF)
        }
    }
}
