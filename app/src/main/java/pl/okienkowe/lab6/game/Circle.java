package pl.okienkowe.lab6.game;

import java.io.Serializable;

public class Circle implements Serializable {
    protected float x;
    protected float y;
    protected float radius;

    public Circle(float x, float y, float radius) {
        if (radius <= 0) {
            throw new IllegalArgumentException("Promień musi być dodatni");
        }
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getRadius() {
        return radius;
    }

    public boolean containsPoint(float px, float py) {
        float dx = px - x;
        float dy = py - y;
        return dx * dx + dy * dy <= radius * radius;
    }

    public boolean overlaps(Circle other) {
        float dx = other.x - x;
        float dy = other.y - y;
        float r = radius + other.radius;
        return dx * dx + dy * dy < r * r;
    }
}
