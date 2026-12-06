# 🎨 Proposta de Design e Identidade Visual — Ideário Mobile

**Projeto Individual — Programação III (Desenvolvimento Android)**  
**Instituição:** Universidade do Estado de Minas Gerais (UEMG) — Unidade Acadêmica de Passos  
**Curso:** Sistemas de Informação · 2º semestre de 2026  
**Autor:** Allan Luiz Filipe Oliveira  
**Professor Orientador:** Prof. Me. Eduardo Henrique Marques Ferreira  
**Sistema de Design:** **Nebulosa** (*Nebulosa Cristal* — Modo Claro · *Nebulosa Neon* — Modo Escuro)

---

## 1. Conceito e Personalidade da Marca

> **Ideário — *Dê vida às suas ideias.***

A identidade visual do **Ideário Mobile** evolui o DNA do projeto original de Programação II (azul, roxo, rosa e lâmpada-broto) para uma linguagem **mobile nativa, contemporânea e autoral**, unindo **foco criativo** (Modo Escuro *Nebulosa Neon*) com **clareza diurna** (Modo Claro *Nebulosa Cristal*).

- **Atributos da marca:** Criativa · Tecnológica · Clara · Instantânea · Confiável.
- **Diferencial visual:** superfícies limpas e de alto contraste para destacar o conteúdo criado pelo usuário (textos, fotos, vídeos, rascunhos desenhados e mapas), reservando os tons luminosos de **Ciano**, **Violeta** e **Rosa** para hierarquia, badges e ações principais.

---

## 2. Logo Oficial — *Cristal Branco*

<img src="./logo-crystal-white.jpg" alt="Logo Oficial Ideário Mobile — Cristal Branco" width="140" />

### 2.1 Anatomia e Significado do Símbolo
- **Base Cristal Branco (`#F8FAFF`):** garante destaque imediato tanto em telas iniciais claras quanto escuras do Android, transmitindo limpeza e foco.
- **Contorno da Lâmpada em Degradê (`#06B6D4 → #7C3AED → #EC4899`):** conecta tecnologia (ciano), inovação (violeta) e inspiração (rosa).
- **Broto Interno (Folha Ciano + Folha Rosa):** traduz visualmente o slogan *"Dê vida às suas ideias"* — uma ideia que nasce e cresce até se tornar projeto.
- **Faísca Central Violeta + 3 Raios Superiores:** representam o momento exato do insight e a funcionalidade de **Ideia Instantânea**.

### 2.2 Especificação para Ícone Adaptativo Android (`mipmap-anydpi-v26`)
Para suportar todos os formatos de launcher (círculo, squircle, quadrado arredondado e gota):
- **`ic_launcher_background`:** fundo sólido `#F8FAFF`.
- **`ic_launcher_foreground`:** vetor da lâmpada-broto centralizado dentro da **zona segura de `66dp × 66dp`** sobre o canvas de `108dp × 108dp` (evitando qualquer corte nas bordas).
- **Uso no cabeçalho do app:** versão reduzida em `36dp × 36dp` com canto arredondado de `10dp` ao lado da marca tipográfica **Ideário`.`** (ponto final em Ciano `#0891B2` no modo claro / `#22D3EE` no modo escuro).

### 2.3 Regras de Uso (O que Evitar)
- Não distorcer proporções (sempre manter aspecto `1:1`).
- Não alterar a ordem do degradê (sempre Ciano → Violeta → Rosa).
- Não aplicar sombra pesada ou bordas espessas que poluam o traço limpo do símbolo.

---

## 3. Sistema de Cores — Dual Theme (`values/` e `values-night/`)

O aplicativo suporta nativamente **dois temas completos**, acompanhando a configuração do Android e oferecendo alternância manual persistida via `SharedPreferences` + `AppCompatDelegate.setDefaultNightMode(...)`.

### 3.1 Tabela Comparativa de Tokens Semânticos

| Token | ☀️ Modo Claro (*Nebulosa Cristal*) | 🌙 Modo Escuro (*Nebulosa Neon*) | Função na Interface |
|---|---|---|---|
| `bg_screen` | `#F4F7FE` | `#070B14` | Fundo base das Activities |
| `bg_surface` | `#FFFFFF` | `#11192C` | Cards, formulários e modais |
| `bg_topbar` | `#FFFFFF` | `#0C1324` | Cabeçalho e Bottom Navigation |
| `bg_input` | `#F8FAFF` | `#0C1324` | Campos `EditText` e `Spinner` |
| `border_subtle` | `#D8E2F3` | `#233354` | Bordas de cards, inputs e divisores |
| `text_primary` | `#0B1224` | `#F8FAFC` | Títulos e texto principal |
| `text_secondary` | `#52607A` | `#94A3B8` | Descrições, datas e legendas |
| `accent_cyan` | `#0891B2` | `#22D3EE` | Destaque tech, links, filtros e aba ativa |
| `accent_violet` | `#7C3AED` | `#8B5CF6` | Primária da marca e status *Desenvolvendo* |
| `accent_pink` | `#DB2777` | `#EC4899` | Prioridade *Alta*, ações destrutivas suaves e gravação |
| `status_success` | `#059669` | `#34D399` | Status *Concluída* e confirmações |
| `status_warning` | `#D97706` | `#FBBF24` | Prioridade *Média* e alertas |
| `status_error` | `#DC2626` | `#F87171` | Mensagens de erro e exclusão |

### 3.2 Cores Semânticas dos Badges (Prioridade & Status)

| Badge | ☀️ Claro (Fundo / Texto) | 🌙 Escuro (Fundo / Texto) |
|---|---|---|
| **Categoria / Status `Ideia`** | `#CFFAFE` / `#0E7490` | `#083344` / `#67E8F9` |
| **Status `Desenvolvendo`** | `#EDE9FE` / `#6D28D9` | `#2E1065` / `#DDD6FE` |
| **Status `Concluída` / Prioridade `Baixa`** | `#D1FAE5` / `#065F46` | `#022C22` / `#6EE7B7` |
| **Prioridade `Média`** | `#FEF3C7` / `#B45309` | `#451A03` / `#FCD34D` |
| **Prioridade `Alta`** | `#FCE7F3` / `#BE185D` | `#500724` / `#F9A8D4` |
| **Status `Arquivada`** | `#E2E8F0` / `#475569` | `#1E293B` / `#CBD5E1` |

### 3.3 Recursos Android Prontos (`colors.xml`)

**`app/src/main/res/values/colors.xml` (Modo Claro — Nebulosa Cristal):**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_screen">#F4F7FE</color>
    <color name="bg_surface">#FFFFFF</color>
    <color name="bg_topbar">#FFFFFF</color>
    <color name="bg_input">#F8FAFF</color>
    <color name="border_subtle">#D8E2F3</color>

    <color name="text_primary">#0B1224</color>
    <color name="text_secondary">#52607A</color>

    <color name="accent_cyan">#0891B2</color>
    <color name="accent_violet">#7C3AED</color>
    <color name="accent_pink">#DB2777</color>

    <color name="status_success">#059669</color>
    <color name="status_warning">#D97706</color>
    <color name="status_error">#DC2626</color>

    <color name="badge_cyan_bg">#CFFAFE</color>
    <color name="badge_cyan_text">#0E7490</color>
    <color name="badge_violet_bg">#EDE9FE</color>
    <color name="badge_violet_text">#6D28D9</color>
    <color name="badge_pink_bg">#FCE7F3</color>
    <color name="badge_pink_text">#BE185D</color>
    <color name="badge_green_bg">#D1FAE5</color>
    <color name="badge_green_text">#065F46</color>
    <color name="badge_amber_bg">#FEF3C7</color>
    <color name="badge_amber_text">#B45309</color>
    <color name="badge_gray_bg">#E2E8F0</color>
    <color name="badge_gray_text">#475569</color>
</resources>
```

**`app/src/main/res/values-night/colors.xml` (Modo Escuro — Nebulosa Neon):**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_screen">#070B14</color>
    <color name="bg_surface">#11192C</color>
    <color name="bg_topbar">#0C1324</color>
    <color name="bg_input">#0C1324</color>
    <color name="border_subtle">#233354</color>

    <color name="text_primary">#F8FAFC</color>
    <color name="text_secondary">#94A3B8</color>

    <color name="accent_cyan">#22D3EE</color>
    <color name="accent_violet">#8B5CF6</color>
    <color name="accent_pink">#EC4899</color>

    <color name="status_success">#34D399</color>
    <color name="status_warning">#FBBF24</color>
    <color name="status_error">#F87171</color>

    <color name="badge_cyan_bg">#083344</color>
    <color name="badge_cyan_text">#67E8F9</color>
    <color name="badge_violet_bg">#2E1065</color>
    <color name="badge_violet_text">#DDD6FE</color>
    <color name="badge_pink_bg">#500724</color>
    <color name="badge_pink_text">#F9A8D4</color>
    <color name="badge_green_bg">#022C22</color>
    <color name="badge_green_text">#6EE7B7</color>
    <color name="badge_amber_bg">#451A03</color>
    <color name="badge_amber_text">#FCD34D</color>
    <color name="badge_gray_bg">#1E293B</color>
    <color name="badge_gray_text">#CBD5E1</color>
</resources>
```

---

## 4. Tipografia, Espaçamento e Geometria

- **Família tipográfica:** Roboto (fonte nativa Android Material Design — zero dependência externa e renderização ótima).
- **Escala tipográfica (`sp`):**
    - **Título de marca / KPI numérico:** `22sp`–`24sp`, Bold (`sans-serif-medium` / `bold`)
    - **Título de tela:** `18sp`–`20sp`, Bold
    - **Título de card / seção:** `15sp`–`16sp`, SemiBold/Bold
    - **Corpo de texto / inputs:** `14sp`, Regular
    - **Badges, datas e rótulos:** `12sp`, Medium (mínimo para garantir legibilidade)
- **Sistema de espaçamento (base `4dp`):**
    - Margem lateral padrão das telas: `16dp`
    - Padding interno dos cards: `14dp`–`16dp`
    - Espaçamento entre cards: `12dp`
- **Raios de borda (`cornerRadius`):**
    - Cards principais e banners: `16dp`
    - Botões, inputs e `Spinner`: `12dp`
    - Badges (pílula): `999dp`
- **Alvo de toque mínimo:** `48dp × 48dp` em todos os botões, ícones clicáveis e itens de navegação (acessibilidade Android).

---

## 5. Padronização dos Componentes de Interface

1. **Barra Superior (`TopBar`):** exibe a logo *Cristal Branco* + marca `Ideário.` e o botão de alternância de tema (`☀️`/`🌙`) na tela inicial (ou botão Voltar nas telas internas), com suporte completo a `displayCutout()` em modo paisagem.
2. **Banner de Nova Ideia:** faixa Nebulosa interativa no topo do Dashboard (`✨ + Nova Ideia (toque aqui ou agite o celular)`), unificando a criação rápida por toque ou gesto do giroscópio (com vibração tátil suave).
3. **Cards de Métricas (KPI):** grid `2 × 2` com número em destaque nas 4 cores da marca (`accent_cyan` Total, `accent_violet` Em andamento, `status_success` Concluídas, `accent_pink` Alta prioridade).
4. **Card de Ideia (Listagem e Recentes):** título em negrito, ícones espaçados de anexos presentes (`📷` foto, `🎥` vídeo, `🎙️` voz, `🎨` rascunho, `📍` GPS) e badges em pílula.
5. **Dock de Anexos (Formulário):** faixa compacta de **5 ícones** (`Foto`, `Vídeo`, `Voz`, `Traço`, `GPS`) com borda colorida ativa apenas quando anexado, gravador de voz estilo WhatsApp (segurar / arrastar para travar 🔒) e prévias compactas exibidas apenas para os itens anexados.
6. **Players Embutidos e Mídias (Detalhes):**
    - **Foto:** visualização com correção automática de orientação EXIF (`fitCenter`);
    - **Vídeo:** bloco com `VideoView`, `MediaController` e botão Reproduzir/Pausar;
    - **Nota de voz:** player compacto com `SeekBar`, tempo decorrido/total e botão Ouvir/Pausar;
    - **Rascunho:** prévia em superfície branca (`#FFFFFF`) para fidelidade das cores desenhadas no `SketchCanvasView` em ambos os temas;
    - **Notificação:** ícone monocromático vetorial da lâmpada com broto (`res/drawable/ic_stat_ideario.xml`) na barra de status.
7. **Navegação Inferior:** 3 destinos principais — **🏠 Início (Dashboard)**, **💡 Ideias** e **🗺️ Mapa**.
8. **Feedback, Estados Vazios e Erros:**
    - **Estado vazio:** mensagem objetiva sugerindo a próxima ação;
    - **Confirmações críticas:** `AlertDialog` com tema sincronizado (claro/escuro) para Arquivar, Excluir e seleção de origem de mídia;
    - **Erros e validações:** `setError()` inline nos campos + `Toast` amigável em falhas de permissão, mídia ou rede.

---

## 6. Protótipo Interativo de Referência

As diretrizes visuais deste documento (Sistema Nebulosa Claro/Escuro e logo *Cristal Branco*) estão demonstradas no protótipo navegável publicado via GitHub Pages:
- `docs/ui/prototypes/prototipo_ideario_android.html` (v2 — Sistema Nebulosa).

> [!NOTE]
> Este artefato corresponde a `docs/ui/03_design_e_identidade_visual.md` no repositório do projeto e documenta os recursos `colors.xml`, `themes.xml`, `drawables` e `mipmaps` da versão `v1.0.0`.
