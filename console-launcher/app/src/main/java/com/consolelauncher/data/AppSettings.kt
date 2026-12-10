package com.consolelauncher.data

/**
 * Temas de destaque disponíveis. Cada tema altera apenas a paleta de acento da
 * interface; nenhum dado de sistema é simulado.
 */
enum class LauncherTheme(val storageKey: String, val displayName: String) {
    PS5_BLUE("ps5_blue", "PS5 Blue"),
    XBOX_GREEN("xbox_green", "Xbox Green"),
    STEAM_DARK("steam_dark", "Steam Deck Dark"),
    OLED_BLACK("oled_black", "OLED Pure Black");

    companion object {
        fun fromKey(key: String?): LauncherTheme =
            entries.firstOrNull { it.storageKey == key } ?: PS5_BLUE
    }
}

data class RecentEntry(val packageName: String, val timestamp: Long)

data class AppSettings(
    val favorites: Set<String> = emptySet(),
    val shelfAdded: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
    val recents: List<RecentEntry> = emptyList(),
    val theme: LauncherTheme = LauncherTheme.PS5_BLUE,
    val soundEnabled: Boolean = true
)
