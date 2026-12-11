package com.consolelauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.consolelauncher.data.AppInfo
import com.consolelauncher.ui.ColorExtractor
import com.consolelauncher.ui.theme.LocalConsolePalette

/** Ícone real do aplicativo, com moldura luminosa quando focado. */
@Composable
fun AppIcon(
    app: AppInfo,
    size: Int,
    modifier: Modifier = Modifier,
    focused: Boolean = false,
    corner: Int = 20
) {
    val palette = LocalConsolePalette.current
    val image = remember(app.icon) { app.icon.asImageBitmap() }
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(corner.dp))
            .background(palette.surfaceElevated)
            .then(
                if (focused) {
                    Modifier.border(2.dp, palette.primarySoft, RoundedCornerShape(corner.dp))
                } else {
                    Modifier
                }
            )
    ) {
        Image(
            bitmap = image,
            contentDescription = app.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Fundo em tela cheia: usa o banner real do aplicativo quando o pacote oferece um;
 * caso contrário, amplia o próprio ícone real do app. A cor de acento é extraída
 * do ícone em tempo real via AndroidX Palette.
 */
@Composable
fun AppBackdrop(app: AppInfo, modifier: Modifier = Modifier) {
    val palette = LocalConsolePalette.current
    val banner = app.banner
    val artwork = remember(banner, app.icon) { (banner ?: app.icon).asImageBitmap() }
    var accent by remember(app.packageName) { mutableStateOf<Color?>(null) }

    LaunchedEffect(app.packageName) {
        accent = ColorExtractor.accentFrom(app.icon)
    }

    val tint = accent
    val glow = tint ?: palette.primary

    Box(modifier = modifier.fillMaxSize().background(palette.background)) {
        Image(
            bitmap = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )

        // Halo com a cor dominante real do ícone (Palette do AndroidX).
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            glow.copy(alpha = if (tint != null) 0.42f else 0.18f),
                            Color.Transparent
                        ),
                        center = Offset.Unspecified,
                        radius = 1600f
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.42f),
                            palette.background.copy(alpha = 0.76f),
                            palette.background.copy(alpha = 0.98f)
                        )
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            palette.background.copy(alpha = 0.94f),
                            Color.Transparent,
                            palette.background.copy(alpha = 0.62f)
                        )
                    )
                )
        )
    }
}

/** Card da estante: ícone + nome real do app, com elevação e halo pulsante no foco. */
@Composable
fun ShelfCard(
    app: AppInfo,
    focused: Boolean,
    modifier: Modifier = Modifier,
    cardSize: Int = 132
) {
    val palette = LocalConsolePalette.current
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.0f else 0.9f,
        animationSpec = tween(durationMillis = 140),
        label = "shelfCardScale"
    )

    val halo = rememberInfiniteTransition(label = "shelfHalo")
    val haloAlpha by halo.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shelfHaloAlpha"
    )
    val haloRotation by halo.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing)
        ),
        label = "shelfHaloRotation"
    )

    Box(modifier = modifier.scale(scale), contentAlignment = Alignment.Center) {
        if (focused) {
            Box(
                Modifier
                    .size((cardSize + 20).dp)
                    .graphicsLayer { rotationZ = haloRotation }
                    .clip(RoundedCornerShape(30.dp))
                    .border(
                        width = 2.dp,
                        brush = Brush.sweepGradient(
                            listOf(
                                palette.glow.copy(alpha = haloAlpha),
                                Color.Transparent,
                                palette.primarySoft.copy(alpha = haloAlpha),
                                Color.Transparent,
                                palette.glow.copy(alpha = haloAlpha)
                            )
                        ),
                        shape = RoundedCornerShape(30.dp)
                    )
            )
        }
        AppIcon(
            app = app,
            size = cardSize,
            focused = focused,
            corner = 24
        )
    }
}
