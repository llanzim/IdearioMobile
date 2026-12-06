<div align="center">

<img src="./docs/ui/logo-crystal-white.jpg" alt="Logo Oficial Ideário Mobile — Cristal Branco" width="140" />

# 💡 Ideário Mobile

**Dê vida às suas ideias — agora na palma da mão.**

`Android (API 23–37)` · `Java 11` · `Gradle KTS` · `SQLite` · `osmdroid` · `Material Design`

Aplicativo Android desenvolvido como adaptação e evolução mobile do projeto web **[Ideário](https://github.com/llanzim/Ideario)** para a disciplina de **Programação III — Desenvolvimento Android**.

**Universidade do Estado de Minas Gerais (UEMG) — Unidade Acadêmica de Passos**  
Curso de Sistemas de Informação · 2º semestre de 2026  
**Desenvolvedor:** Allan Luiz Filipe Oliveira · **Professor Orientador:** Prof. Me. Eduardo Henrique Marques Ferreira

</div>

---

## 🎯 Sobre o projeto

O **Ideário Mobile** é um caderno multimídia para registrar, organizar e acompanhar a evolução de ideias desde o primeiro insight até a conclusão ou arquivamento.

Mantendo o núcleo de gestão do projeto original (dashboard, categorias, prioridades, status, busca, filtros e arquivamento), a versão Android traz uma **identidade visual própria (Sistema Nebulosa — Modos Claro e Escuro)** com a **logo *Cristal Branco*** e integra os **recursos nativos do smartphone** para capturar ideias no momento em que surgem: **abertura rápida pelo giroscópio (com vibração tátil)**, **foto e vídeo pela câmera ou galeria do aparelho**, **nota de voz estilo WhatsApp (segurar / arrastar para travar)**, **quadro de rascunho (`Canvas`)**, **GPS + Mapa de Ideias (`osmdroid`)** e **lembretes agendáveis com data e hora**.

---

## ✅ Recursos de aula e de hardware atendidos

| Recurso exigido / visto em aula | Aplicação no Ideário Mobile | APIs e componentes Android |
|---|---|---|
| 🧱 **Layouts, eventos e navegação** *(Calculadora)* | Dashboard, busca, filtros, tema Claro/Escuro, suporte a recorte de câmera (`displayCutout`) e 7 telas | `Activity`, `Intent`, `Spinner`, `EditText`, `OnClickListener`, `onResume`, `values/` + `values-night/` |
| 🛢️ **Banco local e CRUD (Model + DAO)** *(AppCadProdutos)* | Persistência offline de categorias e ideias com edição, arquivamento e exclusão | `SQLiteOpenHelper`, `ContentValues`, `Cursor`, `Serializable`, `ListView`, `ContextMenu`, `AlertDialog` |
| 🎨 **Desenho livre em View customizada** *(SimplePaint)* | **Quadro de Rascunho** multi-cores (5 cores Nebulosa + 3 espessuras) com exportação PNG | `View` customizada (`SketchCanvasView`), `Canvas`, `Path.quadTo`, `List<StrokePath>`, `MotionEvent`, PNG |
| 📷 **Câmera (Foto e Vídeo) e arquivos** *(AppUseCamera)* | Captura de **foto (`.jpg`)** e **vídeo (`.mp4`)**, galeria interna com miniaturas e importação da galeria do aparelho | `ACTION_IMAGE_CAPTURE`, `ACTION_VIDEO_CAPTURE`, `PickVisualMedia`, `FileProvider`, `VideoView`, `ExifInterface`, `CAMERA` |
| 🎙️ **Microfone** *(Hardware)* | Gravação estilo WhatsApp (segurar / arrastar para travar) e reprodução de **nota de voz (`.m4a`)** | `MediaRecorder`, `MediaPlayer`, `SeekBar`, `RECORD_AUDIO` |
| 📍 **GPS** *(SmartWalk · Hardware)* | Registro das coordenadas de **onde a ideia surgiu** com resolução automática de endereço offline→online | `LocationManager`, `LocationListener`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` |
| 🌐 **Internet e Mapas** *(SmartWalk · Hardware)* | **Mapa de Ideias** com marcadores clicáveis + nome do local (bairro/cidade) via HTTPS | `osmdroid` (`MapView`, `Marker`), `HttpURLConnection` (Nominatim/OSM HTTPS), `INTERNET` |
| 🧭 **Giroscópio / Sensores** *(SmartWalk · Hardware)* | **Abertura rápida por gesto**: agitar/girar o aparelho vibra suavemente e abre o cadastro de nova ideia | `SensorManager`, `SensorEventListener`, `TYPE_GYROSCOPE` (fallback `TYPE_ACCELEROMETER`), `Vibrator` |
| 🔔 **Notificações** *(LembreteInteligente)* | **Lembretes agendáveis** com data e hora, ícone monocromático da logo e abertura direta nos detalhes | `AlarmManager`, `BroadcastReceiver`, `NotificationChannel`, `NotificationCompat` (`BigTextStyle`), `PendingIntent`, `POST_NOTIFICATIONS` |

---

## ✨ Funcionalidades

- **📊 Dashboard (`MainActivity`):** contadores (Total, Em andamento, Concluídas, Alta prioridade), 5 últimas ideias, alternância manual de tema **Claro/Escuro**, banner de nova ideia e monitoramento do giroscópio (com vibração suave).
- **📋 Minhas Ideias (`IdeaListActivity`):** busca por título, filtros combinados (Categoria, Status e Prioridade), ocultação padrão de arquivadas com contador, indicadores de anexos (`📷 🎥 🎙️ 🎨 📍`), `ContextMenu` e confirmações em `AlertDialog`.
- **🔍 Detalhes (`IdeaDetailActivity`):** visualização completa da ideia, data formatada (`dd/MM/yyyy HH:mm`), foto com correção EXIF, player de vídeo (`VideoView`), rascunho PNG sobre fundo branco, player de áudio com `SeekBar`, local GPS (com resolução automática de endereço ao ficar online + atalho pro mapa) e agendamento de **lembrete com data e hora** (`AlarmManager` + `PendingIntent`).
- **✏️ Formulário (`IdeaFormActivity`):** cadastro e edição unificados com **Dock compacto de 5 ícones** (`Foto`, `Vídeo`, `Voz`, `Traço`, `GPS`), gravador de voz estilo WhatsApp (**segurar para gravar / arrastar para cima para travar**), preservação de anexos ao rotacionar a tela, validação obrigatória e bloqueio de edição para ideias `Concluida`.
- **🎨 Quadro de Rascunho (`SketchActivity`):** desenho livre multi-cores (`SketchCanvasView`) com 5 cores Nebulosa, 3 espessuras de traço, desfazer, limpar e exportação PNG.
- **🖼️ Galeria Interna (`MediaGalleryActivity`):** lista fotos `.jpg` e vídeos `.mp4` válidos salvos em `media/` com **miniaturas reais** e permite importar fotos ou vídeos filtrados direto da **galeria do aparelho** (`PickVisualMedia`).
- **🗺️ Mapa de Ideias (`IdeaMapActivity`):** exibe marcadores no OpenStreetMap (`osmdroid`) para todas as ideias geolocalizadas.

---

## 🎨 Identidade Visual — Sistema Nebulosa

- **Logo oficial:** **Cristal Branco** (lâmpada com broto interno em degradê Ciano `#06B6D4` → Violeta `#7C3AED` → Rosa `#EC4899` sobre base `#F8FAFF`).
- **☀️ Modo Claro (*Nebulosa Cristal* — `values/`):** fundo `#F4F7FE`, cards `#FFFFFF`, acentos `#0891B2` / `#7C3AED` / `#DB2777`.
- **🌙 Modo Escuro (*Nebulosa Neon* — `values-night/`):** fundo `#070B14`, cards `#11192C`, acentos `#22D3EE` / `#8B5CF6` / `#EC4899`.

---

## 🛡️ Segurança de Dados e Tratamento de Erros

- Consultas 100% parametrizadas no SQLite (`?` + `selectionArgs` + `ContentValues`) prevenindo SQL Injection.
- Banco em armazenamento interno privado, mídias isoladas em `getExternalFilesDir(null)/media/` e `android:allowBackup="false"`.
- Compartilhamento de foto e vídeo exclusivamente via `FileProvider` (`content://`) e `android:exported="false"` em todas as `Activities` secundárias e `BroadcastReceiver`.
- Tráfego de mapa e geocodificação em **HTTPS** fora da *Main Thread*, com timeout, fallback offline seguro e atualização automática do nome do local ao voltar a ficar online.
- Tratamento defensivo (`try/catch/finally`, fechamento de `Cursor`, liberação de `MediaRecorder`/`MediaPlayer`/`LocationManager`/`SensorManager` e degradação graciosa se permissões forem negadas).

---

## 📚 Documentação de Engenharia (`docs/`) e Protótipos

| Recurso | Descrição | Status |
|---|---|:-:|
| [`docs/01_concepcao_e_requisitos.md`](docs/01_concepcao_e_requisitos.md) | Visão do produto, escopo v1.0 + backlog pós-v1.0, RF01–RF20, RN01–RN08, RNF01–RNF12 | ✅ Concluído |
| [`docs/02_modelagem_e_arquitetura.md`](docs/02_modelagem_e_arquitetura.md) | Camadas, pacotes, DER e DDL/Seed SQLite, diagrama de classes, navegação, `FileProvider`, permissões e preparo web | ✅ Concluído |
| [`docs/ui/03_design_e_identidade_visual.md`](docs/ui/03_design_e_identidade_visual.md) | Sistema Nebulosa (Claro + Escuro), logo *Cristal Branco*, XML de cores, tipografia e componentes | ✅ Concluído |
| [`docs/qa/04_plano_e_registro_de_testes.md`](docs/qa/04_plano_e_registro_de_testes.md) | Testes unitários JUnit (`15/15`), testes por etapa (`45/45`), teste total E2E (`3/3`) e Bug Log | ✅ Aprovado (`v1.0.0`) |

### 🖥️ Protótipos Interativos (GitHub Pages)
- 📱 **[Protótipo Interativo — Ideário Mobile (Sistema Nebulosa)](https://llanzim.github.io/IdearioMobile/ui/prototypes/prototipo_ideario_android.html)**
- 🌐 **[Protótipo de Referência — Ideário Web Original](https://llanzim.github.io/IdearioMobile/ui/prototypes/prototipo_ideario_web_original.html)**

---

## ▶️ Como executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/llanzim/IdearioMobile.git
   ```
2. Abra a pasta do projeto no **Android Studio** (**File › Open**) e aguarde o *Gradle Sync*.
3. Execute em um dispositivo físico (com depuração USB ou Wi-Fi) ou emulador Android (**Run** / `Shift + F10`).
4. Ou compile e rode os testes unitários via terminal:
   ```bash
   ./gradlew clean test assembleDebug
   ```

---

## 📌 Progresso do Desenvolvimento (Roadmap)

### Planejamento e Documentação
- [x] `01` Concepção e Requisitos (v1.3)
- [x] `02` Modelagem e Arquitetura (SQLite, diagramas, permissões e segurança)
- [x] `03` Design, Identidade Visual (*Sistema Nebulosa*) e Logo oficial (*Cristal Branco*)
- [x] `04` Plano e Registro de Testes (por etapa + E2E + Bug Log)

### Implementação — Escopo Principal (`v1.0.0` Concluída ✅)
- [x] **Etapa 1:** Estrutura base do projeto, Gradle, `AndroidManifest.xml`, `FileProvider`, Tema Nebulosa (Claro/Escuro) e Logo *Cristal Branco* + Testes `CT-E1` *(5/5 no S24 Ultra)*
- [x] **Etapa 2:** Banco SQLite (`DatabaseHelper`, seed das 10 categorias, `CategoryDao`, `IdeaDao`, `IdeaFilterService`, `OperationResult`) + Testes `CT-E2` *(5/5)* e JUnit *(10/10)*
- [x] **Etapa 3:** Dashboard (`MainActivity`), Listagem (`IdeaListActivity` + `IdeaAdapter` + `ContextMenu`), Detalhes (`IdeaDetailActivity`) e Formulário (`IdeaFormActivity`) + Testes `CT-E3` *(8/8)*
- [x] **Etapa 4:** Câmera (Foto `.jpg` + Vídeo `.mp4` com `VideoView`), Galeria Interna com miniaturas e importação da galeria do aparelho (`MediaGalleryActivity`) + Testes `CT-E4` *(6/6)*
- [x] **Etapa 5:** Microfone — gravador estilo WhatsApp (segurar/arrastar para travar) e reprodução de Nota de Voz (`.m4a`) com `AudioHelper` + Testes `CT-E5` *(5/5)*
- [x] **Etapa 6:** Quadro de Rascunho (`SketchCanvasView` multi-cores + export PNG) + Testes `CT-E6` *(4/4)*
- [x] **Etapa 7:** GPS (`LocationManager`), Geocodificação HTTPS (com atualização automática offline→online) e Mapa de Ideias (`osmdroid`) + Testes `CT-E7` *(6/6)*
- [x] **Etapa 8:** Giroscópio com vibração suave e Notificações agendáveis (`AlarmManager` + `NotificationChannel` + `PendingIntent` + ícone monocromático) + Testes `CT-E8` *(6/6 + 5/5 JUnit)*
- [x] **Fechamento:** Testes Totais Integrados (`E2E-01`, `E2E-02`, `E2E-03` — `3/3` aprovados), revisão de código e entrega `v1.0.0` no GitHub

### Backlog de Evoluções — Pós-v1.0 *(Prioridade Baixa)*
- [ ] **Usabilidade rápida na lista de ideias (`RecyclerView` + `ItemTouchHelper`):**
    - Botões de **1 toque direto no card** para alternar status (*Em andamento* / *Concluída*) sem precisar abrir a tela de edição.
    - Gestos de **arraste lateral (*swipe*)** no card para **Arquivar** ou **Excluir** (com confirmação / *Snackbar* de desfazer).
    - **Priorização por arraste (*drag-and-drop*)**: reordenar manualmente a lista de ideias (quanto mais no topo, maior a prioridade) + refinamento geral da interface de edição.
- [ ] **Múltiplos anexos por tipo na mesma ideia** (tabela relacional `idea_attachment` `1:N` para anexar várias fotos, vídeos, áudios e rascunhos)
- [ ] **Integração / sincronização REST com o [Ideário Web](https://github.com/llanzim/Ideario)** (usando `remote_id` e `sync_status` já preparados no SQLite)
- [x] ~~**Agendamento futuro de lembretes (`AlarmManager`)**~~ *(antecipado e entregue na v1.0!)*
- [ ] **Bloqueio opcional por biometria/PIN** (`BiometricPrompt`)
- [ ] **Exportação / backup criptografado de ideias** e compartilhamento
- [ ] **Gerenciamento dinâmico de categorias** (CRUD completo de categorias)

---

## 👨‍💻 Créditos Acadêmicos

- **Desenvolvedor:** Allan Luiz Filipe Oliveira
- **Professor Orientador:** Prof. Me. Eduardo Henrique Marques Ferreira
- **Disciplina:** Programação III — Desenvolvimento Mobile
- **Instituição:** Universidade do Estado de Minas Gerais (UEMG) — Unidade Acadêmica de Passos
