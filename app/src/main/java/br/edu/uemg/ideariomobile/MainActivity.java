package br.edu.uemg.ideariomobile;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.List;

import br.edu.uemg.ideariomobile.dao.CategoryDao;
import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.CategoryModel;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.IdeaStatus;
import br.edu.uemg.ideariomobile.model.OperationResult;
import br.edu.uemg.ideariomobile.model.Priority;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left + 24,
                    systemBars.top + 24,
                    systemBars.right + 24,
                    systemBars.bottom + 24
            );
            return insets;
        });

        TextView txtThemeBadge = findViewById(R.id.txtThemeBadge);
        MaterialButton btnToggleTheme = findViewById(R.id.btnToggleTheme);
        MaterialButton btnTestDb = findViewById(R.id.btnTestDb);
        TextView txtDbResult = findViewById(R.id.txtDbResult);

        boolean darkMode = ThemeHelper.isDarkMode(this);
        txtThemeBadge.setText(darkMode ? "Nebulosa Neon (Modo Escuro)" : "Nebulosa Cristal (Modo Claro)");
        btnToggleTheme.setText(darkMode ? R.string.theme_switch_to_light : R.string.theme_switch_to_dark);

        btnToggleTheme.setOnClickListener(v -> ThemeHelper.toggleTheme(this));
        btnTestDb.setOnClickListener(v -> txtDbResult.setText(runStage2DatabaseTests()));
    }

    private String runStage2DatabaseTests() {
        StringBuilder report = new StringBuilder();
        CategoryDao categoryDao = new CategoryDao(this);
        IdeaDao ideaDao = new IdeaDao(this);

        // CT-E2.01: 10 categorias únicas
        List<CategoryModel> cats = categoryDao.findAll();
        boolean e201 = cats.size() == 10;
        report.append("CT-E2.01 (10 categorias): ").append(e201 ? "OK ✅" : "FALHOU ❌ (" + cats.size() + ")").append("\n");

        if (cats.isEmpty()) {
            return report.toString();
        }
        long catId = cats.get(0).getId();

        // CT-E2.02: Insert, findById, update
        IdeaModel idea = new IdeaModel();
        idea.setTitle("Ideia Teste SQLite");
        idea.setDescription("Validando CRUD");
        idea.setCategoryId(catId);
        idea.setPriority(Priority.HIGH);
        idea.setStatus(IdeaStatus.IDEA);
        OperationResult<Long> ins = ideaDao.insert(idea);
        long id = ins.isSuccess() ? ins.getData() : -1;
        idea.setTitle("Ideia Atualizada");
        OperationResult<Boolean> upd = ideaDao.update(idea);
        IdeaModel loaded = ideaDao.findById(id);
        boolean e202 = ins.isSuccess() && upd.isSuccess() && loaded != null
                && "Ideia Atualizada".equals(loaded.getTitle()) && loaded.getCreatedAt() != null;
        report.append("CT-E2.02 (CRUD + datas): ").append(e202 ? "OK ✅" : "FALHOU ❌").append("\n");

        // CT-E2.03: Proteção contra SQL Injection
        IdeaModel sqli = new IdeaModel();
        String payload = "Teste' OR '1'='1; DROP TABLE idea;--";
        sqli.setTitle(payload);
        sqli.setDescription("Teste de segurança");
        sqli.setCategoryId(catId);
        OperationResult<Long> insSqli = ideaDao.insert(sqli);
        IdeaModel loadedSqli = insSqli.isSuccess() ? ideaDao.findById(insSqli.getData()) : null;
        boolean e203 = loadedSqli != null && payload.equals(loadedSqli.getTitle());
        if (insSqli.isSuccess()) {
            ideaDao.delete(insSqli.getData());
        }
        report.append("CT-E2.03 (SQL Injection): ").append(e203 ? "OK ✅" : "FALHOU ❌").append("\n");

        // CT-E2.04: ID inexistente sem crash
        IdeaModel missing = ideaDao.findById(99999L);
        OperationResult<Boolean> delMissing = ideaDao.delete(99999L);
        boolean e204 = missing == null && !delMissing.isSuccess();
        report.append("CT-E2.04 (ID inexistente): ").append(e204 ? "OK ✅" : "FALHOU ❌").append("\n");

        // CT-E2.05: Arquivar e excluir
        OperationResult<Boolean> arch = ideaDao.archive(id);
        IdeaModel afterArch = ideaDao.findById(id);
        OperationResult<Boolean> del = ideaDao.delete(id);
        IdeaModel afterDel = ideaDao.findById(id);
        boolean e205 = arch.isSuccess() && afterArch != null && afterArch.isArchived()
                && del.isSuccess() && afterDel == null;
        report.append("CT-E2.05 (Arquivar/Excluir): ").append(e205 ? "OK ✅" : "FALHOU ❌");

        return report.toString();
    }
}