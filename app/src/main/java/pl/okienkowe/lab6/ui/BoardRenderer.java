package pl.okienkowe.lab6.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.Locale;

import pl.okienkowe.lab6.game.Ball;
import pl.okienkowe.lab6.game.Bonus;
import pl.okienkowe.lab6.game.Circle;
import pl.okienkowe.lab6.game.GameWorld;
import pl.okienkowe.lab6.game.HotZone;
import pl.okienkowe.lab6.game.Level;
import pl.okienkowe.lab6.game.Rect;
import pl.okienkowe.lab6.game.Virus;

public class BoardRenderer {
    private static final int BACKGROUND = Color.rgb(18, 24, 20);
    private static final int PCB = Color.rgb(22, 92, 52);
    private static final int TRACE = Color.argb(110, 214, 160, 70);
    private static final int COMPONENT = Color.rgb(38, 50, 56);
    private static final int COMPONENT_EDGE = Color.rgb(96, 125, 139);
    private static final int GOLD = Color.rgb(230, 190, 90);

    private final float density;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF tmp = new RectF();

    private float cell;
    private float offsetX;
    private float offsetY;
    private float hudHeight;

    public BoardRenderer(float density) {
        this.density = density;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
    }

    public void layout(int width, int height, Level level) {
        hudHeight = 64 * density;
        cell = Math.min(width / (float) level.getColumns(), (height - hudHeight) / (float) level.getRows());
        offsetX = (width - level.getColumns() * cell) / 2f;
        offsetY = hudHeight + (height - hudHeight - level.getRows() * cell) / 2f;
    }

    public float toWorldX(float px) {
        return (px - offsetX) / cell;
    }

    public float toWorldY(float py) {
        return (py - offsetY) / cell;
    }

    private float sx(float x) {
        return offsetX + x * cell;
    }

    private float sy(float y) {
        return offsetY + y * cell;
    }

    public void draw(Canvas canvas, GameWorld world) {
        Level level = world.getLevel();
        canvas.drawColor(BACKGROUND);
        fill.setShader(null);
        fill.setColor(PCB);
        canvas.drawRect(sx(0), sy(0), sx(level.getColumns()), sy(level.getRows()), fill);
        drawTraces(canvas, level);
        drawHotZone(canvas, world);
        for (Circle drop : level.getCoffee()) {
            drawCoffee(canvas, drop);
        }
        for (Circle hole : level.getHoles()) {
            drawHole(canvas, hole);
        }
        for (Rect wall : level.getWalls()) {
            drawComponent(canvas, wall, COMPONENT, null);
        }
        for (Rect gpu : level.getGpus()) {
            drawComponent(canvas, gpu, Color.rgb(60, 30, 30), "GPU");
        }
        drawCpu(canvas, level.getCpu());
        drawPowerConnector(canvas, level.getStartX(), level.getStartY());
        for (Bonus bonus : world.getBonuses()) {
            if (!bonus.isCollected()) {
                drawBonus(canvas, bonus);
            }
        }
        for (Virus virus : world.getViruses()) {
            drawVirus(canvas, virus, world.getElapsed());
        }
        drawBall(canvas, world);
        drawHud(canvas, world);
    }

    private void drawTraces(Canvas canvas, Level level) {
        stroke.setColor(TRACE);
        stroke.setStrokeWidth(cell * 0.12f);
        for (int r = 0; r < level.getRows(); r++) {
            for (int c = 0; c < level.getColumns(); c++) {
                if (level.isSolid(c, r)) {
                    continue;
                }
                float x = sx(c + 0.5f);
                float y = sy(r + 0.5f);
                if (!level.isSolid(c + 1, r)) {
                    canvas.drawLine(x, y, sx(c + 1.5f), y, stroke);
                }
                if (!level.isSolid(c, r + 1)) {
                    canvas.drawLine(x, y, x, sy(r + 1.5f), stroke);
                }
            }
        }
    }

    private void drawHotZone(Canvas canvas, GameWorld world) {
        HotZone zone = world.getHotZone();
        if (zone == null) {
            return;
        }
        float cx = sx(zone.getX());
        float cy = sy(zone.getY());
        float r = zone.getRadius() * cell;
        fill.setShader(new RadialGradient(cx, cy, r,
                new int[]{Color.argb(170, 255, 80, 0), Color.argb(90, 255, 140, 0), Color.argb(0, 255, 200, 0)},
                new float[]{0f, 0.7f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, fill);
        fill.setShader(null);
    }

    private void drawCoffee(Canvas canvas, Circle drop) {
        float cx = sx(drop.getX());
        float cy = sy(drop.getY());
        float r = drop.getRadius() * cell;
        fill.setColor(Color.argb(220, 92, 58, 33));
        canvas.drawCircle(cx, cy, r, fill);
        fill.setColor(Color.argb(160, 150, 105, 70));
        canvas.drawCircle(cx - r * 0.3f, cy - r * 0.3f, r * 0.25f, fill);
    }

    private void drawHole(Canvas canvas, Circle hole) {
        float cx = sx(hole.getX());
        float cy = sy(hole.getY());
        float r = hole.getRadius() * cell;
        fill.setColor(Color.BLACK);
        canvas.drawCircle(cx, cy, r, fill);
        stroke.setColor(Color.rgb(200, 130, 60));
        stroke.setStrokeWidth(cell * 0.08f);
        canvas.drawCircle(cx, cy, r, stroke);
    }

    private void drawComponent(Canvas canvas, Rect rect, int color, String label) {
        float inset = cell * 0.04f;
        tmp.set(sx(rect.left) + inset, sy(rect.top) + inset, sx(rect.right) - inset, sy(rect.bottom) - inset);
        fill.setColor(color);
        canvas.drawRoundRect(tmp, cell * 0.1f, cell * 0.1f, fill);
        stroke.setColor(COMPONENT_EDGE);
        stroke.setStrokeWidth(cell * 0.05f);
        canvas.drawRoundRect(tmp, cell * 0.1f, cell * 0.1f, stroke);
        if (label != null) {
            drawLabel(canvas, label, tmp.centerX(), tmp.centerY(), Color.rgb(255, 170, 150));
        }
    }

    private void drawCpu(Canvas canvas, Rect cpu) {
        tmp.set(sx(cpu.left), sy(cpu.top), sx(cpu.right), sy(cpu.bottom));
        fill.setColor(GOLD);
        canvas.drawRect(tmp, fill);
        float inset = cell * 0.18f;
        tmp.inset(inset, inset);
        fill.setColor(Color.rgb(176, 184, 190));
        canvas.drawRoundRect(tmp, cell * 0.08f, cell * 0.08f, fill);
        drawLabel(canvas, "CPU", tmp.centerX(), tmp.centerY(), Color.rgb(40, 40, 40));
    }

    private void drawPowerConnector(Canvas canvas, float x, float y) {
        float h = cell * 0.42f;
        tmp.set(sx(x) - h, sy(y) - h, sx(x) + h, sy(y) + h);
        stroke.setColor(Color.rgb(250, 210, 40));
        stroke.setStrokeWidth(cell * 0.07f);
        canvas.drawRoundRect(tmp, cell * 0.08f, cell * 0.08f, stroke);
        drawLabel(canvas, "12V", sx(x), sy(y), Color.rgb(250, 210, 40));
    }

    private void drawBonus(Canvas canvas, Bonus bonus) {
        float cx = sx(bonus.getX());
        float cy = sy(bonus.getY());
        float r = bonus.getRadius() * cell;
        switch (bonus.getType()) {
            case CAPACITOR:
                tmp.set(cx - r * 0.7f, cy - r, cx + r * 0.7f, cy + r);
                fill.setColor(Color.rgb(30, 100, 200));
                canvas.drawRoundRect(tmp, r * 0.4f, r * 0.4f, fill);
                fill.setColor(Color.rgb(200, 210, 220));
                canvas.drawOval(cx - r * 0.7f, cy - r, cx + r * 0.7f, cy - r * 0.5f, fill);
                break;
            case HEATSINK:
                fill.setColor(Color.rgb(170, 180, 190));
                canvas.drawRect(cx - r, cy - r * 0.8f, cx + r, cy + r * 0.8f, fill);
                stroke.setColor(Color.rgb(90, 100, 110));
                stroke.setStrokeWidth(r * 0.15f);
                for (int i = -2; i <= 2; i++) {
                    float fx = cx + i * r * 0.4f;
                    canvas.drawLine(fx, cy - r * 0.8f, fx, cy + r * 0.8f, stroke);
                }
                break;
            case THERMAL_PASTE:
                fill.setColor(Color.rgb(235, 235, 235));
                canvas.drawCircle(cx, cy, r, fill);
                drawLabel(canvas, "+", cx, cy, Color.rgb(220, 30, 60));
                break;
        }
    }

    private void drawVirus(Canvas canvas, Virus virus, float time) {
        float cx = sx(virus.getX());
        float cy = sy(virus.getY());
        float r = virus.getRadius() * cell;
        stroke.setColor(Color.rgb(255, 60, 90));
        stroke.setStrokeWidth(r * 0.2f);
        for (int i = 0; i < 8; i++) {
            double a = time * 2 + i * Math.PI / 4;
            canvas.drawLine(cx, cy, cx + (float) Math.cos(a) * r * 1.4f, cy + (float) Math.sin(a) * r * 1.4f, stroke);
        }
        fill.setColor(Color.rgb(200, 20, 60));
        canvas.drawCircle(cx, cy, r, fill);
        fill.setColor(Color.WHITE);
        canvas.drawCircle(cx - r * 0.35f, cy - r * 0.2f, r * 0.18f, fill);
        canvas.drawCircle(cx + r * 0.35f, cy - r * 0.2f, r * 0.18f, fill);
    }

    private void drawBall(Canvas canvas, GameWorld world) {
        Ball ball = world.getBall();
        if (world.getGrace() > 0 && ((int) (world.getGrace() * 8)) % 2 == 0) {
            return;
        }
        float cx = sx(ball.getX());
        float cy = sy(ball.getY());
        float r = ball.getRadius() * cell;
        fill.setColor(Color.argb(70, 255, 240, 120));
        canvas.drawCircle(cx, cy, r * 1.6f, fill);
        fill.setShader(new RadialGradient(cx - r * 0.3f, cy - r * 0.3f, r * 1.3f,
                new int[]{Color.WHITE, Color.rgb(255, 230, 60), Color.rgb(230, 120, 0)},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, fill);
        fill.setShader(null);
        if (world.getHeatImmunity() > 0) {
            stroke.setColor(Color.rgb(80, 220, 255));
            stroke.setStrokeWidth(cell * 0.06f);
            canvas.drawCircle(cx, cy, r * 1.4f, stroke);
        }
        if (world.isOverheating()) {
            stroke.setColor(Color.rgb(255, 80, 0));
            stroke.setStrokeWidth(cell * 0.04f);
            canvas.drawCircle(cx, cy, r * 1.2f, stroke);
        }
    }

    private void drawHud(Canvas canvas, GameWorld world) {
        fill.setColor(Color.rgb(10, 14, 12));
        canvas.drawRect(0, 0, canvas.getWidth(), hudHeight, fill);
        text.setTextAlign(Paint.Align.LEFT);
        text.setColor(Color.WHITE);
        text.setTextSize(16 * density);
        float x = 12 * density;
        canvas.drawText(world.getLevel().getName(), x, 24 * density, text);
        String status = String.format(Locale.ROOT, "Czas %.1f s   ♥ %d   %d pkt   Wirusy %d   Zmiana za %d s",
                world.getTimeLeft(), world.getLives(), world.getScore(), world.getViruses().size(),
                (int) Math.ceil(world.getSecondsToNextCycle()));
        text.setTextSize(13 * density);
        text.setColor(world.getTimeLeft() < 10 ? Color.rgb(255, 120, 100) : Color.rgb(200, 230, 200));
        canvas.drawText(status, x, 46 * density, text);
        if (world.getHeatImmunity() > 0) {
            text.setColor(Color.rgb(80, 220, 255));
            canvas.drawText(String.format(Locale.ROOT, "Radiator: %.0f s", Math.ceil(world.getHeatImmunity())),
                    x, 60 * density, text);
        }
        text.setTextAlign(Paint.Align.CENTER);
    }

    private void drawLabel(Canvas canvas, String label, float cx, float cy, int color) {
        text.setTextAlign(Paint.Align.CENTER);
        text.setColor(color);
        text.setTextSize(cell * 0.38f);
        canvas.drawText(label, cx, cy - (text.descent() + text.ascent()) / 2f, text);
    }
}
