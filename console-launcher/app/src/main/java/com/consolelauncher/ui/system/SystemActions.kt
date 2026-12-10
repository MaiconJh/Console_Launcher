package com.consolelauncher.ui.system

import android.content.Intent

/**
 * Ações reais expostas pela camada de UI. Cada lambda executa uma API nativa do
 * Android (AudioManager, WindowManager, Intents de Configurações, PackageManager).
 */
data class SystemActions(
    val setVolume: (Int) -> Unit,
    val setBrightness: (Float) -> Unit,
    val refreshSystem: () -> Unit,
    val openIntent: (Intent) -> Unit,
    val openWifi: () -> Unit,
    val openBluetooth: () -> Unit,
    val openSystemSettings: () -> Unit,
    val openDisplaySettings: () -> Unit,
    val openSoundSettings: () -> Unit,
    val launchPackage: (String) -> Unit,
    val hasBrightnessPermission: () -> Boolean,
    val requestBrightnessPermission: () -> Unit
)
