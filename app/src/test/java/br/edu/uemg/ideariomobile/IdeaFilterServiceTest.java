package br.edu.uemg.ideariomobile;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.IdeaStatus;
import br.edu.uemg.ideariomobile.model.Priority;
import br.edu.uemg.ideariomobile.service.IdeaFilterService;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class IdeaFilterServiceTest {

    private IdeaModel createIdea(long id, String title, long categoryId, String priority, String status) {
        IdeaModel idea = new IdeaModel();
        idea.setId(id);
        idea.setTitle(title);
        idea.setDescription("Descrição de teste");
        idea.setCategoryId(categoryId);
        idea.setPriority(priority);
        idea.setStatus(status);
        return idea;
    }

    @Test
    public void tu01_validateInput_rejectsBlankTitle() {
        assertEquals("Título é obrigatório.", IdeaFilterService.validateInput("   ", "Desc", 1L));
        assertEquals("Título é obrigatório.", IdeaFilterService.validateInput(null, "Desc", 1L));
    }

    @Test
    public void tu02_validateInput_rejectsBlankDescription() {
        assertEquals("Descrição é obrigatória.", IdeaFilterService.validateInput("App", "  ", 1L));
        assertEquals("Descrição é obrigatória.", IdeaFilterService.validateInput("App", null, 1L));
    }

    @Test
    public void tu03_validateInput_rejectsInvalidCategory() {
        assertEquals("Categoria é obrigatória.", IdeaFilterService.validateInput("App", "Desc", null));
        assertEquals("Categoria é obrigatória.", IdeaFilterService.validateInput("App", "Desc", 0L));
    }

    @Test
    public void tu04_validateInput_acceptsValidData() {
        assertNull(IdeaFilterService.validateInput("Carona UEMG", "Dividir custos", 2L));
    }

    @Test
    public void tu05_isEditable_returnsFalseForCompletedIdea() {
        IdeaModel completed = createIdea(1, "Loja", 1, Priority.HIGH, IdeaStatus.COMPLETED);
        assertFalse(IdeaFilterService.isEditable(completed));
    }

    @Test
    public void tu06_isEditable_returnsTrueForNonCompletedIdeas() {
        assertTrue(IdeaFilterService.isEditable(createIdea(1, "A", 1, Priority.LOW, IdeaStatus.IDEA)));
        assertTrue(IdeaFilterService.isEditable(createIdea(2, "B", 1, Priority.MEDIUM, IdeaStatus.DEVELOPING)));
        assertTrue(IdeaFilterService.isEditable(createIdea(3, "C", 1, Priority.HIGH, IdeaStatus.ARCHIVED)));
    }

    @Test
    public void tu07_filter_hidesArchivedByDefault() {
        List<IdeaModel> list = Arrays.asList(
                createIdea(1, "Ativa", 2, Priority.HIGH, IdeaStatus.IDEA),
                createIdea(2, "Antiga", 2, Priority.LOW, IdeaStatus.ARCHIVED)
        );
        List<IdeaModel> filtered = IdeaFilterService.filter(list, "", null, "", "");
        assertEquals(1, filtered.size());
        assertEquals("Ativa", filtered.get(0).getTitle());
        assertEquals(1, IdeaFilterService.countArchived(list));
    }

    @Test
    public void tu08_filter_returnsOnlyArchivedWhenFiltered() {
        List<IdeaModel> list = Arrays.asList(
                createIdea(1, "Ativa", 2, Priority.HIGH, IdeaStatus.IDEA),
                createIdea(2, "Antiga", 2, Priority.LOW, IdeaStatus.ARCHIVED)
        );
        List<IdeaModel> filtered = IdeaFilterService.filter(list, "", null, IdeaStatus.ARCHIVED, "");
        assertEquals(1, filtered.size());
        assertEquals("Antiga", filtered.get(0).getTitle());
    }

    @Test
    public void tu09_filter_combinesQueryCategoryAndPriorityCaseInsensitive() {
        List<IdeaModel> list = Arrays.asList(
                createIdea(1, "App de Carona Universitária", 2, Priority.HIGH, IdeaStatus.DEVELOPING),
                createIdea(2, "Carona de Bicicleta", 7, Priority.HIGH, IdeaStatus.IDEA),
                createIdea(3, "App de Carona Simples", 2, Priority.LOW, IdeaStatus.IDEA)
        );
        List<IdeaModel> filtered = IdeaFilterService.filter(list, "CARONA", 2L, "", Priority.HIGH);
        assertEquals(1, filtered.size());
        assertEquals(1L, filtered.get(0).getId());
    }

    @Test
    public void tu10_hasLocation_validatesLatitudeAndLongitude() {
        IdeaModel idea = new IdeaModel();
        assertFalse(idea.hasLocation());
        idea.setLatitude(-20.7188);
        assertFalse(idea.hasLocation());
        idea.setLongitude(-46.6097);
        assertTrue(idea.hasLocation());
    }
}