package br.edu.uemg.ideariomobile;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.IdeaStatus;
import br.edu.uemg.ideariomobile.model.Priority;
import br.edu.uemg.ideariomobile.ui.IdeaDetailActivity;
import br.edu.uemg.ideariomobile.ui.IdeaFormActivity;
import br.edu.uemg.ideariomobile.ui.IdeaListActivity;
import br.edu.uemg.ideariomobile.ui.IdeaMapActivity;
import br.edu.uemg.ideariomobile.utils.BadgeStyleHelper;
import br.edu.uemg.ideariomobile.utils.GyroscopeHelper;
import br.edu.uemg.ideariomobile.utils.NotificationHelper;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class MainActivity extends AppCompatActivity {

    private IdeaDao ideaDao;
    private GyroscopeHelper gyroscopeHelper;
    private TextView txtKpiTotal;
    private TextView txtKpiDeveloping;
    private TextView txtKpiCompleted;
    private TextView txtKpiHighPriority;
    private LinearLayout containerRecentIdeas;
    private TextView txtEmptyDashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        NotificationHelper.createChannel(this);
        ideaDao = new IdeaDao(this);
        gyroscopeHelper = new GyroscopeHelper(this, () -> openInstantIdea(true));

        txtKpiTotal = findViewById(R.id.txtKpiTotal);
        txtKpiDeveloping = findViewById(R.id.txtKpiDeveloping);
        txtKpiCompleted = findViewById(R.id.txtKpiCompleted);
        txtKpiHighPriority = findViewById(R.id.txtKpiHighPriority);
        containerRecentIdeas = findViewById(R.id.containerRecentIdeas);
        txtEmptyDashboard = findViewById(R.id.txtEmptyDashboard);

        MaterialButton btnToggleTheme = findViewById(R.id.btnToggleTheme);
        MaterialButton btnNewIdeaTop = findViewById(R.id.btnNewIdeaTop);
        TextView bannerInstantIdea = findViewById(R.id.bannerInstantIdea);
        TextView txtSeeAllIdeas = findViewById(R.id.txtSeeAllIdeas);
        MaterialButton btnNavIdeas = findViewById(R.id.btnNavIdeas);
        MaterialButton btnNavMap = findViewById(R.id.btnNavMap);

        bannerInstantIdea.setText("🧭 Ideia Instantânea: gire o celular ou toque aqui para anotar na hora");

        boolean darkMode = ThemeHelper.isDarkMode(this);
        btnToggleTheme.setText(darkMode ? "☀️ Claro" : "🌙 Escuro");

        btnToggleTheme.setOnClickListener(v -> ThemeHelper.toggleTheme(this));

        btnNewIdeaTop.setOnClickListener(v ->
                startActivity(new Intent(this, IdeaFormActivity.class)));

        bannerInstantIdea.setOnClickListener(v -> openInstantIdea(false));

        findViewById(R.id.cardKpiTotal).setOnClickListener(v -> openList(null, null));
        findViewById(R.id.cardKpiDeveloping).setOnClickListener(v -> openList(IdeaStatus.DEVELOPING, null));
        findViewById(R.id.cardKpiCompleted).setOnClickListener(v -> openList(IdeaStatus.COMPLETED, null));
        findViewById(R.id.cardKpiHighPriority).setOnClickListener(v -> openList(null, Priority.HIGH));

        txtSeeAllIdeas.setOnClickListener(v -> openList(null, null));
        btnNavIdeas.setOnClickListener(v -> openList(null, null));
        btnNavMap.setOnClickListener(v ->
                startActivity(new Intent(this, IdeaMapActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
        gyroscopeHelper.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gyroscopeHelper.stop();
    }

    private void openInstantIdea(boolean fromSensor) {
        gyroscopeHelper.stop();
        if (fromSensor) {
            vibrateLightly();
        }
        Intent intent = new Intent(this, IdeaFormActivity.class);
        intent.putExtra(IdeaFormActivity.EXTRA_INSTANT_MODE, true);
        startActivity(intent);
    }

    @SuppressWarnings("deprecation")
    private void vibrateLightly() {
        try {
            Vibrator vibrator;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
                vibrator = vm != null ? vm.getDefaultVibrator() : null;
            } else {
                vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(55, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(55);
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void openList(String initialStatus, String initialPriority) {
        Intent intent = new Intent(this, IdeaListActivity.class);
        if (initialStatus != null) {
            intent.putExtra(IdeaListActivity.EXTRA_INITIAL_STATUS, initialStatus);
        }
        if (initialPriority != null) {
            intent.putExtra(IdeaListActivity.EXTRA_INITIAL_PRIORITY, initialPriority);
        }
        startActivity(intent);
    }

    private void refreshDashboard() {
        IdeaDao.DashboardStats stats = ideaDao.getDashboardStats();
        txtKpiTotal.setText(String.valueOf(stats.total));
        txtKpiDeveloping.setText(String.valueOf(stats.developing));
        txtKpiCompleted.setText(String.valueOf(stats.completed));
        txtKpiHighPriority.setText(String.valueOf(stats.highPriority));

        List<IdeaModel> recent = ideaDao.findRecent(5);
        containerRecentIdeas.removeAllViews();

        if (recent.isEmpty()) {
            txtEmptyDashboard.setVisibility(View.VISIBLE);
            return;
        }
        txtEmptyDashboard.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (IdeaModel idea : recent) {
            View card = inflater.inflate(R.layout.item_idea, containerRecentIdeas, false);

            TextView txtTitle = card.findViewById(R.id.txtItemTitle);
            TextView txtDescription = card.findViewById(R.id.txtItemDescription);
            TextView txtMediaIcons = card.findViewById(R.id.txtItemMediaIcons);
            TextView txtCategory = card.findViewById(R.id.txtItemCategory);
            TextView txtPriority = card.findViewById(R.id.txtItemPriority);
            TextView txtStatus = card.findViewById(R.id.txtItemStatus);

            txtTitle.setText(idea.getTitle());
            txtDescription.setText(idea.getDescription());

            List<String> icons = new ArrayList<>();
            if (idea.hasPhoto()) icons.add("📷");
            if (idea.hasVideo()) icons.add("🎥");
            if (idea.hasAudio()) icons.add("🎙️");
            if (idea.hasSketch()) icons.add("🎨");
            if (idea.hasLocation()) icons.add("📍");

            if (icons.isEmpty()) {
                txtMediaIcons.setVisibility(View.GONE);
            } else {
                txtMediaIcons.setVisibility(View.VISIBLE);
                txtMediaIcons.setText(TextUtils.join("   ", icons));
            }

            BadgeStyleHelper.applyCategory(this, txtCategory, idea.getCategoryName());
            BadgeStyleHelper.applyPriority(this, txtPriority, idea.getPriority());
            BadgeStyleHelper.applyStatus(this, txtStatus, idea.getStatus());

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, IdeaDetailActivity.class);
                intent.putExtra(IdeaDetailActivity.EXTRA_IDEA_ID, idea.getId());
                startActivity(intent);
            });

            containerRecentIdeas.addView(card);
        }
    }
}