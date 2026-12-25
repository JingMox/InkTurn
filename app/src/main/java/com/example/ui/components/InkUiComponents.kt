package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.BluetoothConnected
import androidx.compose.material.icons.outlined.BluetoothDisabled
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HidConnectionState
import com.example.ui.theme.LocalInkColors
import java.util.Locale

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalInkColors.current.hairline,
    borderWidth: Dp = 1.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun SealStampBadge(
    label: String,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
) {
    val inkColors = LocalInkColors.current
    val bgColor = if (filled) inkColors.sealAccent else Color.Transparent
    val fgColor = if (filled) MaterialTheme.colorScheme.onTertiary else inkColors.sealAccent

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, inkColors.sealAccent, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = fgColor,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun ConnectionStatusPill(
    connectionState: HidConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inkColors = LocalInkColors.current

    val (dotColor, bgColor, borderColor, text) = when (connectionState) {
        is HidConnectionState.Connected -> Quadruple(
            inkColors.connected,
            inkColors.connectedSoft,
            inkColors.connected.copy(alpha = 0.45f),
            stringResource(R.string.status_connected, connectionState.deviceName),
        )
        is HidConnectionState.Connecting -> Quadruple(
            inkColors.warning,
            inkColors.warningSoft,
            inkColors.warning.copy(alpha = 0.45f),
            stringResource(R.string.status_connecting, connectionState.deviceName),
        )
        HidConnectionState.ReadyUnpaired -> Quadruple(
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.surface,
            inkColors.hairlineStrong,
            stringResource(R.string.status_ready_unpaired),
        )
        HidConnectionState.BluetoothDisabled -> Quadruple(
            inkColors.sealAccent,
            inkColors.sealSoft,
            inkColors.sealAccent.copy(alpha = 0.4f),
            stringResource(R.string.status_bt_off),
        )
        HidConnectionState.PermissionRequired -> Quadruple(
            inkColors.sealAccent,
            inkColors.sealSoft,
            inkColors.sealAccent.copy(alpha = 0.4f),
            stringResource(R.string.status_permission_needed),
        )
        HidConnectionState.UnsupportedApi -> Quadruple(
            inkColors.warning,
            inkColors.warningSoft,
            inkColors.warning.copy(alpha = 0.4f),
            stringResource(R.string.status_unsupported_api),
        )
        HidConnectionState.BluetoothUnavailable -> Quadruple(
            inkColors.warning,
            inkColors.warningSoft,
            inkColors.warning.copy(alpha = 0.4f),
            stringResource(R.string.status_bt_unavailable),
        )
    }

    val icon = when (connectionState) {
        is HidConnectionState.Connected -> Icons.Outlined.BluetoothConnected
        HidConnectionState.BluetoothDisabled,
        HidConnectionState.BluetoothUnavailable -> Icons.Outlined.BluetoothDisabled
        HidConnectionState.PermissionRequired,
        HidConnectionState.UnsupportedApi -> Icons.Outlined.WarningAmber
        else -> Icons.Outlined.Bluetooth
    }

    val animatedBg by animateColorAsState(targetValue = bgColor, label = "pill_bg")

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("connection_status_pill"),
        shape = RoundedCornerShape(24.dp),
        color = animatedBg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = dotColor,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun MinimalBluetoothStatusIcon(
    connectionState: HidConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inkColors = LocalInkColors.current

    val icon = when (connectionState) {
        is HidConnectionState.Connected -> Icons.Outlined.BluetoothConnected
        HidConnectionState.BluetoothDisabled,
        HidConnectionState.BluetoothUnavailable -> Icons.Outlined.BluetoothDisabled
        else -> Icons.Outlined.Bluetooth
    }

    val iconTint = when (connectionState) {
        is HidConnectionState.Connected -> inkColors.connected
        is HidConnectionState.Connecting -> inkColors.warning
        HidConnectionState.BluetoothDisabled,
        HidConnectionState.PermissionRequired -> inkColors.sealAccent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val dotColor: Color? = when (connectionState) {
        is HidConnectionState.Connected -> inkColors.connected
        is HidConnectionState.Connecting -> inkColors.warning
        HidConnectionState.BluetoothDisabled,
        HidConnectionState.PermissionRequired,
        HidConnectionState.UnsupportedApi,
        HidConnectionState.BluetoothUnavailable -> inkColors.sealAccent
        HidConnectionState.ReadyUnpaired -> null
    }

    val contentDesc = when (connectionState) {
        is HidConnectionState.Connected -> stringResource(R.string.status_connected, connectionState.deviceName)
        is HidConnectionState.Connecting -> stringResource(R.string.status_connecting, connectionState.deviceName)
        HidConnectionState.ReadyUnpaired -> stringResource(R.string.cd_bluetooth_status)
        HidConnectionState.BluetoothDisabled -> stringResource(R.string.status_bt_off)
        HidConnectionState.PermissionRequired -> stringResource(R.string.status_permission_needed)
        HidConnectionState.UnsupportedApi -> stringResource(R.string.status_unsupported_api)
        HidConnectionState.BluetoothUnavailable -> stringResource(R.string.status_bt_unavailable)
    }

    val pulseAlpha = if (connectionState is HidConnectionState.Connecting) {
        val infiniteTransition = rememberInfiniteTransition(label = "bt_connecting_pulse")
        val animated by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bt_alpha",
        )
        animated
    } else {
        1f
    }

    IconButton(
        onClick = onClick,
        modifier = modifier.testTag("connection_status_icon"),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .alpha(pulseAlpha),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 1.dp, y = (-1).dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

fun formatReadingDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val minutes = (safe % 3600L) / 60L
    val seconds = safe % 60L
    return if (hours > 0L) {
        String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }
}
