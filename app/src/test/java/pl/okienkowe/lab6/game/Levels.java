package pl.okienkowe.lab6.game;

import java.util.Arrays;

final class Levels {
    private Levels() {
    }

    static Level of(String... lines) {
        return LevelParser.parse("test", Arrays.asList(lines));
    }

    static Level corridor() {
        return of("time=60",
                "#######",
                "#S...C#",
                "#######");
    }
}
