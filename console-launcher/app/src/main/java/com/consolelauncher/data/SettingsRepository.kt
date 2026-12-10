package com.consolelauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "console_launcher_settings"
)

/**
 * Persistência real da estante: favoritos, apps na estante, ocultos, histórico de
 * aberturas, tema e preferência de áudio da interface.
 */
class SettingsRepository(context: Context) {

    private val store = context.applicationContext.settingsDataStore

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorites")
        val SHELF_ADDED = stringSetPreferencesKey("shelf_added")
        val HIDDEN = stringSetPreferencesKey("hidden")
        val RECENTS = stringPreferencesKey("recents")
        val THEME = stringPreferencesKey("theme")
        val SOUND = booleanPreferencesKey("sound_enabled")
    }

    val settings: Flow<AppSettings> = store.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            AppSettings(
                favorites = prefs[Keys.FAVORITES] ?: emptySet(),
                shelfAdded = prefs[Keys.SHELF_ADDED] ?: emptySet(),
                hidden = prefs[Keys.HIDDEN] ?: emptySet(),
                recents = RecentsCodec.decode(prefs[Keys.RECENTS].orEmpty()),
                theme = LauncherTheme.fromKey(prefs[Keys.THEME]),
                soundEnabled = prefs[Keys.SOUND] ?: true
            )
        }

    suspend fun toggleFavorite(packageName: String) {
        store.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: emptySet()
            prefs[Keys.FAVORITES] = if (packageName in current) current - packageName else current + packageName
        }
    }

    suspend fun setOnShelf(packageName: String, onShelf: Boolean) {
        store.edit { prefs ->
            val added = prefs[Keys.SHELF_ADDED] ?: emptySet()
            val hidden = prefs[Keys.HIDDEN] ?: emptySet()
            if (onShelf) {
                prefs[Keys.SHELF_ADDED] = added + packageName
                prefs[Keys.HIDDEN] = hidden - packageName
            } else {
                prefs[Keys.SHELF_ADDED] = added - packageName
                prefs[Keys.HIDDEN] = hidden + packageName
            }
        }
    }

    suspend fun hideFromHome(packageName: String) {
        store.edit { prefs ->
            val hidden = prefs[Keys.HIDDEN] ?: emptySet()
            prefs[Keys.HIDDEN] = hidden + packageName
            prefs[Keys.SHELF_ADDED] = (prefs[Keys.SHELF_ADDED] ?: emptySet()) - packageName
        }
    }

    suspend fun showOnHome(packageName: String) {
        store.edit { prefs ->
            prefs[Keys.HIDDEN] = (prefs[Keys.HIDDEN] ?: emptySet()) - packageName
        }
    }

    suspend fun recordLaunch(packageName: String, timestamp: Long) {
        store.edit { prefs ->
            val current = RecentsCodec.decode(prefs[Keys.RECENTS].orEmpty())
            prefs[Keys.RECENTS] = RecentsCodec.encode(
                RecentsCodec.push(current, packageName, timestamp)
            )
        }
    }

    suspend fun setTheme(theme: LauncherTheme) {
        store.edit { prefs -> prefs[Keys.THEME] = theme.storageKey }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        store.edit { prefs -> prefs[Keys.SOUND] = enabled }
    }
}
