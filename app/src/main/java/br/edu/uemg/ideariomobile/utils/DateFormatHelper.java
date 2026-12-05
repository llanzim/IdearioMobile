package br.edu.uemg.ideariomobile.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DateFormatHelper {

    private static final String INPUT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String OUTPUT_PATTERN = "dd/MM/yyyy HH:mm";

    private DateFormatHelper() {
    }

    public static String formatForDisplay(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return "—";
        }
        try {
            SimpleDateFormat input = new SimpleDateFormat(INPUT_PATTERN, Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat(OUTPUT_PATTERN, Locale.getDefault());
            Date parsed = input.parse(isoDate);
            return parsed != null ? output.format(parsed) : isoDate;
        } catch (Exception e) {
            return isoDate;
        }
    }
}