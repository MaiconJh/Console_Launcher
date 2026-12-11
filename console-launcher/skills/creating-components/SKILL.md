# SKILL — Criar e alterar componentes

Procedimento para adicionar ou modificar componentes em `app/src/main/java/com/consolelauncher/ui/components/`.

**Leia antes:** [`../../docs/UI-VISUAL-STANDARD.md`](../../docs/UI-VISUAL-STANDARD.md) — seções 5 (raio), 6 (vidro), 8 (componentes canônicos).

---

## Passo 0 — A regra dos 80%

Antes de escrever um componente novo, responda honestamente:

> **80% do que eu preciso já existe em `ui/components/`?**

Se sim → **parametrize o existente**. Um componente com `focused: Boolean = false` cobre infinitamente mais casos que dois componentes quase iguais.

Se não → justifique no commit por que a reutilização não serve.

### Inventário atual (não duplique)

| Arquivo | Componentes |
| --- | --- |
| `AppIcon.kt` | `AppIcon`, `AppBackdrop`, `ShelfCard` |
| `Chrome.kt` | `TopBar`, `CommandBar` (+ `FilterTab`, `StatusIcon`, `BatteryIndicator`, `CommandChip` privados) |
| `Panels.kt` | `PanelHeader`, `GlassSurface`, `ActionRow`, `SliderRow`, `PanelDivider`, `PanelSectionLabel`, `EmptyShelf` |

---

## Passo 1 — Escolha a categoria do componente

| Categoria | Contrato | Exemplo |
| --- | --- | --- |
| **Primitivo** | Sem estado, sem negócio. Só pixel + token. | `PanelDivider`, `AppIcon` |
| **Composto** | Combina primitivos, recebe callbacks. Sem acesso a ViewModel. | `ActionRow`, `SliderRow` |
| **Chrome** | Estrutura fixa de tela (topo, rodapé). | `TopBar`, `CommandBar` |
| **Domínio** | Conhece `AppInfo`/`SystemStatus`. | `ShelfCard`, `AppBackdrop` |

**Regra absoluta:** nenhum componente em `ui/components/` acessa `LauncherViewModel`. Ele recebe dados e lambdas. Isso mantém o componente testável e reutilizável.

```kotlin
// ✅ correto
@Composable
fun ActionRow(label: String, value: String?, onClick: () -> Unit)

// ❌ errado — acopla a camada
@Composable
fun ActionRow(viewModel: LauncherViewModel)
```

---

## Passo 2 — Assinatura canônica

Toda assinatura segue esta ordem. Não reordene.

```kotlin
@Composable
fun MeuComponente(
    dadoObrigatorio: String,              // 1. dados obrigatórios
    modifier: Modifier = Modifier,        // 2. modifier sempre com default
    estadoVisual: Boolean = false,        // 3. flags visuais com default
    onAcao: () -> Unit                    // 4. callbacks por último
) { }
```

- `modifier` **sempre** existe e **sempre** é aplicado no nó raiz: `Box(modifier = modifier...)`.
- Nada de `Int` para tamanho, cor ou raio solto se já existe token. Use `Dp`, `Color` ou `ConsoleType`.
- Flag booleana deve ter nome de estado, não de ação: `focused`, não `setFocused`.

---

## Passo 3 — Tokens obrigatórios

```kotlin
val palette = LocalConsolePalette.current
```

| O que | Token |
| --- | --- |
| Cor | `palette.primary / primarySoft / glow / surface / surfaceElevated / onSurface / muted` |
| Texto | `ConsoleType.heroTitle / heroSubtitle / sectionTitle / button / body / micro` |
| Raio | tabela da seção 5 do standard |
| Duração | tabela da seção 7 do standard |
| Alpha | tabela da seção 2.3 do standard |

**Proibido:** `Color(0xFF...)` fora de `ui/theme/Theme.kt`. `Color.Red`, `Color.White` só com `.copy(alpha = ...)` em borda/scrim.

---

## Passo 4 — Foco é parte do componente, não do chamador

Se o componente é interativo, ele recebe foco e **desenha** o foco.

```kotlin
@Composable
fun MeuItem(
    label: String,
    modifier: Modifier = Modifier,
    focused: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalConsolePalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(
                if (focused) palette.primary.copy(alpha = 0.18f) else Color.Transparent
            )
            .then(
                if (focused) Modifier.border(1.dp, palette.primarySoft, RoundedCornerShape(13.dp))
                else Modifier
            )
            .consoleClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) { /* ... */ }
}
```

Quando o componente cuida do próprio foco internamente (como `ShelfCard` via `onFocused`), exponha um callback `onFocused: (Boolean) -> Unit` e deixe o chamador sincronizar com o ViewModel.

---

## Passo 5 — Animação: siga a tabela

| O que animar | Duração | Padrão |
| --- | --- | --- |
| Escala de foco | `140ms` | `animateFloatAsState` |
| Cor/fundo no foco | `120–150ms` | `animateColorAsState` |
| Halo pulsante | `1500ms` | `infiniteRepeatable` + `Reverse` |
| Sweep rotativo | `5200ms` | `infiniteRepeatable` + `LinearEasing` |

**Nunca** use `spring` com bounce. **Nunca** anime `Modifier.size` — anime `graphicsLayer`/`scale`.

---

## Passo 6 — Performance (60/120 FPS)

O launcher precisa sustentar 120 FPS ao rolar o carrossel. Regras:

1. **`remember` em tudo que aloca.** Bitmap → `asImageBitmap()` dentro de `remember(bitmap)`.
2. **`key` estável em listas.** `itemsIndexed(apps, key = { _, item -> item.packageName })`.
3. **Nenhum trabalho de I/O em composição.** Leitura de `PackageManager`, `Palette`, `Settings` → `LaunchedEffect` + `Dispatchers.IO/Default`.
4. **Animação infinita só em item focado.** Halo animado em 50 cards simultâneos derruba o frame rate.
5. **Sem `Modifier.shadow`.** Use `graphicsLayer`/borda.

```kotlin
// ✅ bitmap lembrado
val image = remember(app.icon) { app.icon.asImageBitmap() }

// ❌ recria bitmap a cada recomposição
val image = app.icon.asImageBitmap()
```

---

## Passo 7 — Checklist

- [ ] Não duplica componente existente (regra dos 80%)
- [ ] `modifier` como 2º parâmetro, aplicado no nó raiz
- [ ] Zero hex/`sp`/`dp`/duração literal
- [ ] Estado de foco visível quando interativo
- [ ] `consoleClickable*` — nunca `clickable` cru
- [ ] Bitmaps e listas com `remember`/`key`
- [ ] Nenhum I/O em composição
- [ ] Nenhum acesso a ViewModel
- [ ] Sem `shadow`, sem spring bounce
- [ ] `./build.sh` passou

---

## Erros comuns

| Sintoma | Correção |
| --- | --- |
| Scroll engasga | bitmap sem `remember` ou halo animado em item não focado |
| Componente "ignora" modifier externo | `modifier` não aplicado no nó raiz |
| Foco não aparece em 2 lugares | `onFocused` não está sincronizando o ViewModel |
| Texto corta em telas pequenas | falta `maxLines` + `TextOverflow.Ellipsis` |
| Cor diferente do tema | hex solto em vez de `LocalConsolePalette` |
