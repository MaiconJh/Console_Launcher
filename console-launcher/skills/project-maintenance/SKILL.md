# SKILL — Manutenção do projeto

Build, teste, commit, release e atualização de documentação.

---

## 1. Build

### Pré-requisitos

| Item | Versão |
| --- | --- |
| JDK | 17 |
| Android SDK | platform 35, build-tools 35.0.0 |
| Gradle | 8.9 |

### Comando canônico

```bash
cd console-launcher
./build.sh
```

O script:
1. Resolve `ANDROID_HOME` / `JAVA_HOME`
2. Gera `keystore/console-launcher.jks` se ausente
3. Roda `testReleaseUnitTest` + `assembleRelease`
4. Valida a assinatura com `apksigner verify`

### Saída

```
app/build/outputs/apk/release/app-release.apk
```

> ⚠️ O APK **não** é versionado (`.gitignore`). O código e o keystore de release (credenciais conhecidas, para builds reproduzíveis) são.

### Build limpo (quando o Gradle empaca)

```bash
cd console-launcher
rm -rf build app/build .gradle .kotlin
./build.sh
```

---

## 2. Testes

```bash
cd console-launcher
grade :app:testReleaseUnitTest     # ou via ./build.sh, que já roda
```

Resultado em `app/build/test-results/testReleaseUnitTest/`.

### Estado atual

`RecentsCodecTest` — 5 testes (decode vazio, round-trip, entradas corrompidas, dedupe, limite).

### Regra de teste

Lógica pura e serialização **devem** ter teste JVM. Tudo que depende de `PackageManager`, `AudioManager` etc. é validado em dispositivo — declare explicitamente como "não validado" quando não houver aparelho disponível. Nunca finja que testou.

---

## 3. Convenção de commit

```
<área>: <o que mudou>

- detalhe 1
- detalhe 2
```

Áreas: `ui`, `audio`, `data`, `system`, `docs`, `skills`, `build`.

Exemplos:

```
audio: add ConsoleSoundEngine with SoundPool and 3 profiles
ui: animate focus halo on shelf cards
docs: document visual standard v1.0
```

**Um commit por intenção.** Não misture refatoração de UI com nova feature de áudio.

---

## 4. Quando a documentação precisa mudar

Esta é a regra mais importante deste skill.

| Você mudou | Atualize |
| --- | --- |
| Token de cor / tema | `docs/UI-VISUAL-STANDARD.md` seção 2 |
| Tipografia | seção 3 |
| Espaçamento, dimensão fixa | seção 4 |
| Raio de canto | seção 5 |
| Duração de animação | seção 7 |
| Componente novo em `ui/components/` | seção 8 + inventário em `skills/creating-components/SKILL.md` |
| Mapa de teclas | seção 9 |
| Nova camada, repositório ou serviço | `docs/ARCHITECTURE.md` |
| Permissão nova | `README.md` + `docs/ARCHITECTURE.md` |
| Cue de som | `docs/ARCHITECTURE.md` (tabela de áudio) |

**Documentação e código no mesmo commit. Sempre.** Documentação desatualizada é pior que ausente: ela mentir e induz erro.

### Introduzir um token novo

Exige justificativa **escrita no corpo do commit**: por que nenhum token existente serve. Se não consegue justificar em uma frase, o token não é necessário.

---

## 5. Release

### Checklist

- [ ] `./build.sh` verde (build + testes + assinatura)
- [ ] Varredura de mocks vazia (skill `design-review`, bloco 1)
- [ ] Varredura de hex solto fora do tema vazia
- [ ] `versionCode` incrementado em `app/build.gradle.kts`
- [ ] `versionName` atualizado
- [ ] `README.md` reflete o estado real
- [ ] `docs/UI-VISUAL-STANDARD.md` sem divergência do código

### Instalar em dispositivo

```bash
adb install -r console-launcher/app/build/outputs/apk/release/app-release.apk
```

### Definir como launcher padrão

Configurações → Apps → App padrão → Tela inicial → **Console Launcher**.
Em alguns aparelhos o seletor aparece ao pressionar Home.

---

## 6. Estado de validação honesto

O ambiente de desenvolvimento atual **não tem `/dev/kvm`**, portanto não emula Android.

| Validação | Viável aqui? |
| --- | --- |
| Compilação | ✅ `./build.sh` |
| Manifesto final (`aapt2 dump badging`) | ✅ |
| Assinatura (`apksigner verify`) | ✅ |
| Testes JVM | ✅ |
| Varredura estática de mocks/tokens | ✅ |
| Listar apps reais | ❌ precisa dispositivo |
| Abrir jogo | ❌ precisa dispositivo |
| Sliders de volume/brilho | ❌ precisa dispositivo |
| Navegação por gamepad | ❌ precisa dispositivo |

**Regra:** nunca declare "funcionando" o que só foi compilado. Diga "compila e assinado; execução não validada no dispositivo".

---

## 7. Git

O repositório remoto é `origin` → `github.com/MaiconJh/Console_Launcher`.

```bash
cd /home/user/webapp
git add -A
git commit -m "docs: ..."
git push origin master
```

**Nunca** force-push. **Nunca** reescreva histórico já publicado.

---

## 8. Estrutura do repositório

```
webapp/                      # raiz do repositório
└── console-launcher/
    ├── README.md
    ├── build.sh
    ├── docs/
    │   ├── UI-VISUAL-STANDARD.md    # padrão visual (autoritativo)
    │   └── ARCHITECTURE.md          # camadas e contratos
    ├── skills/
    │   ├── README.md                # índice
    │   ├── creating-screens/
    │   ├── creating-components/
    │   ├── design-review/
    │   └── project-maintenance/
    ├── keystore/
    └── app/src/
        ├── main/java/com/consolelauncher/
        └── test/java/com/consolelauncher/
```

Ao adicionar uma skill, registre-a em `skills/README.md`.

---

## 9. Erros frequentes de build

| Erro | Causa | Correção |
| --- | --- | --- |
| `Unresolved reference` em Compose | import faltando após refatorar | adicione o import; `fillMaxSize`, `graphicsLayer` são os mais esquecidos |
| `Argument type mismatch: Double vs Float` | literal `0.30` em parâmetro `Float` | use `0.30f` |
| `SDK location not found` | `local.properties` ausente | crie com `sdk.dir=/home/user/android-sdk` |
| `Duplicate JVM target` | Kotlin e Java divergentes | ambos em 17 |
| Build "travado" sem erro | cache corrompido | `rm -rf .gradle .kotlin build app/build` |
