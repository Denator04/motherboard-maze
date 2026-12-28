package pl.okienkowe.lab6.game;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TiltFilterTest {
    private static final float EPS = 1e-4f;

    private static TiltFilter direct() {
        return new TiltFilter(1f, 0f);
    }

    @Test
    public void portraitMapsSensorAxesToScreen() {
        TiltFilter f = direct();
        f.update(-3f, 2f, TiltFilter.ROTATION_0);
        assertEquals(3f, f.getX(), EPS);
        assertEquals(2f, f.getY(), EPS);
    }

    @Test
    public void otherRotationsSwapAxes() {
        TiltFilter f = direct();
        f.update(1f, 2f, TiltFilter.ROTATION_90);
        assertEquals(2f, f.getX(), EPS);
        assertEquals(1f, f.getY(), EPS);
        f.update(1f, 2f, TiltFilter.ROTATION_180);
        assertEquals(1f, f.getX(), EPS);
        assertEquals(-2f, f.getY(), EPS);
        f.update(1f, 2f, TiltFilter.ROTATION_270);
        assertEquals(-2f, f.getX(), EPS);
        assertEquals(-1f, f.getY(), EPS);
    }

    @Test
    public void lowPassSmoothsJumps() {
        TiltFilter f = new TiltFilter(0.5f, 0f);
        f.update(0f, 0f, TiltFilter.ROTATION_0);
        f.update(-4f, 4f, TiltFilter.ROTATION_0);
        assertEquals(2f, f.getX(), EPS);
        assertEquals(2f, f.getY(), EPS);
    }

    @Test
    public void deadZoneIgnoresTinyTilt() {
        TiltFilter f = new TiltFilter(1f, 0.5f);
        f.update(-0.3f, 0.6f, TiltFilter.ROTATION_0);
        assertEquals(0f, f.getX(), EPS);
        assertEquals(0.6f, f.getY(), EPS);
    }

    @Test
    public void calibrateSetsNeutralPosition() {
        TiltFilter f = direct();
        f.update(0f, 5f, TiltFilter.ROTATION_0);
        f.calibrate();
        assertEquals(0f, f.getY(), EPS);
        f.update(0f, 7f, TiltFilter.ROTATION_0);
        assertEquals(2f, f.getY(), EPS);
    }

    @Test
    public void resetStartsFilterFromNextReading() {
        TiltFilter f = new TiltFilter(0.1f, 0f);
        f.update(-5f, 0f, TiltFilter.ROTATION_0);
        f.reset();
        f.update(-1f, 0f, TiltFilter.ROTATION_0);
        assertEquals(1f, f.getX(), EPS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsBadAlpha() {
        new TiltFilter(0f, 0f);
    }
}
