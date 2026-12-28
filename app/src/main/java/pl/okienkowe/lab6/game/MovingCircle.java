package pl.okienkowe.lab6.game;

public class MovingCircle extends Circle {
    protected float vx;
    protected float vy;

    public MovingCircle(float x, float y, float radius) {
        super(x, y, radius);
    }

    public float getVx() {
        return vx;
    }

    public float getVy() {
        return vy;
    }

    public float speed() {
        return (float) Math.hypot(vx, vy);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setVelocity(float vx, float vy) {
        this.vx = vx;
        this.vy = vy;
    }

    public void move(float dt) {
        x += vx * dt;
        y += vy * dt;
    }
}
