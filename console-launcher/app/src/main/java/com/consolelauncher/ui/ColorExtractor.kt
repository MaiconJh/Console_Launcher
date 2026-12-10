package com.consolelauncher.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Extrai a cor dominante real do ícone do aplicativo usando a biblioteca Palette
 * do AndroidX. Nenhuma cor é inventada: se a paleta não encontrar um tom
 * utilizável, o retorno é null e a UI usa a paleta do tema.
 */
object ColorExtractor {

    suspend fun accentFrom(bitmap: Bitmap): Color? = withContext(Dispatchers.Default) {
        val palette = runCatching {
            Palette.from(bitmap)
                .resizeBitmapArea(MAX_AREA)
                .maximumColorCount(MAX_COLORS)
                .generate()
        }.getOrNull() ?: return@withContext null

        val swatch = palette.vibrantSwatch
            ?: palette.lightVibrantSwatch
            ?: palette.darkVibrantSwatch
            ?: palette.mutedSwatch
            ?: palette.dominantSwatch

        swatch?.rgb?.let { Color(it) }
    }

    private const val MAX_AREA = 112 * 112
    private const val MAX_COLORS = 12
}
