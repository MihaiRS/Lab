package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

// Shared by all threads when used as the FileTable, so every method is synchronized.
public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> dictionary = new HashMap<>();

    @Override
    public synchronized boolean isDefined(K key) {
        return dictionary.containsKey(key);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key is not defined: " + key);
        }
        return dictionary.get(key);
    }

    @Override
    public synchronized void put(K key, V value) {
        dictionary.put(key, value);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key is not defined: " + key);
        }
        dictionary.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key is not defined: " + key);
        }
        dictionary.remove(key);
    }

    @Override
    public synchronized Map<K, V> toMap() {
        return Map.copyOf(dictionary);
    }

    // Enough for the SymTable of a child thread: the values are immutable,
    // so a new map with the same entries is independent of the old one.
    @Override
    public synchronized IDictionary<K, V> copy() {
        MyDictionary<K, V> copy = new MyDictionary<>();
        copy.dictionary.putAll(dictionary);
        return copy;
    }

    @Override
    public synchronized String toString() {
        return dictionary.toString();
    }
}
