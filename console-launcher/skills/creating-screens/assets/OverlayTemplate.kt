// OverlayTemplate.kt — copy-paste skeleton for a side overlay.
//
// Replace: MeuOverlay, MeuConteudo, "Meu Painel".
// Keep: the scrim, the slide choreography, the header, the three states.
//
// Place in ui/ and register a boolean in LauncherUiState + a setter in LauncherViewModel.

package com.consolelauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.consolelauncher.audio.SoundEngine
import com.consolelauncher.data.AppInfo
import com.consolelauncher.ui.components.GlassSurface
import com.consolelauncher.ui.components.PanelDivider
import com.consolelauncher.ui.components.PanelHeader
import com.consolelauncher.ui.components.PanelSectionLabel
import com.consolelauncher.ui.system.SystemActions
import com.consolelauncher.ui.theme.ConsoleType
import com.consolelauncher.ui.theme.LocalConsolePalette
import com.consolelauncher.ui.consoleClickable
import com.consolelauncher.ui.consoleScrim

@Composable
fun MeuOverlay(
    visible: Boolean,
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    systemActions: SystemActions,
    onClose: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {

        // 1. Scrim — closes on tap, no ripple.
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

        // 2. Panel slides from the left edge. Use { it } for a right-edge panel.
        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(tween(260)) { -it } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(220)) { -it } + fadeOut(tween(160))
        ) {
            Row(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.72f)
                    .padding(start = 26.dp, top = 20.dp, bottom = 20.dp)
            ) {
                // 3. Glass content shell.
                GlassSurface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(20.dp)) {

                        // 4. Mandatory header.
                        PanelHeader(
                            title = "Meu Painel",
                            subtitle = "Descrição curta do que há aqui",
                            onBack = onClose
                        )
                        Spacer(Modifier.height(16.dp))
                        PanelDivider()
                        Spacer(Modifier.height(14.dp))

                        MeuConteudo(
                            state = state,
                            viewModel = viewModel,
                            sound = sound,
                            systemActions = systemActions,
                            onClose = onClose
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeuConteudo(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    systemActions: SystemActions,
    onClose: () -> Unit
) {
    val palette = LocalConsolePalette.current

    // 5. The three states. Never skip one.
    when {
        state.loading -> EmptyPanelMessage(
            "Lendo aplicativos instalados",
            "Consultando o PackageManager do dispositivo."
        )

        state.apps.isEmpty() -> EmptyPanelMessage(
            "Nenhum item aqui",
            "Motivo honesto do vazio, com ação real quando existir."
        )

        else -> LazyColumn {
            item { PanelSectionLabel("Seção") }
            items(state.apps, key = { it.packageName }) { app ->
                MeuItem(
                    app = app,
                    onClick = {
                        sound.play(SoundEngine.Cue.CONFIRM)
                        systemActions.launchPackage(app.packageName)
                    }
                )
            }
        }
    }
}

@Composable
private fun MeuItem(app: AppInfo, onClick: () -> Unit) {
    val palette = LocalConsolePalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(13.dp))
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        androidx.compose.material3.Text(
            text = app.label,
            color = palette.onSurface,
            style = ConsoleType.body
        )
    }
}

@Composable
private fun EmptyPanelMessage(title: String, message: String) {
    val palette = LocalConsolePalette.current
    Column(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        androidx.compose.material3.Text(title, color = palette.onSurface, style = ConsoleType.sectionTitle)
        androidx.compose.material3.Text(message, color = palette.muted, style = ConsoleType.body)
    }
}
