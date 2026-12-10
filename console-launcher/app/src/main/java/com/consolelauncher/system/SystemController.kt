package com.consolelauncher.system

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.view.WindowManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Leitura e escrita de estado real do dispositivo: volume de mídia, brilho da
 * janela, bateria/carregamento, Wi-Fi e Bluetooth. Nada é simulado.
 */
class SystemController(private val activity: Activity) {

    private val audioManager =
        activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val batteryManager =
        activity.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

    private val connectivityManager =
        activity.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val bluetoothManager by lazy {
        activity.getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager
    }

    private val _status = MutableStateFlow(SystemStatus())
    val status: StateFlow<SystemStatus> = _status.asStateFlow()

    private var registered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let { readBatteryFromIntent(it) }
        }
    }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == VOLUME_CHANGED_ACTION) refreshVolume()
        }
    }

    private val connectivityReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            _status.value = _status.value.copy(wifiConnected = readWifiConnected())
        }
    }

    fun start() {
        if (!registered) {
            val batteryFilter = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
            ContextCompat.registerReceiver(
                activity, batteryReceiver, batteryFilter, ContextCompat.RECEIVER_NOT_EXPORTED
            )
            ContextCompat.registerReceiver(
                activity,
                volumeReceiver,
                IntentFilter(VOLUME_CHANGED_ACTION),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            ContextCompat.registerReceiver(
                activity,
                connectivityReceiver,
                IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            registered = true
        }
        refresh()
    }

    fun stop() {
        if (!registered) return
        runCatching { activity.unregisterReceiver(batteryReceiver) }
        runCatching { activity.unregisterReceiver(volumeReceiver) }
        runCatching { activity.unregisterReceiver(connectivityReceiver) }
        registered = false
    }

    fun refresh() {
        readBatteryFromManager()
        refreshVolume()
        _status.value = _status.value.copy(
            brightness = currentBrightnessNormalized(),
            wifiConnected = readWifiConnected(),
            bluetoothEnabled = readBluetoothEnabled()
        )
    }

    // ---------------------------------------------------------------- volume

    private fun refreshVolume() {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        _status.value = _status.value.copy(volume = current, maxVolume = max)
    }

    fun setMediaVolume(volume: Int) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume.coerceIn(0, max), 0)
        refreshVolume()
    }

    // -------------------------------------------------------------- brightness

    /** Brilho atual normalizado (0..1) lido da janela ou do sistema. */
    fun currentBrightnessNormalized(): Float {
        val windowBrightness = activity.window.attributes.screenBrightness
        if (windowBrightness >= 0f) return windowBrightness.coerceIn(0.01f, 1f)
        return runCatching {
            android.provider.Settings.System.getInt(
                activity.contentResolver,
                android.provider.Settings.System.SCREEN_BRIGHTNESS
            ) / 255f
        }.getOrDefault(0.5f).coerceIn(0.01f, 1f)
    }

    /** Aplica brilho real na janela do launcher. */
    fun setBrightness(normalized: Float) {
        val value = normalized.coerceIn(0.01f, 1f)
        val params: WindowManager.LayoutParams = activity.window.attributes
        params.screenBrightness = value
        activity.window.attributes = params
        _status.value = _status.value.copy(brightness = value)
    }

    /** Brilho global do sistema disponível apenas com WRITE_SETTINGS autorizado. */
    fun hasSystemBrightnessPermission(): Boolean =
        android.provider.Settings.System.canWrite(activity)

    /**
     * Persiste o brilho no sistema (0..255). Retorna false quando o usuário ainda
     * não autorizou WRITE_SETTINGS; nesse caso só o brilho da janela é aplicado.
     */
    fun applySystemBrightness(normalized: Float): Boolean {
        if (!hasSystemBrightnessPermission()) return false
        val level = (normalized.coerceIn(0.01f, 1f) * 255).toInt().coerceIn(1, 255)
        return runCatching {
            android.provider.Settings.System.putInt(
                activity.contentResolver,
                android.provider.Settings.System.SCREEN_BRIGHTNESS,
                level
            )
        }.getOrDefault(false)
    }

    /** Intent que abre a tela de autorização de WRITE_SETTINGS para este app. */
    fun writeSettingsPermissionIntent(): Intent =
        Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS)
            .setData(android.net.Uri.parse("package:${activity.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    // ----------------------------------------------------------------- battery

    private fun readBatteryFromManager() {
        val percent = batteryManager
            ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 }
        val charging = runCatching { batteryManager?.isCharging == true }.getOrDefault(false)
        _status.value = _status.value.copy(
            batteryPercent = percent,
            charging = charging,
            batteryStatusLabel = if (charging) "Carregando" else "Bateria"
        )
    }

    private fun readBatteryFromIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) {
            ((level.toFloat() / scale.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else {
            _status.value.batteryPercent
        }
        val state = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        val charging = plugged || state == BatteryManager.BATTERY_STATUS_CHARGING ||
            state == BatteryManager.BATTERY_STATUS_FULL

        val label = when (state) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Carregando"
            BatteryManager.BATTERY_STATUS_FULL -> "Carregada"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Descarregando"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Sem carga"
            else -> if (plugged) "Conectada" else "Bateria"
        }

        _status.value = _status.value.copy(
            batteryPercent = percent,
            charging = charging,
            batteryStatusLabel = label
        )
    }

    // ------------------------------------------------------------------ radios

    /** Wi-Fi realmente conectado (rede ativa com transporte Wi-Fi). */
    private fun readWifiConnected(): Boolean {
        val manager = connectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    @Suppress("DEPRECATION")
    private fun readBluetoothEnabled(): Boolean? {
        val adapter = bluetoothManager?.adapter ?: return null
        return runCatching { adapter.isEnabled }.getOrNull()
    }

    fun openWifiSettings(): Intent =
        Intent(android.provider.Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun openBluetoothSettings(): Intent =
        Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun openSystemSettings(): Intent =
        Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun openDisplaySettings(): Intent =
        Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun openSoundSettings(): Intent =
        Intent(android.provider.Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private companion object {
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
    }
}
