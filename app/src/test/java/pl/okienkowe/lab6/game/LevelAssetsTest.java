package pl.okienkowe.lab6.game;

import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LevelAssetsTest {

    private static File[] levelFiles() {
        File dir = new File("src/main/assets/levels");
        if (!dir.isDirectory()) {
            dir = new File("app/src/main/assets/levels");
        }
        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));
        assertNotNull("Brak katalogu z poziomami", files);
        Arrays.sort(files);
        return files;
    }

    private static Level load(File file) throws IOException {
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return LevelParser.parse(file.getName().replace(".txt", ""), reader);
        }
    }

    @Test
    public void thereAreThreeLevels() {
        assertEquals(3, levelFiles().length);
    }

    @Test
    public void everyLevelHasPathFromPowerConnectorToCpuAvoidingHoles() throws IOException {
        for (File file : levelFiles()) {
            Level level = load(file);
            assertTrue(file.getName() + ": brak ścieżki do procesora", pathExists(level));
        }
    }

    @Test
    public void laterLevelsAreHarder() throws IOException {
        File[] files = levelFiles();
        for (int i = 1; i < files.length; i++) {
            Level previous = load(files[i - 1]);
            Level current = load(files[i]);
            assertTrue(current.getTimeLimit() <= previous.getTimeLimit());
            assertTrue(current.getStartViruses() >= previous.getStartViruses());
            assertTrue(solidCells(current) >= solidCells(previous));
        }
    }

    private static int solidCells(Level level) {
        int count = 0;
        for (int r = 0; r < level.getRows(); r++) {
            for (int c = 0; c < level.getColumns(); c++) {
                if (level.isSolid(c, r)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static boolean pathExists(Level level) {
        int cols = level.getColumns();
        int rows = level.getRows();
        boolean[][] blocked = new boolean[rows][cols];
        for (Circle hole : level.getHoles()) {
            blocked[(int) hole.getY()][(int) hole.getX()] = true;
        }
        boolean[][] seen = new boolean[rows][cols];
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{(int) level.getStartX(), (int) level.getStartY()});
        seen[(int) level.getStartY()][(int) level.getStartX()] = true;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            if (level.getCpu().contains(p[0] + 0.5f, p[1] + 0.5f)) {
                return true;
            }
            for (int[] d : dirs) {
                int c = p[0] + d[0];
                int r = p[1] + d[1];
                if (!level.isSolid(c, r) && !blocked[r][c] && !seen[r][c]) {
                    seen[r][c] = true;
                    queue.add(new int[]{c, r});
                }
            }
        }
        return false;
    }
}
