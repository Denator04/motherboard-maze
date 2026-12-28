package pl.okienkowe.lab6.game;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BallTest {
    private static final float EPS = 1e-4f;

    @Test
    public void velocityGrowsWithAccelerationTimesDt() {
        Ball ball = new Ball(0, 0);
        ball.accelerate(2, -4, 0, 0.5f);
        assertEquals(1f, ball.getVx(), EPS);
        assertEquals(-2f, ball.getVy(), EPS);
    }

    @Test
    public void positionGrowsWithVelocityTimesDt() {
        Ball ball = new Ball(1, 1);
        ball.setVelocity(2, 4);
        ball.move(0.25f);
        assertEquals(1.5f, ball.getX(), EPS);
        assertEquals(2f, ball.getY(), EPS);
    }

    @Test
    public void dampingSlowsBallDown() {
        Ball ball = new Ball(0, 0);
        ball.setVelocity(4, 0);
        ball.accelerate(0, 0, 1f, 0.5f);
        assertEquals(2f, ball.getVx(), EPS);
    }

    @Test
    public void speedIsLimited() {
        Ball ball = new Ball(0, 0);
        ball.accelerate(1000, 1000, 0, 1f);
        assertEquals(GameRules.MAX_SPEED, ball.speed(), 1e-3f);
    }

    @Test
    public void virusKeepsConstantSpeed() {
        Virus virus = new Virus(0, 0, 0);
        virus.setVelocity(0.1f, 0.1f);
        virus.keepSpeed();
        assertEquals(GameRules.VIRUS_SPEED, virus.speed(), 1e-3f);
        virus.setVelocity(0, 0);
        virus.keepSpeed();
        assertTrue(virus.speed() > 0);
    }

    @Test
    public void hotZoneGrowsUpToMax() {
        HotZone zone = new HotZone(0, 0, 1, 1.5f);
        assertTrue(zone.grow(0.4f));
        assertTrue(zone.grow(0.4f));
        assertEquals(1.5f, zone.getRadius(), EPS);
        assertTrue(!zone.grow(0.4f));
    }
}
