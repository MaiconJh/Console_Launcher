# Arquitetura — Console Launcher

Camadas, fluxo de dados e contratos. Documento de apoio ao [`UI-VISUAL-STANDARD.md`](UI-VISUAL-STANDARD.md).

---

## 1. Visão geral

MVVM em 4 camadas com dependência **unidirecional** (UI → ViewModel → Domínio → Android API).

```
MainActivity
    │  ↕ lifecycle, imersivo, dispatchKeyEvent
    ▼
HomeScreen ──► LauncherViewModel ──► SettingsRepository ──► DataStore
    │                 │
    │                 └─────────────► AppRepository ──► PackageManager
    │
    ├── GuideOverlay / SystemOverlay / ContextOverlay
    ├── SoundEngine ─────────────► AudioTrack (PCM sintetizado)
    └── SystemController ────────► AudioManager / BatteryManager /
                                   ConnectivityManager / BluetoothManager /
                                   WindowManager / Settings.System
```

**Nenhuma seta aponta de volta.** A camada de dados não conhece Compose. A UI não conhece `DataStore`.

---

## 2. Camadas e arquivos

| Camada | Arquivos | Responsabilidade |
| --- | --- | --- |
| **Entrada** | `MainActivity.kt`, `ConsoleLauncherApp.kt` | Lifecycle, modo imersivo, roteamento global de teclas, injeção de dependência |
| **Apresentação** | `ui/HomeScreen.kt`, `ui/GuideOverlay.kt`, `ui/SystemOverlay.kt`, `ui/ContextOverlay.kt` | Composição; nenhuma regra de negócio |
| **Estado** | `ui/LauncherViewModel.kt` | Estado único (`StateFlow`), transformação, orquestração |
| **Design system** | `ui/theme/Theme.kt`, `ui/components/*.kt`, `ui/ConsoleModifiers.kt` | Tokens, componentes, foco |
| **Domínio** | `data/AppRepository.kt`, `data/SettingsRepository.kt`, `data/RecentsCodec.kt` | Acesso a `PackageManager` e persistência |
| **Sistema** | `system/SystemController.kt`, `system/SystemStatus.kt` | Estado real do aparelho |
| **Áudio** | `audio/SoundEngine.kt` | Cliques sintetizados |
| **Utilidades** | `util/Formatters.kt`, `ui/ColorExtractor.kt` | Formatação e extração de cor |

---

## 3. Estado

### `LauncherUiState` (efêmero, uma instância por processo)

```kotlin
data class LauncherUiState(
    val loading: Boolean = true,
    val apps: List<AppInfo> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val filter: HomeFilter = HomeFilter.GAMES,      // GAMES | FAVORITES | ALL
    val focusedPackage: String? = null,
    val guideVisible: Boolean = false,
    val systemVisible: Boolean = false,
    val contextPackage: String? = null
)
```

Exposto como `StateFlow<LauncherUiState>`, consumido com `collectAsStateWithLifecycle()`.

### `AppSettings` (persistente, `DataStore`)

```kotlin
data class AppSettings(
    val favorites: Set<String> = emptySet(),
    val shelfAdded: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
    val recents: List<RecentEntry> = emptyList(),
    val theme: LauncherTheme = LauncherTheme.PS5_BLUE,
    val soundEnabled: Boolean = true
)
```

**Regra:** estado persistente vive em `AppSettings`; efêmero em `LauncherUiState`. Nunca os dois.

---

## 4. Regra de derivação da estante

Fonte única da verdade para "o que aparece na Home":

```kotlin
fun shelfOf(state: LauncherUiState, filter: HomeFilter = state.filter): List<AppInfo> {
    val visible = state.apps.filterNot { it.packageName in state.settings.hidden }
    val shelf = visible.filter { it.isGame || it.packageName in state.settings.shelfAdded }
    return when (filter) {
        HomeFilter.GAMES -> shelf
        HomeFilter.FAVORITES -> shelf.filter { it.packageName in state.settings.favorites }
        HomeFilter.ALL -> visible
    }
}
```

Ordem das operações importa:
1. Remove ocultos
2. Inclui jogos (`CATEGORY_GAME` real) **ou** adicionados manualmente
3. Aplica filtro de aba

**Não reimplemente essa lógica na UI.** Chame `LauncherViewModel.shelfOf(state)`.

---

## 5. Contratos públicos

### `AppRepository`

| Método | Contrato |
| --- | --- |
| `loadInstalledApps(): List<AppInfo>` | `suspend`, `Dispatchers.IO`. `ACTION_MAIN` + `CATEGORY_LAUNCHER`, exclui o próprio launcher, deduplica por pacote, ordena por label |
| `launchIntentFor(pkg): Intent?` | `getLaunchIntentForPackage` |
| `openAppSettingsIntent(pkg): Intent` | `ACTION_APPLICATION_DETAILS_SETTINGS` |

### `SettingsRepository`

Todos `suspend`. Fonte reativa: `val settings: Flow<AppSettings>` com `.catch { emit(emptyPreferences()) }`.

`toggleFavorite`, `setOnShelf(pkg, onShelf)`, `hideFromHome`, `showOnHome`, `recordLaunch`, `setTheme`, `setSoundEnabled`.

### `LauncherViewModel`

`refreshApps`, `setFilter`, `focus`, `setGuideVisible`, `setSystemVisible`, `openContext`, `closeContext`, `closeOverlays`, `toggleFavorite`, `setOnShelf`, `hideFromHome`, `showOnHome`, `setTheme`, `setSoundEnabled`, `launchIntentFor`, `appSettingsIntentFor`, `onLaunched`, `appByPackage`, `lastAccessFor`.

### `SystemController`

`start`, `stop`, `refresh`, `setMediaVolume`, `currentBrightnessNormalized`, `setBrightness`, `hasSystemBrightnessPermission`, `applySystemBrightness`, `writeSettingsPermissionIntent`, `openWifiSettings`, `openBluetoothSettings`, `openSystemSettings`, `openDisplaySettings`, `openSoundSettings`.
Estado: `val status: StateFlow<SystemStatus>`.

### `SoundEngine`

`prepare()`, `play(Cue)`, `release()`, `enabled: Boolean`.
Cues: `NAVIGATE`, `CONFIRM`, `BACK`, `OVERLAY_OPEN`, `OVERLAY_CLOSE`.

---

## 6. Modelo de dados

```kotlin
data class AppInfo(
    val packageName: String,
    val label: String,
    val isGame: Boolean,          // ApplicationInfo.CATEGORY_GAME
    val categoryLabel: String,    // tradução do category real
    val icon: Bitmap,
    val banner: Bitmap?,          // getApplicationBanner, quando existe
    val lastUpdateTime: Long
)
```

`AppInfo` é **imutável e derivado de API real**. Se `getApplicationIcon` falhar, o app é omitido da lista — nunca substituído por ícone genérico.

---

## 7. Fluxo: abrir um aplicativo

```
1. Usuário pressiona A no card focado
2. HomeScreen.playFocused()
   ├─ sound.play(CONFIRM)
   └─ systemActions.launchPackage(pkg)
3. MainActivity.launchPackage(pkg)
   ├─ viewModel.launchIntentFor(pkg)   → PackageManager
   ├─ viewModel.onLaunched(pkg)        → DataStore (recents + timestamp)
   └─ startActivity(intent)
```

Quando o app abre, o launcher vai a `onPause` → música ambiente faz fade-out (quando implementada).

---

## 8. Rotas de teclado (`MainActivity.dispatchKeyEvent`)

Tratadas **globalmente**, antes do Compose, para funcionarem sem foco em componente:

| Tecla | Ação |
| --- | --- |
| `BUTTON_L1`, `BUTTON_L2` | Fecha Sistema se aberto → toggle Guia |
| `BUTTON_R1`, `BUTTON_R2` | Fecha Guia se aberto → toggle Sistema |
| `BUTTON_B`, `BUTTON_SELECT`, `BACK` | Fecha contexto → fecha overlays → sai do launcher |

Handled = `true` interrompe a propagação. `BACK` sem overlay aberto cai em `super`.

Teclas de **item** (`A`, `X`, `B` de confirmação, D-Pad) são tratadas por `ConsoleModifiers` no componente focado.

---

## 9. Áudio

### Estado atual (v1.0.0)

`SoundEngine` sintetiza 5 tons PCM 16-bit mono 44.1kHz em memória, replicados em `AudioTrack` em `MODE_STATIC`.

| Cue | Varredura | Duração | Volume |
| --- | --- | --- | --- |
| `NAVIGATE` | 880 → 1120 Hz | 38ms | 0.30 |
| `CONFIRM` | 520 → 880 Hz | 90ms | 0.45 |
| `BACK` | 620 → 340 Hz | 80ms | 0.36 |
| `OVERLAY_OPEN` | 300 → 620 Hz | 110ms | 0.34 |
| `OVERLAY_CLOSE` | 560 → 300 Hz | 110ms | 0.30 |

Envelope `sin(π · progress)` (ataque/decay suave). Respeita `RINGER_MODE_SILENT` e o toggle `soundEnabled`.

### Evolução planejada (não implementada)

`ConsoleSoundEngine` (`SoundPool` + DSP orgânico, 3 perfis: PS5 / Xbox / Switch) e `AmbientMusicController` (música ambiente com fade-in 1000ms, fade-out 600–800ms, `requestAudioFocus` e ducking).

**Status honesto:** especificado, **não implementado**. Toda doc que descreva esse sistema deve marcá-lo como pendente até o código existir.

---

## 10. Persistência (`DataStore`)

`preferencesDataStore(name = "console_launcher_settings")`.

| Chave | Tipo | Conteúdo |
| --- | --- | --- |
| `favorites` | `stringSetPreferencesKey` | pacotes favoritos |
| `shelf_added` | `stringSetPreferencesKey` | pacotes adicionados manualmente à estante |
| `hidden` | `stringSetPreferencesKey` | pacotes ocultos |
| `recents` | `stringPreferencesKey` | `pkg\|epoch;pkg\|epoch;...` via `RecentsCodec` |
| `theme` | `stringPreferencesKey` | `ps5_blue` / `xbox_green` / `steam_dark` / `oled_black` |
| `sound_enabled` | `booleanPreferencesKey` | toggle de áudio da UI |

`RecentsCodec` é puro (sem Android), o que o torna testável em JVM — 5 testes cobrem round-trip, entradas corrompidas, dedupe e limite de 20.

---

## 11. Modo imersivo e orientação

```xml
android:screenOrientation="sensorLandscape"
android:launchMode="singleTask"
android:excludeFromRecents="true"
android:configChanges="keyboard|keyboardHidden|navigation|orientation|screenSize|screenLayout|smallestScreenSize|uiMode|density|fontScale"
```

`configChanges` abrangente evita recriação de Activity ao girar ou ao abrir teclado. `FLAG_KEEP_SCREEN_ON` mantém a tela ligada. `layoutInDisplayCutoutMode = SHORT_EDGES` (API 28+) usa a área do notch.

Imersivo via `WindowInsetsControllerCompat.hide(systemBars())` + `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, reaplicado em `onResume`.

---

## 12. Permissões

| Permissão | Motivo | Consequência se ausente |
| --- | --- | --- |
| `QUERY_ALL_PACKAGES` | listar todos os apps | só vê apps visíveis por padrão |
| `ACCESS_NETWORK_STATE` | estado do Wi-Fi | indicador sempre desconectado |
| `ACCESS_WIFI_STATE` | ler `WifiManager` | idem |
| `BLUETOOTH_CONNECT` (runtime, API 31+) | ler `BluetoothAdapter.isEnabled` | indicador indisponível |
| `WRITE_SETTINGS` (opcional) | persistir brilho global | brilho só na janela do launcher |

`WRITE_SETTINGS` é solicitada **apenas** quando o usuário toca em "Autorizar brilho do sistema" — nunca no startup.

---

## 13. Decisões e justificativas

| Decisão | Motivo |
| --- | --- |
| `Bitmap` em `AppInfo` em vez de `Drawable` | desenho mais rápido em Compose e permite `Palette` |
| `shelfOf` como função pura companion | testável e impossível divergir entre callers |
| `RecentsCodec` separado do repositório | testável em JVM sem Android |
| `dispatchKeyEvent` no Activity | teclas globais precisam funcionar sem foco em componente |
| `AudioTrack` `MODE_STATIC` em vez de `SoundPool` (v1) | zero arquivo externo; `MODE_STATIC` pré-carrega o buffer |
| `Crossfade` no backdrop em vez de animar alpha manualmente | Compose gerencia; menos código e menos jank |
| Sem Hilt/Koin | 3 dependências injetadas manualmente; DI framework seria overhead |
| `LocalConsolePalette` em vez de `MaterialTheme.colorScheme` puro | 8 tokens semânticos são mais expressivos que 30 slots Material |

---

**Versão:** 1.0.0 · **Base:** commit `1e3871f`
