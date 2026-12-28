package pl.okienkowe.lab6.game;

import org.junit.Test;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LevelParserTest {

    @Test
    public void parsesHeaderAndAllElements() {
        Level level = LevelParser.parse("l1", new StringReader(
                "name=Testowa\ntime=42\nviruses=2\n"
                        + "######\n"
                        + "#S.cO#\n"
                        + "#KRP.#\n"
                        + "#GG.V#\n"
                        + "#..CC#\n"
                        + "######\n"));
        assertEquals("l1", level.getId());
        assertEquals("Testowa", level.getName());
        assertEquals(42f, level.getTimeLimit(), 0f);
        assertEquals(2, level.getStartViruses());
        assertEquals(6, level.getColumns());
        assertEquals(6, level.getRows());
        assertEquals(1.5f, level.getStartX(), 0f);
        assertEquals(1.5f, level.getStartY(), 0f);
        assertEquals(1, level.getHoles().size());
        assertEquals(1, level.getCoffee().size());
        assertEquals(3, level.getBonuses().size());
        assertEquals(1, level.getVirusSpawns().size());
        assertEquals(1, level.getGpus().size());
        Rect cpu = level.getCpu();
        assertEquals(3f, cpu.left, 0f);
        assertEquals(5f, cpu.right, 0f);
        assertEquals(4f, cpu.top, 0f);
        assertTrue(level.isSolid(0, 0));
        assertTrue(level.isSolid(1, 3));
        assertTrue(!level.isSolid(2, 1));
        assertTrue(level.isSolid(-1, 2));
    }

    @Test
    public void mergesWallCellsIntoRectangles() {
        Level level = Levels.of("####", "#SC#", "####");
        List<Rect> walls = level.getWalls();
        assertEquals(4, walls.size());
        float area = 0;
        for (Rect r : walls) {
            area += r.width() * r.height();
        }
        assertEquals(10f, area, 0f);
    }

    @Test
    public void mergesBlockVertically() {
        boolean[][] cells = {
                {true, true, false},
                {true, true, false},
                {false, false, false}};
        List<Rect> rects = LevelParser.mergeCells(cells);
        assertEquals(1, rects.size());
        assertEquals(2f, rects.get(0).height(), 0f);
        assertEquals(2f, rects.get(0).width(), 0f);
    }

    @Test
    public void defaultsWhenHeaderMissing() {
        Level level = Levels.of("SC");
        assertEquals("test", level.getName());
        assertEquals(60f, level.getTimeLimit(), 0f);
        assertNull(level.getGpuBounds());
        assertNotNull(level.getCpu());
    }

    @Test(expected = LevelFormatException.class)
    public void rejectsMissingStart() {
        Levels.of("#..C#");
    }

    @Test(expected = LevelFormatException.class)
    public void rejectsMissingCpu() {
        Levels.of("#S..#");
    }

    @Test(expected = LevelFormatException.class)
    public void rejectsTwoStarts() {
        Levels.of("SSC");
    }

    @Test(expected = LevelFormatException.class)
    public void rejectsUnknownCharacter() {
        Levels.of("S.X.C");
    }

    @Test(expected = LevelFormatException.class)
    public void rejectsRaggedRows() {
        Levels.of("#S#", "#C");
    }

    @Test(expected = LevelFormatException.class)
    public void rejectsBadNumber() {
        Levels.of("time=dużo", "SC");
    }

    @Test(expected = LevelFormatException.class)
    public void rejectsEmptyGrid() {
        Levels.of("name=pusta");
    }
}
