package pl.okienkowe.lab6.game;

public interface KeyValueStore {
    long getLong(String key, long defaultValue);

    void putLong(String key, long value);

    void clear();
}
