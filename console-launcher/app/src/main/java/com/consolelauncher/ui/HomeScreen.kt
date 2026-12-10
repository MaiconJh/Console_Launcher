package com.consolelauncher.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.consolelauncher.audio.SoundEngine
import com.consolelauncher.data.AppInfo
import com.consolelauncher.system.SystemStatus
import com.consolelauncher.ui.components.AppBackdrop
import com.consolelauncher.ui.components.CommandBar
import com.consolelauncher.ui.components.EmptyShelf
import com.consolelauncher.ui.components.ShelfCard
import com.consolelauncher.ui.components.TopBar
import com.consolelauncher.ui.system.SystemActions
import com.consolelauncher.ui.theme.ConsoleType
import com.consolelauncher.ui.theme.LocalConsolePalette
import com.consolelauncher.util.Formatters
import java.util.Date

@Composable
fun HomeScreen(
    state: LauncherUiState,
    system: SystemStatus,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    systemActions: SystemActions
) {
    val palette = LocalConsolePalette.current
    val shelf = LauncherViewModel.shelfOf(state)
    val focusedApp = viewModel.appByPackage(state.focusedPackage)
        ?: shelf.firstOrNull()

    var clock by remember { mutableStateOf(Formatters.clockTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            clock = Formatters.clockTime(Date())
            kotlinx.coroutines.delay(15_000)
        }
    }

    val playFocused: () -> Unit = {
        val target = focusedApp
        if (target != null) {
            sound.play(SoundEngine.Cue.CONFIRM)
            systemActions.launchPackage(target.packageName)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // ------------------------------------------------ fundo dinâmico (PS5)
        Crossfade(
            targetState = focusedApp?.packageName,
            animationSpec = tween(durationMillis = 420),
            label = "backdropCrossfade"
        ) { packageName ->
            val app = if (packageName == null) null else viewModel.appByPackage(packageName)
            if (app != null) {
                AppBackdrop(app = app)
            } else {
                Box(Modifier.fillMaxSize().background(palette.background))
            }
        }

        Column(Modifier.fillMaxSize()) {
            TopBar(
                filter = state.filter,
                system = system,
                clock = clock,
                onProfileClick = {
                    sound.play(SoundEngine.Cue.OVERLAY_OPEN)
                    viewModel.setGuideVisible(true)
                },
                onFilterSelected = { filter ->
                    sound.play(SoundEngine.Cue.NAVIGATE)
                    viewModel.setFilter(filter)
                },
                onStatusClick = {
                    sound.play(SoundEngine.Cue.OVERLAY_OPEN)
                    systemActions.refreshSystem()
                    viewModel.setSystemVisible(true)
                },
                onSettingsClick = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    systemActions.openSystemSettings()
                }
            )

            // ------------------------------------------- destaque do app focado
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp)
            ) {
                if (focusedApp == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                        EmptyShelf(
                            title = if (state.loading) "Lendo aplicativos instalados" else "Nenhum jogo na estante",
                            message = if (state.loading) {
                                "Consultando o PackageManager do dispositivo."
                            } else {
                                "Nenhum aplicativo com categoria de jogo foi encontrado. " +
                                    "Adicione qualquer app real instalado à estante pelo painel Guia."
                            },
                            actionLabel = "Abrir Biblioteca",
                            onAction = {
                                sound.play(SoundEngine.Cue.OVERLAY_OPEN)
                                viewModel.setGuideVisible(true)
                            },
                            modifier = Modifier.fillMaxWidth(0.55f)
                        )
                    }
                } else {
                    HeroContent(
                        app = focusedApp,
                        lastAccess = viewModel.lastAccessFor(focusedApp.packageName),
                        onPlay = playFocused,
                        onOptions = {
                            sound.play(SoundEngine.Cue.CONFIRM)
                            viewModel.openContext(focusedApp.packageName)
                        }
                    )
                }
            }

            // ------------------------------------------------- carrossel (Switch)
            if (shelf.isNotEmpty()) {
                AppCarousel(
                    apps = shelf,
                    focusedPackage = focusedApp?.packageName,
                    onFocus = { pkg -> viewModel.focus(pkg) },
                    onNavigate = { sound.play(SoundEngine.Cue.NAVIGATE) },
                    onConfirm = playFocused,
                    onSecondary = { pkg ->
                        sound.play(SoundEngine.Cue.CONFIRM)
                        viewModel.openContext(pkg)
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 40.dp, end = 40.dp, top = 10.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommandBar(
                    onPlay = playFocused,
                    onOptions = {
                        focusedApp?.let {
                            sound.play(SoundEngine.Cue.CONFIRM)
                            viewModel.openContext(it.packageName)
                        }
                    },
                    onLibrary = {
                        sound.play(SoundEngine.Cue.OVERLAY_OPEN)
                        viewModel.setGuideVisible(true)
                    },
                    onGuide = {
                        sound.play(SoundEngine.Cue.OVERLAY_OPEN)
                        viewModel.setGuideVisible(true)
                    },
                    onSystem = {
                        sound.play(SoundEngine.Cue.OVERLAY_OPEN)
                        systemActions.refreshSystem()
                        viewModel.setSystemVisible(true)
                    }
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${shelf.size} ${if (shelf.size == 1) "item na estante" else "itens na estante"}",
                    style = ConsoleType.micro,
                    color = palette.muted
                )
            }
        }

        // ------------------------------------------------------------- overlays
        GuideOverlay(
            visible = state.guideVisible,
            state = state,
            viewModel = viewModel,
            sound = sound,
            systemActions = systemActions,
            onClose = {
                sound.play(SoundEngine.Cue.OVERLAY_CLOSE)
                viewModel.setGuideVisible(false)
            }
        )

        SystemOverlay(
            visible = state.systemVisible,
            system = system,
            actions = systemActions,
            sound = sound,
            onClose = {
                sound.play(SoundEngine.Cue.OVERLAY_CLOSE)
                viewModel.setSystemVisible(false)
            }
        )

        val contextApp = viewModel.appByPackage(state.contextPackage)
        if (contextApp != null) {
            ContextOverlay(
                app = contextApp,
                isFavorite = contextApp.packageName in state.settings.favorites,
                isHidden = contextApp.packageName in state.settings.hidden,
                isOnShelf = contextApp.isGame || contextApp.packageName in state.settings.shelfAdded,
                onPlay = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    viewModel.closeContext()
                    systemActions.launchPackage(contextApp.packageName)
                },
                onToggleFavorite = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    viewModel.toggleFavorite(contextApp.packageName)
                },
                onToggleShelf = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    viewModel.setOnShelf(contextApp.packageName, !(contextApp.isGame || contextApp.packageName in state.settings.shelfAdded))
                },
                onToggleHidden = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    if (contextApp.packageName in state.settings.hidden) {
                        viewModel.showOnHome(contextApp.packageName)
                    } else {
                        viewModel.hideFromHome(contextApp.packageName)
                    }
                },
                onOpenSystemSettings = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    viewModel.closeContext()
                    systemActions.openIntent(viewModel.appSettingsIntentFor(contextApp.packageName))
                },
                onClose = {
                    sound.play(SoundEngine.Cue.BACK)
                    viewModel.closeContext()
                }
            )
        }
    }
}

@Composable
private fun HeroContent(
    app: AppInfo,
    lastAccess: Long?,
    onPlay: () -> Unit,
    onOptions: () -> Unit
) {
    val palette = LocalConsolePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth(0.62f)
            .padding(bottom = 18.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Spacer(Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(palette.primarySoft)
            )
            Spacer(Modifier.width(9.dp))
            Text(
                text = app.categoryLabel.uppercase(),
                style = ConsoleType.heroSubtitle,
                color = palette.primarySoft
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = app.label,
            style = ConsoleType.heroTitle,
            color = palette.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = app.packageName,
            style = ConsoleType.micro,
            color = palette.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (lastAccess != null) {
                "Último acesso: ${Formatters.relativeAccess(lastAccess)}"
            } else {
                "Ainda não aberto por este launcher"
            },
            style = ConsoleType.micro,
            color = palette.muted.copy(alpha = 0.85f)
        )

        Spacer(Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryPill(
                label = "Jogar",
                icon = { Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp)) },
                onClick = onPlay
            )
            SecondaryPill(
                label = "Opções",
                icon = { Icon(Icons.Rounded.Tune, null, tint = palette.onSurface, modifier = Modifier.size(18.dp)) },
                onClick = onOptions
            )
        }
    }
}

@Composable
private fun PrimaryPill(label: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(listOf(palette.primary, palette.glow))
            )
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(9.dp))
        Text(text = label, style = ConsoleType.button, color = Color.White)
    }
}

@Composable
private fun SecondaryPill(label: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(9.dp))
        Text(text = label, style = ConsoleType.button, color = palette.onSurface)
    }
}

@Composable
private fun AppCarousel(
    apps: List<AppInfo>,
    focusedPackage: String?,
    onFocus: (String) -> Unit,
    onNavigate: () -> Unit,
    onConfirm: () -> Unit,
    onSecondary: (String) -> Unit
) {
    val palette = LocalConsolePalette.current
    val listState = rememberLazyListState()
    val initialFocus = remember { FocusRequester() }
    val focusedIndex = apps.indexOfFirst { it.packageName == focusedPackage }

    LaunchedEffect(focusedIndex) {
        if (focusedIndex >= 0) {
            val visibleStart = listState.firstVisibleItemIndex
            val visibleEnd = visibleStart + 4
            if (focusedIndex < visibleStart || focusedIndex > visibleEnd) {
                listState.animateScrollToItem(focusedIndex)
            }
        }
    }

    // Foco inicial real no card da esquerda: a D-Pad/Analógico assume o carrossel
    // assim que a Home aparece, sem exigir toque.
    LaunchedEffect(apps.firstOrNull()?.packageName) {
        withFrameNanos { }
        runCatching { initialFocus.requestFocus() }
    }

    Box(Modifier.fillMaxWidth()) {
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 40.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(apps, key = { _, item -> item.packageName }) { index, app ->
                val focused = app.packageName == focusedPackage
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(136.dp)
                ) {
                    ShelfCard(
                        app = app,
                        focused = focused,
                        modifier = Modifier
                            .then(if (index == 0) Modifier.focusRequester(initialFocus) else Modifier)
                            .consoleClickableWithSecondary(
                                onFocused = { isFocused ->
                                    if (isFocused) {
                                        onFocus(app.packageName)
                                    }
                                },
                                onClick = {
                                    if (app.packageName != focusedPackage) {
                                        onFocus(app.packageName)
                                    } else {
                                        onConfirm()
                                    }
                                },
                                onSecondary = { onSecondary(app.packageName) }
                            )
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = app.label,
                        style = ConsoleType.micro,
                        color = if (focused) palette.onSurface else palette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
        // Realce inferior para separar o carrossel do fundo.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.06f))
        )
    }
}
