package com.consolelauncher.data

import android.graphics.Bitmap

/**
 * Representa um aplicativo real instalado no dispositivo, com dados extraídos
 * exclusivamente do PackageManager do Android.
 */
data class AppInfo(
    val packageName: String,
    val label: String,
    val isGame: Boolean,
    val categoryLabel: String,
    val icon: Bitmap,
    val banner: Bitmap?,
    val lastUpdateTime: Long
)
