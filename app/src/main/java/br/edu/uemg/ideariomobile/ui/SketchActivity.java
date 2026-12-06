package br.edu.uemg.ideariomobile.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.canvas.SketchCanvasView;
import br.edu.uemg.ideariomobile.utils.MediaFileHelper;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class SketchActivity extends AppCompatActivity {

    public static final String EXTRA_CURRENT_SKETCH = "extra_current_sketch";
    public static final String EXTRA_SKETCH_PATH = "extra_sketch_path";

    private static final float[] STROKE_WIDTHS = {6f, 12f, 22f};
    private static final String[] STROKE_LABELS = {"✏️ Fino", "✏️ Médio", "✏️ Grosso"};

    private SketchCanvasView canvasView;
    private MaterialCardView[] swatches;
    private int strokeIndex = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sketch);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sketchRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        canvasView = findViewById(R.id.sketchCanvasView);

        MaterialButton btnCancel = findViewById(R.id.btnCancelSketch);
        MaterialButton btnSave = findViewById(R.id.btnSaveSketch);
        MaterialButton btnStrokeWidth = findViewById(R.id.btnStrokeWidth);
        MaterialButton btnUndo = findViewById(R.id.btnUndoSketch);
        MaterialButton btnClear = findViewById(R.id.btnClearSketch);

        MaterialCardView swatchInk = findViewById(R.id.swatchInk);
        MaterialCardView swatchCyan = findViewById(R.id.swatchCyan);
        MaterialCardView swatchViolet = findViewById(R.id.swatchViolet);
        MaterialCardView swatchPink = findViewById(R.id.swatchPink);
        MaterialCardView swatchGreen = findViewById(R.id.swatchGreen);

        swatches = new MaterialCardView[]{
                swatchInk, swatchCyan, swatchViolet, swatchPink, swatchGreen
        };

        // Carrega rascunho anterior caso o usuário esteja editando
        String existingPath = getIntent().getStringExtra(EXTRA_CURRENT_SKETCH);
        if (MediaFileHelper.isValidFile(existingPath)) {
            Bitmap previous = MediaFileHelper.decodeSampledBitmap(existingPath, 1080, 1080);
            if (previous != null) {
                canvasView.setBaseBitmap(previous);
            }
        }

        // Cor inicial: Ciano Nebulosa
        selectColor(swatchCyan, SketchCanvasView.COLOR_CYAN);
        canvasView.setStrokeWidth(STROKE_WIDTHS[strokeIndex]);
        btnStrokeWidth.setText(STROKE_LABELS[strokeIndex]);

        swatchInk.setOnClickListener(v -> selectColor(swatchInk, SketchCanvasView.COLOR_INK));
        swatchCyan.setOnClickListener(v -> selectColor(swatchCyan, SketchCanvasView.COLOR_CYAN));
        swatchViolet.setOnClickListener(v -> selectColor(swatchViolet, SketchCanvasView.COLOR_VIOLET));
        swatchPink.setOnClickListener(v -> selectColor(swatchPink, SketchCanvasView.COLOR_PINK));
        swatchGreen.setOnClickListener(v -> selectColor(swatchGreen, SketchCanvasView.COLOR_GREEN));

        btnStrokeWidth.setOnClickListener(v -> {
            strokeIndex = (strokeIndex + 1) % STROKE_WIDTHS.length;
            canvasView.setStrokeWidth(STROKE_WIDTHS[strokeIndex]);
            btnStrokeWidth.setText(STROKE_LABELS[strokeIndex]);
        });

        btnUndo.setOnClickListener(v -> {
            if (!canvasView.undoLastStroke()) {
                Toast.makeText(this, "Nenhum traço para desfazer.", Toast.LENGTH_SHORT).show();
            }
        });

        btnClear.setOnClickListener(v -> canvasView.clearCanvas());

        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveSketch());
    }

    private void selectColor(MaterialCardView activeSwatch, int color) {
        canvasView.setStrokeColor(color);
        int activeStrokeColor = ContextCompat.getColor(this, R.color.text_primary);
        int normalStrokeColor = ContextCompat.getColor(this, R.color.border_subtle);
        int activeStrokePx = Math.round(3 * getResources().getDisplayMetrics().density);
        int normalStrokePx = Math.round(1 * getResources().getDisplayMetrics().density);

        for (MaterialCardView swatch : swatches) {
            boolean selected = swatch == activeSwatch;
            swatch.setStrokeColor(selected ? activeStrokeColor : normalStrokeColor);
            swatch.setStrokeWidth(selected ? activeStrokePx : normalStrokePx);
            swatch.setScaleX(selected ? 1.18f : 1.0f);
            swatch.setScaleY(selected ? 1.18f : 1.0f);
        }
    }

    private void saveSketch() {
        if (!canvasView.hasContent()) {
            Toast.makeText(this, "Desenhe algo antes de salvar o rascunho.", Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap bitmap = canvasView.exportBitmap();
        if (bitmap == null) {
            Toast.makeText(this, "Não foi possível exportar o rascunho.", Toast.LENGTH_SHORT).show();
            return;
        }

        File sketchFile = null;
        FileOutputStream out = null;
        try {
            sketchFile = MediaFileHelper.createSketchFile(this);
            out = new FileOutputStream(sketchFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();

            Intent result = new Intent();
            result.putExtra(EXTRA_SKETCH_PATH, sketchFile.getAbsolutePath());
            setResult(RESULT_OK, result);
            finish();
        } catch (IOException e) {
            if (sketchFile != null) {
                MediaFileHelper.deleteFileSafely(sketchFile.getAbsolutePath());
            }
            Toast.makeText(this, "Erro ao salvar arquivo do rascunho.", Toast.LENGTH_SHORT).show();
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
            bitmap.recycle();
        }
    }
}