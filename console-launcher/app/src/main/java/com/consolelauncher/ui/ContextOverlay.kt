package com.consolelauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.consolelauncher.data.AppInfo
import com.consolelauncher.ui.components.AppIcon
import com.consolelauncher.ui.components.GlassSurface
import com.consolelauncher.ui.components.PanelDivider
import com.consolelauncher.ui.theme.ConsoleType
import com.consolelauncher.ui.theme.LocalConsolePalette
import com.consolelauncher.ui.consoleClickable
import com.consolelauncher.ui.consoleScrim

/** Menu de opções de um aplicativo real (PS5 "Opções" / Steam "Propriedades"). */
@Composable
fun ContextOverlay(
    app: AppInfo,
    isFavorite: Boolean,
    isHidden: Boolean,
    isOnShelf: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShelf: () -> Unit,
    onToggleHidden: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalConsolePalette.current

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120))
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.66f))
                    .consoleScrim(onClick = onClose)
            )
        }

        AnimatedVisibility(
            visible = true,
            enter = scaleIn(tween(180), initialScale = 0.94f) + fadeIn(tween(150)),
            exit = scaleOut(tween(140), targetScale = 0.96f) + fadeOut(tween(120))
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassSurface(Modifier.width(486.dp)) {
                    Column(Modifier.padding(22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(app = app, size = 62, corner = 16)
                            Spacer(Modifier.width(15.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = palette.onSurface,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    color = palette.muted,
                                    style = ConsoleType.micro,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.categoryLabel,
                                    color = palette.primarySoft,
                                    style = ConsoleType.micro
                                )
                            }
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .consoleClickable(onClick = onClose),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Fechar opções",
                                    tint = palette.muted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        PanelDivider()
                        Spacer(Modifier.height(12.dp))

                        ContextAction(
                            label = "Jogar agora",
                            detail = "Abre o aplicativo real instalado",
                            icon = { Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                            accent = palette.primary,
                            filled = true,
                            onClick = onPlay
                        )
                        ContextAction(
                            label = if (isFavorite) "Remover dos favoritos" else "Fixar nos favoritos",
                            detail = if (isFavorite) "Sai da aba Favoritos" else "Aparece na aba Favoritos",
                            icon = {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = null,
                                    tint = palette.primarySoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = onToggleFavorite
                        )
                        ContextAction(
                            label = if (isOnShelf && !isHidden) "Remover da estante" else "Adicionar à estante",
                            detail = if (isOnShelf && !isHidden) {
                                "Some da Home e das abas Jogos/Favoritos"
                            } else {
                                "Passa a aparecer na Home mesmo sem categoria de jogo"
                            },
                            icon = {
                                Icon(
                                    Icons.Rounded.Apps,
                                    contentDescription = null,
                                    tint = palette.primarySoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = onToggleShelf
                        )
                        ContextAction(
                            label = if (isHidden) "Mostrar novamente na Home" else "Ocultar da Home",
                            detail = if (isHidden) "Volta a aparecer na estante" else "Permanece instalado, fora da estante",
                            icon = {
                                Icon(
                                    imageVector = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = palette.primarySoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = onToggleHidden
                        )
                        ContextAction(
                            label = "Configurações do app no Android",
                            detail = "Abre a tela oficial de informações do pacote",
                            icon = {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = palette.primarySoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = onOpenSystemSettings
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextAction(
    label: String,
    detail: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    accent: Color? = null,
    filled: Boolean = false
) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(
                if (filled) (accent ?: palette.primary) else Color.Transparent
            )
            .then(
                if (filled) Modifier else Modifier.border(
                    1.dp,
                    Color.White.copy(alpha = 0.06f),
                    RoundedCornerShape(13.dp)
                )
            )
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(
                    if (filled) Color.White.copy(alpha = 0.18f) else palette.surfaceElevated
                ),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                color = if (filled) Color.White else palette.onSurface,
                style = ConsoleType.button
            )
            Text(
                text = detail,
                color = if (filled) Color.White.copy(alpha = 0.75f) else palette.muted,
                style = ConsoleType.micro
            )
        }
    }
}
