package com.consolelauncher.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.consolelauncher.system.SystemStatus
import com.consolelauncher.ui.HomeFilter
import com.consolelauncher.ui.theme.ConsoleType
import com.consolelauncher.ui.theme.LocalConsolePalette
import com.consolelauncher.ui.consoleClickable

/**
 * Barra superior minimalista: perfil, abas de filtro reais e status do sistema.
 */
@Composable
fun TopBar(
    filter: HomeFilter,
    system: SystemStatus,
    clock: String,
    onProfileClick: () -> Unit,
    onFilterSelected: (HomeFilter) -> Unit,
    onStatusClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = modifier.padding(horizontal = 40.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.primary.copy(alpha = 0.6f), CircleShape)
                    .consoleClickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = "Abrir painel guia",
                    tint = palette.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(22.dp))

            HomeFilter.entries.forEach { item ->
                FilterTab(
                    label = item.label,
                    selected = item == filter,
                    onClick = { onFilterSelected(item) }
                )
                Spacer(Modifier.width(6.dp))
            }
        }

        Spacer(Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .consoleClickable(onClick = onStatusClick)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusIcon(
                    icon = if (system.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = if (system.wifiConnected) "Wi-Fi conectado" else "Wi-Fi desconectado",
                    active = system.wifiConnected
                )
                StatusIcon(
                    icon = Icons.Rounded.Bluetooth,
                    contentDescription = "Bluetooth",
                    active = system.bluetoothEnabled == true
                )
                BatteryIndicator(system)
                Text(
                    text = clock,
                    style = ConsoleType.sectionTitle,
                    color = palette.onSurface
                )
            }

            Spacer(Modifier.width(10.dp))

            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .consoleClickable(onClick = onSettingsClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Configurações do Android",
                    tint = palette.muted,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalConsolePalette.current
    val icon: ImageVector = when (label) {
        "Jogos" -> Icons.Rounded.SportsEsports
        "Favoritos" -> Icons.Rounded.Star
        else -> Icons.Rounded.Apps
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) palette.surfaceElevated else Color.Transparent
            )
            .border(
                width = 1.dp,
                color = if (selected) palette.primary.copy(alpha = 0.65f) else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) palette.primarySoft else palette.muted,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = ConsoleType.button,
                color = if (selected) palette.onSurface else palette.muted
            )
        }
    }
}

@Composable
private fun StatusIcon(icon: ImageVector, contentDescription: String, active: Boolean) {
    val palette = LocalConsolePalette.current
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (active) palette.onSurface else palette.muted.copy(alpha = 0.45f),
        modifier = Modifier.size(19.dp)
    )
}

/** Anel de bateria desenhado a partir do nível real informado pelo BatteryManager. */
@Composable
private fun BatteryIndicator(system: SystemStatus) {
    val palette = LocalConsolePalette.current
    val percent = system.batteryPercent
    val transition = rememberInfiniteTransition(label = "batteryPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "batteryPulseAlpha"
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            if (percent != null) {
                Canvas(Modifier.size(20.dp)) {
                    val stroke = 2.2.dp.toPx()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f),
                        radius = (size.minDimension - stroke) / 2f,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = if (system.charging) palette.primarySoft else palette.onSurface,
                        startAngle = -90f,
                        sweepAngle = 360f * (percent / 100f),
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            if (system.charging) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = "Carregando",
                    tint = palette.primarySoft.copy(alpha = pulse),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        if (percent != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$percent%",
                style = ConsoleType.micro,
                color = palette.onSurface
            )
        } else {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.BatteryFull,
                contentDescription = "Bateria indisponível",
                tint = palette.muted,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/** Legenda inferior clicável dos comandos ativos. */
@Composable
fun CommandBar(
    onPlay: () -> Unit,
    onOptions: () -> Unit,
    onLibrary: () -> Unit,
    onGuide: () -> Unit,
    onSystem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Black.copy(alpha = 0.42f),
                        Color.Black.copy(alpha = 0.18f)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CommandChip("A", "Jogar", palette.primary, onPlay)
        CommandChip("X", "Opções", palette.primary, onOptions)
        CommandChip("Y", "Biblioteca", palette.primary, onLibrary)
        CommandChip("L1", "Guia", palette.primary, onGuide)
        CommandChip("R1", "Sistema", palette.primary, onSystem)
    }
}

@Composable
private fun CommandChip(
    key: String,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.20f))
                .border(1.dp, accent.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = key,
                style = ConsoleType.micro,
                color = palette.onSurface
            )
        }
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            style = ConsoleType.body,
            color = palette.muted
        )
    }
}
