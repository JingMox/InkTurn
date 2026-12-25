package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoMode
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DevicePresetId
import com.example.model.HidConnectionState
import com.example.model.InputSource
import com.example.model.SwipeAxis
import com.example.model.TouchPadLayout
import com.example.model.TurnDirection
import com.example.ui.components.MinimalBluetoothStatusIcon
import com.example.ui.components.PaperCard
import com.example.ui.components.SealStampBadge
import com.example.ui.components.formatReadingDuration
import com.example.ui.theme.LocalInkColors
import com.example.viewmodel.PageTurnerUiState
import com.example.viewmodel.TurnPulseEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(
    uiState: PageTurnerUiState,
    onConnectionPillClick: () -> Unit,
    onTurnPage: (TurnDirection, InputSource) -> Unit,
    onToggleReadingTimer: () -> Unit,
    onResetReadingSession: () -> Unit,
    onToggleAutoTurn: () -> Unit,
    onAdjustAutoInterval: (Int) -> Unit,
    onSelectPreset: (DevicePresetId) -> Unit,
    onToggleTheme: () -> Unit,
    onSetBlindLocked: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLocked = uiState.session.isBlindLocked
    var showPresetSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = isLocked) {
        // Intentionally consume back press while blind-lock is active to prevent accidental exits.
    }

    if (showPresetSheet && !isLocked) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPresetSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            PresetQuickPickerSheet(
                selectedPreset = uiState.preferences.selectedPresetId,
                onSelect = { preset ->
                    onSelectPreset(preset)
                    showPresetSheet = false
                },
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        val isWideScreen = maxWidth >= 680.dp

        if (isLocked) {
            BlindLockedRemoteView(
                uiState = uiState,
                onTurnPage = onTurnPage,
                onUnlock = { onSetBlindLocked(false) },
            )
        } else if (isWideScreen) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RemoteTopBar(
                        uiState = uiState,
                        onConnectionPillClick = onConnectionPillClick,
                        onToggleTheme = onToggleTheme,
                        onLockClick = { onSetBlindLocked(true) },
                    )
                    PresetChipBar(
                        uiState = uiState,
                        onOpenPresetPicker = { showPresetSheet = true },
                        onExtraAction = { onTurnPage(TurnDirection.EXTRA, InputSource.TOUCH) },
                    )
                    TelemetryAndAutoTurnCard(
                        uiState = uiState,
                        onToggleReadingTimer = onToggleReadingTimer,
                        onResetReadingSession = onResetReadingSession,
                        onToggleAutoTurn = onToggleAutoTurn,
                        onAdjustAutoInterval = onAdjustAutoInterval,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    ActiveInputBadgesRow(uiState = uiState)
                }

                BlindTouchPadCanvas(
                    uiState = uiState,
                    onTurnPage = onTurnPage,
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RemoteTopBar(
                    uiState = uiState,
                    onConnectionPillClick = onConnectionPillClick,
                    onToggleTheme = onToggleTheme,
                    onLockClick = { onSetBlindLocked(true) },
                )

                TelemetryAndAutoTurnCard(
                    uiState = uiState,
                    onToggleReadingTimer = onToggleReadingTimer,
                    onResetReadingSession = onResetReadingSession,
                    onToggleAutoTurn = onToggleAutoTurn,
                    onAdjustAutoInterval = onAdjustAutoInterval,
                )

                PresetChipBar(
                    uiState = uiState,
                    onOpenPresetPicker = { showPresetSheet = true },
                    onExtraAction = { onTurnPage(TurnDirection.EXTRA, InputSource.TOUCH) },
                )

                BlindTouchPadCanvas(
                    uiState = uiState,
                    onTurnPage = onTurnPage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }
}

@Composable
private fun RemoteTopBar(
    uiState: PageTurnerUiState,
    onConnectionPillClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onLockClick: () -> Unit,
) {
    val inkColors = LocalInkColors.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SealStampBadge(label = stringResource(R.string.app_name))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                MinimalBluetoothStatusIcon(
                    connectionState = uiState.connectionState,
                    onClick = onConnectionPillClick,
                )

                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("toggle_theme_button"),
                ) {
                    Icon(
                        imageVector = if (inkColors.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }

                IconButton(
                    onClick = onLockClick,
                    modifier = Modifier.testTag("blind_lock_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.cd_toggle_lock),
                        tint = inkColors.sealAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = inkColors.hairline)
    }
}

@Composable
private fun TelemetryAndAutoTurnCard(
    uiState: PageTurnerUiState,
    onToggleReadingTimer: () -> Unit,
    onResetReadingSession: () -> Unit,
    onToggleAutoTurn: () -> Unit,
    onAdjustAutoInterval: (Int) -> Unit,
) {
    val inkColors = LocalInkColors.current
    val session = uiState.session
    val intervalSec = uiState.preferences.autoTurnIntervalSec

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, inkColors.hairline),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top row: Reading session time & page count
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleReadingTimer)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("reading_timer_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.remote_reading_time),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatReadingDuration(session.readingSeconds),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (session.isReadingTimerRunning) {
                                    Icons.Outlined.Pause
                                } else {
                                    Icons.Outlined.PlayArrow
                                },
                                contentDescription = stringResource(R.string.cd_session_timer_toggle),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.remote_page_count),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.remote_pages_unit, session.pagesTurned),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("pages_turned_counter"),
                        )
                    }
                    IconButton(
                        onClick = onResetReadingSession,
                        modifier = Modifier.testTag("reset_session_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = stringResource(R.string.cd_session_reset),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = inkColors.hairline)

            // Bottom row: Auto-turn controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoMode,
                        contentDescription = null,
                        tint = if (session.isAutoTurnRunning) inkColors.sealAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (session.isAutoTurnRunning) {
                            "${stringResource(R.string.remote_auto_turn)} · ${session.autoTurnRemainingSec}s"
                        } else {
                            "${stringResource(R.string.remote_auto_turn)} · ${stringResource(R.string.remote_auto_turn_every, intervalSec)}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (session.isAutoTurnRunning) inkColors.sealAccent else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("auto_turn_status_label"),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onAdjustAutoInterval(-2) },
                        modifier = Modifier.testTag("auto_interval_decrease"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Remove,
                            contentDescription = stringResource(R.string.cd_auto_turn_decrease),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = { onAdjustAutoInterval(2) },
                        modifier = Modifier.testTag("auto_interval_increase"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = stringResource(R.string.cd_auto_turn_increase),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Surface(
                        onClick = onToggleAutoTurn,
                        shape = RoundedCornerShape(10.dp),
                        color = if (session.isAutoTurnRunning) inkColors.sealAccent else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("auto_turn_toggle_button"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (session.isAutoTurnRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = stringResource(R.string.cd_auto_turn_toggle),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            if (session.isAutoTurnRunning) {
                LinearProgressIndicator(
                    progress = { session.autoTurnProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = inkColors.sealAccent,
                    trackColor = inkColors.sealSoft,
                )
            }
        }
    }
}

@Composable
private fun PresetChipBar(
    uiState: PageTurnerUiState,
    onOpenPresetPicker: () -> Unit,
    onExtraAction: () -> Unit,
) {
    val inkColors = LocalInkColors.current
    val mapping = uiState.activeMapping

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onOpenPresetPicker,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("preset_switcher_chip"),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, inkColors.hairline),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = mapping.presetId.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${mapping.prevKey.shortCode} / ${mapping.nextKey.shortCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            onClick = onExtraAction,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("extra_key_button"),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, inkColors.hairline),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = mapping.extraKey.shortCode,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun ActiveInputBadgesRow(uiState: PageTurnerUiState) {
    val prefs = uiState.preferences
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (prefs.volumeKeyEnabled) {
            InputCapabilityBadge(
                icon = Icons.Outlined.VolumeUp,
                text = if (prefs.invertVolumeKeys) "音量减=下页" else "音量加=下页",
            )
        }
        if (prefs.swipeEnabled) {
            InputCapabilityBadge(
                icon = Icons.Outlined.Swipe,
                text = if (prefs.swipeAxis == SwipeAxis.HORIZONTAL) "左右轻扫" else "上下轻扫",
            )
        }
    }
}

@Composable
private fun InputCapabilityBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    val inkColors = LocalInkColors.current
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, inkColors.hairline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BlindTouchPadCanvas(
    uiState: PageTurnerUiState,
    onTurnPage: (TurnDirection, InputSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    val inkColors = LocalInkColors.current
    val prefs = uiState.preferences
    val mapping = uiState.activeMapping
    val pulse = uiState.session.lastTurnPulse
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 56.dp.toPx() }

    var activeFlashDirection by remember { mutableStateOf<TurnDirection?>(null) }
    var showPulseLabel by remember { mutableStateOf(false) }

    LaunchedEffect(pulse?.eventId) {
        if (pulse != null) {
            activeFlashDirection = pulse.direction
            showPulseLabel = true
            delay(220L)
            activeFlashDirection = null
            delay(1_100L)
            showPulseLabel = false
        }
    }

    val prevZoneBg by animateColorAsState(
        targetValue = if (activeFlashDirection == TurnDirection.PREV) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        animationSpec = tween(160),
        label = "prev_bg",
    )
    val nextZoneBg by animateColorAsState(
        targetValue = if (activeFlashDirection == TurnDirection.NEXT) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(160),
        label = "next_bg",
    )

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, inkColors.hairlineStrong, MaterialTheme.shapes.large)
            .testTag("blind_touch_pad")
            .pointerInput(prefs.padLayout) {
                detectTapGestures { offset ->
                    val direction = when (prefs.padLayout) {
                        TouchPadLayout.VERTICAL_ASYMMETRIC -> {
                            if (offset.y < size.height * 0.30f) TurnDirection.PREV else TurnDirection.NEXT
                        }
                        TouchPadLayout.HORIZONTAL_ASYMMETRIC -> {
                            if (offset.x < size.width * 0.30f) TurnDirection.PREV else TurnDirection.NEXT
                        }
                        TouchPadLayout.FULL_SINGLE_TAP -> TurnDirection.NEXT
                    }
                    onTurnPage(direction, InputSource.TOUCH)
                }
            }
            .pointerInput(prefs.swipeEnabled, prefs.swipeAxis, prefs.invertSwipe) {
                if (!prefs.swipeEnabled) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                    },
                    onDragEnd = {
                        val dir = when (prefs.swipeAxis) {
                            SwipeAxis.HORIZONTAL -> {
                                if (abs(dragAccumX) >= swipeThresholdPx && abs(dragAccumX) > abs(dragAccumY)) {
                                    val naturalNext = dragAccumX < 0f
                                    if (naturalNext xor prefs.invertSwipe) TurnDirection.NEXT else TurnDirection.PREV
                                } else null
                            }
                            SwipeAxis.VERTICAL -> {
                                if (abs(dragAccumY) >= swipeThresholdPx && abs(dragAccumY) > abs(dragAccumX)) {
                                    val naturalNext = dragAccumY < 0f
                                    if (naturalNext xor prefs.invertSwipe) TurnDirection.NEXT else TurnDirection.PREV
                                } else null
                            }
                        }
                        if (dir != null) {
                            onTurnPage(dir, InputSource.SWIPE)
                        }
                    },
                    onDrag = { _, dragAmount ->
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                    },
                )
            },
        color = nextZoneBg,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (prefs.padLayout) {
                TouchPadLayout.VERTICAL_ASYMMETRIC -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top 30%: Previous Page
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.30f)
                                .background(prevZoneBg)
                                .testTag("touch_zone_prev"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowUp,
                                    contentDescription = stringResource(R.string.action_prev_page),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp),
                                )
                                Text(
                                    text = stringResource(R.string.action_prev_page),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = mapping.prevKey.shortCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                )
                            }
                        }

                        // Dashed paper crease line
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp),
                        ) {
                            drawLine(
                                color = inkColors.hairlineStrong,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                            )
                        }

                        // Bottom 70%: Next Page (primary thumb rest area)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.70f)
                                .background(nextZoneBg)
                                .testTag("touch_zone_next"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.action_next_page),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = mapping.nextKey.shortCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.action_next_page),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                    }
                }

                TouchPadLayout.HORIZONTAL_ASYMMETRIC -> {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left 30%: Previous
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(0.30f)
                                .background(prevZoneBg)
                                .testTag("touch_zone_prev"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.action_prev_page),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(
                                    text = stringResource(R.string.action_prev_page),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = mapping.prevKey.shortCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                )
                            }
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp),
                        ) {
                            drawLine(
                                color = inkColors.hairlineStrong,
                                start = Offset(0f, 0f),
                                end = Offset(0f, size.height),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                            )
                        }

                        // Right 70%: Next
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(0.70f)
                                .background(nextZoneBg)
                                .testTag("touch_zone_next"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.action_next_page),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = mapping.nextKey.shortCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.action_next_page),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                    }
                }

                TouchPadLayout.FULL_SINGLE_TAP -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(nextZoneBg)
                            .testTag("touch_zone_next"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.action_next_page),
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${mapping.nextKey.shortCode} · 轻扫可翻回上一页",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Bottom subtle hint & active mode cue
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val hintText = if (prefs.volumeKeyEnabled) {
                    stringResource(R.string.remote_hint_volume_active)
                } else {
                    stringResource(R.string.remote_hint_tap_or_swipe)
                }
                Text(
                    text = hintText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                )
            }

            // Transient sent / practice pulse toast pill inside pad
            AnimatedVisibility(
                visible = showPulseLabel && pulse != null,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(240)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            ) {
                pulse?.let { event ->
                    TurnPulseBadge(event = event)
                }
            }
        }
    }
}

@Composable
private fun TurnPulseBadge(event: TurnPulseEvent) {
    val inkColors = LocalInkColors.current
    val bg = if (event.deliveredOverBluetooth) inkColors.connectedSoft else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (event.deliveredOverBluetooth) inkColors.connected else MaterialTheme.colorScheme.onSurfaceVariant
    val statusWord = if (event.deliveredOverBluetooth) "已发送" else "本地演练"

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
        modifier = Modifier.testTag("turn_pulse_badge"),
    ) {
        Text(
            text = "${event.source.label} · ${event.keyShortCode} · $statusWord",
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun BlindLockedRemoteView(
    uiState: PageTurnerUiState,
    onTurnPage: (TurnDirection, InputSource) -> Unit,
    onUnlock: () -> Unit,
) {
    val inkColors = LocalInkColors.current
    val scope = rememberCoroutineScope()
    val holdProgress = remember { Animatable(0f) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SealStampBadge(label = stringResource(R.string.remote_blind_lock_on))
                Text(
                    text = stringResource(R.string.remote_blind_lock_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "${uiState.session.pagesTurned} 页",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        BlindTouchPadCanvas(
            uiState = uiState,
            onTurnPage = onTurnPage,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        // Hold-to-unlock vermilion seal button (1.0s press avoids accidental pocket unlock)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(inkColors.sealSoft)
                    .border(1.dp, inkColors.sealAccent, RoundedCornerShape(28.dp))
                    .testTag("blind_unlock_hold_button")
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            val holdJob = scope.launch {
                                holdProgress.snapTo(0f)
                                holdProgress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(durationMillis = 900, easing = LinearEasing),
                                )
                                onUnlock()
                            }
                            waitForUpOrCancellation()
                            holdJob.cancel()
                            scope.launch {
                                holdProgress.animateTo(0f, tween(150))
                            }
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier.size(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val sweep by animateFloatAsState(
                            targetValue = holdProgress.value * 360f,
                            label = "unlock_arc",
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = inkColors.sealAccent,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.LockOpen,
                            contentDescription = null,
                            tint = inkColors.sealAccent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.remote_unlock_seal),
                        style = MaterialTheme.typography.labelLarge,
                        color = inkColors.sealAccent,
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetQuickPickerSheet(
    selectedPreset: DevicePresetId,
    onSelect: (DevicePresetId) -> Unit,
) {
    val inkColors = LocalInkColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.devices_presets_section),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        DevicePresetId.entries.forEach { preset ->
            val isSelected = preset == selectedPreset
            PaperCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onSelect(preset) }
                    .testTag("quick_preset_${preset.name.lowercase()}"),
                containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                borderColor = if (isSelected) MaterialTheme.colorScheme.primary else inkColors.hairline,
                borderWidth = if (isSelected) 1.5.dp else 1.dp,
                contentPadding = 12.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = preset.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = preset.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = inkColors.sealAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            text = "${preset.defaultPrev.shortCode} / ${preset.defaultNext.shortCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
