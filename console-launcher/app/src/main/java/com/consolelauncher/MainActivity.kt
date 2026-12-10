package com.consolelauncher

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.consolelauncher.audio.SoundEngine
import com.consolelauncher.system.SystemController
import com.consolelauncher.ui.HomeScreen
import com.consolelauncher.ui.LauncherViewModel
import com.consolelauncher.ui.system.SystemActions
import com.consolelauncher.ui.theme.ConsoleTheme

class MainActivity : ComponentActivity() {

    private lateinit var soundEngine: SoundEngine
    private lateinit var systemController: SystemController
    private lateinit var viewModel: LauncherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyImmersiveMode()

        soundEngine = SoundEngine(this)
        soundEngine.prepare()
        systemController = SystemController(this)
        systemController.start()

        viewModel = androidx.lifecycle.ViewModelProvider(this)[LauncherViewModel::class.java]

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val system by systemController.status.collectAsStateWithLifecycle()

            soundEngine.enabled = state.settings.soundEnabled

            ConsoleTheme(theme = state.settings.theme) {
                HomeScreen(
                    state = state,
                    system = system,
                    viewModel = viewModel,
                    sound = soundEngine,
                    systemActions = SystemActions(
                        setVolume = { systemController.setMediaVolume(it) },
                        setBrightness = { brightness ->
                            systemController.setBrightness(brightness)
                            systemController.applySystemBrightness(brightness)
                        },
                        refreshSystem = { systemController.refresh() },
                        openIntent = { intent -> startActivitySafely(intent) },
                        openWifi = { startActivitySafely(systemController.openWifiSettings()) },
                        openBluetooth = { startActivitySafely(systemController.openBluetoothSettings()) },
                        openSystemSettings = { startActivitySafely(systemController.openSystemSettings()) },
                        openDisplaySettings = { startActivitySafely(systemController.openDisplaySettings()) },
                        openSoundSettings = { startActivitySafely(systemController.openSoundSettings()) },
                        launchPackage = { pkg -> launchPackage(pkg) },
                        hasBrightnessPermission = { systemController.hasSystemBrightnessPermission() },
                        requestBrightnessPermission = {
                            startActivitySafely(systemController.writeSettingsPermissionIntent())
                        }
                    )
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        applyImmersiveMode()
        systemController.refresh()
        viewModel.refreshApps()
    }

    override fun onDestroy() {
        systemController.stop()
        soundEngine.release()
        super.onDestroy()
    }

    /**
     * Roteamento global de controles que precisam funcionar mesmo sem foco em um
     * componente: L1/LB abre o Guia, R1/RB abre o Acesso Rápido e B/Voltar fecha
     * o overlay ativo antes de sair do launcher.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val down = event.action == KeyEvent.ACTION_DOWN
        when (event.keyCode) {
            KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_L2 -> {
                if (down) {
                    if (viewModel.state.value.systemVisible) {
                        viewModel.setSystemVisible(false)
                    }
                    viewModel.setGuideVisible(!viewModel.state.value.guideVisible)
                    playCue(SoundEngine.Cue.OVERLAY_OPEN)
                }
                return true
            }

            KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_BUTTON_R2 -> {
                if (down) {
                    if (viewModel.state.value.guideVisible) {
                        viewModel.setGuideVisible(false)
                    }
                    viewModel.setSystemVisible(!viewModel.state.value.systemVisible)
                    playCue(SoundEngine.Cue.OVERLAY_OPEN)
                }
                return true
            }

            KeyEvent.KEYCODE_BUTTON_B,
            KeyEvent.KEYCODE_BUTTON_SELECT,
            KeyEvent.KEYCODE_BACK -> {
                if (!down) return true
                val snapshot = viewModel.state.value
                val handled = when {
                    snapshot.contextPackage != null -> {
                        viewModel.closeContext()
                        true
                    }

                    snapshot.guideVisible || snapshot.systemVisible -> {
                        viewModel.closeOverlays()
                        true
                    }

                    else -> false
                }
                if (handled) {
                    playCue(SoundEngine.Cue.BACK)
                    return true
                }
                return if (event.keyCode == KeyEvent.KEYCODE_BACK) super.dispatchKeyEvent(event) else true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun playCue(cue: SoundEngine.Cue) {
        if (::soundEngine.isInitialized) soundEngine.play(cue)
    }

    private fun applyImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun launchPackage(packageName: String) {
        val intent = viewModel.launchIntentFor(packageName) ?: return
        viewModel.onLaunched(packageName)
        startActivitySafely(intent)
    }

    private fun startActivitySafely(intent: Intent) {
        runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
