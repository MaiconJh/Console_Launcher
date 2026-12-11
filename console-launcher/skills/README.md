# Skills — Console Launcher

Procedimentos operacionais para evoluir este projeto sem quebrar o padrão visual nem a regra de zero mocks.

## Índice

| Skill | Use quando | Arquivo |
| --- | --- | --- |
| **creating-screens** | Vai criar uma tela, overlay ou painel novo | [`creating-screens/SKILL.md`](creating-screens/SKILL.md) |
| **creating-components** | Vai criar ou alterar um componente em `ui/components/` | [`creating-components/SKILL.md`](creating-components/SKILL.md) |
| **design-review** | Vai revisar código de UI, seu ou de outro | [`design-review/SKILL.md`](design-review/SKILL.md) |
| **project-maintenance** | Vai fazer build, teste, commit, release ou atualizar docs | [`project-maintenance/SKILL.md`](project-maintenance/SKILL.md) |

## Documentos de referência

| Documento | Conteúdo |
| --- | --- |
| [`../docs/UI-VISUAL-STANDARD.md`](../docs/UI-VISUAL-STANDARD.md) | Especificação autoritativa do padrão visual: tokens, tipografia, espaçamento, movimento, anti-padrões |
| [`../docs/ARCHITECTURE.md`](../docs/ARCHITECTURE.md) | Camadas, fluxo de dados, APIs públicas, contratos |
| [`../README.md`](../README.md) | Visão geral, permissões, instalação |

## Regra de precedência

1. **`docs/UI-VISUAL-STANDARD.md`** vence sobre preferência pessoal.
2. **Código em produção** vence sobre documento desatualizado — mas nesse caso o documento deve ser corrigido no mesmo commit.
3. Se uma skill conflita com o standard, o standard vence e a skill deve ser corrigida.

## Os três invariantes do projeto

Nenhuma mudança pode violar estes três. Se violar, está errada, independente de quão bonita ficou:

1. **Zero mocks.** Todo dado visível vem de `PackageManager`, `BatteryManager`, `AudioManager`, `ConnectivityManager`, `BluetoothManager`, relógio do sistema ou `DataStore`. Nenhum app, ícone, estatística ou estado inventado.
2. **Zero valor literal de design.** Cor, tamanho de texto, espaço, raio e duração vêm de token. Nunca hex solto, `sp` solto ou `dp` inventado no componente.
3. **Foco sempre visível.** Todo item interativo responde a gamepad E a toque, com estado de foco inequívoco.
