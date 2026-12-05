package br.edu.uemg.ideariomobile.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.edu.uemg.ideariomobile.model.IdeaModel;

public final class IdeaFilterService {

    public static final int MAX_TITLE_LENGTH = 120;

    private IdeaFilterService() {
    }

    public static String validateInput(String title, String description, Long categoryId) {
        if (title == null || title.trim().isEmpty()) {
            return "Título é obrigatório.";
        }
        if (title.trim().length() > MAX_TITLE_LENGTH) {
            return "Título deve ter no máximo " + MAX_TITLE_LENGTH + " caracteres.";
        }
        if (description == null || description.trim().isEmpty()) {
            return "Descrição é obrigatória.";
        }
        if (categoryId == null || categoryId <= 0) {
            return "Categoria é obrigatória.";
        }
        return null;
    }

    public static boolean isEditable(IdeaModel idea) {
        return idea != null && idea.isEditable();
    }

    public static List<IdeaModel> filter(
            List<IdeaModel> ideas,
            String query,
            Long categoryId,
            String status,
            String priority
    ) {
        List<IdeaModel> result = new ArrayList<>();
        if (ideas == null || ideas.isEmpty()) {
            return result;
        }

        String normalizedQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        boolean hasStatusFilter = status != null && !status.trim().isEmpty();
        boolean hasPriorityFilter = priority != null && !priority.trim().isEmpty();

        for (IdeaModel idea : ideas) {
            if (idea == null) {
                continue;
            }

            if (!normalizedQuery.isEmpty()) {
                String title = idea.getTitle() != null ? idea.getTitle().toLowerCase(Locale.ROOT) : "";
                if (!title.contains(normalizedQuery)) {
                    continue;
                }
            }

            if (categoryId != null && categoryId > 0 && idea.getCategoryId() != categoryId) {
                continue;
            }

            if (hasStatusFilter) {
                if (!status.equals(idea.getStatus())) {
                    continue;
                }
            } else if (idea.isArchived()) {
                continue;
            }

            if (hasPriorityFilter && !priority.equals(idea.getPriority())) {
                continue;
            }

            result.add(idea);
        }

        return result;
    }

    public static int countArchived(List<IdeaModel> ideas) {
        if (ideas == null) {
            return 0;
        }
        int count = 0;
        for (IdeaModel idea : ideas) {
            if (idea != null && idea.isArchived()) {
                count++;
            }
        }
        return count;
    }
}