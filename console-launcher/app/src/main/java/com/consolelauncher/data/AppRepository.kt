package com.consolelauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Fonte de verdade dos aplicativos: consulta exclusivamente o PackageManager do
 * dispositivo. Nenhum item é criado artificialmente.
 */
class AppRepository(private val context: Context) {

    private val packageManager: PackageManager get() = context.packageManager

    /**
     * Lista todos os apps que possuem atividade LAUNCHER real, exceto o próprio
     * launcher. Ícones e banners vêm dos recursos do pacote instalado.
     */
    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val ownPackage = context.packageName

        resolved.asSequence()
            .filter { it.activityInfo.packageName != ownPackage }
            .distinctBy { it.activityInfo.packageName }
            .mapNotNull { info ->
                val pkg = info.activityInfo.packageName
                val appInfo = runCatching {
                    packageManager.getApplicationInfo(pkg, PackageManager.GET_META_DATA)
                }.getOrNull() ?: return@mapNotNull null

                val icon: Bitmap = runCatching {
                    drawableToBitmap(packageManager.getApplicationIcon(appInfo))
                }.getOrNull() ?: return@mapNotNull null

                val banner = runCatching {
                    packageManager.getApplicationBanner(appInfo)
                }.getOrNull()?.let { runCatching { drawableToBitmap(it) }.getOrNull() }

                val category = appInfo.category
                AppInfo(
                    packageName = pkg,
                    label = packageManager.getApplicationLabel(appInfo).toString(),
                    isGame = category == ApplicationInfo.CATEGORY_GAME,
                    categoryLabel = categoryLabelFor(category),
                    icon = icon,
                    banner = banner,
                    lastUpdateTime = appInfo.sourceDir?.let { path ->
                        runCatching {
                            packageManager.getPackageInfo(pkg, 0).lastUpdateTime
                        }.getOrNull()
                    } ?: 0L
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun launchIntentFor(packageName: String): Intent? =
        packageManager.getLaunchIntentForPackage(packageName)

    fun openAppSettingsIntent(packageName: String): Intent =
        Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(android.net.Uri.parse("package:$packageName"))

    private fun categoryLabelFor(category: Int): String = when (category) {
        ApplicationInfo.CATEGORY_GAME -> "Jogo"
        ApplicationInfo.CATEGORY_AUDIO -> "Áudio"
        ApplicationInfo.CATEGORY_VIDEO -> "Vídeo"
        ApplicationInfo.CATEGORY_IMAGE -> "Imagem"
        ApplicationInfo.CATEGORY_SOCIAL -> "Social"
        ApplicationInfo.CATEGORY_NEWS -> "Notícias"
        ApplicationInfo.CATEGORY_MAPS -> "Mapas"
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Produtividade"
        ApplicationInfo.CATEGORY_ACCESSIBILITY -> "Acessibilidade"
        else -> "Aplicativo"
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is android.graphics.drawable.BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: DEFAULT_ICON_SIZE
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: DEFAULT_ICON_SIZE
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private companion object {
        const val DEFAULT_ICON_SIZE = 256
    }
}
