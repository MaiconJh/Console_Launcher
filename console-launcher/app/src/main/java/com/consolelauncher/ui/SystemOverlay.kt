package com.consolelauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.consolelauncher.audio.SoundEngine
import com.consolelauncher.system.SystemStatus
import com.consolelauncher.ui.components.ActionRow
import com.consolelauncher.ui.components.GlassSurface
import com.consolelauncher.ui.components.PanelDivider
import com.consolelauncher.ui.components.PanelHeader
import com.consolelauncher.ui.components.PanelSectionLabel
import com.consolelauncher.ui.components.SliderRow
import com.consolelauncher.ui.system.SystemActions
import com.consolelauncher.ui.theme.ConsoleType
import com.consolelauncher.ui.theme.LocalConsolePalette
import com.consolelauncher.ui.consoleClickable
import com.consolelauncher.ui.consoleScrim
import kotlin.math.roundToInt

@Composable
fun SystemOverlay(
    visible: Boolean,
    system: SystemStatus,
    actions: SystemActions,
    sound: SoundEngine,
    onClose: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .consoleScrim(onClick = onClose)
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(tween(260)) { it } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(220)) { it } + fadeOut(tween(160))
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(top = 20.dp, end = 26.dp, bottom = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                SystemPanel(system, actions, sound, onClose)
            }
        }
    }
}

@Composable
private fun SystemPanel(
    system: SystemStatus,
    actions: SystemActions,
    sound: SoundEngine,
    onClose: () -> Unit
) {
    val palette = LocalConsolePalette.current
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) { actions.refreshSystem() }

    GlassSurface(
        Modifier
            .width(392.dp)
            .fillMaxHeight()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            PanelHeader(
                title = "Acesso Rápido",
                subtitle = "Controles do sistema Android",
                onBack = onClose
            )

            Spacer(Modifier.height(16.dp))
            PanelDivider()
            Spacer(Modifier.height(14.dp))

            // ------------------------------------------------------- bateria
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceElevated.copy(alpha = 0.65f))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(palette.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (system.charging) Icons.Rounded.BatteryChargingFull
                        else Icons.Rounded.BatteryFull,
                        contentDescription = null,
                        tint = palette.primarySoft,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = system.batteryPercent?.let { "$it%" } ?: "Indisponível",
                        color = palette.onSurface,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = system.batteryStatusLabel.ifBlank { "Bateria" },
                        color = palette.muted,
                        style = ConsoleType.micro
                    )
                }
                val percent = system.batteryPercent
                if (percent != null) {
                    Box(
                        Modifier
                            .width(96.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(percent / 100f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(palette.primarySoft)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            PanelSectionLabel("Som")
            SliderRow(
                label = "Volume de mídia",
                valueLabel = "${system.volume} / ${system.maxVolume}",
                fraction = if (system.maxVolume > 0) system.volume.toFloat() / system.maxVolume else 0f,
                onValueChange = { fraction ->
                    val target = (fraction * system.maxVolume).roundToInt()
                    actions.setVolume(target)
                }
            )
            ActionRow(
                label = "Abrir configurações de som",
                value = null,
                onClick = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    actions.openSoundSettings()
                },
                leading = {
                    Icon(
                        Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            Spacer(Modifier.height(12.dp))
            PanelSectionLabel("Tela")
            SliderRow(
                label = "Brilho da tela",
                valueLabel = "${(system.brightness * 100).roundToInt()}%",
                fraction = system.brightness,
                onValueChange = { actions.setBrightness(it) }
            )
            ActionRow(
                label = if (actions.hasBrightnessPermission()) {
                    "Brilho do sistema autorizado"
                } else {
                    "Autorizar brilho do sistema"
                },
                value = if (actions.hasBrightnessPermission()) "Ativo" else "Permitir",
                onClick = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    if (actions.hasBrightnessPermission()) {
                        actions.openDisplaySettings()
                    } else {
                        actions.requestBrightnessPermission()
                    }
                },
                leading = {
                    Icon(
                        Icons.Rounded.Brightness6,
                        contentDescription = null,
                        tint = if (actions.hasBrightnessPermission()) palette.primarySoft else palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            ActionRow(
                label = "Configurações de tela",
                value = null,
                onClick = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    actions.openDisplaySettings()
                },
                leading = {
                    Icon(
                        Icons.Rounded.DisplaySettings,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            Spacer(Modifier.height(12.dp))
            PanelSectionLabel("Conectividade")
            ActionRow(
                label = if (system.wifiConnected) "Wi-Fi conectado" else "Wi-Fi desconectado",
                value = "Abrir",
                onClick = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    actions.openWifi()
                },
                leading = {
                    Icon(
                        imageVector = if (system.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = if (system.wifiConnected) palette.primarySoft else palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            ActionRow(
                label = when (system.bluetoothEnabled) {
                    true -> "Bluetooth ativado"
                    false -> "Bluetooth desativado"
                    null -> "Bluetooth indisponível"
                },
                value = "Abrir",
                onClick = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    actions.openBluetooth()
                },
                leading = {
                    Icon(
                        Icons.Rounded.Bluetooth,
                        contentDescription = null,
                        tint = if (system.bluetoothEnabled == true) palette.primarySoft else palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            Spacer(Modifier.height(12.dp))
            PanelSectionLabel("Sistema")
            ActionRow(
                label = "Configurações do Android",
                value = null,
                onClick = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    actions.openSystemSettings()
                },
                leading = {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            ActionRow(
                label = "Atualizar indicadores",
                value = null,
                onClick = {
                    sound.play(SoundEngine.Cue.NAVIGATE)
                    actions.refreshSystem()
                },
                leading = {
                    Icon(
                        Icons.Rounded.DisplaySettings,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Volume, brilho, bateria e conexões são lidos e alterados pelas APIs nativas " +
                    "do dispositivo em tempo real.",
                color = palette.muted,
                style = ConsoleType.micro,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
