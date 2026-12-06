package br.edu.uemg.ideariomobile.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.IdeaStatus;
import br.edu.uemg.ideariomobile.model.OperationResult;
import br.edu.uemg.ideariomobile.model.Priority;
import br.edu.uemg.ideariomobile.service.IdeaFilterService;
import br.edu.uemg.ideariomobile.utils.MediaFileHelper;

public class IdeaDao {

    private static final String TAG = "IdeaDao";
    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private static final String SELECT_BASE =
            "SELECT i." + DatabaseHelper.COL_IDEA_ID + ", "
                    + "i." + DatabaseHelper.COL_IDEA_TITLE + ", "
                    + "i." + DatabaseHelper.COL_IDEA_DESCRIPTION + ", "
                    + "i." + DatabaseHelper.COL_IDEA_PRIORITY + ", "
                    + "i." + DatabaseHelper.COL_IDEA_STATUS + ", "
                    + "i." + DatabaseHelper.COL_IDEA_CATEGORY_ID + ", "
                    + "c." + DatabaseHelper.COL_CATEGORY_NAME + ", "
                    + "i." + DatabaseHelper.COL_IDEA_CREATED_AT + ", "
                    + "i." + DatabaseHelper.COL_IDEA_UPDATED_AT + ", "
                    + "i." + DatabaseHelper.COL_IDEA_PHOTO_PATH + ", "
                    + "i." + DatabaseHelper.COL_IDEA_VIDEO_PATH + ", "
                    + "i." + DatabaseHelper.COL_IDEA_SKETCH_PATH + ", "
                    + "i." + DatabaseHelper.COL_IDEA_AUDIO_PATH + ", "
                    + "i." + DatabaseHelper.COL_IDEA_LATITUDE + ", "
                    + "i." + DatabaseHelper.COL_IDEA_LONGITUDE + ", "
                    + "i." + DatabaseHelper.COL_IDEA_LOCATION_NAME + ", "
                    + "i." + DatabaseHelper.COL_IDEA_REMOTE_ID + ", "
                    + "i." + DatabaseHelper.COL_IDEA_SYNC_STATUS + " "
                    + "FROM " + DatabaseHelper.TABLE_IDEA + " i "
                    + "INNER JOIN " + DatabaseHelper.TABLE_CATEGORY + " c "
                    + "ON c." + DatabaseHelper.COL_CATEGORY_ID + " = i." + DatabaseHelper.COL_IDEA_CATEGORY_ID + " ";

    private final DatabaseHelper dbHelper;

    public IdeaDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public static class DashboardStats {
        public int total;
        public int developing;
        public int completed;
        public int highPriority;
        public int archived;
    }

    private String nowIso() {
        return new SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(new Date());
    }

    private ContentValues buildValues(IdeaModel idea, String now, boolean isInsert) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_IDEA_TITLE, idea.getTitle().trim());
        values.put(DatabaseHelper.COL_IDEA_DESCRIPTION, idea.getDescription().trim());

        String priority = Priority.isValid(idea.getPriority()) ? idea.getPriority() : Priority.LOW;
        String status = IdeaStatus.isValid(idea.getStatus()) ? idea.getStatus() : IdeaStatus.IDEA;
        String syncStatus = idea.getSyncStatus() != null ? idea.getSyncStatus() : IdeaModel.SYNC_LOCAL;

        values.put(DatabaseHelper.COL_IDEA_PRIORITY, priority);
        values.put(DatabaseHelper.COL_IDEA_STATUS, status);
        values.put(DatabaseHelper.COL_IDEA_CATEGORY_ID, idea.getCategoryId());
        if (isInsert) {
            values.put(DatabaseHelper.COL_IDEA_CREATED_AT, now);
        }
        values.put(DatabaseHelper.COL_IDEA_UPDATED_AT, now);

        values.put(DatabaseHelper.COL_IDEA_PHOTO_PATH, idea.getPhotoPath());
        values.put(DatabaseHelper.COL_IDEA_VIDEO_PATH, idea.getVideoPath());
        values.put(DatabaseHelper.COL_IDEA_SKETCH_PATH, idea.getSketchPath());
        values.put(DatabaseHelper.COL_IDEA_AUDIO_PATH, idea.getAudioPath());

        if (idea.getLatitude() != null) {
            values.put(DatabaseHelper.COL_IDEA_LATITUDE, idea.getLatitude());
        } else {
            values.putNull(DatabaseHelper.COL_IDEA_LATITUDE);
        }

        if (idea.getLongitude() != null) {
            values.put(DatabaseHelper.COL_IDEA_LONGITUDE, idea.getLongitude());
        } else {
            values.putNull(DatabaseHelper.COL_IDEA_LONGITUDE);
        }

        values.put(DatabaseHelper.COL_IDEA_LOCATION_NAME, idea.getLocationName());

        if (idea.getRemoteId() != null) {
            values.put(DatabaseHelper.COL_IDEA_REMOTE_ID, idea.getRemoteId());
        } else {
            values.putNull(DatabaseHelper.COL_IDEA_REMOTE_ID);
        }

        values.put(DatabaseHelper.COL_IDEA_SYNC_STATUS, syncStatus);
        return values;
    }

    public OperationResult<Long> insert(IdeaModel idea) {
        if (idea == null) {
            return OperationResult.error("Dados da ideia inválidos.");
        }
        String validationError = IdeaFilterService.validateInput(
                idea.getTitle(),
                idea.getDescription(),
                idea.getCategoryId()
        );
        if (validationError != null) {
            return OperationResult.error(validationError);
        }

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            String now = nowIso();
            ContentValues values = buildValues(idea, now, true);
            long newId = db.insert(DatabaseHelper.TABLE_IDEA, null, values);
            if (newId <= 0) {
                return OperationResult.error("Não foi possível cadastrar a ideia.");
            }
            idea.setId(newId);
            idea.setCreatedAt(now);
            idea.setUpdatedAt(now);
            return OperationResult.ok(newId);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao inserir ideia", e);
            return OperationResult.error("Erro ao salvar a ideia no banco local.");
        }
    }

    public OperationResult<Boolean> update(IdeaModel idea) {
        if (idea == null || idea.getId() <= 0) {
            return OperationResult.error("Ideia inválida para atualização.");
        }

        IdeaModel existing = findById(idea.getId());
        if (existing == null) {
            return OperationResult.error("Ideia não encontrada.");
        }
        if (!existing.isEditable()) {
            return OperationResult.error("Ideias concluídas não podem ser editadas.");
        }

        String validationError = IdeaFilterService.validateInput(
                idea.getTitle(),
                idea.getDescription(),
                idea.getCategoryId()
        );
        if (validationError != null) {
            return OperationResult.error(validationError);
        }

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            String now = nowIso();
            ContentValues values = buildValues(idea, now, false);
            String[] args = {String.valueOf(idea.getId())};
            int rows = db.update(
                    DatabaseHelper.TABLE_IDEA,
                    values,
                    DatabaseHelper.COL_IDEA_ID + " = ?",
                    args
            );
            if (rows > 0) {
                idea.setUpdatedAt(now);
                return OperationResult.ok(true);
            }
            return OperationResult.error("Não foi possível atualizar a ideia.");
        } catch (Exception e) {
            Log.e(TAG, "Erro ao atualizar ideia ID=" + idea.getId(), e);
            return OperationResult.error("Erro ao atualizar a ideia no banco local.");
        }
    }

    public boolean updateLocationName(long id, String locationName) {
        if (id <= 0 || locationName == null || locationName.trim().isEmpty()) {
            return false;
        }
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_IDEA_LOCATION_NAME, locationName.trim());
            int rows = db.update(
                    DatabaseHelper.TABLE_IDEA,
                    values,
                    DatabaseHelper.COL_IDEA_ID + " = ?",
                    new String[]{String.valueOf(id)}
            );
            return rows > 0;
        } catch (Exception e) {
            Log.e(TAG, "Erro ao atualizar nome da localização ID=" + id, e);
            return false;
        }
    }

    public OperationResult<Boolean> archive(long id) {
        if (id <= 0) {
            return OperationResult.error("ID de ideia inválido.");
        }
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_IDEA_STATUS, IdeaStatus.ARCHIVED);
            values.put(DatabaseHelper.COL_IDEA_UPDATED_AT, nowIso());
            String[] args = {String.valueOf(id)};
            int rows = db.update(
                    DatabaseHelper.TABLE_IDEA,
                    values,
                    DatabaseHelper.COL_IDEA_ID + " = ?",
                    args
            );
            if (rows > 0) {
                return OperationResult.ok(true);
            }
            return OperationResult.error("Ideia não encontrada para arquivamento.");
        } catch (Exception e) {
            Log.e(TAG, "Erro ao arquivar ideia ID=" + id, e);
            return OperationResult.error("Erro ao arquivar a ideia.");
        }
    }

    public OperationResult<Boolean> delete(long id) {
        if (id <= 0) {
            return OperationResult.error("ID de ideia inválido.");
        }
        try {
            IdeaModel existing = findById(id);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            String[] args = {String.valueOf(id)};
            int rows = db.delete(
                    DatabaseHelper.TABLE_IDEA,
                    DatabaseHelper.COL_IDEA_ID + " = ?",
                    args
            );
            if (rows > 0) {
                // RN06: remove arquivos exclusivos da ideia (nota de voz e rascunho)
                if (existing != null) {
                    MediaFileHelper.deleteFileSafely(existing.getAudioPath());
                    MediaFileHelper.deleteFileSafely(existing.getSketchPath());
                }
                return OperationResult.ok(true);
            }
            return OperationResult.error("Ideia não encontrada para exclusão.");
        } catch (Exception e) {
            Log.e(TAG, "Erro ao excluir ideia ID=" + id, e);
            return OperationResult.error("Erro ao excluir a ideia.");
        }
    }

    public IdeaModel findById(long id) {
        if (id <= 0) {
            return null;
        }
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String sql = SELECT_BASE + "WHERE i." + DatabaseHelper.COL_IDEA_ID + " = ?";
            cursor = db.rawQuery(sql, new String[]{String.valueOf(id)});
            if (cursor.moveToFirst()) {
                return mapRow(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao buscar ideia ID=" + id, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public List<IdeaModel> findAll() {
        List<IdeaModel> list = new ArrayList<>();
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String sql = SELECT_BASE + "ORDER BY i." + DatabaseHelper.COL_IDEA_CREATED_AT
                    + " DESC, i." + DatabaseHelper.COL_IDEA_ID + " DESC";
            cursor = db.rawQuery(sql, null);
            while (cursor.moveToNext()) {
                list.add(mapRow(cursor));
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao listar ideias", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    public List<IdeaModel> findRecent(int limit) {
        List<IdeaModel> list = new ArrayList<>();
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String sql = SELECT_BASE + "ORDER BY i." + DatabaseHelper.COL_IDEA_CREATED_AT
                    + " DESC, i." + DatabaseHelper.COL_IDEA_ID + " DESC LIMIT ?";
            cursor = db.rawQuery(sql, new String[]{String.valueOf(Math.max(1, limit))});
            while (cursor.moveToNext()) {
                list.add(mapRow(cursor));
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao listar últimas ideias", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    public List<IdeaModel> findWithLocation() {
        List<IdeaModel> list = new ArrayList<>();
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String sql = SELECT_BASE
                    + "WHERE i." + DatabaseHelper.COL_IDEA_LATITUDE + " IS NOT NULL "
                    + "AND i." + DatabaseHelper.COL_IDEA_LONGITUDE + " IS NOT NULL "
                    + "ORDER BY i." + DatabaseHelper.COL_IDEA_CREATED_AT + " DESC";
            cursor = db.rawQuery(sql, null);
            while (cursor.moveToNext()) {
                list.add(mapRow(cursor));
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao listar ideias com GPS", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        List<IdeaModel> all = findAll();
        stats.total = all.size();
        for (IdeaModel idea : all) {
            if (IdeaStatus.DEVELOPING.equals(idea.getStatus())) {
                stats.developing++;
            } else if (IdeaStatus.COMPLETED.equals(idea.getStatus())) {
                stats.completed++;
            } else if (IdeaStatus.ARCHIVED.equals(idea.getStatus())) {
                stats.archived++;
            }
            if (Priority.HIGH.equals(idea.getPriority())) {
                stats.highPriority++;
            }
        }
        return stats;
    }

    private IdeaModel mapRow(Cursor c) {
        IdeaModel idea = new IdeaModel();
        idea.setId(c.getLong(0));
        idea.setTitle(c.getString(1));
        idea.setDescription(c.getString(2));
        idea.setPriority(c.getString(3));
        idea.setStatus(c.getString(4));
        idea.setCategoryId(c.getLong(5));
        idea.setCategoryName(c.getString(6));
        idea.setCreatedAt(c.getString(7));
        idea.setUpdatedAt(c.getString(8));
        idea.setPhotoPath(c.getString(9));
        idea.setVideoPath(c.getString(10));
        idea.setSketchPath(c.getString(11));
        idea.setAudioPath(c.getString(12));
        idea.setLatitude(c.isNull(13) ? null : c.getDouble(13));
        idea.setLongitude(c.isNull(14) ? null : c.getDouble(14));
        idea.setLocationName(c.getString(15));
        idea.setRemoteId(c.isNull(16) ? null : c.getLong(16));
        idea.setSyncStatus(c.getString(17));
        return idea;
    }
}