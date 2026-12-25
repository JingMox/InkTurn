package com.example

import com.example.bluetooth.HidReportDescriptor
import com.example.model.DevicePresetId
import com.example.model.HidChannel
import com.example.model.HidKeyAction
import com.example.model.UserPreferences
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class HidReportDescriptorTest {

    @Test
    fun keyboardPageDownReport_hasStandard8ByteFrame() {
        val (reportId, downPayload) = HidReportDescriptor.buildKeyDownReport(HidKeyAction.PAGE_DOWN)
        assertEquals(1, reportId)
        assertArrayEquals(
            byteArrayOf(0x00, 0x00, 0x4E, 0x00, 0x00, 0x00, 0x00, 0x00),
            downPayload,
        )

        val (upReportId, upPayload) = HidReportDescriptor.buildKeyUpReport(HidChannel.KEYBOARD)
        assertEquals(1, upReportId)
        assertArrayEquals(ByteArray(8), upPayload)
    }

    @Test
    fun consumerVolumeDownReport_usesReportId2Bitfield() {
        val (reportId, downPayload) = HidReportDescriptor.buildKeyDownReport(HidKeyAction.VOLUME_DOWN)
        assertEquals(2, reportId)
        assertArrayEquals(byteArrayOf(0x02), downPayload)

        val (upReportId, upPayload) = HidReportDescriptor.buildKeyUpReport(HidChannel.CONSUMER)
        assertEquals(2, upReportId)
        assertArrayEquals(byteArrayOf(0x00), upPayload)
    }

    @Test
    fun resolveActiveMapping_switchesBetweenPresetsAndCustom() {
        val volumePresetPrefs = UserPreferences(selectedPresetId = DevicePresetId.READING_APPS_VOLUME)
        val volMapping = volumePresetPrefs.resolveActiveMapping()
        assertEquals(HidKeyAction.VOLUME_DOWN, volMapping.nextKey)
        assertEquals(HidKeyAction.VOLUME_UP, volMapping.prevKey)

        val customPrefs = UserPreferences(
            selectedPresetId = DevicePresetId.CUSTOM,
            customNextKey = HidKeyAction.SPACE,
            customPrevKey = HidKeyAction.BACKSPACE,
            customExtraKey = HidKeyAction.ESCAPE,
        )
        val customMapping = customPrefs.resolveActiveMapping()
        assertEquals(HidKeyAction.SPACE, customMapping.nextKey)
        assertEquals(HidKeyAction.BACKSPACE, customMapping.prevKey)
        assertEquals(HidKeyAction.ESCAPE, customMapping.extraKey)
    }
}
