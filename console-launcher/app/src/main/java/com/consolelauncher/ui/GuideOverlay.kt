package com.consolelauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.consolelauncher.audio.SoundEngine
import com.consolelauncher.data.AppInfo
import com.consolelauncher.data.LauncherTheme
import com.consolelauncher.ui.components.AppIcon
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
fun GuideOverlay(
    visible: Boolean,
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    systemActions: SystemActions,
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
            enter = slideInHorizontally(tween(260)) { -it } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(220)) { -it } + fadeOut(tween(160))
        ) {
            GuidePanel(
                state = state,
                viewModel = viewModel,
                sound = sound,
                systemActions = systemActions,
                onClose = onClose
            )
        }
    }
}

@Composable
private fun GuidePanel(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    systemActions: SystemActions,
    onClose: () -> Unit
) {
    val palette = LocalConsolePalette.current
    var section by remember { mutableStateOf(GuideSection.RECENTS) }
    var query by remember { mutableStateOf("") }

    Row(
        Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.72f)
            .padding(start = 26.dp, top = 20.dp, bottom = 20.dp)
    ) {
        // Navegação vertical do painel
        Column(
            Modifier
                .width(216.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface.copy(alpha = 0.94f))
                .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(24.dp))
                .padding(vertical = 18.dp, horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.primary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.LibraryBooks,
                        contentDescription = null,
                        tint = palette.primarySoft,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text(
                        text = "Menu Guia",
                        color = palette.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Console Launcher",
                        color = palette.muted,
                        style = ConsoleType.micro
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            GuideSection.entries.forEach { item ->
                GuideSectionButton(
                    section = item,
                    selected = section == item,
                    onClick = {
                        sound.play(SoundEngine.Cue.NAVIGATE)
                        section = item
                    }
                )
            }

            Spacer(Modifier.weight(1f))
            PanelDivider()
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${state.apps.size} apps instalados",
                color = palette.muted,
                style = ConsoleType.micro,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }

        Spacer(Modifier.width(16.dp))

        GlassSurface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                PanelHeader(
                    title = section.label,
                    subtitle = sectionSubtitle(section, state),
                    onBack = onClose
                )
                Spacer(Modifier.height(16.dp))
                PanelDivider()
                Spacer(Modifier.height(14.dp))

                when (section) {
                    GuideSection.RECENTS -> RecentsSection(state, viewModel, sound, systemActions)
                    GuideSection.LIBRARY -> LibrarySection(
                        state = state,
                        viewModel = viewModel,
                        sound = sound,
                        query = query,
                        onQueryChange = { query = it },
                        onOpenSystemSettings = { pkg ->
                            sound.play(SoundEngine.Cue.CONFIRM)
                            systemActions.openIntent(viewModel.appSettingsIntentFor(pkg))
                        }
                    )

                    GuideSection.SHELF -> ShelfSection(state, viewModel, sound)
                    GuideSection.PERSONALIZATION -> PersonalizationSection(state, viewModel, sound)
                }
            }
        }
    }
}

private fun sectionSubtitle(section: GuideSection, state: LauncherUiState): String = when (section) {
    GuideSection.RECENTS -> "Últimos aplicativos abertos por este launcher"
    GuideSection.LIBRARY -> "${state.apps.size} aplicativos executáveis encontrados no dispositivo"
    GuideSection.SHELF -> "Escolha o que aparece na estante principal"
    GuideSection.PERSONALIZATION -> "Tema de destaque e áudio da interface"
}

@Composable
private fun GuideSectionButton(
    section: GuideSection,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalConsolePalette.current
    val icon: ImageVector = when (section) {
        GuideSection.RECENTS -> Icons.Rounded.History
        GuideSection.LIBRARY -> Icons.Rounded.LibraryBooks
        GuideSection.SHELF -> Icons.Rounded.Create
        GuideSection.PERSONALIZATION -> Icons.Rounded.Palette
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) palette.primary.copy(alpha = 0.18f) else Color.Transparent)
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) palette.primarySoft else palette.muted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(11.dp))
        Text(
            text = section.label,
            color = if (selected) palette.onSurface else palette.muted,
            style = ConsoleType.body,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

// ----------------------------------------------------------------- navegação

@Composable
private fun RecentsSection(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    systemActions: SystemActions
) {
    val palette = LocalConsolePalette.current
    val recentApps = state.settings.recents.take(5).mapNotNull { entry ->
        val app = viewModel.appByPackage(entry.packageName) ?: return@mapNotNull null
        app to entry.timestamp
    }

    if (recentApps.isEmpty()) {
        EmptyPanelMessage(
            "Nenhum aplicativo aberto ainda",
            "Abra qualquer aplicativo pela estante para preencher este histórico real."
        )
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(recentApps, key = { it.first.packageName }) { (app, timestamp) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .consoleClickable(onClick = {
                        sound.play(SoundEngine.Cue.CONFIRM)
                        systemActions.launchPackage(app.packageName)
                    })
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(app = app, size = 42, corner = 12)
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        color = palette.onSurface,
                        style = ConsoleType.body,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = com.consolelauncher.util.Formatters.lastAccess(timestamp),
                        color = palette.muted,
                        style = ConsoleType.micro
                    )
                }
                Text(
                    text = app.categoryLabel,
                    color = palette.primarySoft,
                    style = ConsoleType.micro
                )
            }
        }
    }
}

@Composable
private fun LibrarySection(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenSystemSettings: (String) -> Unit
) {
    val palette = LocalConsolePalette.current
    val filtered = remember(state.apps, query) {
        if (query.isBlank()) state.apps
        else state.apps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(palette.surfaceElevated.copy(alpha = 0.75f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.Search,
            contentDescription = null,
            tint = palette.muted,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Pesquisar aplicativo instalado",
                    color = palette.muted,
                    style = ConsoleType.body
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = ConsoleType.body.copy(color = palette.onSurface),
                cursorBrush = SolidColor(palette.primarySoft),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Limpar busca",
                tint = palette.muted,
                modifier = Modifier
                    .size(17.dp)
                    .consoleClickable(onClick = { onQueryChange("") })
            )
        }
    }

    Spacer(Modifier.height(12.dp))

    if (filtered.isEmpty()) {
        EmptyPanelMessage("Nenhum resultado", "Nenhum aplicativo instalado corresponde à pesquisa.")
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(108.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(filtered, key = { it.packageName }) { app ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .consoleClickableWithSecondary(
                        onClick = {
                            sound.play(SoundEngine.Cue.CONFIRM)
                            viewModel.setOnShelf(app.packageName, true)
                        },
                        onSecondary = { onOpenSystemSettings(app.packageName) }
                    )
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            ) {
                AppIcon(app = app, size = 58, corner = 16)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = app.label,
                    color = palette.onSurface,
                    style = ConsoleType.micro,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (app.isGame) {
                    Text(
                        text = "JOGO",
                        color = palette.primarySoft,
                        style = ConsoleType.micro.copy(fontSize = 9.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelfSection(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine
) {
    val palette = LocalConsolePalette.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items(state.apps, key = { it.packageName }) { app ->
            val onShelf = app.isGame || app.packageName in state.settings.shelfAdded
            val hidden = app.packageName in state.settings.hidden
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .consoleClickable(onClick = {
                        sound.play(SoundEngine.Cue.CONFIRM)
                        viewModel.setOnShelf(app.packageName, !onShelf)
                    })
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIcon(app = app, size = 38, corner = 11)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        color = if (hidden) palette.muted else palette.onSurface,
                        style = ConsoleType.body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(app.categoryLabel)
                            if (app.isGame) append(" • categoria de jogo do sistema")
                        },
                        color = palette.muted,
                        style = ConsoleType.micro,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (onShelf && !hidden) palette.primary else palette.surfaceElevated
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (onShelf && !hidden) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Na estante",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalizationSection(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine
) {
    val palette = LocalConsolePalette.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PanelSectionLabel("Tema de destaque")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(LauncherTheme.entries.toList()) { theme ->
                val selected = state.settings.theme == theme
                val themePalette = com.consolelauncher.ui.theme.paletteFor(theme)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            if (selected) palette.surfaceElevated else Color.Transparent
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) themePalette.primarySoft else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(15.dp)
                        )
                        .consoleClickable(onClick = {
                            sound.play(SoundEngine.Cue.CONFIRM)
                            viewModel.setTheme(theme)
                        })
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(themePalette.primary)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = theme.displayName,
                        color = palette.onSurface,
                        style = ConsoleType.micro
                    )
                    if (selected) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "ATIVO",
                            color = themePalette.primarySoft,
                            style = ConsoleType.micro.copy(fontSize = 9.sp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        PanelSectionLabel("Áudio da interface")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (state.settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                contentDescription = null,
                tint = palette.primarySoft,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Cliques sintetizados",
                    color = palette.onSurface,
                    style = ConsoleType.body
                )
                Text(
                    text = "Sons gerados em memória via AudioTrack",
                    color = palette.muted,
                    style = ConsoleType.micro
                )
            }
            Switch(
                checked = state.settings.soundEnabled,
                onCheckedChange = {
                    sound.play(SoundEngine.Cue.CONFIRM)
                    viewModel.setSoundEnabled(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = palette.primary,
                    uncheckedThumbColor = palette.muted,
                    uncheckedTrackColor = palette.surfaceElevated
                )
            )
        }

        Spacer(Modifier.height(10.dp))
        PanelSectionLabel("Sobre o launcher")
        Column(Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = "Todos os aplicativos, ícones e categorias são lidos do PackageManager. " +
                    "Nenhum jogo, capa ou estatística é simulado.",
                color = palette.muted,
                style = ConsoleType.micro
            )
        }
    }
}

@Composable
private fun EmptyPanelMessage(title: String, message: String) {
    val palette = LocalConsolePalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = title, color = palette.onSurface, style = ConsoleType.sectionTitle)
        Text(text = message, color = palette.muted, style = ConsoleType.body)
    }
}
