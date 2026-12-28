package pl.okienkowe.lab6.game;

import java.util.HashMap;
import java.util.Map;

public class MemoryStore implements KeyValueStore {
    private final Map<String, Long> values = new HashMap<>();

    @Override
    public long getLong(String key, long defaultValue) {
        Long value = values.get(key);
        return value == null ? defaultValue : value;
    }

    @Override
    public void putLong(String key, long value) {
        values.put(key, value);
    }

    @Override
    public void clear() {
        values.clear();
    }
}
