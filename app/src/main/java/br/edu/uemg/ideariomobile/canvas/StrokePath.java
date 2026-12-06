package br.edu.uemg.ideariomobile.canvas;

import android.graphics.Paint;
import android.graphics.Path;

public class StrokePath {

    private final Path path;
    private final Paint paint;

    public StrokePath(int color, float strokeWidth) {
        this.path = new Path();
        this.paint = new Paint();
        this.paint.setAntiAlias(true);
        this.paint.setDither(true);
        this.paint.setColor(color);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeWidth(strokeWidth);
    }

    public Path getPath() {
        return path;
    }

    public Paint getPaint() {
        return paint;
    }
}