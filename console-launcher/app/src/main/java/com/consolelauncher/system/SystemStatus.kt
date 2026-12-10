package com.consolelauncher.system

/** Estado real do sistema, lido das APIs do Android. */
data class SystemStatus(
    val batteryPercent: Int? = null,
    val charging: Boolean = false,
    val batteryStatusLabel: String = "",
    val wifiConnected: Boolean = false,
    val bluetoothEnabled: Boolean? = null,
    val volume: Int = 0,
    val maxVolume: Int = 1,
    val brightness: Float = 0.5f
)
