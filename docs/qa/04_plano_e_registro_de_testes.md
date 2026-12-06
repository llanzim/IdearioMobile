# 🧪 Plano e Registro de Testes — Ideário Mobile

**Projeto Individual — Programação III (Desenvolvimento Android)**  
**Instituição:** Universidade do Estado de Minas Gerais (UEMG) — Unidade Acadêmica de Passos  
**Curso:** Sistemas de Informação · 2º semestre de 2026  
**Autor:** Allan Luiz Filipe Oliveira  
**Professor Orientador:** Prof. Me. Eduardo Henrique Marques Ferreira  
**Versão do Documento:** 1.1 (Ambiente físico S24 Ultra + JUnit JVM, sem emulador)

---

## 1. Estratégia de Validação e Critérios de Aprovação

A qualidade do **Ideário Mobile** será validada em **quatro níveis complementares**, com registro obrigatório ao final de cada etapa de desenvolvimento e antes da entrega final no GitHub:

1. **Verificação de Build e Análise Estática:** `./gradlew assembleDebug` e `./gradlew lintDebug` sem erros bloqueantes.
2. **Testes Unitários Automatizados (`./gradlew test`):** cobertura em JUnit na JVM das regras puras de negócio (`IdeaFilterService`, validações `RN01`–`RN03`, estado de edição e filtros).
3. **Testes Manuais Incrementais por Etapa (Etapas 1 a 8):** execução guiada diretamente em **smartphone físico real** (via Depuração por Wi-Fi), validando **caminho feliz**, **erros/entradas inválidas** e **permissões negadas**.
4. **Teste Total Integrado (End-to-End):** validação completa de ponta a ponta no dispositivo físico antes do fechamento da versão `v1.0.0`.

### Legenda de Status
- `⬜ Pendente` — aguardando execução
- `✅ Passou` — comportamento idêntico ao esperado
- `❌ Falhou` — divergência encontrada (abrir registro na Seção 5)
- `🔁 Revalidado` — corrigido e aprovado em novo teste

### Ambientes de Teste Utilizados

| ID | Ambiente | Dispositivo / Runtime | Conexão | Sensores Físicos? |
|---|---|---|---|---|
| `ENV-01` | Smartphone Físico | Samsung Galaxy S24 Ultra | Depuração por Wi-Fi | Sim (Câmera, Mic, GPS, Giroscópio) |
| `ENV-02` | JVM Local (Gradle) | JUnit 4 (`./gradlew test`) | Notebook local | N/A (regras puras) |

---

## 2. Suite de Testes Unitários Automatizados (JUnit — `app/src/test/` · `ENV-02`)

| ID | Classe / Método Alvo | Cenário Testado | Resultado Esperado | Status | Data |
|---|---|---|---|:-:|:-:|
| `TU01` | `IdeaFilterService.validateInput` | Título vazio ou apenas espaços (`"   "`) | Retorna erro `"Título é obrigatório."` (`RN01`) | ✅ | 05/12/2026 |
| `TU02` | `IdeaFilterService.validateInput` | Descrição vazia ou apenas espaços | Retorna erro `"Descrição é obrigatória."` (`RN01`) | ✅ | 05/12/2026 |
| `TU03` | `IdeaFilterService.validateInput` | Categoria nula ou `<= 0` | Retorna erro `"Categoria é obrigatória."` (`RN01`) | ✅ | 05/12/2026 |
| `TU04` | `IdeaFilterService.validateInput` | Título, descrição e categoria válidos | Retorna `null` (válido) | ✅ | 05/12/2026 |
| `TU05` | `IdeaFilterService.isEditable` | Ideia com status `Concluida` | Retorna `false` (`RN02`) | ✅ | 05/12/2026 |
| `TU06` | `IdeaFilterService.isEditable` | Ideia com status `Ideia`, `Desenvolvendo` ou `Arquivada` | Retorna `true` | ✅ | 05/12/2026 |
| `TU07` | `IdeaFilterService.filter` | Filtro de status vazio com ideias arquivadas na lista | Oculta todas as `Arquivada` (`RN03`) | ✅ | 05/12/2026 |
| `TU08` | `IdeaFilterService.filter` | Filtro de status = `"Arquivada"` | Retorna somente ideias `Arquivada` | ✅ | 05/12/2026 |
| `TU09` | `IdeaFilterService.filter` | Busca case-insensitive (`"carona"`) + categoria + prioridade | Retorna apenas itens que atendem aos 3 critérios simultaneamente | ✅ | 05/12/2026 |
| `TU10` | `IdeaModel.hasLocation` | Latitude/longitude nulas vs. preenchidas | Retorna `false` se algum for nulo; `true` se ambos presentes | ✅ | 05/12/2026 |

---

## 3. Registro de Testes por Etapa (Incrementais)

### Etapa 1 — Estrutura Base, Tema Nebulosa (Claro/Escuro) e Logo Cristal Branco
*Critério de saída: projeto compila limpo, logo adaptativa exibida corretamente e alternância Claro/Escuro funcionando e persistida.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E1.01` | RNF01, RNF12 | Executar build e rodar o app no aparelho | Compila e abre sem erros | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E1.02` | Seção 3 | Instalar app e conferir ícone na tela inicial | Logo *Cristal Branco* centralizada sem cortes | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E1.03` | RF20 | Alternar entre Modo Claro (*Nebulosa Cristal*) e Modo Escuro (*Nebulosa Neon*) | Interface adapta cores (`values/` vs `values-night/`) corretamente | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E1.04` | RF20 | Fechar completamente o app e reabrir após trocar o tema | Preferência salva em `SharedPreferences` mantida | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E1.05` | RNF09 | Conferir `AndroidManifest.xml` (Activities e `FileProvider`) | Apenas `MainActivity` `exported="true"`; `allowBackup="false"` | Revisão | ✅ | 05/12/2026 | Verificado no Manifest |

---

### Etapa 2 — Banco SQLite, Model, DAO e Seed das 10 Categorias
*Critério de saída: banco criado com integridade referencial, 10 categorias únicas, CRUD seguro e sem vazamento de `Cursor`.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E2.01` | RF02 | Abrir app pela 1ª vez e fechar/reabrir 3 vezes | Exatamente 10 categorias cadastradas, sem duplicação | `ENV-01` | ✅ | 05/12/2026 | 10 categorias confirmadas no S24 Ultra |
| `CT-E2.02` | RF03, RF07 | Inserir, listar, buscar por ID e alterar ideia via DAO | Dados e datas (`created_at`, `updated_at`) gravados corretamente | `ENV-01` | ✅ | 05/12/2026 | CRUD e datas aprovados |
| `CT-E2.03` | RNF07 | Cadastrar título com aspas/SQL (`"Teste' OR '1'='1; DROP TABLE idea;--"`) | Texto salvo literalmente sem quebrar query ou tabela | `ENV-01` | ✅ | 05/12/2026 | SQL parametrizado validado |
| `CT-E2.04` | RNF06 | Tentar buscar/excluir ID inexistente (`id = 99999`) | Retorna nulo/erro controlado sem crash | `ENV-01` | ✅ | 05/12/2026 | Sem crash |
| `CT-E2.05` | RF08, RF09 | Arquivar e excluir ideia pelo DAO | Status muda para `Arquivada`; exclusão remove registro do banco | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |

---

### Etapa 3 — Dashboard, Listagem, Busca, Filtros, Detalhes e Formulário
*Critério de saída: todo o núcleo funcional do Ideário Web funcionando no Android com validações, confirmações e ciclo de vida `onResume()`.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E3.01` | RF01, RN05 | Cadastrar nova ideia e voltar ao Dashboard | Contadores (Total/Desenvolvendo/Concluídas/Alta) e *Últimas ideias* atualizam no `onResume()` | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (ajuste visual de rótulo KPI) |
| `CT-E3.02` | RN01 | Tentar salvar formulário com título ou descrição vazios/espaços | Exibe `setError()`, foca o campo e impede salvamento | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E3.03` | RF05 | Filtrar simultaneamente por texto + categoria + status + prioridade | Lista exibe somente itens compatíveis; exibe estado vazio se zero | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E3.04` | RF08, RN03, RN04 | Arquivar ideia com confirmação | `AlertDialog` solicita confirmação; ideia some da lista padrão e incrementa aviso de arquivadas | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E3.05` | RF05, RN03 | Selecionar filtro `Status = Arquivada` | Ideias arquivadas aparecem na listagem | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E3.06` | RF07, RN02 | Marcar ideia como `Concluida` e abrir na Lista e nos Detalhes | Botão **Editar** oculto; tentativa direta bloqueada com aviso | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E3.07` | RF09, RN04 | Excluir ideia pelo `ContextMenu` (toque longo) e pela tela de Detalhes | Pede confirmação em `AlertDialog`, remove do banco e atualiza lista | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E3.08` | RF06 | Abrir Detalhes de uma ideia existente | Exibe todos os campos + data formatada `dd/MM/yyyy HH:mm` | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |

---

### Etapa 4 — Câmera (Foto + Vídeo), `FileProvider` e Galeria Interna
*Critério de saída: captura e exibição de foto e vídeo via `FileProvider`, galeria funcional e zero crash em cancelamento ou permissão negada.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E4.01` | RN08 | Negar permissão `CAMERA` ao tocar em Tirar Foto / Gravar Vídeo | Exibe `Toast` explicativo; app continua funcionando normalmente | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E4.02` | RF10 | Conceder `CAMERA`, tirar foto e salvar ideia | Arquivo `PHOTO_*.jpg` salvo em `media/`; miniatura exibida no Formulário e nos Detalhes | `ENV-01` | ✅ | 05/12/2026 | Revalidado após BUG-01 e BUG-02 |
| `CT-E4.03` | RF11 | Gravar vídeo curto (5–10s), salvar ideia e reproduzir nos Detalhes | Arquivo `VIDEO_*.mp4` salvo em `media/`; `VideoView` reproduz com controles | `ENV-01` | ✅ | 05/12/2026 | Revalidado após BUG-01 |
| `CT-E4.04` | RN06 | Abrir câmera (foto ou vídeo) e pressionar **Voltar/Cancelar** sem gravar | Arquivo vazio (`length == 0`) descartado e não aparece na galeria | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E4.05` | RF12 | Abrir `MediaGalleryActivity` e selecionar foto/vídeo anterior | Lista mídias válidas (mais recentes primeiro) e vincula o item escolhido à ideia | `ENV-01` | ✅ | 05/12/2026 | Evoluído com miniaturas reais de foto/vídeo |
| `CT-E4.06` | RNF04, RNF06 | Remover arquivo `.jpg`/`.mp4` e abrir Detalhes da ideia | App detecta arquivo ausente e exibe aviso suave sem crash | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra via Device Explorer |

---

### Etapa 5 — Microfone (Nota de Voz)
*Critério de saída: gravação `.m4a` e reprodução com `MediaPlayer` estáveis, com liberação correta de recursos.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E5.01` | RN08 | Negar permissão `RECORD_AUDIO` ao tocar em Gravar Voz | Exibe `Toast` amigável sem crash | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E5.02` | RF13 | Gravar nota de voz (5–15s), parar e salvar ideia | Arquivo `AUDIO_*.m4a` criado e vinculado; indicador `🎙️` aparece no card | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E5.03` | RF13 | Reproduzir, pausar e retomar áudio nos Detalhes | Áudio toca limpo com atualização de estado/progresso | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (SeekBar + tempo) |
| `CT-E5.04` | RNF04 | Sair da tela (`Back` ou `Home`) durante gravação ou reprodução | `MediaRecorder`/`MediaPlayer` interrompidos e liberados sem travar microfone | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E5.05` | RN06 | Excluir ideia com nota de voz anexada | Registro e arquivo `.m4a` exclusivo removidos | `ENV-01` | ✅ | 05/12/2026 | Revalidado após BUG-03 via Device Explorer |

---

### Etapa 6 — Quadro de Rascunho Livre (`SketchCanvasView`)
*Critério de saída: desenho multi-cores fluido, export PNG salvo corretamente e visível em Claro e Escuro.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E6.01` | RF14 | Desenhar traço em Ciano, trocar para Violeta e depois Rosa | Todos os traços anteriores permanecem intactos com suas respectivas cores | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (paleta 5 cores + espessura) |
| `CT-E6.02` | RF14 | Usar **Desfazer** e **Limpar** no `SketchCanvasView` | Desfazer remove apenas o último traço; Limpar zera todo o quadro | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E6.03` | RF14 | Salvar rascunho PNG, salvar ideia e abrir Detalhes (Modo Claro e Escuro) | `SKETCH_*.png` salvo em `media/` e exibido com fundo branco legível nos dois temas | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (Claro e Escuro) |
| `CT-E6.04` | RN06 | Excluir ideia com rascunho anexado | Arquivo `.png` exclusivo removido | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra via Device Explorer |

---

### Etapa 7 — GPS, Internet (Nominatim HTTPS) e Mapa de Ideias (`osmdroid`)
*Critério de saída: captura de coordenadas, nome de local via HTTPS, fallback offline e marcadores clicáveis no mapa.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E7.01` | RN08 | Negar permissão de localização | Exibe aviso amigável; permite salvar ideia sem GPS | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E7.02` | RF15, RF16 | Capturar GPS com Internet ativa | Salva `latitude`/`longitude` e preenche `location_name` (bairro/cidade via HTTPS) sem travar a UI | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (Nominatim HTTPS) |
| `CT-E7.03` | RNF03, RNF06 | Capturar GPS em **Modo Avião** (sem Internet) | Salva coordenadas com fallback textual (`lat, lng`) e aviso de offline, sem crash | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E7.04` | RF17 | Abrir `IdeaMapActivity` com 2+ ideias geolocalizadas | Exibe tiles OpenStreetMap e marcadores clicáveis; toque no pino abre `IdeaDetailActivity` | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (`osmdroid`) |
| `CT-E7.05` | RF17 | Abrir mapa a partir do botão **Ver no mapa** nos Detalhes de uma ideia | Mapa abre já centralizado na coordenada daquela ideia | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E7.06` | RNF04 | Minimizar app estando no mapa/captura GPS | `LocationManager.removeUpdates()` chamado em `onPause()` (ícone de GPS apaga) | `ENV-01` | ✅ | 05/12/2026 | Confirmado no S24 Ultra (GPS encerrou ao minimizar) |

---

### Etapa 8 — Giroscópio (*Ideia Instantânea*) e Notificações (`PendingIntent`)
*Critério de saída: gesto no giroscópio abre cadastro instantâneo com cooldown controlado; notificação abre detalhes corretamente no Android 13+.*

| ID | Requisito | Cenário de Teste | Resultado Esperado | Amb. | Status | Data | Obs. |
|---|---|---|---|---|:-:|:-:|---|
| `CT-E8.01` | RF18 | No Dashboard, girar/agitar o S24 Ultra | Abre `IdeaFormActivity` em modo *Ideia Instantânea* com banner e foco no título | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (com vibração suave de 55ms) |
| `CT-E8.02` | RN07 | Agitar continuamente durante 5 segundos | Cooldown de 3s evita abertura de múltiplas telas empilhadas; não dispara já estando no formulário | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (apenas 1 tela aberta) |
| `CT-E8.03` | RNF05 | Validar lógica de fallback para acelerômetro (`TYPE_ACCELEROMETER`) | Quando giroscópio indisponível, `GyroscopeHelper` seleciona acelerômetro automaticamente | `ENV-02` | ✅ | 05/12/2026 | 5/5 testes verdes em `GyroscopeHelperTest` |
| `CT-E8.04` | RF19, RN08 | Negar `POST_NOTIFICATIONS` ao tocar em **Lembrar** | Exibe aviso amigável sem crash | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra |
| `CT-E8.05` | RF19 | Conceder `POST_NOTIFICATIONS` e agendar/enviar **Lembrete** nos Detalhes | Notificação aparece no canal `canal_lembretes` com ícone monocromático da logo, título e descrição (`BigTextStyle`) | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra + agendamento com `AlarmManager` e `ReminderReceiver` |
| `CT-E8.06` | RF19 | Fechar o app e tocar na notificação na barra do Android | App reabre diretamente na `IdeaDetailActivity` da ideia correta e o botão Voltar retorna ao app | `ENV-01` | ✅ | 05/12/2026 | Aprovado no S24 Ultra (`TaskStackBuilder`) |

---

## 4. Teste Total Integrado (End-to-End — Pré-Entrega)

Executado **após todas as 8 etapas concluídas**, validando o aplicativo inteiro no S24 Ultra:

| ID | Roteiro Integrado (End-to-End) | Resultado Esperado | Amb. | Status | Data |
|---|---|---|---|:-:|:-:|
| `E2E-01` | **Jornada Completa Multimídia:** Alternar para Modo Escuro → girar S24 Ultra (*Ideia Instantânea* com vibração) → preencher dados → anexar Foto (câmera/galeria do aparelho) + Vídeo + Voz (segurar/arrastar para travar) + Rascunho + GPS → Salvar → conferir Dashboard → abrir pelo Mapa → agendar Lembrete → fechar app → abrir pela Notificação → reproduzir Vídeo e Voz → editar status para `Concluida` → confirmar bloqueio de edição → arquivar → filtrar arquivadas → excluir e validar limpeza | Fluxo inteiro concluído sem erros, travamentos ou inconsistência visual em ambos os temas | `ENV-01` | ✅ | 05/12/2026 |
| `E2E-02` | **Resiliência e Ciclo de Vida:** Ativar Modo Avião + negar permissões + rotacionar a tela em todas as 7 Activities (revalidado após `BUG-04` de `displayCutout`) + minimizar e retomar o app | Zero crashes, dados preservados, fallbacks claros e funcionamento offline garantido | `ENV-01` | ✅ | 05/12/2026 |
| `E2E-03` | **Auditoria Final de Segurança e Entrega:** Rodar `.\gradlew clean test assembleDebug` (39 tasks, `BUILD SUCCESSFUL`) + revisar `git status` (sem `local.properties`/`build/`/`.idea` local) + conferir 100% SQL parametrizado, HTTPS, `FileProvider` e `allowBackup="false"` | 100% dos testes JUnit verdes (`15/15`), APK de debug gerado e repositório pronto para entrega | `ENV-02` | ✅ | 05/12/2026 |

---

## 5. Registro de Defeitos Encontrados e Correções (Bug Log)

> Preencher sempre que qualquer caso de teste acima receber status `❌ Falhou`.

| ID Bug | Etapa / Caso | Descrição do Defeito | Causa Raiz | Correção Aplicada | Commit / Data | Revalidado? |
|---|---|---|---|---|---|:-:|
| `BUG-01` | Etapa 4 / `CT-E4.02`, `CT-E4.03` | Ao rotacionar a tela durante o preenchimento do formulário (`IdeaFormActivity`), a foto e o vídeo recém-capturados sumiam antes de salvar | Recriação da `Activity` sem persistência dos caminhos de mídia em `Bundle` | Implementado `onSaveInstanceState` e restauração de `currentPhotoPath`, `currentVideoPath` e caminhos pendentes no `onCreate` | Etapa 4 (`05/12/2026`) | ✅ |
| `BUG-02` | Etapa 4 / `CT-E4.02` | Prévia da foto no formulário aparecia rotacionada em 90° no Galaxy S24 Ultra | `BitmapFactory.decodeFile` não aplicava a tag de orientação EXIF da câmera | Adicionada leitura de `ExifInterface.TAG_ORIENTATION` e rotação automática em `MediaFileHelper.decodeSampledBitmap` | Etapa 4 (`05/12/2026`) | ✅ |
| `BUG-03` | Etapa 5 / `CT-E5.05` | Arquivos `AUDIO_*.m4a` gravados e descartados/cancelados no formulário antes de salvar permaneciam órfãos em `media/` | `IdeaFormActivity` só removia a referência em memória ao cancelar ou regravar áudio | Adicionado controle `sessionAudioPaths` em `IdeaFormActivity` para excluir arquivos de áudio não vinculados ao cancelar (`isFinishing()`) ou substituir ao salvar | Etapa 5 (`05/12/2026`) | ✅ |
| `BUG-04` | Fechamento / `E2E-02` | Ao rotacionar o aparelho para modo paisagem, o conteúdo lateral encostava no recorte (notch) da câmera frontal no S24 Ultra | `WindowInsetsCompat.Type.systemBars()` não inclui `displayCutout()` em paisagem | Atualizado o listener de insets nas 7 `Activities` para `systemBars() \| displayCutout()` | Fechamento (`05/12/2026`) | ✅ |

---

## 6. Resumo Consolidado da Entrega (Preencher no Encerramento)

- **Total de Testes Unitários (JUnit):** `15 / 15` aprovados ✅ *(10 `IdeaFilterServiceTest` + 5 `GyroscopeHelperTest`)*
- **Total de Casos por Etapa (CT-E1 a CT-E8):** `45 / 45` aprovados *(Todas as 8 etapas concluídas ✅)*
- **Total de Testes Integrados (E2E):** `3 / 3` aprovados ✅
- **Bugs abertos:** `0` *(4 encontrados e corrigidos durante a execução dos testes)*
- **Status final da Release `v1.0.0`:** ✅ Aprovada e pronta para entrega

> [!NOTE]
> Este documento corresponde a `docs/qa/04_plano_e_registro_de_testes.md` no repositório do projeto e registra todas as evidências de validação da Release `v1.0.0`.
