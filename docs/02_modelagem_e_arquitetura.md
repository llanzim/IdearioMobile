# 🏗️ Modelagem e Arquitetura — Ideário Mobile

**Projeto Individual — Programação III (Desenvolvimento Android)**  
**Instituição:** Universidade do Estado de Minas Gerais (UEMG) — Unidade Acadêmica de Passos  
**Curso:** Sistemas de Informação · 2º semestre de 2026  
**Autor:** Allan Luiz Filipe Oliveira  
**Professor Orientador:** Prof. Me. Eduardo Henrique Marques Ferreira  
**Versão do Documento:** 1.1 (Nomenclatura técnica padronizada em inglês)

---

## 1. Visão Arquitetural em Camadas

O **Ideário Mobile** adota uma arquitetura **modular em camadas inspirada no padrão Model + DAO da disciplina**, utilizando nomenclatura técnica em inglês para pacotes, classes, métodos, banco e recursos XML (mantendo textos de interface em português via `strings.xml`).

```mermaid
flowchart TD
    subgraph UI["Presentation Layer (ui/ + canvas/)"]
        MAIN["MainActivity (Dashboard)"]
        LISTA["IdeaListActivity"]
        DET["IdeaDetailActivity"]
        FORM["IdeaFormActivity"]
        RASC["SketchActivity + SketchCanvasView"]
        MIDIA["MediaGalleryActivity"]
        MAPA["IdeaMapActivity (osmdroid)"]
    end

    subgraph BIZ["Domain Rules & Helpers (service/ + utils/)"]
        FILTRO["IdeaFilterService (JUnit)"]
        TEMA["ThemeHelper (Light/Dark)"]
        GIRO["GyroscopeHelper (Instant Idea)"]
        NOTIF["NotificationHelper (PendingIntent)"]
        GEO["GeocodingHelper (HTTPS Nominatim)"]
        FILE["MediaFileHelper (FileProvider)"]
    end

    subgraph DATA["Data Layer (model/ + dao/)"]
        MODEL["IdeaModel / CategoryModel"]
        CDAO["CategoryDao"]
        IDAO["IdeaDao"]
        DBH["DatabaseHelper (SQLiteOpenHelper)"]
    end

    subgraph INFRA["Storage & External Services"]
        SQLITE[("SQLite ideario.db")]
        FS["Private App Files (media/)"]
        OSM["OpenStreetMap / Nominatim (HTTPS)"]
        WEB["Post-v1.0 Backlog: Ideario Web API"]
    end

    UI --> BIZ
    UI --> DATA
    IDAO --> DBH
    CDAO --> DBH
    DBH --> SQLITE
    FILE --> FS
    GEO --> OSM
    MAPA --> OSM
    IDAO -. "Prepared via sync_status / remote_id" .-> WEB
```

### Estrutura de Pacotes (`br.edu.uemg.ideariomobile`)

```text
app/src/main/java/br/edu/uemg/ideariomobile/
├── model/
│   ├── CategoryModel.java        # Entidade Category (Serializable)
│   ├── IdeaModel.java            # Entidade Idea + anexos + sync (Serializable)
│   ├── Priority.java             # Constantes (Baixa, Media, Alta)
│   ├── IdeaStatus.java           # Constantes (Ideia, Desenvolvendo, Concluida, Arquivada)
│   └── OperationResult.java      # Envelope padronizado de sucesso/erro amigável
├── dao/
│   ├── DatabaseHelper.java       # SQLiteOpenHelper (DDL, PRAGMA FK, seed 10 categorias)
│   ├── CategoryDao.java          # Consultas parametrizadas de categorias
│   └── IdeaDao.java              # CRUD, arquivamento, métricas Dashboard e filtros SQL
├── service/
│   └── IdeaFilterService.java    # Regras puras (RN01–RN03, filtros) cobertas por JUnit
├── canvas/
│   ├── BrushStyle.java           # Fábrica de Paint (paleta Nebulosa)
│   ├── StrokePath.java           # Par Path + Paint para múltiplos traços
│   └── SketchCanvasView.java     # View customizada (Path.quadTo + export PNG)
├── utils/
│   ├── ThemeHelper.java          # Alternância Claro/Escuro (SharedPreferences + AppCompatDelegate)
│   ├── GyroscopeHelper.java      # TYPE_GYROSCOPE + fallback ACCELEROMETER + cooldown
│   ├── NotificationHelper.java   # NotificationChannel + BigTextStyle + PendingIntent
│   ├── GeocodingHelper.java      # Consulta HTTPS Nominatim fora da Main Thread
│   ├── MediaFileHelper.java      # FileProvider, criação/limpeza segura de mídia e Bitmap
│   └── PermissionHelper.java     # Verificação centralizada de permissões por SDK
└── ui/
    ├── MainActivity.java         # Dashboard + Giroscópio (Ideia Instantânea) + toggle tema
    ├── IdeaListActivity.java     # Busca, filtros, ListView + ContextMenu
    ├── IdeaAdapter.java          # Adapter customizado com badges e ícones de anexos
    ├── IdeaDetailActivity.java   # Ficha completa + Foto + VideoView + Audio + Mapa + Lembrete
    ├── IdeaFormActivity.java     # Cadastro/Edição + Modo Ideia Instantânea + 5 capturas
    ├── SketchActivity.java       # Tela do Quadro de Rascunho (SketchCanvasView)
    ├── MediaGalleryActivity.java # Galeria interna (.jpg e .mp4 válidos)
    └── IdeaMapActivity.java      # Mapa interativo osmdroid com marcadores clicáveis
```

---

## 2. Modelagem de Dados (SQLite — `ideario.db`)

Evolução do modelo relacional original de `banco/ideario.sql` para SQLite com colunas técnicas em inglês e mapeamento direto para futura integração com a API Web.

### 2.1 Diagrama Entidade-Relacionamento (DER)

```mermaid
erDiagram
    CATEGORY ||--o{ IDEA : "classifies (1:N)"

    CATEGORY {
        INTEGER id PK "AUTOINCREMENT"
        TEXT name UK "NOT NULL (50)"
    }

    IDEA {
        INTEGER id PK "AUTOINCREMENT"
        TEXT title "NOT NULL (120)"
        TEXT description "NOT NULL"
        TEXT priority "CHECK Baixa|Media|Alta"
        TEXT status "CHECK Ideia|Desenvolvendo|Concluida|Arquivada"
        INTEGER category_id FK "NOT NULL -> category.id"
        TEXT created_at "ISO-8601 NOT NULL"
        TEXT updated_at "ISO-8601 NOT NULL"
        TEXT photo_path "Optional (.jpg)"
        TEXT video_path "Optional (.mp4)"
        TEXT sketch_path "Optional (.png)"
        TEXT audio_path "Optional (.m4a)"
        REAL latitude "Optional (GPS)"
        REAL longitude "Optional (GPS)"
        TEXT location_name "Optional (Nominatim)"
        INTEGER remote_id "Optional (Web sync prep)"
        TEXT sync_status "LOCAL|PENDING|SYNCED"
    }
```

### 2.2 Script DDL e Seed SQLite (`docs/db/ideario_sqlite.sql`)

```sql
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS category (
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT    NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS idea (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    title         TEXT    NOT NULL,
    description   TEXT    NOT NULL,
    priority      TEXT    NOT NULL CHECK (priority IN ('Baixa', 'Media', 'Alta')),
    status        TEXT    NOT NULL CHECK (status IN ('Ideia', 'Desenvolvendo', 'Concluida', 'Arquivada')),
    category_id   INTEGER NOT NULL,
    created_at    TEXT    NOT NULL,
    updated_at    TEXT    NOT NULL,
    photo_path    TEXT,
    video_path    TEXT,
    sketch_path   TEXT,
    audio_path    TEXT,
    latitude      REAL,
    longitude     REAL,
    location_name TEXT,
    remote_id     INTEGER,
    sync_status   TEXT    NOT NULL DEFAULT 'LOCAL'
                  CHECK (sync_status IN ('LOCAL', 'PENDING', 'SYNCED')),
    FOREIGN KEY (category_id) REFERENCES category(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_idea_category   ON idea(category_id);
CREATE INDEX IF NOT EXISTS idx_idea_status     ON idea(status);
CREATE INDEX IF NOT EXISTS idx_idea_created_at ON idea(created_at DESC);

-- Seed automático das 10 categorias padrão (compatíveis com o Ideário Web)
INSERT OR IGNORE INTO category (name) VALUES
    ('Negócios'),
    ('Tecnologia'),
    ('Estudos'),
    ('Criatividade'),
    ('Pessoal'),
    ('Finanças'),
    ('Saúde e Bem-estar'),
    ('Viagens e Lazer'),
    ('Social'),
    ('Outros');
```

> [!NOTE]
> No `DatabaseHelper`, o método `onConfigure(SQLiteDatabase db)` chamará `db.setForeignKeyConstraintsEnabled(true)` para garantir integridade referencial em toda conexão aberta. Em `onUpgrade`, novas versões aplicarão migrações incrementais (`ALTER TABLE`) sem apagar dados do usuário.

---

## 3. Diagrama de Classes Principais

```mermaid
classDiagram
    class CategoryModel {
        -long id
        -String name
        +toString() String
    }

    class IdeaModel {
        -long id
        -String title
        -String description
        -String priority
        -String status
        -long categoryId
        -String categoryName
        -String createdAt
        -String updatedAt
        -String photoPath
        -String videoPath
        -String sketchPath
        -String audioPath
        -Double latitude
        -Double longitude
        -String locationName
        -Long remoteId
        -String syncStatus
        +isEditable() boolean
        +hasLocation() boolean
    }

    class DatabaseHelper {
        -String DB_NAME
        -int DB_VERSION
        +onConfigure(SQLiteDatabase)
        +onCreate(SQLiteDatabase)
        +onUpgrade(SQLiteDatabase, int, int)
    }

    class IdeaDao {
        +insert(IdeaModel) OperationResult~Long~
        +update(IdeaModel) OperationResult~Boolean~
        +archive(long) OperationResult~Boolean~
        +delete(long) OperationResult~Boolean~
        +findById(long) IdeaModel
        +findAll() List~IdeaModel~
        +findWithLocation() List~IdeaModel~
    }

    class CategoryDao {
        +findAll() List~CategoryModel~
        +findById(long) CategoryModel
    }

    class IdeaFilterService {
        +filter(List~IdeaModel~, String, Long, String, String) List~IdeaModel~
        +validateInput(String, String, Long) String
        +isEditable(IdeaModel) boolean
        +countArchived(List~IdeaModel~) int
    }

    class SketchCanvasView {
        -List~StrokePath~ strokes
        -StrokePath currentStroke
        +setStrokeColor(int)
        +clearCanvas()
        +undoLastStroke()
        +exportBitmap() Bitmap
    }

    class GyroscopeHelper {
        +start()
        +stop()
        +onSensorChanged(SensorEvent)
    }

    class NotificationHelper {
        +createChannel(Context)
        +sendReminder(Context, IdeaModel)
    }

    IdeaModel --> CategoryModel : categoryId
    IdeaDao --> DatabaseHelper
    CategoryDao --> DatabaseHelper
    IdeaDao ..> IdeaModel
    CategoryDao ..> CategoryModel
    IdeaFilterService ..> IdeaModel
```

---

## 4. Navegação entre Telas e Contratos de `Intent`

```mermaid
flowchart TD
    MAIN["MainActivity (Dashboard)"]
    LISTA["IdeaListActivity (Minhas Ideias)"]
    DET["IdeaDetailActivity (Detalhes)"]
    FORM["IdeaFormActivity (Nova / Editar)"]
    RASC["SketchActivity (SketchCanvasView)"]
    MIDIA["MediaGalleryActivity (Galeria)"]
    MAPA["IdeaMapActivity (osmdroid)"]
    NOTIF["System Notification (PendingIntent)"]

    MAIN -->|"BottomNav / Ver todas / KPI"| LISTA
    MAIN -->|"Button + Nova"| FORM
    MAIN -->|"Gyroscope (EXTRA_INSTANT_MODE=true)"| FORM
    MAIN -->|"Tap Recent Idea (EXTRA_IDEA_ID)"| DET
    MAIN -->|"BottomNav Mapa"| MAPA

    LISTA -->|"Button + Nova"| FORM
    LISTA -->|"Tap Item (EXTRA_IDEA_ID)"| DET
    LISTA -->|"Edit if != Concluida (EXTRA_IDEA_ID)"| FORM

    DET -->|"Edit if != Concluida"| FORM
    DET -->|"View on Map (EXTRA_FOCUS_IDEA_ID)"| MAPA

    FORM -->|"ActivityResult: Sketch"| RASC
    FORM -->|"ActivityResult: Gallery"| MIDIA
    FORM -->|"ACTION_IMAGE_CAPTURE / ACTION_VIDEO_CAPTURE"| FORM

    MAPA -->|"Tap Marker (EXTRA_IDEA_ID)"| DET
    NOTIF -->|"PendingIntent + TaskStackBuilder"| DET
```

### Tabela de Contratos de `Intent`

| Origem → Destino | Extra / Constante | Tipo | Finalidade |
|---|---|---|---|
| Qualquer tela → `IdeaDetailActivity` | `EXTRA_IDEA_ID` | `long` | Carrega a ideia atualizada direto do SQLite (evita objeto obsoleto ou nulo). |
| `MainActivity` (Giroscópio) → `IdeaFormActivity` | `EXTRA_INSTANT_MODE` | `boolean` | Abre em modo *Ideia Instantânea* (banner ativo + foco automático no título). |
| `IdeaList` / `IdeaDetail` → `IdeaFormActivity` | `EXTRA_IDEA_ID` | `long` | Carrega ideia para edição (validando `RN02`: bloqueia se `Concluida`). |
| `IdeaFormActivity` → `SketchActivity` | `EXTRA_CURRENT_SKETCH` | `String` | Opcional: carrega rascunho prévio; devolve `EXTRA_SKETCH_PATH` via `ActivityResultLauncher`. |
| `IdeaFormActivity` → `MediaGalleryActivity` | `EXTRA_MEDIA_TYPE` | `String` (`PHOTO` / `VIDEO`) | Lista `.jpg` ou `.mp4` válidos e devolve `EXTRA_SELECTED_MEDIA_PATH`. |
| `IdeaDetailActivity` → `IdeaMapActivity` | `EXTRA_FOCUS_IDEA_ID` | `long` | Centraliza o mapa diretamente no marcador daquela ideia. |
| Notificação → `IdeaDetailActivity` | `EXTRA_IDEA_ID` | `long` | Via `PendingIntent` (`FLAG_IMMUTABLE | FLAG_UPDATE_CURRENT`) + `TaskStackBuilder` para que o botão Voltar retorne ao app. |

---

## 5. Armazenamento de Arquivos e `FileProvider`

Todos os arquivos gerados pelo usuário ficam isolados no diretório privado externo do app (`getExternalFilesDir(null)/media/`), sem precisar de permissões globais de armazenamento:

| Mídia | Padrão de Nome | Formato | Origem |
|---|---|---|---|
| Foto | `PHOTO_yyyyMMdd_HHmmss.jpg` | JPEG | `MediaStore.ACTION_IMAGE_CAPTURE` + `FileProvider` |
| Vídeo | `VIDEO_yyyyMMdd_HHmmss.mp4` | MP4 | `MediaStore.ACTION_VIDEO_CAPTURE` + `FileProvider` |
| Nota de voz | `AUDIO_yyyyMMdd_HHmmss.m4a` | MPEG-4 / AAC | `MediaRecorder` |
| Rascunho | `SKETCH_yyyyMMdd_HHmmss.png` | PNG | `SketchCanvasView.exportBitmap()` |

**Configuração de `res/xml/file_paths.xml`:**
```xml
<?xml version="1.0" encoding="utf-8"?>
<paths xmlns:android="http://schemas.android.com/apk/res/android">
    <external-files-path name="media" path="media/" />
</paths>
```

**Declaração segura no `AndroidManifest.xml`:**
- `<provider android:name="androidx.core.content.FileProvider" android:authorities="${applicationId}.fileprovider" android:exported="false" android:grantUriPermissions="true"> ... </provider>`
- Todas as `Activities` secundárias declaradas com `android:exported="false"`; somente `MainActivity` possui `android:exported="true"` (`LAUNCHER`).

---

## 6. Matriz de Permissões, Sensores e Fallbacks

| Permissão / Recurso | Quando é Solicitada | Gestão de Ciclo de Vida | Fallback se Negada ou Hardware Ausente |
|---|---|---|---|
| `CAMERA` | Ao tocar em **Tirar foto** ou **Gravar vídeo** | Uso via app nativo da câmera (`ActivityResultLauncher`) | Exibe `Toast` explicativo; o usuário ainda pode anexar mídia já salva ou usar texto/voz/canvas. |
| `RECORD_AUDIO` | Ao tocar em **Gravar voz** | `MediaRecorder`/`MediaPlayer` liberados em `onStop()` e `onDestroy()` | Exibe `Toast` explicativo e desativa apenas a gravação sem afetar a reprodução ou demais campos. |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Ao tocar em **Capturar GPS** ou abrir **Mapa** (para posição atual) | `LocationManager.removeUpdates()` obrigatório em `onPause()` | Exibe aviso amigável; a ideia é salva normalmente sem coordenadas e o Mapa continua mostrando ideias já geolocalizadas. |
| `POST_NOTIFICATIONS` *(API 33+)* | Ao tocar em **Lembrar** pela primeira vez no Android 13+ | Checagem `Build.VERSION.SDK_INT >= 33` + callback de permissão | Exibe aviso informando que notificações estão desativadas nas configurações, sem crash. |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Permissão normal (declarada no Manifest) | Chamadas Nominatim executadas em `ExecutorService` (fora da Main Thread) com timeout de 5s | Sem Internet: salva as coordenadas `lat, lng` como texto do local; `osmdroid` usa cache local se disponível e avisa sobre ausência de conexão. |
| **Giroscópio** (`TYPE_GYROSCOPE`) | Sem permissão especial | Registrado em `onResume()` da `MainActivity` e removido em `onPause()`; cooldown de 3s | Se `getDefaultSensor(TYPE_GYROSCOPE) == null`, usa automaticamente `TYPE_ACCELEROMETER` (detecção de sacudida); se ambos ausentes, o banner permite acionar *Ideia Instantânea* por toque. |

---

## 7. Segurança de Dados e Tratamento Defensivo de Erros

### 7.1 Segurança Aplicada
1. **Zero SQL Injection:** 100% das operações no `IdeaDao` e `CategoryDao` utilizam `ContentValues` e placeholders `?` com `selectionArgs`.
2. **Isolamento de dados:** banco SQLite no armazenamento interno privado + `android:allowBackup="false"`.
3. **URIs seguras:** compartilhamento de foto/vídeo somente via `FileProvider` (`content://`) com flags temporárias de leitura/escrita.
4. **Tráfego protegido:** requisições de mapa (`osmdroid`) e geocodificação (Nominatim) exclusivamente em **HTTPS** (sem `usesCleartextTraffic="true"`).
5. **Validação de fronteira:** toda `Activity` valida se `EXTRA_IDEA_ID > 0` e se o registro existe no banco antes de renderizar; caso contrário, informa erro e chama `finish()`.

### 7.2 Padrão de Tratamento de Erros
- **Camada DAO:** retorna `OperationResult<T>` (`success`, `data`, `userMessage`), captura `SQLException` / `Exception`, registra `Log.e(TAG, ..., e)` e fecha `Cursor` em bloco `finally`.
- **Camada Mídia/Arquivos:** verifica `file != null && file.exists() && file.length() > 0` antes de decodificar; carrega fotos com redimensionamento (`inSampleSize`) para evitar `OutOfMemoryError`; descarta arquivos vazios caso o usuário cancele a câmera; envolve `MediaRecorder`/`MediaPlayer` em `try/catch` tratando `IOException` e `IllegalStateException`.
- **Camada Rede:** `HttpURLConnection` com `setConnectTimeout(5000)`, `setReadTimeout(5000)`, `User-Agent` próprio e fallback gracioso em qualquer HTTP != 200.

---

## 8. Preparo para Integração Futura com o Ideário Web (Backlog Pós-v1.0)

Mapeamento direto entre a tabela SQLite `idea` (Android) e o payload JSON da API Node.js/Express (`https://github.com/llanzim/Ideario`):

| Coluna SQLite (Android) | Campo JSON (API Ideário Web) | Observação |
|---|---|---|
| `remote_id` | `id` | Vincula registro local ao ID do MySQL após primeiro `POST`. |
| `title` | `titulo` | Mesma restrição (`<= 120` caracteres, obrigatório). |
| `description` | `descricao` | Mesmo campo textual obrigatório. |
| `priority` | `prioridade` | Valores idênticos: `Baixa`, `Media`, `Alta`. |
| `status` | `status` | Valores idênticos: `Ideia`, `Desenvolvendo`, `Concluida`, `Arquivada`. |
| `category_id` | `categoriaId` | Mesmas 10 categorias na mesma ordem de seed. |
| `sync_status` | *(controle local)* | Marca `LOCAL` / `PENDING` / `SYNCED` para fila de envio futura. |

---

> [!NOTE]
> Este artefato corresponde a `docs/02-modeling-and-architecture.md` no repositório Android.
