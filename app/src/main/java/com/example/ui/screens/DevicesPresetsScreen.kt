package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.BluetoothConnected
import androidx.compose.material.icons.outlined.BluetoothSearching
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.SettingsBluetooth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DevicePresetId
import com.example.model.HidConnectionState
import com.example.model.HidKeyAction
import com.example.model.InputSource
import com.example.model.PairedDeviceUi
import com.example.model.TurnDirection
import com.example.ui.components.ConnectionStatusPill
import com.example.ui.components.PaperCard
import com.example.ui.components.SealStampBadge
import com.example.ui.theme.LocalInkColors
import com.example.viewmodel.PageTurnerUiState

@Composable
fun DevicesPresetsScreen(
    uiState: PageTurnerUiState,
    onRequestPermissionsOrEnable: () -> Unit,
    onMakeDiscoverable: () -> Unit,
    onOpenSystemBluetoothSettings: () -> Unit,
    onRefreshDevices: () -> Unit,
    onConnectDevice: (String) -> Unit,
    onDisconnectDevice: () -> Unit,
    onSelectPreset: (DevicePresetId) -> Unit,
    onUpdateCustomKeys: (HidKeyAction, HidKeyAction, HidKeyAction) -> Unit,
    onTestTurnNext: () -> Unit,
    onClearPacketLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inkColors = LocalInkColors.current
    var showPrincipleGuide by remember { mutableStateOf(true) }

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
            // Editorial Hero & Bluetooth HID Status Card
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_pairing_hero_1798187977142)
                    } else {
                        null
                    }
                    AsyncImage(
                        model = R.drawable.img_pairing_hero_1798187977142,
                        contentDescription = stringResource(R.string.cd_pairing_illustration),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.small),
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SealStampBadge(label = "HID")
                        Text(
                            text = stringResource(R.string.devices_hero_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.devices_hero_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ConnectionStatusPill(
                        connectionState = uiState.connectionState,
                        onClick = onRequestPermissionsOrEnable,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onMakeDiscoverable,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("make_discoverable_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BluetoothSearching,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.devices_make_discoverable),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenSystemBluetoothSettings,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_bt_settings_button"),
                            border = BorderStroke(1.dp, inkColors.hairlineStrong),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SettingsBluetooth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = stringResource(R.string.devices_open_bt_settings))
                        }
                    }
                }
            }

            // Paired Bluetooth Devices Section
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.devices_paired_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        IconButton(
                            onClick = onRefreshDevices,
                            modifier = Modifier.testTag("refresh_paired_devices_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh_devices),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    if (uiState.pairedDevices.isEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.devices_paired_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.pairedDevices.forEach { device ->
                                PairedDeviceRow(
                                    device = device,
                                    isConnecting = uiState.connectionState is HidConnectionState.Connecting &&
                                        uiState.connectionState.deviceAddress == device.address,
                                    onConnect = { onConnectDevice(device.address) },
                                    onDisconnect = onDisconnectDevice,
                                )
                            }
                        }
                    }
                }
            }

            // Multi-Device Key Presets Section
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.devices_presets_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DevicePresetId.entries.forEach { preset ->
                            val isSelected = uiState.preferences.selectedPresetId == preset
                            PresetOptionItem(
                                preset = preset,
                                isSelected = isSelected,
                                onSelect = { onSelectPreset(preset) },
                            )
                        }
                    }

                    AnimatedVisibility(visible = uiState.preferences.selectedPresetId == DevicePresetId.CUSTOM) {
                        CustomKeyMapperPanel(
                            nextKey = uiState.preferences.customNextKey,
                            prevKey = uiState.preferences.customPrevKey,
                            extraKey = uiState.preferences.customExtraKey,
                            onUpdate = onUpdateCustomKeys,
                        )
                    }
                }
            }

            // Real-time HID Packet Inspector
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.devices_hid_log_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = onTestTurnNext,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("test_hid_packet_button"),
                                border = BorderStroke(1.dp, inkColors.hairlineStrong),
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "测试发送", style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(
                                onClick = onClearPacketLog,
                                modifier = Modifier.testTag("clear_hid_log_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_clear_log),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val logs = uiState.session.packetLog
                    if (logs.isEmpty()) {
                        Text(
                            text = stringResource(R.string.devices_hid_log_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, inkColors.hairline),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                logs.take(6).forEachIndexed { index, entry ->
                                    if (index > 0) {
                                        HorizontalDivider(color = inkColors.hairline, thickness = 0.5.dp)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${entry.timestamp}  [${entry.sourceLabel}]  ${entry.actionLabel}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = "ID:${entry.reportIdHex}  [${entry.payloadHex}]",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Text(
                                            text = if (entry.deliveredOverBluetooth) "已送达" else "演练",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (entry.deliveredOverBluetooth) {
                                                inkColors.connected
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // HID Principle & Pairing Guide Accordion
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { showPrincipleGuide = !showPrincipleGuide }
                            .testTag("toggle_principle_guide"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = inkColors.sealAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.devices_principle_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Icon(
                            imageVector = if (showPrincipleGuide) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    AnimatedVisibility(visible = showPrincipleGuide) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.devices_principle_step1),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.devices_principle_step2),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.devices_principle_step3),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = inkColors.warningSoft,
                                border = BorderStroke(1.dp, inkColors.warning.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = stringResource(R.string.devices_kindle_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PairedDeviceRow(
    device: PairedDeviceUi,
    isConnecting: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val inkColors = LocalInkColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = if (device.isConnected) inkColors.connectedSoft else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (device.isConnected) inkColors.connected.copy(alpha = 0.5f) else inkColors.hairline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (device.isConnected) {
                            Icons.Outlined.BluetoothConnected
                        } else {
                            Icons.Outlined.Bluetooth
                        },
                        contentDescription = null,
                        tint = if (device.isConnected) inkColors.connected else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (device.isAudioOnly) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (device.isAudioOnly) {
                            Text(
                                text = stringResource(R.string.devices_audio_tag),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = device.address,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (device.isConnected) {
                OutlinedButton(
                    onClick = onDisconnect,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("disconnect_device_button"),
                    border = BorderStroke(1.dp, inkColors.connected),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = stringResource(R.string.devices_btn_disconnect),
                        color = inkColors.connected,
                    )
                }
            } else {
                Button(
                    onClick = onConnect,
                    enabled = !isConnecting,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("connect_device_button"),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(text = if (isConnecting) "连接中…" else stringResource(R.string.devices_btn_connect))
                }
            }
        }
    }
}

@Composable
private fun PresetOptionItem(
    preset: DevicePresetId,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val inkColors = LocalInkColors.current

    Surface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("preset_card_${preset.name.lowercase()}"),
        shape = MaterialTheme.shapes.small,
        color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else inkColors.hairline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isSelected) {
                        SealStampBadge(label = "启用", filled = true)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = preset.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "下: ${preset.defaultNext.shortCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "上: ${preset.defaultPrev.shortCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomKeyMapperPanel(
    nextKey: HidKeyAction,
    prevKey: HidKeyAction,
    extraKey: HidKeyAction,
    onUpdate: (HidKeyAction, HidKeyAction, HidKeyAction) -> Unit,
) {
    val inkColors = LocalInkColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(color = inkColors.hairline)
        Text(
            text = stringResource(R.string.devices_custom_keys_title),
            style = MaterialTheme.typography.titleSmall,
            color = inkColors.sealAccent,
        )

        KeyChoiceGroup(
            title = stringResource(R.string.devices_custom_next),
            selected = nextKey,
            onSelect = { onUpdate(it, prevKey, extraKey) },
        )
        KeyChoiceGroup(
            title = stringResource(R.string.devices_custom_prev),
            selected = prevKey,
            onSelect = { onUpdate(nextKey, it, extraKey) },
        )
        KeyChoiceGroup(
            title = stringResource(R.string.devices_custom_extra),
            selected = extraKey,
            onSelect = { onUpdate(nextKey, prevKey, it) },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeyChoiceGroup(
    title: String,
    selected: HidKeyAction,
    onSelect: (HidKeyAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "$title · ${selected.displayName} (${selected.channel.label})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            HidKeyAction.entries.forEach { keyAction ->
                val isSelected = keyAction == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(keyAction) },
                    label = {
                        Text(
                            text = keyAction.shortCode,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    } else null,
                )
            }
        }
    }
}
