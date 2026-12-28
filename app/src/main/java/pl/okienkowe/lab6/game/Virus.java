package pl.okienkowe.lab6.game;

public class Virus extends MovingCircle {

    public Virus(float x, float y, double angle) {
        super(x, y, GameRules.VIRUS_RADIUS);
        vx = (float) (Math.cos(angle) * GameRules.VIRUS_SPEED);
        vy = (float) (Math.sin(angle) * GameRules.VIRUS_SPEED);
    }

    public void keepSpeed() {
        float speed = speed();
        if (speed < 1e-3f) {
            vx = GameRules.VIRUS_SPEED;
            vy = 0;
            return;
        }
        float k = GameRules.VIRUS_SPEED / speed;
        vx *= k;
        vy *= k;
    }
}
