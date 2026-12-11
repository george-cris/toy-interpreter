package interpreter.model.adt;

import interpreter.model.value.IValue;
import interpreter.exceptions.ADTException;
import java.util.Map;
import java.util.HashMap;

public final class MyHeap implements IHeap {
    private Map<Integer,IValue> cells = new HashMap<>();
    private int nextFree = 1;
    public synchronized boolean isDefined(int address) { return cells.containsKey(address); }
    public synchronized String toString() { return new java.util.TreeMap<>(cells).toString(); }
    public synchronized int allocate(IValue value) {
        int address = nextFree++;
        cells.put(address, value);
        return address;
    }
    public synchronized IValue get(int address) throws ADTException {
        if (!cells.containsKey(address)) throw new ADTException("address " + address + " is not in the heap");
        return cells.get(address);
    }
    public synchronized void update(int address, IValue value) throws ADTException {
        if (!cells.containsKey(address)) throw new ADTException("address " + address + " is not in the heap");
        cells.put(address, value);
    }
    public synchronized Map<Integer,IValue> getContent() { return Map.copyOf(cells); }
    public synchronized void setContent(Map<Integer,IValue> content) { cells = new HashMap<>(content); }
}
