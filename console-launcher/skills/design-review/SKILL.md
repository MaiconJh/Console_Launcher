# SKILL — Revisão de design (design review)

Checklist auditável para revisar qualquer mudança de UI antes de aceitar. Cada item é verificável por leitura de código ou por teste manual.

**Referência:** [`../../docs/UI-VISUAL-STANDARD.md`](../../docs/UI-VISUAL-STANDARD.md)

---

## Como executar

Rode as verificações na ordem abaixo. **Pare no primeiro item reprovado** — não adianta revisar espaçamento de um componente que já violou zero mocks.

Ao final, produza um relatório com veredito por bloco: **APROVADO** / **REPROVADO** / **RESSALVA**.

---

## Bloco 1 — Invariantes do projeto (reprovação automática)

Estes três não admitem ressalva. Falhou → reprovado.

### 1.1 Zero mocks

```bash
grep -rn "TODO\|FIXME\|mock\|Mock\|placeholder\|lorem" app/src/
grep -rniE "\"GTA|\"FIFA|\"Fortnite|\"Call of Duty|fakeGame|dummyData" app/src/
```

Manual: todo dado visível tem origem rastreável?

| Dado na tela | Origem exigida |
| --- | --- |
| Lista de apps | `PackageManager` |
| Ícone / banner | `PackageManager.getApplicationIcon/Banner` |
| Categoria | `ApplicationInfo.category` |
| Bateria | `BatteryManager` |
| Volume | `AudioManager` |
| Brilho | `WindowManager` / `Settings.System` |
| Wi-Fi | `ConnectivityManager` |
| Bluetooth | `BluetoothAdapter` |
| Relógio | relógio do sistema |
| Último acesso | `DataStore` (escrito por `onLaunched`) |
| Favoritos/estante/ocultos/tema/som | `DataStore` |

### 1.2 Zero valor literal de design

```bash
# hex fora do tema
grep -rn "Color(0xFF" app/src/main/java --include=*.kt | grep -v "ui/theme/Theme.kt"

# cores nomeadas sem alpha (borda/scrim é permitido)
grep -rn "Color\.\(Red\|Blue\|Green\|Gray\|Yellow\|Magenta\|Cyan\)" app/src/main/java
```

Todo `Color(...)` deve vir de `LocalConsolePalette.current`. `Color.Black`/`Color.White` só com `.copy(alpha = ...)`.

### 1.3 Foco visível

Para cada `consoleClickable` / `consoleClickableWithSecondary` no diff: existe mudança visual de foco (borda, halo, escala ou fundo)?

---

## Bloco 2 — Conformidade de tokens

| Verificação | Comando / método |
| --- | --- |
| Nenhum `clickable` cru | `grep -rn "\.clickable(" app/src/main/java` → deve retornar só `ConsoleModifiers.kt` |
| Nenhuma sombra | `grep -rn "\.shadow(" app/src/main/java` → vazio |
| Tipografia tokenizada | `grep -rn "fontSize = [0-9]" app/src/main/java` → só `ui/theme/Theme.kt` |
| Cues de som usadas | `grep -rn "SoundEngine.Cue" app/src/main/java` |
| Sem emoji na UI | inspeção visual de strings de UI |

---

## Bloco 3 — Layout e composição

- [ ] Margem lateral da Home = `40.dp`
- [ ] Padding de painel = `20.dp`
- [ ] Painel lateral encosta na borda com margem `20–26.dp` (não centraliza)
- [ ] Coluna do herói ≤ `0.62f` da largura
- [ ] Rail do Guia = `216.dp`, painel Sistema = `392.dp`
- [ ] Raio coerente com a tabela da seção 5 (raio cresce com a área)
- [ ] Espaço entre seções > espaço dentro da seção

---

## Bloco 4 — Movimento

- [ ] Navegação de foco ≤ `150ms` (`140ms` é o padrão)
- [ ] Fade de overlay `160–180ms`
- [ ] Slide de painel `220–260ms`
- [ ] Crossfade de fundo = `420ms`
- [ ] Entrada mais lenta que saída
- [ ] Sem spring com bounce
- [ ] Animação infinita só em foco/status, nunca em decoração de fundo

```bash
grep -rho "tween([0-9]*)" app/src/main/java | sort | uniq -c
```

---

## Bloco 5 — Estados

Toda lista tem os três estados?

- [ ] Carregando
- [ ] Vazio com ação real (quando aplicável)
- [ ] Preenchido

Proibido: shimmer, skeleton, spinner decorativo.

---

## Bloco 6 — Gamepad e toque

Teste manual obrigatório:

| Ação | Esperado |
| --- | --- |
| D-Pad esquerda/direita no carrossel | foco move, card cresce, fundo faz crossfade |
| `A` no card focado | abre o app real |
| `X` no card focado | abre `ContextOverlay` |
| `L1` | abre Guia |
| `R1` | abre Sistema |
| `B` com overlay aberto | fecha overlay, não sai do launcher |
| `B` sem overlay | sai do launcher (comportamento de HOME) |
| Toque em tudo acima | funciona igual |
| Foco inicial ao abrir | primeiro card, sem precisar tocar |

---

## Bloco 7 — Performance

- [ ] Bitmaps com `remember`
- [ ] Listas com `key` estável
- [ ] Nenhum I/O em composição (tudo em `LaunchedEffect` + `Dispatchers.IO/Default`)
- [ ] Halo animado apenas no card focado
- [ ] Scroll do carrossel a 60/120 FPS

---

## Template de relatório

```markdown
## Design review — <arquivo ou feature>

**Veredito:** APROVADO / REPROVADO / RESSALVA

### Bloco 1 — Invariantes
- 1.1 Zero mocks: OK
- 1.2 Zero literal: OK
- 1.3 Foco visível: OK

### Bloco 2 — Tokens
- OK / falha com arquivo:linha

### Bloco 3 — Layout
- ...

### Bloco 4 — Movimento
- ...

### Bloco 5 — Estados
- ...

### Bloco 6 — Gamepad/toque
- Não testável estaticamente — requer dispositivo

### Bloco 7 — Performance
- ...

### Ações necessárias
1. arquivo:linha — problema — correção sugerida
```

---

## Ressalvas aceitáveis

Só estas (e devem ser registradas, não ignoradas):

- Feature incompleta declarada explicitamente pelo autor (ex.: áudio pendente).
- Teste em dispositivo impossível no ambiente atual — declarar como não validado.
- Uso de `Color.White.copy(alpha=...)` em borda/scrim: permitido pelo standard.

## Ressalvas inaceitáveis

- "Depois eu ajusto o foco."
- "Ficou provisório." sem issue rastreada.
- Hex solto com justificativa estética.
- Dado mockado "só para demonstrar layout".
