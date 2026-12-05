package br.edu.uemg.ideariomobile.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.Log;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeHelper {

    private static final String TAG = "ThemeHelper";
    private static final String PREFS_NAME = "ideario_prefs";
    private static final String KEY_NIGHT_MODE = "night_mode";

    private ThemeHelper() {
    }

    public static void applySavedTheme(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            int savedMode = prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            AppCompatDelegate.setDefaultNightMode(savedMode);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao aplicar tema salvo", e);
        }
    }

    public static boolean isDarkMode(Context context) {
        int currentNightMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void toggleTheme(Context context) {
        try {
            int nextMode = isDarkMode(context)
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES;

            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putInt(KEY_NIGHT_MODE, nextMode).apply();
            AppCompatDelegate.setDefaultNightMode(nextMode);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao alternar tema", e);
        }
    }
}