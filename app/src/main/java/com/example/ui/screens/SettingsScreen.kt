package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HapticStrength
import com.example.model.SwipeAxis
import com.example.model.TouchPadLayout
import com.example.ui.components.PaperCard
import com.example.ui.theme.LocalInkColors
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.PageTurnerUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: PageTurnerUiState,
    onSetAutoReconnectEnabled: (Boolean) -> Unit,
    onClearLastConnectedDevice: () -> Unit,
    onSetVolumeKeyEnabled: (Boolean) -> Unit,
    onSetInvertVolumeKeys: (Boolean) -> Unit,
    onSetSwipeEnabled: (Boolean) -> Unit,
    onSetSwipeAxis: (SwipeAxis) -> Unit,
    onSetInvertSwipe: (Boolean) -> Unit,
    onSetPadLayout: (TouchPadLayout) -> Unit,
    onSetHapticStrength: (HapticStrength) -> Unit,
    onSetKeepScreenAwake: (Boolean) -> Unit,
    onSetAutoTurnInterval: (Int) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = uiState.preferences
    val inkColors = LocalInkColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }

            // Section 0: Bluetooth Auto-Reconnect
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_section_connection),
                        style = MaterialTheme.typography.titleMedium,
                        color = inkColors.sealAccent,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        title = stringResource(R.string.settings_auto_reconnect),
                        description = stringResource(R.string.settings_auto_reconnect_desc),
                        checked = prefs.autoReconnectEnabled,
                        onCheckedChange = onSetAutoReconnectEnabled,
                        testTag = "switch_auto_reconnect",
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val rememberedLabel = if (prefs.lastConnectedAddress.isNotBlank()) {
                        val display = prefs.lastConnectedName.ifBlank { prefs.lastConnectedAddress }
                        stringResource(R.string.settings_auto_reconnect_target, display)
                    } else {
                        stringResource(R.string.settings_auto_reconnect_none)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = rememberedLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        if (prefs.lastConnectedAddress.isNotBlank()) {
                            TextButton(
                                onClick = onClearLastConnectedDevice,
                                modifier = Modifier.testTag("clear_remembered_device_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_auto_reconnect_clear),
                                    color = inkColors.sealAccent,
                                )
                            }
                        }
                    }
                }
            }

            // Section 1: Input & Ergonomics
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_section_input),
                        style = MaterialTheme.typography.titleMedium,
                        color = inkColors.sealAccent,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        title = stringResource(R.string.settings_volume_keys),
                        description = stringResource(R.string.settings_volume_keys_desc),
                        checked = prefs.volumeKeyEnabled,
                        onCheckedChange = onSetVolumeKeyEnabled,
                        testTag = "switch_volume_keys",
                    )

                    if (prefs.volumeKeyEnabled) {
                        HorizontalDivider(color = inkColors.hairline, modifier = Modifier.padding(vertical = 8.dp))
                        SettingToggleRow(
                            title = stringResource(R.string.settings_invert_volume),
                            description = stringResource(R.string.settings_invert_volume_desc),
                            checked = prefs.invertVolumeKeys,
                            onCheckedChange = onSetInvertVolumeKeys,
                            testTag = "switch_invert_volume",
                        )
                    }

                    HorizontalDivider(color = inkColors.hairline, modifier = Modifier.padding(vertical = 8.dp))

                    SettingToggleRow(
                        title = stringResource(R.string.settings_swipe_enable),
                        description = stringResource(R.string.settings_swipe_enable_desc),
                        checked = prefs.swipeEnabled,
                        onCheckedChange = onSetSwipeEnabled,
                        testTag = "switch_swipe_enable",
                    )

                    if (prefs.swipeEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.settings_swipe_axis),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prefs.swipeAxis == SwipeAxis.HORIZONTAL,
                                onClick = { onSetSwipeAxis(SwipeAxis.HORIZONTAL) },
                                label = { Text(stringResource(R.string.settings_swipe_horizontal)) },
                                modifier = Modifier.testTag("chip_swipe_horizontal"),
                            )
                            FilterChip(
                                selected = prefs.swipeAxis == SwipeAxis.VERTICAL,
                                onClick = { onSetSwipeAxis(SwipeAxis.VERTICAL) },
                                label = { Text(stringResource(R.string.settings_swipe_vertical)) },
                                modifier = Modifier.testTag("chip_swipe_vertical"),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingToggleRow(
                            title = stringResource(R.string.settings_swipe_invert),
                            description = stringResource(R.string.settings_swipe_invert_desc),
                            checked = prefs.invertSwipe,
                            onCheckedChange = onSetInvertSwipe,
                            testTag = "switch_invert_swipe",
                        )
                    }

                    HorizontalDivider(color = inkColors.hairline, modifier = Modifier.padding(vertical = 10.dp))

                    Text(
                        text = stringResource(R.string.settings_pad_layout),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LayoutChoiceRow(
                            label = stringResource(R.string.settings_layout_vertical),
                            selected = prefs.padLayout == TouchPadLayout.VERTICAL_ASYMMETRIC,
                            onClick = { onSetPadLayout(TouchPadLayout.VERTICAL_ASYMMETRIC) },
                            testTag = "layout_vertical",
                        )
                        LayoutChoiceRow(
                            label = stringResource(R.string.settings_layout_horizontal),
                            selected = prefs.padLayout == TouchPadLayout.HORIZONTAL_ASYMMETRIC,
                            onClick = { onSetPadLayout(TouchPadLayout.HORIZONTAL_ASYMMETRIC) },
                            testTag = "layout_horizontal",
                        )
                        LayoutChoiceRow(
                            label = stringResource(R.string.settings_layout_single),
                            selected = prefs.padLayout == TouchPadLayout.FULL_SINGLE_TAP,
                            onClick = { onSetPadLayout(TouchPadLayout.FULL_SINGLE_TAP) },
                            testTag = "layout_single",
                        )
                    }
                }
            }

            // Section 2: Auto-Turn Timer
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_section_auto),
                        style = MaterialTheme.typography.titleMedium,
                        color = inkColors.sealAccent,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_auto_interval, prefs.autoTurnIntervalSec),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Slider(
                        value = prefs.autoTurnIntervalSec.toFloat(),
                        onValueChange = { onSetAutoTurnInterval(it.roundToInt()) },
                        valueRange = 3f..120f,
                        colors = SliderDefaults.colors(
                            thumbColor = inkColors.sealAccent,
                            activeTrackColor = inkColors.sealAccent,
                            inactiveTrackColor = inkColors.hairline,
                        ),
                        modifier = Modifier.testTag("auto_turn_interval_slider"),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 25, 45, 60).forEach { seconds ->
                            FilterChip(
                                selected = prefs.autoTurnIntervalSec == seconds,
                                onClick = { onSetAutoTurnInterval(seconds) },
                                label = { Text("${seconds}s") },
                                modifier = Modifier.testTag("chip_interval_${seconds}s"),
                            )
                        }
                    }
                }
            }

            // Section 3: Feedback & Display
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_section_feedback),
                        style = MaterialTheme.typography.titleMedium,
                        color = inkColors.sealAccent,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.settings_haptic),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.hapticStrength == HapticStrength.CRISP,
                            onClick = { onSetHapticStrength(HapticStrength.CRISP) },
                            label = { Text(stringResource(R.string.settings_haptic_crisp)) },
                            modifier = Modifier.testTag("chip_haptic_crisp"),
                        )
                        FilterChip(
                            selected = prefs.hapticStrength == HapticStrength.SOFT,
                            onClick = { onSetHapticStrength(HapticStrength.SOFT) },
                            label = { Text(stringResource(R.string.settings_haptic_soft)) },
                            modifier = Modifier.testTag("chip_haptic_soft"),
                        )
                        FilterChip(
                            selected = prefs.hapticStrength == HapticStrength.OFF,
                            onClick = { onSetHapticStrength(HapticStrength.OFF) },
                            label = { Text(stringResource(R.string.settings_haptic_off)) },
                            modifier = Modifier.testTag("chip_haptic_off"),
                        )
                    }

                    HorizontalDivider(color = inkColors.hairline, modifier = Modifier.padding(vertical = 10.dp))

                    SettingToggleRow(
                        title = stringResource(R.string.settings_keep_awake),
                        description = stringResource(R.string.settings_keep_awake_desc),
                        checked = prefs.keepScreenAwake,
                        onCheckedChange = onSetKeepScreenAwake,
                        testTag = "switch_keep_awake",
                    )

                    HorizontalDivider(color = inkColors.hairline, modifier = Modifier.padding(vertical = 10.dp))

                    Text(
                        text = stringResource(R.string.settings_theme),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.PAPER_LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.PAPER_LIGHT) },
                            label = { Text(stringResource(R.string.settings_theme_paper)) },
                            modifier = Modifier.testTag("chip_theme_paper"),
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.INK_NIGHT,
                            onClick = { onSetThemeMode(ThemeMode.INK_NIGHT) },
                            label = { Text(stringResource(R.string.settings_theme_night)) },
                            modifier = Modifier.testTag("chip_theme_night"),
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.SYSTEM,
                            onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                            label = { Text(stringResource(R.string.settings_theme_system)) },
                            modifier = Modifier.testTag("chip_theme_system"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val inkColors = LocalInkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = inkColors.sealAccent,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun LayoutChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val inkColors = LocalInkColors.current
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else inkColors.hairline,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
