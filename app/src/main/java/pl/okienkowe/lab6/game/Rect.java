package pl.okienkowe.lab6.game;

import java.io.Serializable;

public final class Rect implements Serializable {
    public final float left;
    public final float top;
    public final float right;
    public final float bottom;

    public Rect(float left, float top, float right, float bottom) {
        if (right < left || bottom < top) {
            throw new IllegalArgumentException("Niepoprawny prostokąt");
        }
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    public float width() {
        return right - left;
    }

    public float height() {
        return bottom - top;
    }

    public float centerX() {
        return (left + right) / 2f;
    }

    public float centerY() {
        return (top + bottom) / 2f;
    }

    public boolean contains(float x, float y) {
        return x >= left && x <= right && y >= top && y <= bottom;
    }

    public Rect union(Rect other) {
        return new Rect(Math.min(left, other.left), Math.min(top, other.top),
                Math.max(right, other.right), Math.max(bottom, other.bottom));
    }
}
