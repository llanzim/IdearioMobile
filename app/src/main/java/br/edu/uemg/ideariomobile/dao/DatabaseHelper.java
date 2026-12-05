package br.edu.uemg.ideariomobile.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DB_NAME = "ideario.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_CATEGORY = "category";
    public static final String COL_CATEGORY_ID = "id";
    public static final String COL_CATEGORY_NAME = "name";

    public static final String TABLE_IDEA = "idea";
    public static final String COL_IDEA_ID = "id";
    public static final String COL_IDEA_TITLE = "title";
    public static final String COL_IDEA_DESCRIPTION = "description";
    public static final String COL_IDEA_PRIORITY = "priority";
    public static final String COL_IDEA_STATUS = "status";
    public static final String COL_IDEA_CATEGORY_ID = "category_id";
    public static final String COL_IDEA_CREATED_AT = "created_at";
    public static final String COL_IDEA_UPDATED_AT = "updated_at";
    public static final String COL_IDEA_PHOTO_PATH = "photo_path";
    public static final String COL_IDEA_VIDEO_PATH = "video_path";
    public static final String COL_IDEA_SKETCH_PATH = "sketch_path";
    public static final String COL_IDEA_AUDIO_PATH = "audio_path";
    public static final String COL_IDEA_LATITUDE = "latitude";
    public static final String COL_IDEA_LONGITUDE = "longitude";
    public static final String COL_IDEA_LOCATION_NAME = "location_name";
    public static final String COL_IDEA_REMOTE_ID = "remote_id";
    public static final String COL_IDEA_SYNC_STATUS = "sync_status";

    private static final String[] DEFAULT_CATEGORIES = {
            "Negócios",
            "Tecnologia",
            "Estudos",
            "Criatividade",
            "Pessoal",
            "Finanças",
            "Saúde e Bem-estar",
            "Viagens e Lazer",
            "Social",
            "Outros"
    };

    private static volatile DatabaseHelper instance;

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createCategoryTable = "CREATE TABLE IF NOT EXISTS " + TABLE_CATEGORY + " ("
                + COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CATEGORY_NAME + " TEXT NOT NULL UNIQUE"
                + ");";

        String createIdeaTable = "CREATE TABLE IF NOT EXISTS " + TABLE_IDEA + " ("
                + COL_IDEA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_IDEA_TITLE + " TEXT NOT NULL, "
                + COL_IDEA_DESCRIPTION + " TEXT NOT NULL, "
                + COL_IDEA_PRIORITY + " TEXT NOT NULL CHECK (" + COL_IDEA_PRIORITY + " IN ('Baixa', 'Media', 'Alta')), "
                + COL_IDEA_STATUS + " TEXT NOT NULL CHECK (" + COL_IDEA_STATUS + " IN ('Ideia', 'Desenvolvendo', 'Concluida', 'Arquivada')), "
                + COL_IDEA_CATEGORY_ID + " INTEGER NOT NULL, "
                + COL_IDEA_CREATED_AT + " TEXT NOT NULL, "
                + COL_IDEA_UPDATED_AT + " TEXT NOT NULL, "
                + COL_IDEA_PHOTO_PATH + " TEXT, "
                + COL_IDEA_VIDEO_PATH + " TEXT, "
                + COL_IDEA_SKETCH_PATH + " TEXT, "
                + COL_IDEA_AUDIO_PATH + " TEXT, "
                + COL_IDEA_LATITUDE + " REAL, "
                + COL_IDEA_LONGITUDE + " REAL, "
                + COL_IDEA_LOCATION_NAME + " TEXT, "
                + COL_IDEA_REMOTE_ID + " INTEGER, "
                + COL_IDEA_SYNC_STATUS + " TEXT NOT NULL DEFAULT 'LOCAL' "
                + "CHECK (" + COL_IDEA_SYNC_STATUS + " IN ('LOCAL', 'PENDING', 'SYNCED')), "
                + "FOREIGN KEY (" + COL_IDEA_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORY + "(" + COL_CATEGORY_ID + ") "
                + "ON UPDATE CASCADE ON DELETE RESTRICT"
                + ");";

        db.execSQL(createCategoryTable);
        db.execSQL(createIdeaTable);
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_idea_category ON " + TABLE_IDEA + "(" + COL_IDEA_CATEGORY_ID + ");");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_idea_status ON " + TABLE_IDEA + "(" + COL_IDEA_STATUS + ");");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_idea_created_at ON " + TABLE_IDEA + "(" + COL_IDEA_CREATED_AT + " DESC);");

        seedDefaultCategories(db);
    }

    private void seedDefaultCategories(SQLiteDatabase db) {
        try {
            for (String categoryName : DEFAULT_CATEGORIES) {
                ContentValues values = new ContentValues();
                values.put(COL_CATEGORY_NAME, categoryName);
                db.insertWithOnConflict(TABLE_CATEGORY, null, values, SQLiteDatabase.CONFLICT_IGNORE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao inserir categorias padrão", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migrações futuras devem usar ALTER TABLE incremental para preservar os dados do usuário.
        Log.i(TAG, "Atualizando banco de v" + oldVersion + " para v" + newVersion);
    }
}