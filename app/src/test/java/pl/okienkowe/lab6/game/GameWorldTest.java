package pl.okienkowe.lab6.game;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GameWorldTest {
    private static final float DT = 0.02f;
    private static final float G = 9.81f;

    private final List<GameEvent> events = new ArrayList<>();

    private GameWorld world(Level level) {
        GameWorld world = new GameWorld(level, 42);
        world.setListener(events::add);
        return world;
    }

    private static void run(GameWorld world, float seconds, float tiltX, float tiltY) {
        for (float t = 0; t < seconds; t += DT) {
            world.update(DT, tiltX, tiltY);
        }
    }

    @Test
    public void ballRollsInDirectionOfTilt() {
        GameWorld world = world(Levels.corridor());
        float startX = world.getBall().getX();
        run(world, 0.3f, 3f, 0f);
        assertTrue(world.getBall().getX() > startX);
        assertTrue(world.getBall().getVx() > 0);
    }

    @Test
    public void ballDoesNotMoveWithoutTilt() {
        GameWorld world = world(Levels.corridor());
        run(world, 1f, 0f, 0f);
        assertEquals(1.5f, world.getBall().getX(), 1e-4f);
    }

    @Test
    public void reachingCpuWinsLevelAndAddsTimeBonus() {
        GameWorld world = world(Levels.corridor());
        run(world, 3f, G, 0f);
        assertEquals(GameState.WON, world.getState());
        assertTrue(events.contains(GameEvent.LEVEL_COMPLETE));
        int timeBonus = (int) world.getTimeLeft() * GameRules.POINTS_PER_SECOND_LEFT;
        assertEquals(GameRules.LEVEL_POINTS + timeBonus + 3 * GameRules.POINTS_PER_LIFE_LEFT, world.getScore());
        assertTrue(world.getElapsedMillis() > 0);
    }

    @Test
    public void ballBouncesOffWallAndStaysOnBoard() {
        GameWorld world = world(Levels.of("#######", "#..S.C#", "#######"));
        run(world, 0.8f, -G, 0f);
        assertTrue(world.getBall().getX() >= 1 + GameRules.BALL_RADIUS - 1e-4f);
        assertTrue(events.contains(GameEvent.WALL_HIT));
    }

    @Test
    public void ballStaysInsideCorridorVertically() {
        GameWorld world = world(Levels.corridor());
        run(world, 1f, 0f, G);
        assertEquals(2f - GameRules.BALL_RADIUS, world.getBall().getY(), 1e-3f);
    }

    @Test
    public void fallingIntoHoleCostsLifeAndRespawnsAtStart() {
        GameWorld world = world(Levels.of("######", "#SO.C#", "######"));
        run(world, 0.6f, G, 0f);
        assertEquals(2, world.getLives());
        assertTrue(events.contains(GameEvent.SHORT_CIRCUIT));
        assertTrue(world.getGrace() > 0);
        assertEquals(GameState.RUNNING, world.getState());
    }

    @Test
    public void graceProtectsAfterRespawn() {
        GameWorld world = world(Levels.of("######", "#SO.C#", "######"));
        run(world, 0.6f, G, 0f);
        int lives = world.getLives();
        world.getBall().setPosition(2.5f, 1.5f);
        world.update(DT, 0, 0);
        assertEquals(lives, world.getLives());
    }

    @Test
    public void losingAllLivesEndsGame() {
        GameWorld world = world(Levels.of("#####", "#S.O#", "#C###"));
        run(world, 10f, G, 0f);
        assertEquals(0, world.getLives());
        assertEquals(GameState.LOST, world.getState());
        assertTrue(events.contains(GameEvent.GAME_OVER));
    }

    @Test
    public void capacitorGivesPointsOnce() {
        GameWorld world = world(Levels.of("#######", "#Sc..C#", "#######"));
        run(world, 0.4f, 4f, 0f);
        assertEquals(GameRules.CAPACITOR_POINTS, world.getScore());
        assertTrue(world.getBonuses().get(0).isCollected());
        assertEquals(1, count(GameEvent.CAPACITOR_COLLECTED));
    }

    @Test
    public void thermalPasteAddsLifeUpToMaximum() {
        GameWorld world = world(Levels.of("#########", "#SPPP...C", "#########"));
        run(world, 1.5f, 4f, 0f);
        assertEquals(GameRules.MAX_LIVES, world.getLives());
        assertEquals(3, count(GameEvent.PASTE_COLLECTED));
    }

    @Test
    public void heatsinkGivesImmunityToOverheating() {
        GameWorld world = world(Levels.of("######", "#SR..#", "#.GG.#", "#C...#", "######"));
        assertTrue(world.isOverheating());
        run(world, 1.5f, 3f, 0f);
        assertTrue(events.contains(GameEvent.HEATSINK_COLLECTED));
        assertTrue(world.getHeatImmunity() > 0);
        assertFalse(world.isOverheating());
    }

    @Test
    public void hotZoneSlowsBallDown() {
        GameWorld hot = world(Levels.of("##########", "#S.......C", "#.GG.....#", "##########"));
        GameWorld cold = world(Levels.of("##########", "#S.......C", "#.##.....#", "##########"));
        run(hot, 0.4f, 4f, 0f);
        run(cold, 0.4f, 4f, 0f);
        assertTrue(hot.getBall().getX() < cold.getBall().getX());
    }

    @Test
    public void coffeeMakesBallHardToControl() {
        GameWorld coffee = world(Levels.of("##########", "#.K......C", "#S.......#", "##########"));
        GameWorld dry = world(Levels.of("##########", "#........C", "#S.......#", "##########"));
        assertFalse(coffee.isOnCoffee());
        coffee.getBall().setPosition(2.5f, 1.5f);
        dry.getBall().setPosition(2.5f, 1.5f);
        assertTrue(coffee.isOnCoffee());
        run(coffee, 0.1f, 4f, 0f);
        run(dry, 0.1f, 4f, 0f);
        assertTrue(coffee.getBall().getVx() < dry.getBall().getVx());
    }

    @Test
    public void everyCycleSpawnsVirusAndGrowsHotZone() {
        GameWorld world = world(Levels.of("time=100", "##########", "#S.......#", "#.GG...V.#",
                "#........#", "#.......C#", "##########"));
        float radius = world.getHotZone().getRadius();
        assertEquals(0, world.getViruses().size());
        run(world, GameRules.CYCLE_SECONDS + 0.1f, 0f, 0f);
        assertEquals(1, world.getCycle());
        assertEquals(1, world.getViruses().size());
        assertTrue(world.getHotZone().getRadius() > radius);
        assertTrue(events.contains(GameEvent.NEW_VIRUS));
        assertTrue(events.contains(GameEvent.HOT_ZONE_GROWN));
        assertTrue(world.getSecondsToNextCycle() <= GameRules.CYCLE_SECONDS);
    }

    @Test
    public void startVirusesAppearAwayFromBall() {
        GameWorld world = world(Levels.of("viruses=2", "##########", "#S.......#", "#........#",
                "#.......C#", "##########"));
        assertEquals(2, world.getViruses().size());
        for (Virus virus : world.getViruses()) {
            float d = (float) Math.hypot(virus.getX() - world.getBall().getX(), virus.getY() - world.getBall().getY());
            assertTrue(d >= GameRules.VIRUS_MIN_SPAWN_DISTANCE);
        }
    }

    @Test
    public void virusCannotSpawnWhenNoPlaceIsFarEnough() {
        GameWorld world = world(Levels.of("viruses=1", "S.C"));
        assertEquals(0, world.getViruses().size());
    }

    @Test
    public void virusMovesAndHitsBall() {
        GameWorld world = world(Levels.of("viruses=1", "time=60", "#########", "#S.....V#", "#########",
                "#C.......", "#########"));
        run(world, 20f, 0f, 0f);
        assertTrue(events.contains(GameEvent.VIRUS_HIT));
        Virus virus = world.getViruses().get(0);
        assertEquals(GameRules.VIRUS_SPEED, virus.speed(), 1e-3f);
    }

    @Test
    public void timeLimitEndsLevel() {
        GameWorld world = world(Levels.of("time=1", "#######", "#S...C#", "#######"));
        run(world, 1.2f, 0f, 0f);
        assertEquals(GameState.LOST, world.getState());
        assertTrue(events.contains(GameEvent.TIME_UP));
        assertEquals(0f, world.getTimeLeft(), 0f);
    }

    @Test
    public void longFrameIsClampedAndFinishedGameIsFrozen() {
        GameWorld world = world(Levels.corridor());
        world.update(5f, 0f, 0f);
        assertEquals(GameRules.MAX_FRAME_DT, world.getElapsed(), 1e-6f);
        run(world, 3f, G, 0f);
        float elapsed = world.getElapsed();
        world.update(DT, 0f, 0f);
        assertEquals(elapsed, world.getElapsed(), 0f);
    }

    @Test
    public void worldSurvivesSerialization() throws Exception {
        GameWorld world = world(Levels.of("viruses=1", "##########", "#Sc......#", "#........#",
                "#.......C#", "##########"));
        run(world, 0.5f, 3f, 1f);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(world);
        }
        GameWorld copy;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            copy = (GameWorld) in.readObject();
        }
        assertEquals(world.getBall().getX(), copy.getBall().getX(), 0f);
        assertEquals(world.getScore(), copy.getScore());
        assertEquals(world.getElapsed(), copy.getElapsed(), 0f);
        assertEquals(world.getViruses().size(), copy.getViruses().size());
        copy.update(DT, 0f, 0f);
    }

    private int count(GameEvent event) {
        int n = 0;
        for (GameEvent e : events) {
            if (e == event) {
                n++;
            }
        }
        return n;
    }
}
