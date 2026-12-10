package com.consolelauncher.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.consolelauncher.data.AppInfo
import com.consolelauncher.data.AppRepository
import com.consolelauncher.data.AppSettings
import com.consolelauncher.data.LauncherTheme
import com.consolelauncher.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class HomeFilter(val label: String) {
    GAMES("Jogos"),
    FAVORITES("Favoritos"),
    ALL("Todos")
}

enum class GuideSection(val label: String) {
    RECENTS("Recentes"),
    LIBRARY("Biblioteca"),
    SHELF("Gerenciar Estante"),
    PERSONALIZATION("Personalização")
}

data class LauncherUiState(
    val loading: Boolean = true,
    val apps: List<AppInfo> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val filter: HomeFilter = HomeFilter.GAMES,
    val focusedPackage: String? = null,
    val guideVisible: Boolean = false,
    val systemVisible: Boolean = false,
    val contextPackage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application)
    private val settingsRepository = SettingsRepository(application)

    private val _state = MutableStateFlow(LauncherUiState())
    val state: StateFlow<LauncherUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                val previous = _state.value
                val updated = previous.copy(settings = settings)
                _state.value = if (previous.focusedPackage == null) {
                    updated.copy(focusedPackage = shelfOf(updated).firstOrNull()?.packageName)
                } else {
                    updated
                }
            }
        }
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val installed = appRepository.loadInstalledApps()
            val current = _state.value
            val next = current.copy(apps = installed, loading = false)
            val visible = shelfOf(next, current.filter)
            val stillFocused = visible.any { it.packageName == current.focusedPackage }
            _state.value = if (stillFocused) {
                next
            } else {
                next.copy(focusedPackage = visible.firstOrNull()?.packageName ?: installed.firstOrNull()?.packageName)
            }
        }
    }

    // ------------------------------------------------------------------ estado

    fun setFilter(filter: HomeFilter) {
        val current = _state.value
        val visible = shelfOf(current, filter)
        _state.value = current.copy(
            filter = filter,
            focusedPackage = visible.firstOrNull()?.packageName
        )
    }

    fun focus(packageName: String) {
        if (_state.value.focusedPackage == packageName) return
        _state.value = _state.value.copy(focusedPackage = packageName)
    }

    fun setGuideVisible(visible: Boolean) {
        _state.value = _state.value.copy(guideVisible = visible)
    }

    fun setSystemVisible(visible: Boolean) {
        _state.value = _state.value.copy(systemVisible = visible)
    }

    fun openContext(packageName: String) {
        _state.value = _state.value.copy(contextPackage = packageName)
    }

    fun closeContext() {
        _state.value = _state.value.copy(contextPackage = null)
    }

    fun closeOverlays() {
        _state.value = _state.value.copy(guideVisible = false, systemVisible = false, contextPackage = null)
    }

    // -------------------------------------------------------------- biblioteca

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch { settingsRepository.toggleFavorite(packageName) }
    }

    fun setOnShelf(packageName: String, onShelf: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOnShelf(packageName, onShelf)
            val updated = _state.value
            val visible = shelfOf(updated, updated.filter)
            if (visible.none { it.packageName == updated.focusedPackage }) {
                _state.value = updated.copy(focusedPackage = visible.firstOrNull()?.packageName)
            }
        }
    }

    fun hideFromHome(packageName: String) {
        viewModelScope.launch {
            settingsRepository.hideFromHome(packageName)
            val updated = _state.value
            val visible = shelfOf(updated, updated.filter)
            if (visible.none { it.packageName == updated.focusedPackage }) {
                _state.value = updated.copy(focusedPackage = visible.firstOrNull()?.packageName)
            }
        }
    }

    fun showOnHome(packageName: String) {
        viewModelScope.launch { settingsRepository.showOnHome(packageName) }
    }

    fun setTheme(theme: LauncherTheme) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    // --------------------------------------------------------------- execução

    fun launchIntentFor(packageName: String): Intent? =
        appRepository.launchIntentFor(packageName)

    fun appSettingsIntentFor(packageName: String): Intent =
        appRepository.openAppSettingsIntent(packageName)

    fun onLaunched(packageName: String) {
        val timestamp = System.currentTimeMillis()
        viewModelScope.launch { settingsRepository.recordLaunch(packageName, timestamp) }
    }

    // -------------------------------------------------------------- consultas

    fun appByPackage(packageName: String?): AppInfo? =
        packageName?.let { pkg -> _state.value.apps.firstOrNull { it.packageName == pkg } }

    fun lastAccessFor(packageName: String): Long? =
        _state.value.settings.recents.firstOrNull { it.packageName == packageName }?.timestamp

    companion object {
        /** Aplica o filtro ativo e remove os itens ocultos pelo usuário. */
        fun shelfOf(state: LauncherUiState, filter: HomeFilter = state.filter): List<AppInfo> {
            val settings = state.settings
            val visible = state.apps.filterNot { it.packageName in settings.hidden }
            val shelf = visible.filter { it.isGame || it.packageName in settings.shelfAdded }
            return when (filter) {
                HomeFilter.GAMES -> shelf
                HomeFilter.FAVORITES -> shelf.filter { it.packageName in settings.favorites }
                HomeFilter.ALL -> visible
            }
        }
    }
}
