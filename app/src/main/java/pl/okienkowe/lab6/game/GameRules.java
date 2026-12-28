package pl.okienkowe.lab6.game;

public final class GameRules {
    public static final float BALL_RADIUS = 0.32f;
    public static final float HOLE_RADIUS = 0.36f;
    public static final float COFFEE_RADIUS = 0.8f;
    public static final float BONUS_RADIUS = 0.3f;
    public static final float VIRUS_RADIUS = 0.28f;

    public static final float TILT_TO_ACCEL = 1.6f;
    public static final float DAMPING = 0.5f;
    public static final float RESTITUTION = 0.45f;
    public static final float MAX_SPEED = 9f;
    public static final float MAX_FRAME_DT = 0.05f;
    public static final float MAX_STEP_DISTANCE = BALL_RADIUS / 2f;
    public static final float WALL_HIT_SPEED = 3f;

    public static final float HOT_ACCEL_FACTOR = 0.4f;
    public static final float HOT_DAMPING = 3.5f;
    public static final float COFFEE_ACCEL_FACTOR = 0.35f;
    public static final float COFFEE_DAMPING = 0f;

    public static final float VIRUS_SPEED = 1.6f;
    public static final float VIRUS_MIN_SPAWN_DISTANCE = 3f;
    public static final int MAX_VIRUSES = 8;

    public static final float CYCLE_SECONDS = 15f;
    public static final float HOT_ZONE_MARGIN = 1f;
    public static final float HOT_ZONE_GROWTH = 0.4f;
    public static final float HOT_ZONE_MAX_EXTRA = 2f;

    public static final float HEATSINK_SECONDS = 8f;
    public static final float RESPAWN_GRACE_SECONDS = 1.5f;
    public static final int START_LIVES = 3;
    public static final int MAX_LIVES = 5;

    public static final int CAPACITOR_POINTS = 10;
    public static final int HEATSINK_POINTS = 5;
    public static final int PASTE_POINTS = 5;
    public static final int LEVEL_POINTS = 100;
    public static final int POINTS_PER_SECOND_LEFT = 5;
    public static final int POINTS_PER_LIFE_LEFT = 20;

    private GameRules() {
    }
}
