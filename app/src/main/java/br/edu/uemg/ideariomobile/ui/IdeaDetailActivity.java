package br.edu.uemg.ideariomobile.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.OperationResult;
import br.edu.uemg.ideariomobile.utils.BadgeStyleHelper;
import br.edu.uemg.ideariomobile.utils.DateFormatHelper;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class IdeaDetailActivity extends AppCompatActivity {

    public static final String EXTRA_IDEA_ID = "extra_idea_id";

    private IdeaDao ideaDao;
    private long ideaId = -1L;
    private IdeaModel currentIdea;

    private TextView txtTitle;
    private TextView txtCategory;
    private TextView txtPriority;
    private TextView txtStatus;
    private TextView txtDescription;
    private TextView txtDate;
    private TextView txtCompletedNotice;
    private MaterialButton btnEdit;
    private MaterialButton btnArchive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idea_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ideaDao = new IdeaDao(this);
        ideaId = getIntent().getLongExtra(EXTRA_IDEA_ID, -1L);
        if (ideaId <= 0) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTitle = findViewById(R.id.txtDetailTitle);
        txtCategory = findViewById(R.id.txtDetailCategory);
        txtPriority = findViewById(R.id.txtDetailPriority);
        txtStatus = findViewById(R.id.txtDetailStatus);
        txtDescription = findViewById(R.id.txtDetailDescription);
        txtDate = findViewById(R.id.txtDetailDate);
        txtCompletedNotice = findViewById(R.id.txtCompletedNotice);
        btnEdit = findViewById(R.id.btnEditDetail);
        btnArchive = findViewById(R.id.btnArchiveDetail);

        MaterialButton btnBack = findViewById(R.id.btnBackDetail);
        MaterialButton btnDelete = findViewById(R.id.btnDeleteDetail);

        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> openEdit());
        btnArchive.setOnClickListener(v -> confirmArchive());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadIdea();
    }

    private void loadIdea() {
        currentIdea = ideaDao.findById(ideaId);
        if (currentIdea == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTitle.setText(currentIdea.getTitle());
        txtDescription.setText(currentIdea.getDescription());
        txtDate.setText(getString(R.string.label_created_at) + ": "
                + DateFormatHelper.formatForDisplay(currentIdea.getCreatedAt()));

        BadgeStyleHelper.applyCategory(this, txtCategory, currentIdea.getCategoryName());
        BadgeStyleHelper.applyPriority(this, txtPriority, currentIdea.getPriority());
        BadgeStyleHelper.applyStatus(this, txtStatus, currentIdea.getStatus());

        if (currentIdea.isEditable()) {
            btnEdit.setVisibility(View.VISIBLE);
            txtCompletedNotice.setVisibility(View.GONE);
        } else {
            btnEdit.setVisibility(View.GONE);
            txtCompletedNotice.setVisibility(View.VISIBLE);
            ViewCompat.setBackgroundTintList(
                    txtCompletedNotice,
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_green_bg))
            );
        }

        btnArchive.setVisibility(currentIdea.isArchived() ? View.GONE : View.VISIBLE);
    }

    private void openEdit() {
        if (currentIdea == null || !currentIdea.isEditable()) {
            Toast.makeText(this, R.string.msg_completed_locked, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, IdeaFormActivity.class);
        intent.putExtra(IdeaFormActivity.EXTRA_IDEA_ID, currentIdea.getId());
        startActivity(intent);
    }

    private void confirmArchive() {
        if (currentIdea == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_archive_title)
                .setMessage(R.string.dialog_archive_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                    OperationResult<Boolean> res = ideaDao.archive(currentIdea.getId());
                    if (res.isSuccess()) {
                        Toast.makeText(this, R.string.msg_archived_ok, Toast.LENGTH_SHORT).show();
                        loadIdea();
                    } else {
                        Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void confirmDelete() {
        if (currentIdea == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                    OperationResult<Boolean> res = ideaDao.delete(currentIdea.getId());
                    if (res.isSuccess()) {
                        Toast.makeText(this, R.string.msg_deleted_ok, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }
}