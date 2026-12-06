package br.edu.uemg.ideariomobile.canvas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SketchCanvasView extends View {

    public static final int COLOR_INK = 0xFF0F172A;
    public static final int COLOR_CYAN = 0xFF06B6D4;
    public static final int COLOR_VIOLET = 0xFF7C3AED;
    public static final int COLOR_PINK = 0xFFEC4899;
    public static final int COLOR_GREEN = 0xFF10B981;

    private final List<StrokePath> strokes = new ArrayList<>();
    private StrokePath currentStroke = null;
    private Bitmap baseBitmap = null;

    private int currentColor = COLOR_CYAN;
    private float currentStrokeWidth = 10f;
    private float lastX = 0f;
    private float lastY = 0f;

    public SketchCanvasView(Context context) {
        super(context);
        init();
    }

    public SketchCanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SketchCanvasView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setBackgroundColor(Color.WHITE);
    }

    public void setStrokeColor(int color) {
        this.currentColor = color;
    }

    public void setStrokeWidth(float widthPx) {
        this.currentStrokeWidth = Math.max(2f, widthPx);
    }

    public void setBaseBitmap(@Nullable Bitmap bitmap) {
        this.baseBitmap = bitmap;
        invalidate();
    }

    public boolean undoLastStroke() {
        if (!strokes.isEmpty()) {
            strokes.remove(strokes.size() - 1);
            invalidate();
            return true;
        }
        return false;
    }

    public void clearCanvas() {
        strokes.clear();
        currentStroke = null;
        baseBitmap = null;
        invalidate();
    }

    public boolean hasContent() {
        return !strokes.isEmpty() || baseBitmap != null;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.WHITE);

        if (baseBitmap != null && !baseBitmap.isRecycled()) {
            Rect dest = new Rect(0, 0, getWidth(), getHeight());
            canvas.drawBitmap(baseBitmap, null, dest, null);
        }

        for (StrokePath stroke : strokes) {
            canvas.drawPath(stroke.getPath(), stroke.getPaint());
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                currentStroke = new StrokePath(currentColor, currentStrokeWidth);
                currentStroke.getPath().moveTo(x, y);
                // Garante que um toque simples (ponto) também apareça no quadro
                currentStroke.getPath().lineTo(x + 0.1f, y + 0.1f);
                strokes.add(currentStroke);
                lastX = x;
                lastY = y;
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (currentStroke != null) {
                    float midX = (lastX + x) / 2f;
                    float midY = (lastY + y) / 2f;
                    currentStroke.getPath().quadTo(lastX, lastY, midX, midY);
                    lastX = x;
                    lastY = y;
                    invalidate();
                }
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (currentStroke != null) {
                    currentStroke.getPath().lineTo(x, y);
                    currentStroke = null;
                    invalidate();
                }
                return true;

            default:
                return super.onTouchEvent(event);
        }
    }

    @Nullable
    public Bitmap exportBitmap() {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }
        try {
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas exportCanvas = new Canvas(bitmap);
            exportCanvas.drawColor(Color.WHITE);

            if (baseBitmap != null && !baseBitmap.isRecycled()) {
                Rect dest = new Rect(0, 0, width, height);
                exportCanvas.drawBitmap(baseBitmap, null, dest, null);
            }
            for (StrokePath stroke : strokes) {
                exportCanvas.drawPath(stroke.getPath(), stroke.getPaint());
            }
            return bitmap;
        } catch (OutOfMemoryError e) {
            return null;
        }
    }
}