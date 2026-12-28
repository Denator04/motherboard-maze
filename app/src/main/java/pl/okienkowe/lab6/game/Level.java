package pl.okienkowe.lab6.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Level implements Serializable {
    private final String id;
    private final String name;
    private final float timeLimit;
    private final int startViruses;
    private final int columns;
    private final int rows;
    private final boolean[][] solid;
    private final List<Rect> walls;
    private final List<Rect> gpus;
    private final Rect cpu;
    private final float startX;
    private final float startY;
    private final List<Circle> holes;
    private final List<Circle> coffee;
    private final List<Bonus> bonuses;
    private final List<float[]> virusSpawns;

    Level(String id, String name, float timeLimit, int startViruses, boolean[][] solid,
          List<Rect> walls, List<Rect> gpus, Rect cpu, float startX, float startY,
          List<Circle> holes, List<Circle> coffee, List<Bonus> bonuses, List<float[]> virusSpawns) {
        this.id = id;
        this.name = name;
        this.timeLimit = timeLimit;
        this.startViruses = startViruses;
        this.rows = solid.length;
        this.columns = solid[0].length;
        this.solid = solid;
        this.walls = Collections.unmodifiableList(new ArrayList<>(walls));
        this.gpus = Collections.unmodifiableList(new ArrayList<>(gpus));
        this.cpu = cpu;
        this.startX = startX;
        this.startY = startY;
        this.holes = Collections.unmodifiableList(new ArrayList<>(holes));
        this.coffee = Collections.unmodifiableList(new ArrayList<>(coffee));
        this.bonuses = Collections.unmodifiableList(new ArrayList<>(bonuses));
        this.virusSpawns = Collections.unmodifiableList(new ArrayList<>(virusSpawns));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public float getTimeLimit() {
        return timeLimit;
    }

    public int getStartViruses() {
        return startViruses;
    }

    public int getColumns() {
        return columns;
    }

    public int getRows() {
        return rows;
    }

    public boolean isSolid(int column, int row) {
        if (column < 0 || row < 0 || column >= columns || row >= rows) {
            return true;
        }
        return solid[row][column];
    }

    public List<Rect> getWalls() {
        return walls;
    }

    public List<Rect> getGpus() {
        return gpus;
    }

    public Rect getGpuBounds() {
        Rect bounds = null;
        for (Rect gpu : gpus) {
            bounds = bounds == null ? gpu : bounds.union(gpu);
        }
        return bounds;
    }

    public Rect getCpu() {
        return cpu;
    }

    public float getStartX() {
        return startX;
    }

    public float getStartY() {
        return startY;
    }

    public List<Circle> getHoles() {
        return holes;
    }

    public List<Circle> getCoffee() {
        return coffee;
    }

    public List<Bonus> getBonuses() {
        return bonuses;
    }

    public List<float[]> getVirusSpawns() {
        return virusSpawns;
    }
}
