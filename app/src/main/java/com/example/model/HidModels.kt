package com.example.model

import com.example.ui.theme.ThemeMode

enum class HidChannel(val reportId: Int, val label: String) {
    KEYBOARD(1, "键盘通道 (ID 0x01)"),
    CONSUMER(2, "媒体通道 (ID 0x02)"),
}

enum class HidKeyAction(
    val channel: HidChannel,
    val code: Byte,
    val shortCode: String,
    val displayName: String,
) {
    PAGE_DOWN(HidChannel.KEYBOARD, 0x4E, "PGDN", "PageDown (下翻页)"),
    PAGE_UP(HidChannel.KEYBOARD, 0x4B, "PGUP", "PageUp (上翻页)"),
    ARROW_RIGHT(HidChannel.KEYBOARD, 0x4F, "RIGHT →", "右方向键"),
    ARROW_LEFT(HidChannel.KEYBOARD, 0x50, "LEFT ←", "左方向键"),
    ARROW_DOWN(HidChannel.KEYBOARD, 0x51, "DOWN ↓", "下方向键"),
    ARROW_UP(HidChannel.KEYBOARD, 0x52, "UP ↑", "上方向键"),
    SPACE(HidChannel.KEYBOARD, 0x2C, "SPACE", "空格键"),
    BACKSPACE(HidChannel.KEYBOARD, 0x2A, "BKSP", "退格键"),
    ENTER(HidChannel.KEYBOARD, 0x28, "ENTER", "确认键"),
    ESCAPE(HidChannel.KEYBOARD, 0x29, "ESC", "返回 / 菜单"),
    VOLUME_DOWN(HidChannel.CONSUMER, 0x02, "VOL -", "蓝牙音量减"),
    VOLUME_UP(HidChannel.CONSUMER, 0x01, "VOL +", "蓝牙音量加"),
    PLAY_PAUSE(HidChannel.CONSUMER, 0x08, "PLAY", "播放 / 暂停"),
    NEXT_TRACK(HidChannel.CONSUMER, 0x10, "NEXT", "下一曲"),
    PREV_TRACK(HidChannel.CONSUMER, 0x20, "PREV", "上一曲");

    companion object {
        fun fromNameOrDefault(name: String?, fallback: HidKeyAction): HidKeyAction {
            return entries.firstOrNull { it.name == name } ?: fallback
        }
    }
}

enum class DevicePresetId(
    val title: String,
    val subtitle: String,
    val defaultNext: HidKeyAction,
    val defaultPrev: HidKeyAction,
    val defaultExtra: HidKeyAction,
) {
    CN_ANDROID_EREADER(
        title = "国产开放电纸书",
        subtitle = "文石 / 墨案 / 掌阅 / 汉王 / 大我",
        defaultNext = HidKeyAction.ARROW_RIGHT,
        defaultPrev = HidKeyAction.ARROW_LEFT,
        defaultExtra = HidKeyAction.ESCAPE,
    ),
    READING_APPS_VOLUME(
        title = "音量键阅读模式",
        subtitle = "微信读书 / 静读天下 / 多看阅读",
        defaultNext = HidKeyAction.VOLUME_DOWN,
        defaultPrev = HidKeyAction.VOLUME_UP,
        defaultExtra = HidKeyAction.PLAY_PAUSE,
    ),
    STANDARD_EREADER(
        title = "标准 PageDown 模式",
        subtitle = "通用电子书 / PDF / 键盘翻页",
        defaultNext = HidKeyAction.PAGE_DOWN,
        defaultPrev = HidKeyAction.PAGE_UP,
        defaultExtra = HidKeyAction.ENTER,
    ),
    KOBO_VERTICAL(
        title = "Kobo / 上下滚动",
        subtitle = "Kobo / KOReader / 竖屏条漫",
        defaultNext = HidKeyAction.ARROW_DOWN,
        defaultPrev = HidKeyAction.ARROW_UP,
        defaultExtra = HidKeyAction.ENTER,
    ),
    WEB_SPACE(
        title = "空格极速翻页",
        subtitle = "网页阅读 / 电脑文档 / 演示文稿",
        defaultNext = HidKeyAction.SPACE,
        defaultPrev = HidKeyAction.BACKSPACE,
        defaultExtra = HidKeyAction.ENTER,
    ),
    CUSTOM(
        title = "自定义键值映射",
        subtitle = "自由组合键盘与媒体 HID 按键",
        defaultNext = HidKeyAction.PAGE_DOWN,
        defaultPrev = HidKeyAction.PAGE_UP,
        defaultExtra = HidKeyAction.ENTER,
    );

    companion object {
        fun fromNameOrDefault(name: String?): DevicePresetId {
            return entries.firstOrNull { it.name == name } ?: CN_ANDROID_EREADER
        }
    }
}

data class ActiveKeyMapping(
    val presetId: DevicePresetId,
    val nextKey: HidKeyAction,
    val prevKey: HidKeyAction,
    val extraKey: HidKeyAction,
)

enum class TouchPadLayout {
    VERTICAL_ASYMMETRIC,
    HORIZONTAL_ASYMMETRIC,
    FULL_SINGLE_TAP;

    companion object {
        fun fromNameOrDefault(name: String?): TouchPadLayout {
            return entries.firstOrNull { it.name == name } ?: VERTICAL_ASYMMETRIC
        }
    }
}

enum class SwipeAxis {
    HORIZONTAL,
    VERTICAL;

    companion object {
        fun fromNameOrDefault(name: String?): SwipeAxis {
            return entries.firstOrNull { it.name == name } ?: HORIZONTAL
        }
    }
}

enum class HapticStrength {
    CRISP,
    SOFT,
    OFF;

    companion object {
        fun fromNameOrDefault(name: String?): HapticStrength {
            return entries.firstOrNull { it.name == name } ?: CRISP
        }
    }
}

data class UserPreferences(
    val selectedPresetId: DevicePresetId = DevicePresetId.CN_ANDROID_EREADER,
    val customNextKey: HidKeyAction = HidKeyAction.PAGE_DOWN,
    val customPrevKey: HidKeyAction = HidKeyAction.PAGE_UP,
    val customExtraKey: HidKeyAction = HidKeyAction.ENTER,
    val volumeKeyEnabled: Boolean = true,
    val invertVolumeKeys: Boolean = true,
    val swipeEnabled: Boolean = true,
    val swipeAxis: SwipeAxis = SwipeAxis.HORIZONTAL,
    val invertSwipe: Boolean = false,
    val padLayout: TouchPadLayout = TouchPadLayout.VERTICAL_ASYMMETRIC,
    val hapticStrength: HapticStrength = HapticStrength.CRISP,
    val keepScreenAwake: Boolean = true,
    val autoTurnIntervalSec: Int = 15,
    val themeMode: ThemeMode = ThemeMode.PAPER_LIGHT,
    val autoReconnectEnabled: Boolean = true,
    val lastConnectedAddress: String = "",
    val lastConnectedName: String = "",
) {
    fun resolveActiveMapping(): ActiveKeyMapping {
        return if (selectedPresetId == DevicePresetId.CUSTOM) {
            ActiveKeyMapping(
                presetId = DevicePresetId.CUSTOM,
                nextKey = customNextKey,
                prevKey = customPrevKey,
                extraKey = customExtraKey,
            )
        } else {
            ActiveKeyMapping(
                presetId = selectedPresetId,
                nextKey = selectedPresetId.defaultNext,
                prevKey = selectedPresetId.defaultPrev,
                extraKey = selectedPresetId.defaultExtra,
            )
        }
    }
}

sealed interface HidConnectionState {
    data object UnsupportedApi : HidConnectionState
    data object BluetoothUnavailable : HidConnectionState
    data object PermissionRequired : HidConnectionState
    data object BluetoothDisabled : HidConnectionState
    data object ReadyUnpaired : HidConnectionState
    data class Connecting(val deviceName: String, val deviceAddress: String) : HidConnectionState
    data class Connected(val deviceName: String, val deviceAddress: String) : HidConnectionState
}

data class PairedDeviceUi(
    val name: String,
    val address: String,
    val isConnected: Boolean = false,
    val isAudioOnly: Boolean = false,
)

data class HidPacketLogEntry(
    val id: Long,
    val timestamp: String,
    val sourceLabel: String,
    val actionLabel: String,
    val reportIdHex: String,
    val payloadHex: String,
    val deliveredOverBluetooth: Boolean,
)

enum class TurnDirection {
    NEXT,
    PREV,
    EXTRA,
}

enum class InputSource(val label: String) {
    TOUCH("触控"),
    SWIPE("手势"),
    VOLUME_KEY("音量键"),
    AUTO_TIMER("定时"),
    TEST_BUTTON("测试"),
}
