# UI Visual Standard — Console Launcher

Especificação autoritativa do padrão visual do launcher.
Todo valor aqui foi extraído do código em produção (`ui/theme/Theme.kt`, `ui/components/`, `ui/*Overlay.kt`).
**Se o código divergir deste documento, o código está errado** — ou este documento precisa ser atualizado junto com a mudança.

---

## 1. Princípios

O padrão nasce da fusão de referências de console. Cada decisão tem um porquê declarado:

| Princípio | Origem | Regra prática |
| --- | --- | --- |
| **Imersão primeiro** | PS5 | O fundo é o conteúdo. Nunca use fundo chapado onde existe um app focado. |
| **Velocidade percebida** | Nintendo Switch | Nenhuma animação de navegação passa de 150ms. Foco reage antes do olho. |
| **Densidade contida** | Xbox Series | Máximo 2 níveis de painel. Sem submenus de submenus. |
| **Legibilidade sobre imagem** | SteamOS | Todo texto sobre imagem exige scrim/gradiente. Nunca texto cru sobre foto. |
| **Foco sempre visível** | Todas | Se um item é clicável, ele tem estado de foco inequívoco. Sem exceção. |
| **Zero ornamento falso** | Regra do projeto | Nada de dado, cor ou ícone inventado para "encher" a tela. |

**Regra de ouro:** o console é a moldura, o app do usuário é a obra. A UI recua quando o conteúdo aparece.

---

## 2. Paleta

Quatro temas. A paleta é **semântica**, não literal — troque o tema e a UI inteira acompanha.

### 2.1 Contrato de tokens

Todo componente consome somente estas 8 chaves, via `LocalConsolePalette.current`:

```kotlin
data class ConsolePalette(
    val primary: Color,          // ação primária, preenchimento
    val primarySoft: Color,      // acento legível sobre escuro, texto de destaque
    val glow: Color,             // halo, gradiente, brilho de foco
    val background: Color,       // fundo absoluto da tela
    val surface: Color,          // painéis, overlays
    val surfaceElevated: Color,  // chips, ion containers, trilhas de slider
    val onSurface: Color,        // texto principal
    val muted: Color             // texto secundário, ícones inativos
)
```

### 2.2 Valores reais por tema

**PS5 Blue** (padrão)

| Token | Hex |
| --- | --- |
| primary | `#2E7BF6` |
| primarySoft | `#7FB2FF` |
| glow | `#4C9BFF` |
| background | `#070B14` |
| surface | `#101827` |
| surfaceElevated | `#17233A` |
| onSurface | `#F2F6FF` |
| muted | `#9AA9C2` |

**Xbox Green**

| Token | Hex |
| --- | --- |
| primary | `#1EA81E` |
| primarySoft | `#8BE07A` |
| glow | `#52C93F` |
| background | `#050C06` |
| surface | `#0F1A10` |
| surfaceElevated | `#17281A` |
| onSurface | `#F1FAF0` |
| muted | `#9DB29E` |

**Steam Deck Dark**

| Token | Hex |
| --- | --- |
| primary | `#1A9FFF` |
| primarySoft | `#9BD8FF` |
| glow | `#66C0F4` |
| background | `#0B1219` |
| surface | `#16202D` |
| surfaceElevated | `#1D2B3C` |
| onSurface | `#EAF4FF` |
| muted | `#93A8BE` |

**OLED Pure Black** — fundo `#000000` real, para painéis OLED sem consumo em preto.

| Token | Hex |
| --- | --- |
| primary | `#EDEDED` |
| primarySoft | `#FFFFFF` |
| glow | `#BFBFBF` |
| background | `#000000` |
| surface | `#070707` |
| surfaceElevated | `#121212` |
| onSurface | `#FFFFFF` |
| muted | `#9C9C9C` |

### 2.3 Alphas canônicos

Não invente alpha. Estes são os únicos valores em uso:

| Uso | Alpha | Composição |
| --- | --- | --- |
| Scrim de overlay (Guia/Sistema) | `0.62f` | `Color.Black.copy(alpha = 0.62f)` |
| Scrim de modal de opções | `0.66f` | `Color.Black.copy(alpha = 0.66f)` |
| Superfície de vidro | `0.93f` | `palette.surface.copy(alpha = 0.93f)` |
| Borda de vidro | `0.08f` | `Color.White.copy(alpha = 0.08f)` |
| Divisor de painel | `0.07f` | `Color.White.copy(alpha = 0.07f)` |
| Fundo de chip/status | `0.28f` | `Color.Black.copy(alpha = 0.28f)` |
| Realce de item selecionado | `0.18f` | `palette.primary.copy(alpha = 0.18f)` |
| Ícone desabilitado | `0.45f` | `muted.copy(alpha = 0.45f)` |
| Texto secundário suave | `0.85f` | `muted.copy(alpha = 0.85f)` |

### 2.4 Regra de acento

- `primary` **preenche** (botão sólido, trilha ativa de slider, checkbox).
- `primarySoft` **escreve e delineia** (texto de destaque, borda de foco, ícone ativo).
- `glow` **irradia** (halo de card, gradiente de botão primário). Nunca use `glow` como texto — contraste insuficiente.

---

## 3. Tipografia

`FontFamily.SansSerif`, uma única família. Hierarquia por peso e espaçamento, não por decoração.

| Token (`ConsoleType`) | Peso | Size | Line height | Letter spacing | Uso |
| --- | --- | --- | --- | --- | --- |
| `heroTitle` | Bold | `42sp` | `46sp` | `-0.8sp` | Nome do app focado |
| `heroSubtitle` | Medium | `14sp` | — | `1.2sp` | Categoria em caixa alta |
| `sectionTitle` | SemiBold | `17sp` | — | `0.2sp` | Título de painel, relógio |
| `button` | SemiBold | `15sp` | — | `0.4sp` | Rótulo de botão e aba |
| `body` | Normal | `14sp` | — | `0` | Texto corrido, linhas de ação |
| `micro` | Medium | `11sp` | — | `0.9sp` | Pacote, metadados, legenda |
| `panelHeading` | Bold | `20sp` | — | `-0.2sp` | Nome do app no cabeçalho do modal de opções |
| `metric` | Bold | `26sp` | — | `-0.5sp` | Métrica numérica de destaque (bateria) |
| `badge` | SemiBold | `9sp` | — | `1.2sp` | Etiqueta curta de estado (`JOGO`, `ATIVO`) |

**Regras:**
- Rótulo de micro-categoria usa `micro` com `letterSpacing = 1.6sp` e caixa alta.
- `heroTitle` aceita no máximo **2 linhas**, com `TextOverflow.Ellipsis`. Nome de app longo não empurra a UI.
- Letter spacing negativo **só** no `heroTitle`. Em `sp` pequeno, espaçamento apertado destrói legibilidade.
- Nunca use `FontWeight.Black` nem itálico. O console não grita.

---

## 4. Espaçamento e layout

### 4.1 Escala

A UI usa uma escala semi-orgânica, mas os valores são fixos e reutilizados:

`2 · 3 · 4 · 6 · 8 · 9 · 10 · 11 · 12 · 13 · 14 · 16 · 17 · 18 · 19 · 20 · 22 · 26 · 30 · 40`

| Papel | Valor |
| --- | --- |
| Margem lateral da Home / carrossel | `40.dp` |
| Padding da barra superior | `horizontal = 40.dp, vertical = 18.dp` |
| Padding do rodapé de comandos | `start/end = 40.dp, top = 10.dp, bottom = 16.dp` |
| Padding interno de painel | `20.dp` |
| Gap entre cards do carrossel | `18.dp` |
| Gap em listas de ação | `4.dp` a `6.dp` |
| Divisor de seção | `1.dp` de altura |

**Regra:** espaço entre seções é sempre maior que espaço dentro da seção. Se dois elementos parecem "quase juntos", o gap está errado — dobre-o.

### 4.2 Geometria fixa

| Elemento | Dimensão |
| --- | --- |
| Coluna do card no carrossel | `136.dp` |
| Card (ícone) da estante | `132.dp` |
| Halo de foco do card | card + `20.dp` |
| Rail de navegação do Guia | `216.dp` |
| Largura útil do painel Guia | `fillMaxWidth(0.72f)` |
| Painel Sistema (direita) | `392.dp` fixo |
| Coluna do herói | `fillMaxWidth(0.62f)` |
| Estado vazio | `fillMaxWidth(0.55f)` |
| Avatar / botão circular | `40.dp` |
| Ícone dentro de chip | `17–19.dp` |

### 4.3 Proporções de tela

Paisagem travada (`sensorLandscape`), edge-to-edge, barras ocultas.
A Home é uma coluna de 4 faixas: **barra superior → herói (weight 1) → carrossel → rodapé**.
O herói sempre ocupa o espaço livre (`Modifier.weight(1f)`) e alinha seu conteúdo na base. Nunca centralize verticalmente o herói — o texto deve "sentar" sobre o carrossel.

---

## 5. Raio de canto

| Raio | Onde |
| --- | --- |
| `3.dp` | Barra de progresso de bateria |
| `8.dp` | Checkbox de estante |
| `12–13.dp` | Chip de comando, linha de ação, item de lista |
| `14.dp` | Item de grade, card de biblioteca |
| `16.dp` | Botão (pill primária e secundária) |
| `20.dp` | Ícone de app, chip de status |
| `22–24.dp` | Card da estante, painel do Guia |
| `26.dp` | Superfície de vidro (painel flutuante) |
| `30.dp` | Halo de foco |

**Regra:** raio cresce com a área. Ícone pequeno nunca tem canto de painel. Painel nunca tem canto de chip.
`CircleShape` é reservado para avatar, chave de comando e botão de ícone.

---

## 6. Elevação e vidro

O projeto **não usa sombra** (`shadow`/`elevation`). Profundidade vem de três recursos:

1. **Vidro** — `surface` em `alpha 0.93` + borda `1.dp` branca em `alpha 0.08`.
   ```kotlin
   Modifier
       .clip(RoundedCornerShape(26.dp))
       .background(palette.surface.copy(alpha = 0.93f))
       .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
   ```
2. **Scrim** — preto em `0.62`/`0.66` atrás do overlay.
3. **Glow** — halo radial/sweep em `primary`/`glow`, nunca um drop shadow.

**Regra:** se você sentiu necessidade de uma sombra, o problema é a falta de scrim ou de contraste de superfície.

---

## 7. Movimento

| Situação | Duração | Easing |
| --- | --- | --- |
| Navegação de foco (card) | `140ms` | `tween` |
| Toque/confirmação (ripple, chip) | `120–150ms` | `tween` |
| Fade de overlay (entrada/saída) | `160–180ms` | `tween` |
| Slide horizontal de painel | `220–260ms` | `tween` |
| Crossfade de fundo dinâmico | `420ms` | `tween` |
| Escala de modal | `180ms` (entra) / `140ms` (sai) | `tween`, `initialScale = 0.94f` |
| Pulso do halo de foco | `1500ms` | `infiniteRepeatable` + `Reverse` |
| Rotação do sweep do halo | `5200ms` | `infiniteRepeatable` + `LinearEasing` |
| Pulso do anel de bateria | `1100ms` | `infiniteRepeatable` + `Reverse` |

**Regras:**
- Entrada mais lenta que saída. O usuário percebe a chegada, não a partida.
- Nenhuma animação de navegação acima de `150ms`. Acima disso o controle "trava".
- Animação infinita só em elemento de foco ou de status — nunca em decoração de fundo.
- Sem `spring` com bounce. O console é preciso, não elástico.

---

## 8. Componentes canônicos

Reutilize. **Não recrie um componente que já existe em `ui/components/`.**

### `GlassSurface`
Container de painel flutuante. Raio `26.dp`, vidro, borda tênue.
### `PanelHeader`
Botão de voltar circular `34.dp` + título `sectionTitle` + subtítulo `micro`.
### `ActionRow`
Linha `13.dp` com `consoleClickable`, rótulo `body`, valor `micro` à direita, `leading` opcional.
### `SliderRow`
Rótulo + valor em `primarySoft` + `Slider` Material 3 com `thumbColor = primarySoft`, `activeTrackColor = primary`, `inactiveTrackColor = surfaceElevated`.
### `PanelSectionLabel`
Caixa alta, `micro` com `letterSpacing 1.6sp`, cor `muted`.
### `PanelDivider`
`1.dp` branco em `alpha 0.07`.
### `EmptyShelf`
Estado vazio real: título, mensagem, botão de ação. Nunca use ilustração fake.
### `AppIcon`
Ícone real do pacote, canto parametrizável, borda `2.dp` em `primarySoft` quando focado.
### `ShelfCard`
`AppIcon` + halo sweep animado quando focado; escala `1.0` focado / `0.9` não focado.
### `AppBackdrop`
Banner real ou ícone ampliado + halo radial na cor extraída por `Palette` + dois gradientes (vertical e horizontal).
### `TopBar`
Perfil + abas de filtro + cluster de status (Wi-Fi, Bluetooth, bateria, relógio) + engrenagem.
### `CommandBar`
Chips clicáveis `[A] Jogar` · `[X] Opções` · `[Y] Biblioteca` · `[L1] Guia` · `[R1] Sistema`.

---

## 9. Interação e foco (gamepad + toque)

### 9.1 Modificadores obrigatórios

```kotlin
Modifier.consoleClickable(onClick = ...)                     // item padrão
Modifier.consoleClickableWithSecondary(onClick, onSecondary)  // com ação X / toque longo
Modifier.consoleScrim(onClick = ...)                          // fundo de overlay, sem ripple
```

**Nunca use `Modifier.clickable` cru** em item de console: o botão A de gamepad não é reconhecido pelo Compose e o item deixa de responder ao controle.

### 9.2 Mapa de teclas

| Tecla | Constantes | Ação |
| --- | --- | --- |
| Confirmar | `KEYCODE_BUTTON_A`, `KEYCODE_BUTTON_1` | Abre / ativa |
| Opções | `KEYCODE_BUTTON_X`, `KEYCODE_BUTTON_2` | Menu de contexto |
| Voltar | `KEYCODE_BUTTON_B`, `KEYCODE_BUTTON_SELECT`, `KEYCODE_BACK` | Fecha overlay → sai |
| Guia | `KEYCODE_BUTTON_L1`, `KEYCODE_BUTTON_L2` | Painel esquerdo |
| Sistema | `KEYCODE_BUTTON_R1`, `KEYCODE_BUTTON_R2` | Painel direito |

### 9.3 Regra de foco

- Todo item interativo tem estado de foco **visível**: borda, halo, mudança de escala ou mudança de cor. Nunca só o ripple.
- O foco inicial da Home é o primeiro card do carrossel, requisitado após o primeiro frame:
  ```kotlin
  LaunchedEffect(apps.firstOrNull()?.packageName) {
      withFrameNanos { }
      runCatching { initialFocus.requestFocus() }
  }
  ```
- `B` fecha o overlay ativo antes de sair do launcher. Ordem: contexto → guia/sistema → sistema.

---

## 10. Iconografia

- Exclusivamente `Icons.Rounded.*` do `material-icons-extended`. **Nenhum emoji na UI.**
- Ícones de app vêm do `PackageManager`. Nunca substitua por ícone genérico.
- Tamanhos: `17–19.dp` dentro de chip de status, `19–21.dp` em botão circular, `23–26.dp` em destaque de painel.
- Cor: `muted` inativo, `primarySoft` ativo, `onSurface` neutro sobre vidro.

---

## 11. Conteúdo e estados

### Estados obrigatórios de qualquer lista
1. **Carregando** — texto neutro ("Lendo aplicativos instalados").
2. **Vazio** — `EmptyShelf` com ação real (abrir Biblioteca).
3. **Preenchido** — conteúdo real.

Nunca use esqueleto/shimmer decorativo. O launcher lê o `PackageManager` em milissegundos.

### Microcopy
- Voz do sistema, não do marketing. "Nenhum jogo na estante", não "Que tal adicionar algo novo?"
- Nada de exclamação, nada de emoji.
- Números sempre com unidade ou contexto: `73%`, `3 / 15`, `há 2 h`, `12 itens na estante`.

---

## 12. Anti-padrões (reprovação imediata em review)

| ❌ Não faça | ✅ Faça |
| --- | --- |
| Cor hex solta no componente | `LocalConsolePalette.current.primary` |
| `Color.Blue`, `Color.Gray` | token semântico |
| `FontSize` inventado | `ConsoleType.*` |
| `Modifier.clickable` em item de console | `consoleClickable` |
| Cards sem estado de foco | borda/halo + escala |
| Texto sobre imagem sem scrim | gradiente + scrim obrigatórios |
| Sombra (`shadow`) | vidro + scrim + glow |
| Animação de navegação > 150ms | `140ms` |
| Ícone de app genérico quando o real falha | ocultar o item |
| Lista de "jogos recomendados" fictícios | estado vazio real |
| Anel de bateria com valor fixo | `BatteryManager` |
| Emoji como ícone | `Icons.Rounded` |
| Centralizar herói verticalmente | alinhar na base |

---

## 13. Como prosseguir (fluxo de trabalho)

Ao criar ou alterar qualquer tela, siga esta ordem — ela evita retrabalho:

1. **Consulte este documento.** Identifique quais tokens e componentes já resolvem o que você precisa.
2. **Reutilize antes de criar.** Verifique `ui/components/`. Se 80% do componente existe, parametrize o existente em vez de duplicar.
3. **Nunca introduza valor literal.** Cor → paleta. Texto → `ConsoleType`. Espaço → escala. Raio → tabela da seção 5. Tempo → tabela da seção 7.
4. **Declare o estado de foco junto com o layout.** Se você escreveu o item e o foco veio depois, o foco vai ficar errado.
5. **Verifique os 3 estados** (carregando / vazio / preenchido) antes de considerar a tela pronta.
6. **Rode o checklist da seção 12** contra o seu próprio código.
7. **Compile e valide** (`./build.sh`), depois atualize este documento **no mesmo commit** se introduziu um token novo.

### Quando este documento muda
Introduzir um token novo exige justificativa escrita no commit: por que nenhum dos existentes serve.
Documentação e código mudam no mesmo commit. Sempre.

---

## 14. Referência rápida

```kotlin
val palette = LocalConsolePalette.current

// Texto
Text("Meu app", style = ConsoleType.heroTitle, color = palette.onSurface)
Text("METADADOS", style = ConsoleType.micro, color = palette.muted)

// Superfície de painel
GlassSurface(Modifier.width(392.dp)) {
    Column(Modifier.padding(20.dp)) {
        PanelHeader(title = "Acesso Rápido", subtitle = "Sistema", onBack = onClose)
        Spacer(Modifier.height(16.dp))
        PanelDivider()
        PanelSectionLabel("Som")
        SliderRow(label = "Volume", valueLabel = "7 / 15", fraction = 0.46f, onValueChange = {})
    }
}

// Item interativo
Row(
    Modifier
        .clip(RoundedCornerShape(13.dp))
        .consoleClickable(onClick = ::abrir)
        .padding(horizontal = 12.dp, vertical = 11.dp)
) { /* conteúdo */ }
```

---

**Versão:** 1.0.0 · **Base:** commit `1e3871f` · **Fonte de verdade:** `app/src/main/java/com/consolelauncher/ui/`
