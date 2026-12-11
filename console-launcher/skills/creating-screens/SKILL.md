# SKILL — Criar telas, painéis e overlays

Procedimento para adicionar uma superfície nova ao launcher sem romper a coerência visual.

**Leia antes:** [`../../docs/UI-VISUAL-STANDARD.md`](../../docs/UI-VISUAL-STANDARD.md) — seções 2 (paleta), 4 (layout), 7 (movimento) e 9 (foco).

---

## Passo 0 — Classifique a superfície

O launcher tem exatamente **quatro tipos de superfície**. Identifique o seu antes de escrever código; cada tipo tem um contrato diferente.

| Tipo | Exemplo | Chave no estado | Animação | Scrim |
| --- | --- | --- | --- | --- |
| **Tela raiz** | `HomeScreen` | — | — | — |
| **Overlay lateral** | `GuideOverlay`, `SystemOverlay` | `guideVisible`, `systemVisible` | slide + fade | `0.62f` |
| **Overlay modal** | `ContextOverlay` | `contextPackage` | scale `0.94→1.0` + fade | `0.66f` |
| **Seção interna** | Recents, Library, Shelf | estado local `remember` | — | — |

**Não crie um quinto tipo.** Se a sua tela não encaixa em nenhum dos quatro, provavelmente ela é uma **seção interna** de um overlay existente — prefira isso.

---

## Passo 1 — Estado vem do ViewModel, nunca de `remember` para dado persistente

Toda superfície que mostra dado real lê de `LauncherUiState`.

```kotlin
// ✅ correto
@Composable
fun MinhaTela(state: LauncherUiState, viewModel: LauncherViewModel) {
    val shelf = LauncherViewModel.shelfOf(state)
}

// ❌ errado — fonte duplicada de verdade
@Composable
fun MinhaTela() {
    var apps by remember { mutableStateOf(emptyList<AppInfo>()) }
}
```

`remember` é permitido **apenas** para estado puramente de UI: aba selecionada, texto de busca, clock local.

### Se precisar de um campo novo no estado

Adicione em `LauncherUiState` (efêmero) ou em `AppSettings` (persistente), nunca em ambos.

- **Persistente** (sobrevive a reboot) → `AppSettings` + `SettingsRepository` + chave em `DataStore`.
- **Efêmero** (só nesta sessão) → `LauncherUiState` + setter no `LauncherViewModel`.

---

## Passo 2 — Estrutura de overlay lateral (copy-paste seguro)

Este é o esqueleto canônico. Copie e adapte; não improvise a coreografia.

```kotlin
@Composable
fun MeuOverlay(
    visible: Boolean,
    state: LauncherUiState,
    viewModel: LauncherViewModel,
    sound: SoundEngine,
    onClose: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        // 1. Scrim — fecha ao toque, sem ripple
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .consoleScrim(onClick = onClose)
            )
        }

        // 2. Painel — desliza da borda
        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(tween(260)) { -it } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(220)) { -it } + fadeOut(tween(160))
        ) {
            // 3. Conteúdo em vidro
            Row(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.72f)   // largura útil do overlay
                    .padding(start = 26.dp, top = 20.dp, bottom = 20.dp)
            ) {
                // rail de navegação (216.dp) + GlassSurface do conteúdo
            }
        }
    }
}
```

**Regras do esqueleto:**
- Scrim usa `consoleScrim`, **nunca** `consoleClickable` (ripple em tela cheia fica errado).
- Entrada mais lenta que saída. `260/220` para slide, `180/160` para fade.
- O painel **não** centraliza na tela: encosta na borda com margem de `20–26.dp`.
- Fechar sempre toca `SoundEngine.Cue.OVERLAY_CLOSE`.

---

## Passo 3 — Cabeçalho obrigatório

Todo painel começa igual. Não invente um header novo.

```kotlin
PanelHeader(
    title = "Meu Painel",
    subtitle = "Descrição curta do que há aqui",
    onBack = onClose
)
Spacer(Modifier.height(16.dp))
PanelDivider()
Spacer(Modifier.height(14.dp))
```

Depois disso, agrupe conteúdo com `PanelSectionLabel("SEÇÃO")` antes de cada bloco.

---

## Passo 4 — Os três estados (obrigatório)

Toda lista precisa dos três. **Sem exceção.**

```kotlin
when {
    state.loading -> EmptyPanelMessage(
        "Lendo aplicativos instalados",
        "Consultando o PackageManager do dispositivo."
    )
    items.isEmpty() -> EmptyPanelMessage(
        "Nenhum item aqui",
        "Descrição honesta do motivo."   // + ação real se houver
    )
    else -> LazyColumn { /* conteúdo real */ }
}
```

Proibido: shimmer, skeleton, spinner decorativo, "carregando..." eterno. O `PackageManager` responde em milissegundos — se trava, é bug, não estado.

---

## Passo 5 — Foco e gamepad

Cada item interativo recebe um dos três modificadores. **Nunca `Modifier.clickable` cru.**

```kotlin
// Item simples
Row(Modifier.consoleClickable(onClick = ::acao) { /* foco visível */ })

// Item com ação secundária (X / toque longo)
Row(Modifier.consoleClickableWithSecondary(onClick = ::abrir, onSecondary = ::opcoes))

// Fundo de overlay
Box(Modifier.consoleScrim(onClick = onClose))
```

**Foco inicial:** se a superfície é a Home, requisite foco no primeiro item após o primeiro frame:

```kotlin
LaunchedEffect(chaveDoPrimeiroItem) {
    withFrameNanos { }
    runCatching { initialFocus.requestFocus() }
}
```

**Teclas globais** já são tratadas em `MainActivity.dispatchKeyEvent`: `L1/L2` → Guia, `R1/R2` → Sistema, `B/SELECT/BACK` → fecha overlay ativo. Se a sua tela precisa de tecla própria, trate via `onKeyEvent` no item — **não** adicione ao `dispatchKeyEvent` sem necessidade real.

---

## Passo 6 — Som

| Interação | Cue |
| --- | --- |
| Mover foco / trocar aba | `NAVIGATE` |
| Confirmar / tocar botão | `CONFIRM` |
| Voltar / fechar modal | `BACK` |
| Abrir painel lateral | `OVERLAY_OPEN` |
| Fechar painel lateral | `OVERLAY_CLOSE` |

```kotlin
sound.play(SoundEngine.Cue.CONFIRM)
```

Toda ação audível vem daqui. Nunca instancie `AudioTrack`/`MediaPlayer` na tela.

---

## Passo 7 — Checklist antes de abrir o PR

- [ ] Encosta na borda com margem, não centraliza
- [ ] Scrim `0.62f` (lateral) ou `0.66f` (modal) com `consoleScrim`
- [ ] `PanelHeader` + `PanelDivider` no topo
- [ ] Três estados cobertos
- [ ] Todo item tem foco visível + `consoleClickable*`
- [ ] Cues de som corretos
- [ ] Zero hex, `sp` ou `dp` inventado — tokens apenas
- [ ] Testado com teclado/gamepad **e** toque
- [ ] `./build.sh` passou

---

## Erros comuns (e o que fazer no lugar)

| Sintoma | Correção |
| --- | --- |
| Painel "flutua" no meio da tela | `.align(Alignment.CenterStart/CenterEnd)` + margem de borda |
| Item não responde ao botão A | trocou `consoleClickable` por `clickable` |
| Foco invisível | adicione borda `primary`/`primarySoft` ou halo |
| Tela trava ao abrir | leitura de `PackageManager` na main thread — mova para `Dispatchers.IO` |
| Some ao girar a tela | o `configChanges` do manifesto já cobre; se sumiu, o estado está em `remember` e deveria estar no ViewModel |
