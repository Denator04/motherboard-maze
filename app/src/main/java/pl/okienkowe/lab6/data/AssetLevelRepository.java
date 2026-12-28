package pl.okienkowe.lab6.data;

import android.content.res.AssetManager;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import pl.okienkowe.lab6.game.Level;
import pl.okienkowe.lab6.game.LevelParser;

public class AssetLevelRepository {
    private static final String DIR = "levels";

    private final AssetManager assets;
    private final List<String> files;

    public AssetLevelRepository(AssetManager assets) {
        this.assets = assets;
        try {
            String[] names = assets.list(DIR);
            List<String> list = new ArrayList<>();
            if (names != null) {
                for (String name : names) {
                    if (name.endsWith(".txt")) {
                        list.add(name);
                    }
                }
            }
            Collections.sort(list);
            this.files = Collections.unmodifiableList(list);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public int count() {
        return files.size();
    }

    public Level load(int index) {
        String file = files.get(index);
        try (Reader reader = new InputStreamReader(assets.open(DIR + "/" + file), StandardCharsets.UTF_8)) {
            return LevelParser.parse(file.replace(".txt", ""), reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<Level> loadAll() {
        Level[] levels = new Level[files.size()];
        for (int i = 0; i < levels.length; i++) {
            levels[i] = load(i);
        }
        return Arrays.asList(levels);
    }
}
