package br.edu.uemg.ideariomobile.model;

public final class IdeaStatus {

    public static final String IDEA = "Ideia";
    public static final String DEVELOPING = "Desenvolvendo";
    public static final String COMPLETED = "Concluida";
    public static final String ARCHIVED = "Arquivada";

    private IdeaStatus() {
    }

    public static boolean isValid(String value) {
        return IDEA.equals(value)
                || DEVELOPING.equals(value)
                || COMPLETED.equals(value)
                || ARCHIVED.equals(value);
    }

    public static String getDisplayLabel(String value) {
        if (DEVELOPING.equals(value)) {
            return "Desenvolvendo";
        }
        if (COMPLETED.equals(value)) {
            return "Concluída";
        }
        if (ARCHIVED.equals(value)) {
            return "Arquivada";
        }
        return "Ideia";
    }

    public static String[] getAllValues() {
        return new String[]{IDEA, DEVELOPING, COMPLETED, ARCHIVED};
    }

    public static String[] getAllDisplayLabels() {
        return new String[]{"Ideia", "Desenvolvendo", "Concluída", "Arquivada"};
    }
}