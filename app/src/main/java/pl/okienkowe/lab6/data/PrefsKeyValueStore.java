package pl.okienkowe.lab6.data;

import android.content.Context;
import android.content.SharedPreferences;

import pl.okienkowe.lab6.game.KeyValueStore;

public class PrefsKeyValueStore implements KeyValueStore {
    private static final String FILE = "best_results";

    private final SharedPreferences prefs;

    public PrefsKeyValueStore(Context context) {
        this.prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    @Override
    public long getLong(String key, long defaultValue) {
        return prefs.getLong(key, defaultValue);
    }

    @Override
    public void putLong(String key, long value) {
        prefs.edit().putLong(key, value).apply();
    }

    @Override
    public void clear() {
        prefs.edit().clear().apply();
    }
}
