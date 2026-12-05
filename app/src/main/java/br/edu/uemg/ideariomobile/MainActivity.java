package br.edu.uemg.ideariomobile;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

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

        boolean darkMode = ThemeHelper.isDarkMode(this);
        txtThemeBadge.setText(darkMode ? "Nebulosa Neon (Modo Escuro)" : "Nebulosa Cristal (Modo Claro)");
        btnToggleTheme.setText(darkMode ? R.string.theme_switch_to_light : R.string.theme_switch_to_dark);

        btnToggleTheme.setOnClickListener(v -> ThemeHelper.toggleTheme(this));
    }
}