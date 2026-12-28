package pl.okienkowe.lab6.game;

public class Ball extends MovingCircle {

    public Ball(float x, float y) {
        super(x, y, GameRules.BALL_RADIUS);
    }

    public void accelerate(float ax, float ay, float damping, float dt) {
        vx += ax * dt;
        vy += ay * dt;
        float keep = Math.max(0f, 1f - damping * dt);
        vx *= keep;
        vy *= keep;
        float speed = speed();
        if (speed > GameRules.MAX_SPEED) {
            float k = GameRules.MAX_SPEED / speed;
            vx *= k;
            vy *= k;
        }
    }

    public void stop() {
        vx = 0;
        vy = 0;
    }
}
