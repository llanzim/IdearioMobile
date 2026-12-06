# 💡 Documento de Concepção e Requisitos — Ideário Mobile

**Projeto Individual — Programação III (Desenvolvimento Android)**  
**Instituição:** Universidade do Estado de Minas Gerais (UEMG) — Unidade Acadêmica de Passos  
**Curso:** Sistemas de Informação · 2º semestre de 2026  
**Autor:** Allan Luiz Filipe Oliveira  
**Professor Orientador:** Prof. Me. Eduardo Henrique Marques Ferreira  
**Versão do Documento:** 1.3 (Identidade Nebulosa Claro/Escuro e Logo oficial Cristal Branco consolidadas)

---

## 1. Visão Geral e Evolução do Produto

> **Ideário — *Dê vida às suas ideias.***

O **Ideário Mobile** é a adaptação e evolução nativa para Android do sistema web **[Ideário](https://github.com/llanzim/Ideario)**, originalmente concebido na disciplina de Programação II como um gerenciador de ideias.

Mais do que um bloco de notas, o aplicativo acompanha a evolução de uma ideia desde o primeiro insight até sua conclusão ou arquivamento. Na versão Android, o projeto preserva o núcleo de gestão (dashboard, categorias, prioridades, status, busca, filtros e arquivamento), recebe uma **identidade visual mobile autêntica (Sistema Nebulosa, com Modo Claro e Modo Escuro) e logo própria (*Cristal Branco*)** e incorpora os **recursos nativos do smartphone** para capturar ideias no exato instante em que surgem:

- 🧭 **Giroscópio (*Ideia Instantânea*):** ao girar/agitar o celular, abre imediatamente a tela de criação de uma nova ideia para registrar o insight sem perder tempo;
- 📷 **Câmera (Foto e Vídeo):** captura fotografias de referência e grava vídeos curtos vinculados à ideia;
- 🎙️ **Microfone:** grava e reproduz notas de voz rápidas;
- 🎨 **Quadro de Rascunho (`Canvas`):** permite desenhar esboços, diagramas e wireframes à mão livre;
- 📍 **GPS + 🌐 Internet/Mapa (`osmdroid`):** registra onde a ideia surgiu, obtém o nome legível do local e exibe o **Mapa de Ideias**;
- 🔔 **Notificações:** envia lembretes clicáveis que reabrem diretamente os detalhes da ideia.

---

## 2. Escopo e Priorização

### 2.1 Escopo Principal — Versão 1.0 (Prioridade Alta — Entregue)
- **Identidade visual autêntica (Sistema Nebulosa) e logo exclusiva (*Cristal Branco*)** criadas especificamente para o **Ideário Mobile**.
- **Suporte nativo a Modo Claro (*Nebulosa Cristal*) e Modo Escuro (*Nebulosa Neon*)**, acompanhando o sistema operacional (`values/` e `values-night/`) e permitindo alternância manual com preferência salva (`SharedPreferences` + `AppCompatDelegate`), além de suporte a recorte de câmera (`displayCutout`) em retrato e paisagem.
- Persistência 100% local e offline-first em **SQLite** (padrão Model + DAO) com seed automático das 10 categorias e estrutura já preparada para futura sincronização web.
- Dashboard com métricas resumidas, banner de nova ideia (por toque ou agitação) e últimas ideias cadastradas.
- CRUD completo de ideias com busca por título, filtros combinados (categoria, status e prioridade), arquivamento e bloqueio de edição para ideias concluídas.
- Anexos multimídia opcionais por ideia organizados em **Dock compacto de 5 ícones**: **foto** (câmera, galeria interna com miniaturas e galeria do aparelho), **vídeo** (gravação, galeria e reprodução), **rascunho desenhado** (PNG multi-cores), **nota de voz** (gravador estilo WhatsApp — segurar/arrastar para travar — e reprodução com `SeekBar`) e **localização GPS**.
- Visualização das ideias geolocalizadas em mapa OpenStreetMap (`osmdroid`) com geocodificação reversa via Internet (HTTPS) e atualização automática do nome do local ao ficar online.
- Abertura rápida de **Nova Ideia** disparada por giroscópio (com vibração tátil suave e fallback para acelerômetro).
- **Agendamento de lembretes com data e hora** (`DatePickerDialog` + `TimePickerDialog` + `AlarmManager` + `ReminderReceiver`) com notificação (`NotificationChannel` + ícone monocromático da logo + `PendingIntent` abrindo diretamente os detalhes da ideia).
- **Tratamento defensivo de erros** em todas as camadas e **práticas de segurança de dados** desde o início.
- **Testes unitários, por etapa e teste total integrado** executados e registrados formalmente em `docs/qa/04_plano_e_registro_de_testes.md`.

### 2.2 Backlog de Evoluções — Pós-v1.0 (Prioridade Baixa)
> [!IMPORTANT]
> Os itens abaixo representam a visão de evolução futura do produto após a entrega da `v1.0.0`. A arquitetura já foi estruturada para recebê-los com mínimo retrabalho. *(Nota: o agendamento de lembretes futuros com `AlarmManager`, inicialmente previsto neste backlog, foi antecipado e entregue na `v1.0.0`!)*

| Prioridade | Evolução Planejada | Preparo Arquitetural / Abordagem |
|:-:|---|---|
| Baixa 1 | **Evolução de UX e gestão rápida na lista de ideias** | Migração da listagem para `RecyclerView` + `ItemTouchHelper`: botões rápidos de **Em andamento** e **Concluída** direto no card (sem abrir edição), gestos de **arraste lateral (*swipe*)** para **Arquivar/Excluir** e **reordenação por arraste (*drag-and-drop*)** definindo a prioridade visual pelo topo da lista, além de melhorias na tela de edição. |
| Baixa 2 | **Múltiplos anexos por tipo na mesma ideia** | Migração incremental do SQLite (`DB_VERSION` 1 → 2) criando tabela relacional `idea_attachment` (`1:N`) para várias fotos, vídeos, áudios e rascunhos por ideia. |
| Baixa 3 | **Integração / Sincronização com o Ideário Web** (API Node.js/Express `/ideias` e `/categorias`) | Domínios idênticos aos da API web (`Priority`, `IdeaStatus`, 10 categorias) + colunas de controle (`remote_id`, `sync_status`) já criadas no SQLite. |
| Baixa 4 | **Bloqueio de acesso opcional** (PIN ou Biometria via `BiometricPrompt`) | Fluxo de entrada centralizado na `MainActivity`, facilitando a inclusão de tela/prompt de desbloqueio. |
| Baixa 5 | **Exportação / Backup criptografado de ideias** | Modelos serializáveis e centralização de mídias em diretório próprio (`media/`). |
| Baixa 6 | **Gerenciamento dinâmico de categorias** (CRUD de categorias) | Tabela `category` normalizada com `CategoryDao` separado de `IdeaDao`. |

---

## 3. Identidade Visual Autêntica — Sistema Nebulosa (Claro & Escuro)

O **Ideário Mobile** adota uma identidade visual autoral batizada de **Sistema Nebulosa**, evoluindo a essência azul/roxo/rosa do Ideário Web com a introdução do **Ciano Pulso** e suporte completo aos **modos Claro e Escuro** via recursos nativos do Android (`values/colors.xml` e `values-night/colors.xml`):

- **Modo Escuro — *Nebulosa Neon*:** superfícies em azul-abismo (`#070B14`) e cards em vidro escuro (`#11192C`), com acentos luminosos em **Ciano Pulso (`#22D3EE`)**, **Violeta Neon (`#8B5CF6`)** e **Rosa Choque (`#EC4899`)**.
- **Modo Claro — *Nebulosa Cristal*:** superfícies em branco-cristalino (`#F4F7FE`) e cards brancos (`#FFFFFF`) com bordas suaves (`#D8E2F3`), mantendo a mesma assinatura cromática ajustada para alto contraste: **Ciano Profundo (`#0891B2`)**, **Violeta Vibrante (`#7C3AED`)** e **Rosa Faísca (`#DB2777`)**.

| Token (`colors.xml`) | ☀️ Modo Claro (`values/`) | 🌙 Modo Escuro (`values-night/`) | Aplicação |
|---|---|---|---|
| `bg_screen` | `#F4F7FE` | `#070B14` | Fundo principal das telas |
| `bg_surface` | `#FFFFFF` | `#11192C` | Cards, inputs e formulários |
| `bg_topbar` | `#FFFFFF` | `#0C1324` | Barra superior e navegação inferior |
| `border_subtle` | `#D8E2F3` | `#233354` | Bordas sutis e divisores |
| `text_primary` | `#0B1224` | `#F8FAFC` | Títulos e conteúdo principal |
| `text_secondary` | `#52607A` | `#94A3B8` | Descrições, datas e legendas |
| `accent_cyan` | `#0891B2` | `#22D3EE` | Destaque tech, filtros e aba ativa |
| `accent_violet` | `#7C3AED` | `#8B5CF6` | Cor primária da marca e status *Desenvolvendo* |
| `accent_pink` | `#DB2777` | `#EC4899` | Faísca criativa e prioridade *Alta* |
| `status_success` | `#059669` | `#34D399` | Status *Concluída* e confirmações |

- **Logo oficial — *Cristal Branco*:** fundo branco-cristalino (`#F8FAFF`) com a lâmpada-broto desenhada em degradê **Ciano (`#06B6D4`) → Violeta (`#7C3AED`) → Rosa (`#EC4899`)**, folha esquerda ciano, folha direita rosa e ponto de faísca violeta no centro, garantindo contraste nítido em qualquer tela inicial do Android (clara ou escura) e pronta para ícone adaptativo (`ic_launcher_background` + `ic_launcher_foreground`). Detalhamento completo em `docs/ui/03-design-e-identidade-visual.md`.

---

## 4. Estrutura de Dados Conceitual

### 4.1 Campos da Entidade `Ideia`

| Campo | Obrigatório? | Origem | Motivo |
|---|---|---|---|
| **Título** | ✅ Sim | Ideário Web | Identifica a ideia de forma objetiva. |
| **Descrição** | ✅ Sim | Ideário Web | Detalha o contexto e o propósito da ideia. |
| **Categoria** | ✅ Sim | Ideário Web | Organiza as ideias por tema. |
| **Prioridade** | ✅ Sim | Ideário Web | Define urgência/importância (`Baixa`, `Media`, `Alta`). |
| **Status** | ✅ Sim | Ideário Web | Acompanha a evolução (`Ideia`, `Desenvolvendo`, `Concluida`, `Arquivada`). |
| **Data de criação** | Automática | Ideário Web | Registro histórico do momento do cadastro. |
| **Data de atualização** | Automática | Ideário Web | Registro histórico da última alteração. |
| **Caminho da foto** | Opcional | Novo (Mobile) | Referência ao arquivo `.jpg` capturado pela câmera (`FileProvider`). |
| **Caminho do vídeo** | Opcional | Novo (Mobile) | Referência ao arquivo `.mp4` gravado pela câmera (`FileProvider`). |
| **Caminho do rascunho** | Opcional | Novo (Mobile) | Referência ao arquivo `.png` gerado no Quadro de Rascunho (`ViewCanvas`). |
| **Caminho do áudio** | Opcional | Novo (Mobile) | Referência ao arquivo `.m4a` gravado pelo microfone (`MediaRecorder`). |
| **Latitude / Longitude** | Opcional | Novo (Mobile) | Coordenadas GPS do local onde a ideia foi registrada. |
| **Nome do local** | Opcional | Novo (Mobile) | Bairro/cidade obtido via geocodificação reversa (Internet). |
| **ID remoto (`remote_id`)** | Opcional | Preparo Web | ID correspondente no backend Node.js/MySQL para sincronização futura. |
| **Status de sync (`sync_status`)** | Automática | Preparo Web | Estado de sincronização (`LOCAL`, `PENDENTE`, `SINCRONIZADO`). |

### 4.2 Categorias Padrão (Seed Automático — Compatível com o Ideário Web)

| # | Categoria | O que entra nela |
|:-:|---|---|
| 1 | 💼 **Negócios** | Empresas, startups, produtos, monetização. |
| 2 | 💻 **Tecnologia** | Apps, sites, sistemas, automações, IA. |
| 3 | 📚 **Estudos** | Trabalhos, pesquisas, cursos, TCC, artigos. |
| 4 | 🎨 **Criatividade** | Design, escrita, fotografia, música, conteúdo. |
| 5 | 🏠 **Pessoal** | Metas, hobbies, rotina, organização da vida. |
| 6 | 💰 **Finanças** | Investimentos, economia, renda extra, orçamento. |
| 7 | ❤️ **Saúde e Bem-estar** | Exercícios, alimentação, hábitos, saúde mental. |
| 8 | 🌍 **Viagens e Lazer** | Passeios, viagens, eventos, experiências. |
| 9 | 🤝 **Social** | Projetos sociais, voluntariado, comunidade. |
| 10 | 📦 **Outros** | Tudo o que não se encaixar nas anteriores. |

### 4.3 Domínios de Prioridade e Status

- **Prioridade:** `Baixa` · `Media` *(exibida como "Média")* · `Alta`
- **Status:** `Ideia` · `Desenvolvendo` · `Concluida` *(exibida como "Concluída")* · `Arquivada`

---

## 5. Requisitos Funcionais (RF)

### Núcleo do Ideário (Gestão e Persistência)
- **RF01 — Dashboard inicial:** Exibir na tela inicial a quantidade total de ideias, em desenvolvimento, concluídas, de alta prioridade e a lista das 5 ideias mais recentes.
- **RF02 — Seed inicial de categorias:** Na primeira inicialização do SQLite, cadastrar automaticamente as 10 categorias padrão sem duplicação.
- **RF03 — Cadastro de ideia:** Permitir cadastrar uma nova ideia com título, descrição, categoria, prioridade, status e anexos opcionais, gravando automaticamente datas de criação/atualização e `sync_status = LOCAL`.
- **RF04 — Listagem de ideias:** Listar ideias (mais recentes primeiro) exibindo título, categoria, badges de prioridade/status e ícones indicadores de anexos (foto, vídeo, áudio, rascunho e GPS).
- **RF05 — Busca e filtros combinados:** Filtrar simultaneamente por título (case-insensitive), categoria, status e prioridade, exibindo mensagem amigável quando não houver resultados.
- **RF06 — Consulta detalhada:** Exibir todos os dados textuais da ideia, data de criação formatada (`dd/MM/yyyy HH:mm`) e todos os anexos vinculados (imagem, player de vídeo, rascunho, player de áudio e localização).
- **RF07 — Edição de ideia:** Permitir editar ideias existentes no formulário preenchido com dados e anexos atuais, atualizando a data de atualização.
- **RF08 — Arquivamento de ideia:** Permitir arquivar ideias ativas mediante confirmação, alterando o status para `Arquivada`.
- **RF09 — Exclusão de ideia:** Permitir excluir permanentemente uma ideia mediante confirmação (via detalhes ou `ContextMenu`/ação na listagem).

### Recursos Nativos, Mídia, Sensores e Hardware
- **RF10 — Captura de foto com a Câmera:** Capturar foto em alta resolução (`MediaStore.ACTION_IMAGE_CAPTURE` + `FileProvider`), salvar em `getExternalFilesDir(null)/media/PHOTO_yyyyMMdd_HHmmss.jpg`, aplicar correção automática de orientação EXIF e vincular à ideia.
- **RF11 — Gravação e reprodução de vídeo com a Câmera:** Gravar vídeo curto (`MediaStore.ACTION_VIDEO_CAPTURE` + `FileProvider`), salvar em `getExternalFilesDir(null)/media/VIDEO_yyyyMMdd_HHmmss.mp4`, vincular à ideia e reproduzir na tela de detalhes (`VideoView` com `MediaController` e botão Reproduzir/Pausar).
- **RF12 — Galeria interna de mídias e galeria do aparelho:** Disponibilizar tela (`MediaGalleryActivity`) que lista fotos (`.jpg`) e vídeos (`.mp4`) válidos (`length() > 0`) salvos pelo app com **miniaturas reais** (mais recentes primeiro) e permite importar fotos ou vídeos filtrados diretamente da **galeria do aparelho** via `PickVisualMedia`.
- **RF13 — Gravação e reprodução de nota de voz (Microfone):** Gravar áudio (`MediaRecorder`, formato `.m4a`) via gravador estilo WhatsApp (segurar para gravar ou arrastar para cima para travar 🔒) vinculado à ideia e reproduzir (`MediaPlayer`) com `SeekBar` e controles de play/pause no formulário e nos detalhes.
- **RF14 — Quadro de rascunho livre (`SketchCanvasView`):** Disponibilizar tela de desenho livre por toque com curvas suaves (`Path.quadTo`), 5 cores da paleta Nebulosa sem apagar traços anteriores (`List<StrokePath>`), 3 espessuras de pincel, desfazer, limpar e exportação `.png` sobre fundo branco vinculada à ideia.
- **RF15 — Captura de localização via GPS:** Capturar latitude e longitude atuais via `LocationManager` ao cadastrar ou editar uma ideia.
- **RF16 — Geocodificação reversa via Internet:** Com conexão ativa e coordenadas GPS disponíveis, consultar o nome legível do local (bairro/cidade) via HTTPS (Nominatim/OpenStreetMap) e salvar na ideia; caso tenha sido capturada offline, atualizar automaticamente o nome do local no banco assim que a ideia for aberta com conexão ativa.
- **RF17 — Mapa de Ideias (`osmdroid`):** Exibir mapa interativo (OpenStreetMap via Internet) com marcadores em todas as ideias geolocalizadas, abrindo os detalhes da ideia ao tocar no marcador e centralizando diretamente quando aberto pelo botão **Ver no mapa**.
- **RF18 — Abertura rápida via Giroscópio:** Monitorar o giroscópio (`Sensor.TYPE_GYROSCOPE`, com fallback automático para `Sensor.TYPE_ACCELEROMETER`) no Dashboard para detectar gesto intencional de agitação/rotação, emitir vibração tátil suave e abrir imediatamente a tela de **Nova Ideia** (`IdeaFormActivity`) com foco no campo Título.
- **RF19 — Lembretes agendáveis por Notificação:** Permitir agendar dia e hora futuros (`DatePickerDialog` + `TimePickerDialog` + `AlarmManager` + `ReminderReceiver`) para disparar notificação do sistema (`NotificationChannel` + `BigTextStyle` + ícone monocromático da logo `ic_stat_ideario`); ao tocar na notificação, abrir diretamente os detalhes daquela ideia via `PendingIntent` + `TaskStackBuilder`.
- **RF20 — Modo Claro e Modo Escuro (Tema Nebulosa):** Adaptar automaticamente toda a interface ao tema do sistema Android (`values/` e `values-night/`) e oferecer botão de alternância manual entre **Nebulosa Cristal (Claro)** e **Nebulosa Neon (Escuro)**, persistindo a escolha em `SharedPreferences`.

---

## 6. Regras de Negócio (RN)

- **RN01 — Campos obrigatórios e sanitização:** Título, descrição e categoria são obrigatórios; espaços extras nas extremidades devem ser removidos (`trim()`) e entradas vazias rejeitadas com aviso claro.
- **RN02 — Bloqueio de edição de concluídas:** Ideias com status `Concluida` não podem ser editadas; o botão Editar permanece oculto e qualquer tentativa direta de edição é bloqueada com mensagem ao usuário.
- **RN03 — Ocultação padrão de arquivadas:** A listagem principal oculta ideias `Arquivada` quando o filtro de status está em *Ativas*, exibindo o contador de arquivadas disponíveis via filtro.
- **RN04 — Confirmação em ações críticas:** Arquivamento e exclusão exigem confirmação via `AlertDialog` antes de persistir a alteração.
- **RN05 — Consistência no ciclo de vida:** Dashboard e listagem recarregam os dados atualizados em `onResume()`.
- **RN06 — Integridade de arquivos de mídia:** Arquivos vazios (`length() == 0`, gerados quando o usuário cancela câmera/gravação) são descartados; ao cancelar o formulário ou excluir uma ideia, arquivos exclusivos (rascunho e áudio) são limpos automaticamente para evitar lixo no armazenamento.
- **RN07 — Controle de disparo pelo Giroscópio:** O sensor é registrado apenas em `onResume()` da `MainActivity` e desregistrado em `onPause()`, respeita cooldown mínimo de 3 segundos e não dispara se o usuário já estiver no formulário (`IdeaFormActivity`).
- **RN08 — Resiliência a falhas e permissões negadas:** Nenhuma falha de permissão, hardware ausente, arquivo corrompido ou falta de Internet pode fechar o aplicativo (crash); toda exceção prevista é capturada, registrada em log e comunicada ao usuário em linguagem clara.

---

## 7. Requisitos Não Funcionais (RNF)

### Plataforma, Arquitetura e Desempenho
- **RNF01 — Stack Android:** Java (JDK 11), Gradle Kotlin DSL (`*.gradle.kts`), Version Catalog (`libs.versions.toml`, AGP 9.4.1), `minSdk 23` (Android 6.0) e `targetSdk`/`compileSdk 37`.
- **RNF02 — Arquitetura preparada para evolução:** Camadas `model`, `dao`, `service`, `canvas`, `ui` e `utils`, mantendo compatibilidade de domínio com a API do Ideário Web para futura integração.
- **RNF03 — Operação Offline-First:** Todo o CRUD, busca/filtros, foto, vídeo, áudio e rascunho funcionam sem Internet; Internet é necessária apenas para tiles do mapa (`osmdroid`), geocodificação reversa e (futuramente) sincronização web.
- **RNF04 — Gestão de recursos e threads:** Fechamento garantido de `Cursor` em blocos `finally`, liberação de `MediaRecorder`/`MediaPlayer`/`VideoView` em `onStop`/`onDestroy`, desregistro de sensores/GPS em `onPause`, decodificação segura de `Bitmap` (evitando `OutOfMemoryError`), execução de chamadas HTTP e importação de mídia fora da *Main Thread* e respeito a `displayCutout()` em modo paisagem.
- **RNF05 — Compatibilidade de sensores:** Fallback automático do giroscópio para acelerômetro caso o aparelho não possua `TYPE_GYROSCOPE` (coberto por testes JUnit).

### Tratamento de Erros (Defensivo em Todas as Camadas)
- **RNF06 — Tratamento abrangente de exceções:**
    - **UI/Formulários:** validações inline (`setError` + `requestFocus`), proteção contra cliques duplicados, preservação de anexos em `onSaveInstanceState` e validação de extras vindos de `Intent`.
    - **Banco de Dados (DAO):** todos os métodos protegidos com `try/catch/finally`, retorno estruturado (`OperationResult<T>`) e logs técnicos via `Log.e` sem exibir stack traces ao usuário.
    - **Hardware, Mídia e Arquivos:** verificação de app de câmera para resolver `Intent`, captura de `IOException`, `SecurityException`, `IllegalStateException` e checagem de existência/tamanho dos arquivos antes de abrir.
    - **Rede/Internet:** timeouts explícitos (`connectTimeout`/`readTimeout` de 5s), checagem de status HTTP, tratamento de resposta vazia/JSON inválido e fallback exibindo coordenadas formatadas caso a geocodificação falhe.

### Segurança de Dados
- **RNF07 — Prevenção contra SQL Injection:** 100% das consultas, atualizações e exclusões no SQLite utilizam **parâmetros vinculados (`?` + `selectionArgs`)** e `ContentValues`, nunca concatenação direta de strings SQL com entrada do usuário.
- **RNF08 — Isolamento de dados e arquivos:** Banco armazenado no diretório interno privado do aplicativo e mídias salvas no armazenamento privado do app (`getExternalFilesDir(null)/media/`), sem exigir permissões amplas de leitura global de arquivos.
- **RNF09 — Compartilhamento seguro de URIs e componentes:** Uso exclusivo de `FileProvider` (`content://`) com `android:exported="false"` e `android:grantUriPermissions="true"`; todas as `Activities` secundárias e `ReminderReceiver` declarados com `android:exported="false"`.
- **RNF10 — Proteção em trânsito e de backup:** Comunicação externa via **HTTPS**; configuração explícita de `android:allowBackup="false"` para evitar extração indevida de dados locais; nenhuma credencial/segredo hardcoded.

### Qualidade, Testes e Portabilidade
- **RNF11 — Qualidade verificável e registro de testes:** Cada etapa concluída passa por bateria de testes documentada e o projeto completo por teste fim a fim registrado em `docs/qa/04_plano_e_registro_de_testes.md`.
- **RNF12 — Portabilidade de build:** Compilação limpa via `./gradlew clean test assembleDebug`, com `.gitignore` apropriado (sem `local.properties`, `build/` ou arquivos temporários do IDE).

---

## 8. Estratégia de Testes por Etapa e Testes Totais (Com Registro)

Para garantir qualidade de engenharia e rastreabilidade completa, o desenvolvimento seguiu um protocolo formal de testes:

1. **Testes Unitários (JUnit — `ENV-02`):** 15 testes automatizados em `IdeaFilterServiceTest` (10) e `GyroscopeHelperTest` (5) executados via `./gradlew test`.
2. **Testes por Etapa (Incrementais — `ENV-01` Samsung Galaxy S24 Ultra):** 45 casos de teste (`CT-E1` a `CT-E8`) cobrindo caminho feliz, rotação de tela, modo offline e permissões negadas.
3. **Teste Total Integrado (End-to-End — Pré-Entrega):** 3 baterias completas (`E2E-01`, `E2E-02` e `E2E-03`) validando toda a jornada multimídia, resiliência e build limpo.
4. Todos os resultados e defeitos encontrados/corrigidos (`BUG-01` a `BUG-04`) estão registrados em **`docs/qa/04_plano_e_registro_de_testes.md`**.

---

## 9. Matriz de Cobertura do Enunciado (Programação III)

| Critério do Enunciado / Projeto de Aula | RFs Relacionados | Como é atendido no Ideário Mobile |
|---|---|---|
| **Eventos e ligação XML ↔ Java** *(Calculadora)* | RF01, RF05, RF07 | Dashboard interativo, busca, filtros por `Spinner`, Dock de anexos e formulários validados |
| **Desenho em View customizada** *(SimplePaint)* | RF14 | `SketchActivity` + `SketchCanvasView` com `Path.quadTo`, 5 cores Nebulosa, 3 espessuras e export PNG |
| **SQLite + Model + DAO + ContextMenu** *(AppCadProdutos)* | RF02–RF09 | `DatabaseHelper`, `CategoryDao`, `IdeaDao`, `IdeaModel` (`Serializable`), `ListView` e `ContextMenu` |
| **Câmera (Foto + Vídeo) + `FileProvider` + Galeria** *(AppUseCamera)* | RF10, RF11, RF12 | Captura de foto (`.jpg`), gravação de vídeo (`.mp4`), galeria interna com miniaturas e `PickVisualMedia` |
| **Notificações + Canal + `PendingIntent`** *(LembreteInteligente)* | RF19 | `NotificationHelper` (`canal_lembretes`), `AlarmManager`, `ReminderReceiver`, ícone monocromático e `TaskStackBuilder` |
| **Mapas (`osmdroid`) + GPS** *(SmartWalk)* | RF15, RF17 | `LocationManager` capturando coordenadas + `IdeaMapActivity` com marcadores clicáveis |
| **Hardware: Câmera** | RF10, RF11, RF12 | Foto de referência (com EXIF) e vídeo curto anexados e reproduzíveis na ideia |
| **Hardware: Microfone** | RF13 | Gravador estilo WhatsApp (`MediaRecorder`) e reprodução com `SeekBar` (`MediaPlayer`) |
| **Hardware: GPS** | RF15, RF17 | Localização de onde cada insight nasceu + atualização automática de endereço offline→online |
| **Hardware: Giroscópio** | RF18 | Abertura rápida de **Nova Ideia** por gesto com vibração tátil e fallback para acelerômetro |
| **Hardware: Internet** | RF16, RF17 | Tiles OpenStreetMap (`osmdroid`) + consulta HTTPS Nominatim para nome do local |

---

> [!NOTE]
> Documento revisado e consolidado para a entrega da Release `v1.0.0` em `docs/01_concepcao_e_requisitos.md`.
