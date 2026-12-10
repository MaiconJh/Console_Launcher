package com.consolelauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.consolelauncher.ui.theme.ConsoleType
import com.consolelauncher.ui.theme.LocalConsolePalette
import com.consolelauncher.ui.consoleClickable

/** Cabeçalho reutilizável dos painéis laterais (estilo Xbox / SteamOS). */
@Composable
fun PanelHeader(
    title: String,
    subtitle: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(palette.surfaceElevated)
                .consoleClickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "Fechar painel",
                tint = palette.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                color = palette.onSurface,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                style = ConsoleType.sectionTitle
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = palette.muted,
                    style = ConsoleType.micro,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Container de vidro escuro usado por todos os overlays. */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalConsolePalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(palette.surface.copy(alpha = 0.93f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
    ) {
        content()
    }
}

/** Linha de ação com rótulo, valor e estado de foco visível. */
@Composable
fun ActionRow(
    label: String,
    value: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null
) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = label,
            color = palette.onSurface,
            style = ConsoleType.body,
            modifier = Modifier.weight(1f)
        )
        if (value != null) {
            Text(
                text = value,
                color = palette.muted,
                style = ConsoleType.micro
            )
        }
    }
}

/** Barra de progresso interativa usada em volume e brilho. */
@Composable
fun SliderRow(
    label: String,
    valueLabel: String,
    fraction: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalConsolePalette.current
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = palette.onSurface,
                style = ConsoleType.body,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueLabel,
                color = palette.primarySoft,
                style = ConsoleType.micro
            )
        }
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.Slider(
            value = fraction.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = palette.primarySoft,
                activeTrackColor = palette.primary,
                inactiveTrackColor = palette.surfaceElevated
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Divisor sutil entre seções. */
@Composable
fun PanelDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.07f))
    )
}

@Composable
fun PanelSectionLabel(text: String, modifier: Modifier = Modifier) {
    val palette = LocalConsolePalette.current
    Text(
        text = text.uppercase(),
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        color = palette.muted,
        style = ConsoleType.micro.copy(letterSpacing = 1.6.sp)
    )
}

/** Estado vazio real, exibido quando o filtro não retorna aplicativos. */
@Composable
fun EmptyShelf(
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalConsolePalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
            .padding(horizontal = 26.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            color = palette.onSurface,
            style = ConsoleType.sectionTitle
        )
        Text(
            text = message,
            color = palette.muted,
            style = ConsoleType.body
        )
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(palette.primary)
                .consoleClickable(onClick = onAction)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(
                text = actionLabel,
                color = Color.White,
                style = ConsoleType.button
            )
        }
    }
}
