package pl.okienkowe.lab6.game;

public class HotZone extends Circle {
    private final float maxRadius;

    public HotZone(float x, float y, float radius, float maxRadius) {
        super(x, y, radius);
        this.maxRadius = maxRadius;
    }

    public float getMaxRadius() {
        return maxRadius;
    }

    public boolean grow(float delta) {
        if (radius >= maxRadius) {
            return false;
        }
        radius = Math.min(maxRadius, radius + delta);
        return true;
    }
}
