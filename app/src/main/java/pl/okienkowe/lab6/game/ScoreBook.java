package pl.okienkowe.lab6.game;

import java.util.Locale;

public class ScoreBook {
    public static final long NO_TIME = -1L;

    private final KeyValueStore store;

    public ScoreBook(KeyValueStore store) {
        this.store = store;
    }

    public long getBestTimeMillis(String levelId) {
        return store.getLong("time_" + levelId, NO_TIME);
    }

    public int getBestScore(String levelId) {
        return (int) store.getLong("score_" + levelId, 0);
    }

    public Result submit(String levelId, long timeMillis, int score) {
        if (timeMillis < 0) {
            throw new IllegalArgumentException("Czas nie może być ujemny");
        }
        long bestTime = getBestTimeMillis(levelId);
        boolean newTime = bestTime == NO_TIME || timeMillis < bestTime;
        boolean newScore = score > getBestScore(levelId);
        if (newTime) {
            store.putLong("time_" + levelId, timeMillis);
        }
        if (newScore) {
            store.putLong("score_" + levelId, score);
        }
        return new Result(newTime, newScore);
    }

    public void clear() {
        store.clear();
    }

    public static String formatTime(long millis) {
        if (millis < 0) {
            return "–";
        }
        long minutes = millis / 60000;
        long seconds = (millis / 1000) % 60;
        long tenths = (millis / 100) % 10;
        return String.format(Locale.ROOT, "%d:%02d.%d", minutes, seconds, tenths);
    }

    public static final class Result {
        public final boolean newBestTime;
        public final boolean newBestScore;

        public Result(boolean newBestTime, boolean newBestScore) {
            this.newBestTime = newBestTime;
            this.newBestScore = newBestScore;
        }
    }
}
