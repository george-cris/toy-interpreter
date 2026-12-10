package interpreter.model.adt;
import java.util.HashMap;
import java.util.Map;
import interpreter.exceptions.ADTException;
public class MyDictionary<K,V> implements IDictionary<K,V> {
    private final Map<K,V> data = new HashMap<>();
    public synchronized boolean isDefined(K key) { return data.containsKey(key); }
    public synchronized V lookup(K key) throws ADTException {
        if (!data.containsKey(key)) throw new ADTException("missing key: " + key);
        return data.get(key);
    }
    public synchronized void put(K key,V value) { data.put(key,value); }
    public synchronized void update(K key,V value) throws ADTException {
        if (!data.containsKey(key)) throw new ADTException("missing key: " + key);
        data.put(key,value);
    }
    public synchronized void remove(K key) throws ADTException {
        if (!data.containsKey(key)) throw new ADTException("missing key: " + key);
        data.remove(key);
    }
    public synchronized Map<K,V> toMap() { return java.util.Collections.unmodifiableMap(new HashMap<>(data)); }
    public synchronized IDictionary<K,V> copy() {
        MyDictionary<K,V> result = new MyDictionary<>(); result.data.putAll(data); return result;
    }
    public synchronized String toString() { return data.toString(); }
}
