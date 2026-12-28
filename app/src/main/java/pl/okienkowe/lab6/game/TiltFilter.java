package pl.okienkowe.lab6.game;

import java.io.Serializable;

public class TiltFilter implements Serializable {
    public static final int ROTATION_0 = 0;
    public static final int ROTATION_90 = 1;
    public static final int ROTATION_180 = 2;
    public static final int ROTATION_270 = 3;

    private final float alpha;
    private final float deadZone;
    private float filteredX;
    private float filteredY;
    private float neutralX;
    private float neutralY;
    private boolean initialized;

    public TiltFilter(float alpha, float deadZone) {
        if (alpha <= 0 || alpha > 1) {
            throw new IllegalArgumentException("alpha musi być w (0, 1]");
        }
        this.alpha = alpha;
        this.deadZone = deadZone;
    }

    public void update(float sensorX, float sensorY, int displayRotation) {
        float sx;
        float sy;
        switch (displayRotation) {
            case ROTATION_90:
                sx = sensorY;
                sy = sensorX;
                break;
            case ROTATION_180:
                sx = sensorX;
                sy = -sensorY;
                break;
            case ROTATION_270:
                sx = -sensorY;
                sy = -sensorX;
                break;
            default:
                sx = -sensorX;
                sy = sensorY;
        }
        if (!initialized) {
            filteredX = sx;
            filteredY = sy;
            initialized = true;
        } else {
            filteredX += alpha * (sx - filteredX);
            filteredY += alpha * (sy - filteredY);
        }
    }

    public void calibrate() {
        neutralX = filteredX;
        neutralY = filteredY;
    }

    public void reset() {
        initialized = false;
        filteredX = 0;
        filteredY = 0;
    }

    public float getX() {
        return applyDeadZone(filteredX - neutralX);
    }

    public float getY() {
        return applyDeadZone(filteredY - neutralY);
    }

    private float applyDeadZone(float value) {
        return Math.abs(value) < deadZone ? 0f : value;
    }
}
