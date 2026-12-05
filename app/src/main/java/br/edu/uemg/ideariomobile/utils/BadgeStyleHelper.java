package br.edu.uemg.ideariomobile.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.model.IdeaStatus;
import br.edu.uemg.ideariomobile.model.Priority;

public final class BadgeStyleHelper {

    private BadgeStyleHelper() {
    }

    public static void applyCategory(Context context, TextView tv, String categoryName) {
        tv.setText(categoryName != null ? categoryName : "Outros");
        applyColors(context, tv, R.color.badge_cyan_bg, R.color.badge_cyan_text);
    }

    public static void applyPriority(Context context, TextView tv, String priority) {
        tv.setText(Priority.getDisplayLabel(priority));
        if (Priority.HIGH.equals(priority)) {
            applyColors(context, tv, R.color.badge_pink_bg, R.color.badge_pink_text);
        } else if (Priority.MEDIUM.equals(priority)) {
            applyColors(context, tv, R.color.badge_amber_bg, R.color.badge_amber_text);
        } else {
            applyColors(context, tv, R.color.badge_green_bg, R.color.badge_green_text);
        }
    }

    public static void applyStatus(Context context, TextView tv, String status) {
        tv.setText(IdeaStatus.getDisplayLabel(status));
        if (IdeaStatus.DEVELOPING.equals(status)) {
            applyColors(context, tv, R.color.badge_violet_bg, R.color.badge_violet_text);
        } else if (IdeaStatus.COMPLETED.equals(status)) {
            applyColors(context, tv, R.color.badge_green_bg, R.color.badge_green_text);
        } else if (IdeaStatus.ARCHIVED.equals(status)) {
            applyColors(context, tv, R.color.badge_gray_bg, R.color.badge_gray_text);
        } else {
            applyColors(context, tv, R.color.badge_cyan_bg, R.color.badge_cyan_text);
        }
    }

    private static void applyColors(Context context, TextView tv, int bgColorRes, int textColorRes) {
        tv.setBackgroundResource(R.drawable.bg_badge_pill);
        ViewCompat.setBackgroundTintList(
                tv,
                ColorStateList.valueOf(ContextCompat.getColor(context, bgColorRes))
        );
        tv.setTextColor(ContextCompat.getColor(context, textColorRes));
    }
}