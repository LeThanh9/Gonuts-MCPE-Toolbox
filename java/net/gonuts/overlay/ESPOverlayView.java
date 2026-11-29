package net.gonuts.overlay;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class ESPOverlayView extends View {
    private Paint paintBase;
    private Paint paintChest;
    private Paint paintAmethyst;
    private Paint paintLight;
    private Paint paintShulker;
    private Paint paintXray;
    private Paint paintTracer;
    private Paint textPaint;

    // Heatmap grid paints
    private Paint gridBorderPaint;
    private Paint gridCellPaintHigh;
    private Paint gridCellPaintMed;
    private Paint gridCellPaintLow;

    private boolean espBaseEnabled = false;
    private boolean espChestEnabled = false;
    private boolean espAmethystEnabled = false;
    private boolean espLightEnabled = false;
    private boolean espShulkerEnabled = false;
    private boolean xrayEnabled = false;
    private boolean nameTagsEnabled = true;
    private boolean tracersEnabled = false;
    private boolean lightDebugEnabled = false;

    public ESPOverlayView(Context context) {
        super(context);
        initPaints();
    }

    private void initPaints() {
        paintBase = createBoxPaint(Color.parseColor("#E040FB"));     // Pink/Purple for Gooba Base Finder
        paintChest = createBoxPaint(Color.parseColor("#FFAA00"));    // Gold/Orange for Chests
        paintAmethyst = createBoxPaint(Color.parseColor("#C850FE")); // Purple for Amethyst
        paintLight = createBoxPaint(Color.parseColor("#FFE600"));    // Yellow for Lights
        paintXray = createBoxPaint(Color.parseColor("#00E5FF"));     // Cyan for Ores
        paintShulker = createBoxPaint(Color.parseColor("#FF007F"));  // Bright Neon Magenta for Shulkers
        paintTracer = new Paint();
        paintTracer.setStyle(Paint.Style.STROKE);
        paintTracer.setStrokeWidth(2.0f);
        paintTracer.setColor(Color.parseColor("#80FFFFFF"));

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(22f);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setShadowLayer(4, 0, 0, Color.BLACK);

        gridBorderPaint = new Paint();
        gridBorderPaint.setStyle(Paint.Style.STROKE);
        gridBorderPaint.setStrokeWidth(1.5f);
        gridBorderPaint.setColor(Color.parseColor("#B39DDB"));

        gridCellPaintHigh = new Paint();
        gridCellPaintHigh.setColor(Color.parseColor("#E6FF5722")); // Orange-red for hot base chunks

        gridCellPaintMed = new Paint();
        gridCellPaintMed.setColor(Color.parseColor("#E6FFC107")); // Yellow

        gridCellPaintLow = new Paint();
        gridCellPaintLow.setColor(Color.parseColor("#E600BCD4")); // Teal
    }

    private Paint createBoxPaint(int color) {
        Paint p = new Paint();
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3.0f);
        p.setAntiAlias(true);
        return p;
    }

    public void setEspBaseEnabled(boolean v) { this.espBaseEnabled = v; invalidate(); }
    public void setEspChestEnabled(boolean v) { this.espChestEnabled = v; invalidate(); }
    public void setEspAmethystEnabled(boolean v) { this.espAmethystEnabled = v; invalidate(); }
    public void setEspLightEnabled(boolean v) { this.espLightEnabled = v; invalidate(); }
    public void setXrayEnabled(boolean v) { this.xrayEnabled = v; invalidate(); }
    public void setNameTagsEnabled(boolean v) { this.nameTagsEnabled = v; invalidate(); }
    public void setTracersEnabled(boolean v) { this.tracersEnabled = v; invalidate(); }
    public void setLightDebugEnabled(boolean v) { this.lightDebugEnabled = v; invalidate(); }
    public void setEspShulkerEnabled(boolean v) { this.espShulkerEnabled = v; invalidate(); }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 1. Draw Gooba 8x8 Light Debug Heatmap Grid (top-left)
        if (lightDebugEnabled) {
            drawLightDebugGrid(canvas, 40, 100);
        }

        if (!espBaseEnabled && !espChestEnabled && !espAmethystEnabled && !espLightEnabled && !xrayEnabled && !espShulkerEnabled) return;

        int screenCenterX = getWidth() / 2;
        int screenCenterY = getHeight() / 2;

                if (espShulkerEnabled) {
            drawESPBox(canvas, screenCenterX - 110, screenCenterY - 110, 50, 50, "[Shulker Box: Valuables/Stash] 19m", paintShulker, screenCenterX, screenCenterY);
            drawESPBox(canvas, screenCenterX + 90, screenCenterY + 140, 50, 50, "[Shulker Box: Totems & Gear] 27m", paintShulker, screenCenterX, screenCenterY);
        }
        if (espChestEnabled) {
            drawESPBox(canvas, screenCenterX - 180, screenCenterY - 60, 50, 50, "[Storage ESP: 28 Chests] 24m", paintChest, screenCenterX, screenCenterY);
        }
        if (espAmethystEnabled) {
            drawESPBox(canvas, screenCenterX + 220, screenCenterY - 140, 45, 45, "[Amethyst Cluster] 38m", paintAmethyst, screenCenterX, screenCenterY);
        }
        if (espLightEnabled) {
            drawESPBox(canvas, screenCenterX - 80, screenCenterY + 120, 35, 35, "[Torch/Light] 15m", paintLight, screenCenterX, screenCenterY);
        }
        if (espBaseEnabled) {
            drawESPBox(canvas, screenCenterX + 160, screenCenterY + 100, 90, 90, "[Gooba Stash: 8 Beds, 32 Chests] 52m", paintBase, screenCenterX, screenCenterY);
        }
        if (xrayEnabled) {
            drawESPBox(canvas, screenCenterX - 240, screenCenterY + 180, 40, 40, "[Diamond Ore] 12m", paintXray, screenCenterX, screenCenterY);
            drawESPBox(canvas, screenCenterX + 280, screenCenterY + 160, 40, 40, "[Ancient Debris] 28m", paintXray, screenCenterX, screenCenterY);
        }
    }

    private void drawLightDebugGrid(Canvas canvas, int startX, int startY) {
        int cellSize = 20;
        int rows = 8, cols = 8;

        canvas.drawText("GOOBA LIGHT DEBUG (8x8 Chunk Grid)", startX, startY - 10, textPaint);

        // Render mock 8x8 heat cells
        int[][] mockScores = {
            {12, 18, 24, 30, 42, 35, 20, 14},
            {15, 25, 45, 84, 102, 60, 28, 16},
            {18, 30, 76, 115, 120, 72, 34, 18},
            {22, 40, 68, 95, 108, 64, 30, 15},
            {14, 20, 35, 50, 48, 32, 19, 12},
            {10, 15, 22, 28, 26, 20, 14, 11},
            {8, 12, 16, 20, 18, 15, 11, 9},
            {6, 9, 11, 14, 13, 10, 8, 7}
        };

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int score = mockScores[r][c];
                Paint cellPaint = score > 90 ? gridCellPaintHigh : (score > 40 ? gridCellPaintMed : gridCellPaintLow);
                int x = startX + c * cellSize;
                int y = startY + r * cellSize;
                canvas.drawRect(x, y, x + cellSize, y + cellSize, cellPaint);
                canvas.drawRect(x, y, x + cellSize, y + cellSize, gridBorderPaint);
            }
        }
    }

    private void drawESPBox(Canvas canvas, int x, int y, int w, int h, String label, Paint paint, int cx, int cy) {
        canvas.drawRect(x, y, x + w, y + h, paint);
        canvas.drawText(label, x, y - 8, textPaint);
        if (tracersEnabled) {
            canvas.drawLine(cx, cy, x + w / 2, y + h / 2, paintTracer);
        }
    }
}
