package pl.okienkowe.lab6.game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LevelParser {
    private static final String ALLOWED = "#.SCGOKVcRP";

    private LevelParser() {
    }

    public static Level parse(String id, Reader source) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(source)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return parse(id, lines);
    }

    public static Level parse(String id, List<String> lines) {
        Map<String, String> header = new HashMap<>();
        List<String> grid = new ArrayList<>();
        int firstGridLine = 0;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).replace("﻿", "").trim();
            if (line.isEmpty() || line.startsWith("//")) {
                continue;
            }
            int eq = line.indexOf('=');
            if (grid.isEmpty() && eq > 0) {
                header.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
            } else {
                if (grid.isEmpty()) {
                    firstGridLine = i + 1;
                }
                grid.add(line);
            }
        }
        if (grid.isEmpty()) {
            throw new LevelFormatException(id + ": brak siatki planszy");
        }
        String name = header.getOrDefault("name", id);
        float time = parseNumber(id, header, "time", 60);
        int viruses = (int) parseNumber(id, header, "viruses", 0);
        if (time <= 0) {
            throw new LevelFormatException(id + ": time musi być > 0");
        }
        return build(id, name, time, viruses, grid, firstGridLine);
    }

    private static float parseNumber(String id, Map<String, String> header, String key, float def) {
        String value = header.get(key);
        if (value == null) {
            return def;
        }
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            throw new LevelFormatException(id + ": niepoprawna wartość " + key + "=" + value);
        }
    }

    private static Level build(String id, String name, float time, int viruses, List<String> grid, int firstLine) {
        int rows = grid.size();
        int columns = grid.get(0).length();
        boolean[][] solid = new boolean[rows][columns];
        boolean[][] gpu = new boolean[rows][columns];
        Rect cpu = null;
        float startX = -1;
        float startY = -1;
        List<Circle> holes = new ArrayList<>();
        List<Circle> coffee = new ArrayList<>();
        List<Bonus> bonuses = new ArrayList<>();
        List<float[]> spawns = new ArrayList<>();

        for (int r = 0; r < rows; r++) {
            String row = grid.get(r);
            if (row.length() != columns) {
                throw new LevelFormatException(id + ": wiersz " + (firstLine + r) + " ma długość "
                        + row.length() + ", oczekiwano " + columns);
            }
            for (int c = 0; c < columns; c++) {
                char ch = row.charAt(c);
                if (ALLOWED.indexOf(ch) < 0) {
                    throw new LevelFormatException(id + ": nieznany znak '" + ch + "' w wierszu " + (firstLine + r));
                }
                float cx = c + 0.5f;
                float cy = r + 0.5f;
                switch (ch) {
                    case '#':
                        solid[r][c] = true;
                        break;
                    case 'G':
                        solid[r][c] = true;
                        gpu[r][c] = true;
                        break;
                    case 'S':
                        if (startX >= 0) {
                            throw new LevelFormatException(id + ": więcej niż jeden start S");
                        }
                        startX = cx;
                        startY = cy;
                        break;
                    case 'C':
                        Rect cell = new Rect(c, r, c + 1, r + 1);
                        cpu = cpu == null ? cell : cpu.union(cell);
                        break;
                    case 'O':
                        holes.add(new Circle(cx, cy, GameRules.HOLE_RADIUS));
                        break;
                    case 'K':
                        coffee.add(new Circle(cx, cy, GameRules.COFFEE_RADIUS));
                        break;
                    case 'V':
                        spawns.add(new float[]{cx, cy});
                        break;
                    case '.':
                        break;
                    default:
                        bonuses.add(new Bonus(BonusType.fromSymbol(ch), cx, cy));
                }
            }
        }
        if (startX < 0) {
            throw new LevelFormatException(id + ": brak startu S (złącze zasilania)");
        }
        if (cpu == null) {
            throw new LevelFormatException(id + ": brak celu C (procesor)");
        }
        boolean[][] onlyWalls = new boolean[rows][columns];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                onlyWalls[r][c] = solid[r][c] && !gpu[r][c];
            }
        }
        return new Level(id, name, time, viruses, solid, mergeCells(onlyWalls), mergeCells(gpu), cpu,
                startX, startY, holes, coffee, bonuses, spawns);
    }

    static List<Rect> mergeCells(boolean[][] cells) {
        List<Rect> done = new ArrayList<>();
        Map<Long, int[]> open = new HashMap<>();
        for (int r = 0; r < cells.length; r++) {
            Map<Long, int[]> next = new HashMap<>();
            int c = 0;
            while (c < cells[r].length) {
                if (!cells[r][c]) {
                    c++;
                    continue;
                }
                int start = c;
                while (c < cells[r].length && cells[r][c]) {
                    c++;
                }
                long key = ((long) start << 32) | c;
                int[] rect = open.remove(key);
                if (rect == null) {
                    rect = new int[]{start, r, c, r + 1};
                } else {
                    rect[3] = r + 1;
                }
                next.put(key, rect);
            }
            for (int[] rect : open.values()) {
                done.add(toRect(rect));
            }
            open = next;
        }
        for (int[] rect : open.values()) {
            done.add(toRect(rect));
        }
        return done;
    }

    private static Rect toRect(int[] r) {
        return new Rect(r[0], r[1], r[2], r[3]);
    }
}
