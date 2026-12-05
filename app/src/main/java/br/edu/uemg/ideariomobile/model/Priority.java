package br.edu.uemg.ideariomobile.model;

public final class Priority {

    public static final String LOW = "Baixa";
    public static final String MEDIUM = "Media";
    public static final String HIGH = "Alta";

    private Priority() {
    }

    public static boolean isValid(String value) {
        return LOW.equals(value) || MEDIUM.equals(value) || HIGH.equals(value);
    }

    public static String getDisplayLabel(String value) {
        if (MEDIUM.equals(value)) {
            return "Média";
        }
        if (HIGH.equals(value)) {
            return "Alta";
        }
        return "Baixa";
    }

    public static String[] getAllValues() {
        return new String[]{LOW, MEDIUM, HIGH};
    }

    public static String[] getAllDisplayLabels() {
        return new String[]{"Baixa", "Média", "Alta"};
    }
}