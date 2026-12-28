package pl.okienkowe.lab6.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameWorld implements Serializable {
    private final Level level;
    private final Random random;
    private final Ball ball;
    private final List<Bonus> bonuses = new ArrayList<>();
    private final List<Virus> viruses = new ArrayList<>();
    private final HotZone hotZone;
    private transient GameListener listener;

    private GameState state = GameState.RUNNING;
    private float elapsed;
    private int cycle;
    private int lives = GameRules.START_LIVES;
    private int score;
    private float heatImmunity;
    private float grace;

    public GameWorld(Level level, long seed) {
        this.level = level;
        this.random = new Random(seed);
        this.ball = new Ball(level.getStartX(), level.getStartY());
        for (Bonus bonus : level.getBonuses()) {
            bonuses.add(bonus.copy());
        }
        Rect gpu = level.getGpuBounds();
        if (gpu == null) {
            hotZone = null;
        } else {
            float r = (float) Math.hypot(gpu.width(), gpu.height()) / 2f + GameRules.HOT_ZONE_MARGIN;
            hotZone = new HotZone(gpu.centerX(), gpu.centerY(), r, r + GameRules.HOT_ZONE_MAX_EXTRA);
        }
        for (int i = 0; i < level.getStartViruses(); i++) {
            spawnVirus();
        }
    }

    public void setListener(GameListener listener) {
        this.listener = listener;
    }

    public void update(float dt, float tiltX, float tiltY) {
        if (state != GameState.RUNNING || dt <= 0) {
            return;
        }
        dt = Math.min(dt, GameRules.MAX_FRAME_DT);
        advanceTimers(dt);
        if (state != GameState.RUNNING) {
            return;
        }
        float accelFactor = 1f;
        float damping = GameRules.DAMPING;
        if (isOverheating()) {
            accelFactor = GameRules.HOT_ACCEL_FACTOR;
            damping = GameRules.HOT_DAMPING;
        } else if (isOnCoffee()) {
            accelFactor = GameRules.COFFEE_ACCEL_FACTOR;
            damping = GameRules.COFFEE_DAMPING;
        }
        float ax = tiltX * GameRules.TILT_TO_ACCEL * accelFactor;
        float ay = tiltY * GameRules.TILT_TO_ACCEL * accelFactor;

        int steps = Math.max(1, (int) Math.ceil(GameRules.MAX_SPEED * dt / GameRules.MAX_STEP_DISTANCE));
        float step = dt / steps;
        float strongestHit = 0f;
        for (int i = 0; i < steps; i++) {
            ball.accelerate(ax, ay, damping, step);
            ball.move(step);
            strongestHit = Math.max(strongestHit, collideWithBoard(ball));
            for (Virus virus : viruses) {
                virus.move(step);
                collideWithBoard(virus);
                virus.keepSpeed();
            }
        }
        if (strongestHit >= GameRules.WALL_HIT_SPEED) {
            fire(GameEvent.WALL_HIT);
        }
        checkHazards();
        if (state == GameState.RUNNING) {
            collectBonuses();
            checkGoal();
        }
    }

    private void advanceTimers(float dt) {
        elapsed += dt;
        heatImmunity = Math.max(0f, heatImmunity - dt);
        grace = Math.max(0f, grace - dt);
        while (elapsed >= (cycle + 1) * GameRules.CYCLE_SECONDS) {
            cycle++;
            onNewCycle();
        }
        if (elapsed >= level.getTimeLimit()) {
            state = GameState.LOST;
            fire(GameEvent.TIME_UP);
        }
    }

    private void onNewCycle() {
        if (viruses.size() < GameRules.MAX_VIRUSES && spawnVirus()) {
            fire(GameEvent.NEW_VIRUS);
        }
        if (hotZone != null && hotZone.grow(GameRules.HOT_ZONE_GROWTH)) {
            fire(GameEvent.HOT_ZONE_GROWN);
        }
    }

    boolean spawnVirus() {
        List<float[]> candidates = new ArrayList<>();
        for (float[] p : level.getVirusSpawns()) {
            if (farFromBall(p[0], p[1])) {
                candidates.add(p);
            }
        }
        if (candidates.isEmpty()) {
            for (int r = 0; r < level.getRows(); r++) {
                for (int c = 0; c < level.getColumns(); c++) {
                    if (!level.isSolid(c, r) && farFromBall(c + 0.5f, r + 0.5f)) {
                        candidates.add(new float[]{c + 0.5f, r + 0.5f});
                    }
                }
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }
        float[] p = candidates.get(random.nextInt(candidates.size()));
        viruses.add(new Virus(p[0], p[1], random.nextDouble() * 2 * Math.PI));
        return true;
    }

    private boolean farFromBall(float x, float y) {
        return Math.hypot(x - ball.getX(), y - ball.getY()) >= GameRules.VIRUS_MIN_SPAWN_DISTANCE;
    }

    private float collideWithBoard(MovingCircle body) {
        float hit = Collisions.resolveBounds(body, level.getColumns(), level.getRows(), GameRules.RESTITUTION);
        for (Rect wall : level.getWalls()) {
            hit = Math.max(hit, Collisions.resolveCircleRect(body, wall, GameRules.RESTITUTION));
        }
        for (Rect gpu : level.getGpus()) {
            hit = Math.max(hit, Collisions.resolveCircleRect(body, gpu, GameRules.RESTITUTION));
        }
        return hit;
    }

    private void checkHazards() {
        if (grace > 0) {
            return;
        }
        for (Circle hole : level.getHoles()) {
            if (hole.containsPoint(ball.getX(), ball.getY())) {
                loseLife(GameEvent.SHORT_CIRCUIT);
                return;
            }
        }
        for (Virus virus : viruses) {
            if (virus.overlaps(ball)) {
                loseLife(GameEvent.VIRUS_HIT);
                return;
            }
        }
    }

    private void loseLife(GameEvent reason) {
        lives--;
        fire(reason);
        if (lives <= 0) {
            state = GameState.LOST;
            fire(GameEvent.GAME_OVER);
            return;
        }
        ball.setPosition(level.getStartX(), level.getStartY());
        ball.stop();
        grace = GameRules.RESPAWN_GRACE_SECONDS;
    }

    private void collectBonuses() {
        for (Bonus bonus : bonuses) {
            if (bonus.isCollected() || !bonus.overlaps(ball)) {
                continue;
            }
            bonus.collect();
            switch (bonus.getType()) {
                case CAPACITOR:
                    score += GameRules.CAPACITOR_POINTS;
                    fire(GameEvent.CAPACITOR_COLLECTED);
                    break;
                case HEATSINK:
                    score += GameRules.HEATSINK_POINTS;
                    heatImmunity = GameRules.HEATSINK_SECONDS;
                    fire(GameEvent.HEATSINK_COLLECTED);
                    break;
                case THERMAL_PASTE:
                    score += GameRules.PASTE_POINTS;
                    lives = Math.min(GameRules.MAX_LIVES, lives + 1);
                    fire(GameEvent.PASTE_COLLECTED);
                    break;
            }
        }
    }

    private void checkGoal() {
        if (level.getCpu().contains(ball.getX(), ball.getY())) {
            state = GameState.WON;
            score += GameRules.LEVEL_POINTS
                    + (int) getTimeLeft() * GameRules.POINTS_PER_SECOND_LEFT
                    + lives * GameRules.POINTS_PER_LIFE_LEFT;
            fire(GameEvent.LEVEL_COMPLETE);
        }
    }

    private void fire(GameEvent event) {
        if (listener != null) {
            listener.onGameEvent(event);
        }
    }

    public boolean isOverheating() {
        return hotZone != null && heatImmunity <= 0 && hotZone.containsPoint(ball.getX(), ball.getY());
    }

    public boolean isOnCoffee() {
        for (Circle drop : level.getCoffee()) {
            if (drop.containsPoint(ball.getX(), ball.getY())) {
                return true;
            }
        }
        return false;
    }

    public Level getLevel() {
        return level;
    }

    public Ball getBall() {
        return ball;
    }

    public List<Bonus> getBonuses() {
        return Collections.unmodifiableList(bonuses);
    }

    public List<Virus> getViruses() {
        return Collections.unmodifiableList(viruses);
    }

    public HotZone getHotZone() {
        return hotZone;
    }

    public GameState getState() {
        return state;
    }

    public float getElapsed() {
        return elapsed;
    }

    public float getTimeLeft() {
        return Math.max(0f, level.getTimeLimit() - elapsed);
    }

    public long getElapsedMillis() {
        return Math.round(elapsed * 1000.0);
    }

    public int getCycle() {
        return cycle;
    }

    public float getSecondsToNextCycle() {
        return (cycle + 1) * GameRules.CYCLE_SECONDS - elapsed;
    }

    public int getLives() {
        return lives;
    }

    public int getScore() {
        return score;
    }

    public float getHeatImmunity() {
        return heatImmunity;
    }

    public float getGrace() {
        return grace;
    }
}
