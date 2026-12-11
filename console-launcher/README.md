# Console Launcher — Android nativo (Kotlin + Compose)

Launcher de videogame para Android em modo paisagem (`sensorLandscape`), tela cheia imersiva,
com estante que lista **os aplicativos realmente instalados no aparelho**.

## Regra de ouro: zero mocks

Nenhum dado é fictício. Tudo na interface vem de APIs nativas:

| Elemento | Origem real |
| --- | --- |
| Apps, ícones, banners, categoria | `PackageManager` (`QUERY_ALL_PACKAGES`, `ACTION_MAIN` + `CATEGORY_LAUNCHER`, `ApplicationInfo.CATEGORY_GAME`) |
| Abrir jogo | `packageManager.getLaunchIntentForPackage()` |
| Bateria e carregamento | `BatteryManager` + `BroadcastReceiver` (`ACTION_BATTERY_CHANGED`, `ACTION_POWER_*`) |
| Volume de mídia | `AudioManager.getStreamVolume` / `setStreamVolume(STREAM_MUSIC)` |
| Brilho | `WindowManager.LayoutParams.screenBrightness` + `Settings.System.SCREEN_BRIGHTNESS` (com `WRITE_SETTINGS`) |
| Wi-Fi | `ConnectivityManager` + `NetworkCapabilities.TRANSPORT_WIFI` |
| Bluetooth | `BluetoothManager.adapter.isEnabled` |
| Relógio | relógio do sistema |
| Cor de destaque do fundo | `androidx.palette` extraindo a cor dominante do ícone real |
| Favoritos, estante, ocultos, histórico, tema, som | `DataStore` (Preferences) |
| Cliques da UI | `AudioTrack` PCM sintetizado em memória (sem arquivos externos) |

Se não existir nenhum app com `CATEGORY_GAME`, a Home mostra um estado vazio real com botão
funcional que abre a Biblioteca para adicionar qualquer app instalado à estante.

## Funcionalidades

### Home
- Fundo dinâmico com `Crossfade` por app focado (banner real do pacote ou ícone ampliado + halo na cor extraída por `Palette`).
- Carrossel horizontal com escala animada (`animateFloatAsState`), halo em `sweepGradient` animado e foco inicial automático (funciona com controle sem toque).
- Destaque: nome real, pacote, categoria, último acesso registrado pelo launcher, botão **Jogar** e **Opções**.
- Barra superior: perfil (abre Guia), abas `Jogos` / `Favoritos` / `Todos`, e à direita Wi-Fi, Bluetooth, anel de bateria real e relógio (toque abre o Acesso Rápido).
- Legenda inferior clicável: `[A] Jogar` • `[X] Opções` • `[Y] Biblioteca` • `[L1] Guia` • `[R1] Sistema`.

### Painel Guia (esquerda, L1/LB)
- **Recentes**: últimos apps abertos (histórico real persistido).
- **Biblioteca Completa**: grade pesquisável com todos os apps executáveis.
- **Gerenciar Estante**: escolhe o que aparece na Home.
- **Personalização**: temas `PS5 Blue`, `Xbox Green`, `Steam Deck Dark`, `OLED Pure Black` + toggle de áudio da UI.

### Painel Sistema (direita, R1/RB)
- Slider real de volume de mídia, slider de brilho (janela + sistema se autorizado), bateria/carregamento real.
- Atalhos por `Intent`: Wi-Fi, Bluetooth, Configurações do Android, Tela e Som.

### Controles
- `KEYCODE_BUTTON_A` (confirmar), `X` (opções), `B` (voltar), `L1/L2` (Guia), `R1/R2` (Sistema), D-Pad/analógico/botão central (foco nativo do Compose).
- Todos os elementos interativos têm foco visível e suporte total a toque.

## Estrutura

```
console-launcher/
├── app/src/main/java/com/consolelauncher/
│   ├── MainActivity.kt              # launcher, imersivo, dispatchKeyEvent
│   ├── ConsoleLauncherApp.kt
│   ├── data/AppRepository.kt        # PackageManager real
│   ├── data/SettingsRepository.kt   # DataStore
│   ├── data/RecentsCodec.kt         # serialização testável do histórico
│   ├── audio/SoundEngine.kt         # AudioTrack PCM sintetizado
│   ├── system/SystemController.kt   # volume, brilho, bateria, Wi-Fi, BT
│   ├── ui/LauncherViewModel.kt      # MVVM
│   ├── ui/HomeScreen.kt             # Home + carrossel + herói
│   ├── ui/GuideOverlay.kt           # painel esquerdo
│   ├── ui/SystemOverlay.kt          # painel direito
│   ├── ui/ContextOverlay.kt         # opções do app
│   └── ui/theme/, ui/components/    # design system
└── app/src/test/                    # testes JVM (RecentsCodec)
```

## Compilar

Requisitos: JDK 17, Android SDK 35.

```bash
cd console-launcher
./build.sh          # ou: gradle :app:assembleRelease
```

APK assinado gerado em `app/build/outputs/apk/release/app-release.apk`.

## Instalar como launcher padrão

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

Depois: **Configurações → Apps → App padrão → Assistente de dispositivo/Tela inicial → Console Launcher**.
Em alguns aparelhos o seletor aparece ao pressionar Home.

## Permissões

- `QUERY_ALL_PACKAGES` — listar apps reais.
- `ACCESS_NETWORK_STATE` / `ACCESS_WIFI_STATE` — estado do Wi-Fi.
- `BLUETOOTH_CONNECT` — estado do Bluetooth.
- `WRITE_SETTINGS` (opcional) — persistir brilho global; o app solicita apenas quando o usuário toca em "Autorizar brilho do sistema".

## Status

- Build: `assembleRelease` OK, APK assinado.
- Testes: 5 testes JVM passando (`RecentsCodecTest`).
- Sem `TODO`, `FIXME`, mocks ou placeholders.

## Documentação e skills

| Documento | Conteúdo |
| --- | --- |
| [`docs/UI-VISUAL-STANDARD.md`](docs/UI-VISUAL-STANDARD.md) | **Padrão visual autoritativo**: paleta dos 4 temas, tipografia, escala de espaçamento, raios, movimento, componentes canônicos, anti-padrões e fluxo de trabalho |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Camadas MVVM, contratos públicos, modelo de dados, fluxo de abertura de app, persistência, permissões e decisões de projeto |
| [`skills/README.md`](skills/README.md) | Índice das skills operacionais |

### Skills

Seguem o formato **Agent Skills** (Anthropic): `SKILL.md` com frontmatter YAML (`name`, `description`), *progressive disclosure* via `references/`, verificações executáveis em `scripts/` e scaffolds copiáveis em `assets/`.

| Skill | Use quando |
| --- | --- |
| [`skills/applying-visual-standard`](skills/applying-visual-standard/SKILL.md) | Estilizar, reestilizar ou revisar qualquer UI Compose — paleta, tipografia, espaçamento, raios, movimento, vidro, foco |
| [`skills/creating-screens`](skills/creating-screens/SKILL.md) | Criar tela, overlay ou painel novo — classificação de superfície, esqueleto canônico, três estados, foco |
| [`skills/creating-components`](skills/creating-components/SKILL.md) | Criar/alterar componente — regra dos 80%, assinatura canônica, tokens, performance 60/120 FPS |
| [`skills/design-review`](skills/design-review/SKILL.md) | Revisar UI — 7 blocos, script de auditoria executável + checagem manual de gamepad |
| [`skills/project-maintenance`](skills/project-maintenance/SKILL.md) | Build, testes, commits, release, sincronização de docs, estado de validação honesto |

Auditoria automatizada (obrigatória antes de release):

```bash
python3 skills/design-review/scripts/audit_ui.py
```

### Os três invariantes

1. **Zero mocks** — todo dado visível vem de API nativa ou `DataStore`.
2. **Zero valor literal de design** — cor, texto, espaço, raio e duração vêm de token.
3. **Foco sempre visível** — gamepad e toque, com estado de foco inequívoco.

**Regra de manutenção:** documentação e código mudam no mesmo commit. Documento desatualizado é pior que documento ausente.

