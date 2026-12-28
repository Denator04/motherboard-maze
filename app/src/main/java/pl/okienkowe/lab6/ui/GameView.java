package pl.okienkowe.lab6.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import pl.okienkowe.lab6.game.GameState;
import pl.okienkowe.lab6.game.GameWorld;

public class GameView extends View {
    private static final float TOUCH_TILT = 6f;

    private final BoardRenderer renderer;
    private GameWorld world;
    private boolean running;
    private long lastFrameNanos;
    private float tiltX;
    private float tiltY;
    private boolean touching;
    private float touchX;
    private float touchY;

    public GameView(Context context) {
        this(context, null);
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        renderer = new BoardRenderer(getResources().getDisplayMetrics().density);
        setKeepScreenOn(true);
    }

    public void setWorld(GameWorld world) {
        this.world = world;
        if (getWidth() > 0) {
            renderer.layout(getWidth(), getHeight(), world.getLevel());
        }
        invalidate();
    }

    public void setTilt(float x, float y) {
        tiltX = x;
        tiltY = y;
    }

    public void resume() {
        running = true;
        lastFrameNanos = 0;
        postInvalidateOnAnimation();
    }

    public void pause() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (world != null) {
            renderer.layout(w, h, world.getLevel());
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (world == null) {
            return;
        }
        long now = System.nanoTime();
        if (running && lastFrameNanos != 0) {
            float dt = (now - lastFrameNanos) / 1_000_000_000f;
            float[] tilt = currentTilt();
            world.update(dt, tilt[0], tilt[1]);
        }
        lastFrameNanos = now;
        renderer.draw(canvas, world);
        if (running && world.getState() == GameState.RUNNING) {
            postInvalidateOnAnimation();
        }
    }

    private float[] currentTilt() {
        if (!touching) {
            return new float[]{tiltX, tiltY};
        }
        float dx = renderer.toWorldX(touchX) - world.getBall().getX();
        float dy = renderer.toWorldY(touchY) - world.getBall().getY();
        float len = (float) Math.hypot(dx, dy);
        if (len < 0.2f) {
            return new float[]{0f, 0f};
        }
        return new float[]{dx / len * TOUCH_TILT, dy / len * TOUCH_TILT};
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                touching = true;
                touchX = event.getX();
                touchY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                touching = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                touching = false;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
