package br.edu.uemg.ideariomobile.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.dao.CategoryDao;
import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.CategoryModel;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.IdeaStatus;
import br.edu.uemg.ideariomobile.model.OperationResult;
import br.edu.uemg.ideariomobile.model.Priority;
import br.edu.uemg.ideariomobile.service.IdeaFilterService;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class IdeaListActivity extends AppCompatActivity {

    public static final String EXTRA_INITIAL_STATUS = "extra_initial_status";
    public static final String EXTRA_INITIAL_PRIORITY = "extra_initial_priority";

    private static final int MENU_VIEW = 1;
    private static final int MENU_EDIT = 2;
    private static final int MENU_ARCHIVE = 3;
    private static final int MENU_DELETE = 4;

    private IdeaDao ideaDao;
    private CategoryDao categoryDao;

    private EditText edtSearch;
    private Spinner spnFilterCategory;
    private Spinner spnFilterStatus;
    private Spinner spnFilterPriority;
    private ListView listViewIdeas;
    private TextView txtEmptyList;
    private TextView txtArchivedNotice;

    private List<CategoryModel> filterCategories = new ArrayList<>();
    private List<IdeaModel> allIdeas = new ArrayList<>();
    private final List<IdeaModel> filteredIdeas = new ArrayList<>();
    private IdeaAdapter adapter;
    private IdeaModel selectedForMenu;

    private final String[] statusFilterValues = {
            "",
            IdeaStatus.IDEA,
            IdeaStatus.DEVELOPING,
            IdeaStatus.COMPLETED,
            IdeaStatus.ARCHIVED
    };

    private final String[] priorityFilterValues = {
            "",
            Priority.HIGH,
            Priority.MEDIUM,
            Priority.LOW
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idea_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.listRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ideaDao = new IdeaDao(this);
        categoryDao = new CategoryDao(this);

        MaterialButton btnBack = findViewById(R.id.btnBackList);
        MaterialButton btnNew = findViewById(R.id.btnNewIdeaList);
        edtSearch = findViewById(R.id.edtSearch);
        spnFilterCategory = findViewById(R.id.spnFilterCategory);
        spnFilterStatus = findViewById(R.id.spnFilterStatus);
        spnFilterPriority = findViewById(R.id.spnFilterPriority);
        listViewIdeas = findViewById(R.id.listViewIdeas);
        txtEmptyList = findViewById(R.id.txtEmptyList);
        txtArchivedNotice = findViewById(R.id.txtArchivedNotice);

        adapter = new IdeaAdapter(this, filteredIdeas);
        listViewIdeas.setAdapter(adapter);
        registerForContextMenu(listViewIdeas);

        setupFilters();
        applyInitialIntentFilters();

        btnBack.setOnClickListener(v -> finish());
        btnNew.setOnClickListener(v -> startActivity(new Intent(this, IdeaFormActivity.class)));

        listViewIdeas.setOnItemClickListener((parent, view, position, id) -> {
            IdeaModel clicked = filteredIdeas.get(position);
            openDetails(clicked.getId());
        });

        listViewIdeas.setOnItemLongClickListener((parent, view, position, id) -> {
            selectedForMenu = filteredIdeas.get(position);
            return false; // permite abrir o ContextMenu
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        txtArchivedNotice.setOnClickListener(v -> spnFilterStatus.setSelection(4));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadIdeas();
    }

    private void setupFilters() {
        filterCategories = new ArrayList<>();
        filterCategories.add(new CategoryModel(0L, getString(R.string.filter_all_categories)));
        filterCategories.addAll(categoryDao.findAll());

        ArrayAdapter<CategoryModel> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filterCategories
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFilterCategory.setAdapter(catAdapter);

        String[] statusLabels = {
                getString(R.string.filter_active_status),
                "Ideia",
                "Desenvolvendo",
                "Concluída",
                "Arquivada"
        };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statusLabels
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFilterStatus.setAdapter(statusAdapter);

        String[] priorityLabels = {
                getString(R.string.filter_all_priorities),
                "Alta",
                "Média",
                "Baixa"
        };
        ArrayAdapter<String> prioAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorityLabels
        );
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFilterPriority.setAdapter(prioAdapter);

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        };

        spnFilterCategory.setOnItemSelectedListener(listener);
        spnFilterStatus.setOnItemSelectedListener(listener);
        spnFilterPriority.setOnItemSelectedListener(listener);
    }

    private void applyInitialIntentFilters() {
        String initStatus = getIntent().getStringExtra(EXTRA_INITIAL_STATUS);
        if (initStatus != null) {
            for (int i = 0; i < statusFilterValues.length; i++) {
                if (statusFilterValues[i].equals(initStatus)) {
                    spnFilterStatus.setSelection(i);
                    break;
                }
            }
        }
        String initPriority = getIntent().getStringExtra(EXTRA_INITIAL_PRIORITY);
        if (initPriority != null) {
            for (int i = 0; i < priorityFilterValues.length; i++) {
                if (priorityFilterValues[i].equals(initPriority)) {
                    spnFilterPriority.setSelection(i);
                    break;
                }
            }
        }
    }

    private void reloadIdeas() {
        allIdeas = ideaDao.findAll();
        applyFilters();
    }

    private void applyFilters() {
        String query = edtSearch.getText().toString();

        Long categoryId = null;
        int catPos = spnFilterCategory.getSelectedItemPosition();
        if (catPos > 0 && catPos < filterCategories.size()) {
            categoryId = filterCategories.get(catPos).getId();
        }

        int statusPos = Math.max(0, spnFilterStatus.getSelectedItemPosition());
        String status = statusFilterValues[statusPos];

        int prioPos = Math.max(0, spnFilterPriority.getSelectedItemPosition());
        String priority = priorityFilterValues[prioPos];

        filteredIdeas.clear();
        filteredIdeas.addAll(IdeaFilterService.filter(allIdeas, query, categoryId, status, priority));
        adapter.notifyDataSetChanged();

        boolean isEmpty = filteredIdeas.isEmpty();
        listViewIdeas.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        txtEmptyList.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        int archivedCount = IdeaFilterService.countArchived(allIdeas);
        if (archivedCount > 0 && !IdeaStatus.ARCHIVED.equals(status)) {
            txtArchivedNotice.setText("📦 " + archivedCount + " ideia(s) arquivada(s) — toque para visualizar");
            txtArchivedNotice.setVisibility(View.VISIBLE);
        } else {
            txtArchivedNotice.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (selectedForMenu == null) {
            return;
        }
        menu.setHeaderTitle(selectedForMenu.getTitle());
        menu.add(0, MENU_VIEW, 0, R.string.menu_view);
        if (selectedForMenu.isEditable()) {
            menu.add(0, MENU_EDIT, 1, R.string.menu_edit);
        }
        if (!selectedForMenu.isArchived()) {
            menu.add(0, MENU_ARCHIVE, 2, R.string.menu_archive);
        }
        menu.add(0, MENU_DELETE, 3, R.string.menu_delete);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedForMenu == null) {
            return super.onContextItemSelected(item);
        }
        int id = item.getItemId();
        if (id == MENU_VIEW) {
            openDetails(selectedForMenu.getId());
            return true;
        } else if (id == MENU_EDIT) {
            Intent intent = new Intent(this, IdeaFormActivity.class);
            intent.putExtra(IdeaFormActivity.EXTRA_IDEA_ID, selectedForMenu.getId());
            startActivity(intent);
            return true;
        } else if (id == MENU_ARCHIVE) {
            confirmArchive(selectedForMenu);
            return true;
        } else if (id == MENU_DELETE) {
            confirmDelete(selectedForMenu);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void openDetails(long ideaId) {
        Intent intent = new Intent(this, IdeaDetailActivity.class);
        intent.putExtra(IdeaDetailActivity.EXTRA_IDEA_ID, ideaId);
        startActivity(intent);
    }

    private void confirmArchive(IdeaModel idea) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_archive_title)
                .setMessage(R.string.dialog_archive_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                    OperationResult<Boolean> res = ideaDao.archive(idea.getId());
                    if (res.isSuccess()) {
                        Toast.makeText(this, R.string.msg_archived_ok, Toast.LENGTH_SHORT).show();
                        reloadIdeas();
                    } else {
                        Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void confirmDelete(IdeaModel idea) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                    OperationResult<Boolean> res = ideaDao.delete(idea.getId());
                    if (res.isSuccess()) {
                        Toast.makeText(this, R.string.msg_deleted_ok, Toast.LENGTH_SHORT).show();
                        reloadIdeas();
                    } else {
                        Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }
}