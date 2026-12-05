package br.edu.uemg.ideariomobile.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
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

public class IdeaFormActivity extends AppCompatActivity {

    public static final String EXTRA_IDEA_ID = "extra_idea_id";
    public static final String EXTRA_INSTANT_MODE = "extra_instant_mode";

    private EditText edtTitle;
    private EditText edtDescription;
    private Spinner spnCategory;
    private Spinner spnPriority;
    private Spinner spnStatus;
    private MaterialButton btnSaveIdea;

    private IdeaDao ideaDao;
    private CategoryDao categoryDao;
    private List<CategoryModel> categories = new ArrayList<>();
    private IdeaModel editingIdea = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idea_form);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.formRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ideaDao = new IdeaDao(this);
        categoryDao = new CategoryDao(this);

        TextView txtHeader = findViewById(R.id.txtFormHeader);
        TextView txtInstantBanner = findViewById(R.id.txtInstantBanner);
        MaterialButton btnCancel = findViewById(R.id.btnCancelForm);
        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDescription);
        spnCategory = findViewById(R.id.spnCategory);
        spnPriority = findViewById(R.id.spnPriority);
        spnStatus = findViewById(R.id.spnStatus);
        btnSaveIdea = findViewById(R.id.btnSaveIdea);

        setupSpinners();

        long ideaId = getIntent().getLongExtra(EXTRA_IDEA_ID, -1L);
        boolean instantMode = getIntent().getBooleanExtra(EXTRA_INSTANT_MODE, false);

        if (ideaId > 0) {
            editingIdea = ideaDao.findById(ideaId);
            if (editingIdea == null) {
                Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            if (!editingIdea.isEditable()) {
                Toast.makeText(this, R.string.msg_completed_locked, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            txtHeader.setText(R.string.title_edit_idea);
            btnSaveIdea.setText(R.string.btn_update);
            populateForm(editingIdea);
        } else if (instantMode) {
            txtHeader.setText(R.string.title_instant_idea);
            txtInstantBanner.setVisibility(View.VISIBLE);
            edtTitle.requestFocus();
        }

        btnCancel.setOnClickListener(v -> finish());
        btnSaveIdea.setOnClickListener(v -> saveIdea());
    }

    private void setupSpinners() {
        categories = categoryDao.findAll();
        ArrayAdapter<CategoryModel> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(catAdapter);

        ArrayAdapter<String> prioAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                Priority.getAllDisplayLabels()
        );
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnPriority.setAdapter(prioAdapter);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                IdeaStatus.getAllDisplayLabels()
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnStatus.setAdapter(statusAdapter);
    }

    private void populateForm(IdeaModel idea) {
        edtTitle.setText(idea.getTitle());
        edtDescription.setText(idea.getDescription());

        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == idea.getCategoryId()) {
                spnCategory.setSelection(i);
                break;
            }
        }

        String[] prioValues = Priority.getAllValues();
        for (int i = 0; i < prioValues.length; i++) {
            if (prioValues[i].equals(idea.getPriority())) {
                spnPriority.setSelection(i);
                break;
            }
        }

        String[] statusValues = IdeaStatus.getAllValues();
        for (int i = 0; i < statusValues.length; i++) {
            if (statusValues[i].equals(idea.getStatus())) {
                spnStatus.setSelection(i);
                break;
            }
        }
    }

    private void saveIdea() {
        String title = edtTitle.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();

        Long categoryId = null;
        if (!categories.isEmpty() && spnCategory.getSelectedItemPosition() >= 0) {
            categoryId = categories.get(spnCategory.getSelectedItemPosition()).getId();
        }

        String error = IdeaFilterService.validateInput(title, description, categoryId);
        if (error != null) {
            if (title.isEmpty() || title.length() > IdeaFilterService.MAX_TITLE_LENGTH) {
                edtTitle.setError(error);
                edtTitle.requestFocus();
            } else if (description.isEmpty()) {
                edtDescription.setError(error);
                edtDescription.requestFocus();
            } else {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        btnSaveIdea.setEnabled(false);

        IdeaModel target = editingIdea != null ? editingIdea : new IdeaModel();
        target.setTitle(title);
        target.setDescription(description);
        target.setCategoryId(categoryId);
        target.setPriority(Priority.getAllValues()[spnPriority.getSelectedItemPosition()]);
        target.setStatus(IdeaStatus.getAllValues()[spnStatus.getSelectedItemPosition()]);

        if (editingIdea != null) {
            OperationResult<Boolean> res = ideaDao.update(target);
            if (res.isSuccess()) {
                Toast.makeText(this, R.string.msg_updated_ok, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                btnSaveIdea.setEnabled(true);
                Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            OperationResult<Long> res = ideaDao.insert(target);
            if (res.isSuccess()) {
                Toast.makeText(this, R.string.msg_saved_ok, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                btnSaveIdea.setEnabled(true);
                Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}