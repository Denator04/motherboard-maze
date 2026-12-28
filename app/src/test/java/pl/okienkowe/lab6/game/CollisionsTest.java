package pl.okienkowe.lab6.game;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CollisionsTest {
    private static final float EPS = 1e-4f;

    @Test
    public void noCollisionWhenFarAway() {
        MovingCircle c = new MovingCircle(5, 5, 0.5f);
        float hit = Collisions.resolveCircleRect(c, new Rect(0, 0, 1, 1), 0.5f);
        assertEquals(Collisions.NO_COLLISION, hit, EPS);
        assertEquals(5f, c.getX(), EPS);
    }

    @Test
    public void circleHittingWallFromLeftBouncesBack() {
        MovingCircle c = new MovingCircle(1.8f, 0.5f, 0.5f);
        c.setVelocity(4, 0);
        float hit = Collisions.resolveCircleRect(c, new Rect(2, 0, 3, 1), 0.5f);
        assertEquals(4f, hit, EPS);
        assertEquals(1.5f, c.getX(), EPS);
        assertEquals(-2f, c.getVx(), EPS);
        assertEquals(0f, c.getVy(), EPS);
    }

    @Test
    public void circleOnCornerIsPushedDiagonally() {
        MovingCircle c = new MovingCircle(2.8f, 2.8f, 0.5f);
        c.setVelocity(-1, -1);
        Collisions.resolveCircleRect(c, new Rect(0, 0, 2.5f, 2.5f), 0f);
        float dist = (float) Math.hypot(c.getX() - 2.5f, c.getY() - 2.5f);
        assertEquals(0.5f, dist, EPS);
        assertEquals(0f, c.getVx() + c.getVy(), EPS);
    }

    @Test
    public void centerInsideRectIsPushedOutOnNearestSide() {
        MovingCircle c = new MovingCircle(1.1f, 2f, 0.3f);
        Collisions.resolveCircleRect(c, new Rect(1, 0, 4, 4), 0f);
        assertEquals(0.7f, c.getX(), EPS);
    }

    @Test
    public void movingAwayIsNotReflected() {
        MovingCircle c = new MovingCircle(1.8f, 0.5f, 0.5f);
        c.setVelocity(-3, 0);
        float hit = Collisions.resolveCircleRect(c, new Rect(2, 0, 3, 1), 0.5f);
        assertEquals(0f, hit, EPS);
        assertEquals(-3f, c.getVx(), EPS);
    }

    @Test
    public void boundsKeepCircleInsideBoard() {
        MovingCircle c = new MovingCircle(-1, 12, 0.5f);
        c.setVelocity(-2, 3);
        float hit = Collisions.resolveBounds(c, 10, 10, 1f);
        assertTrue(hit > 0);
        assertEquals(0.5f, c.getX(), EPS);
        assertEquals(9.5f, c.getY(), EPS);
        assertEquals(2f, c.getVx(), EPS);
        assertEquals(-3f, c.getVy(), EPS);
    }

    @Test
    public void circlesOverlap() {
        assertTrue(new Circle(0, 0, 1).overlaps(new Circle(1.5f, 0, 1)));
        assertTrue(!new Circle(0, 0, 1).overlaps(new Circle(2.5f, 0, 1)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeRadiusIsRejected() {
        new Circle(0, 0, -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void invertedRectIsRejected() {
        new Rect(2, 0, 1, 1);
    }
}
