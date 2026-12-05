package br.edu.uemg.ideariomobile.dao;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.ideariomobile.model.CategoryModel;

public class CategoryDao {

    private static final String TAG = "CategoryDao";
    private final DatabaseHelper dbHelper;

    public CategoryDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<CategoryModel> findAll() {
        List<CategoryModel> categories = new ArrayList<>();
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String[] columns = {
                    DatabaseHelper.COL_CATEGORY_ID,
                    DatabaseHelper.COL_CATEGORY_NAME
            };
            cursor = db.query(
                    DatabaseHelper.TABLE_CATEGORY,
                    columns,
                    null,
                    null,
                    null,
                    null,
                    DatabaseHelper.COL_CATEGORY_NAME + " ASC"
            );
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                String name = cursor.getString(1);
                categories.add(new CategoryModel(id, name));
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao listar categorias", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return categories;
    }

    public CategoryModel findById(long id) {
        if (id <= 0) {
            return null;
        }
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String[] columns = {
                    DatabaseHelper.COL_CATEGORY_ID,
                    DatabaseHelper.COL_CATEGORY_NAME
            };
            String[] args = {String.valueOf(id)};
            cursor = db.query(
                    DatabaseHelper.TABLE_CATEGORY,
                    columns,
                    DatabaseHelper.COL_CATEGORY_ID + " = ?",
                    args,
                    null,
                    null,
                    null
            );
            if (cursor.moveToFirst()) {
                return new CategoryModel(cursor.getLong(0), cursor.getString(1));
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao buscar categoria por ID: " + id, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public int count() {
        Cursor cursor = null;
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_CATEGORY, null);
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao contar categorias", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return 0;
    }
}