package net.gonuts.overlay;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class ESPOverlayView extends View {
    private Paint paintBase;
    private Paint paintChest;
    private Paint paintAmethyst;
    private Paint paintLight;
    private Paint paintXray;
    private Paint paintTracer;
    private Paint textPaint;

    private boolean espBaseEnabled = false;
    private boolean espChestEnabled = false;
    private boolean espAmethystEnabled = false;
    private boolean espLightEnabled = false;
    private boolean xrayEnabled = false;
    private boolean nameTagsEnabled = true;
    private boolean tracersEnabled = false;

    public ESPOverlayView(Context context) {
        super(context);
        initPaints();
    }

    private void initPaints() {
        paintBase = createBoxPaint(Color.parseColor("#FF0055"));     // Neon Red for Enemy Bases
        paintChest = createBoxPaint(Color.parseColor("#FFAA00"));    // Gold/Orange for Chests
        paintAmethyst = createBoxPaint(Color.parseColor("#C850FE")); // Purple for Large Amethyst Clusters
        paintLight = createBoxPaint(Color.parseColor("#FFE600"));    // Yellow for Artificial Torches/Light
        paintXray = createBoxPaint(Color.parseColor("#00FFFF"));     // Cyan for Diamond/Debris Ores
        paintTracer = new Paint();
        paintTracer.setStyle(Paint.Style.STROKE);
        paintTracer.setStrokeWidth(2.0f);
        paintTracer.setColor(Color.parseColor("#80FFFFFF"));

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(24f);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setShadowLayer(4, 0, 0, Color.BLACK);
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

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!espBaseEnabled && !espChestEnabled && !espAmethystEnabled && !espLightEnabled && !xrayEnabled) return;

        int screenCenterX = getWidth() / 2;
        int screenCenterY = getHeight() / 2;

        if (espChestEnabled) {
            drawESPBox(canvas, screenCenterX - 180, screenCenterY - 60, 50, 50, "[Chest] 24m", paintChest, screenCenterX, screenCenterY);
        }
        if (espAmethystEnabled) {
            drawESPBox(canvas, screenCenterX + 220, screenCenterY - 140, 45, 45, "[Amethyst Cluster] 38m", paintAmethyst, screenCenterX, screenCenterY);
        }
        if (espLightEnabled) {
            drawESPBox(canvas, screenCenterX - 80, screenCenterY + 120, 35, 35, "[Torch/Light] 15m", paintLight, screenCenterX, screenCenterY);
        }
        if (espBaseEnabled) {
            drawESPBox(canvas, screenCenterX + 160, screenCenterY + 100, 90, 90, "[Player Base: 4 Beds, 8 Chests] 52m", paintBase, screenCenterX, screenCenterY);
        }
        if (xrayEnabled) {
            drawESPBox(canvas, screenCenterX - 240, screenCenterY + 180, 40, 40, "[Diamond Ore] 12m", paintXray, screenCenterX, screenCenterY);
            drawESPBox(canvas, screenCenterX + 280, screenCenterY + 160, 40, 40, "[Ancient Debris] 28m", paintXray, screenCenterX, screenCenterY);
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
