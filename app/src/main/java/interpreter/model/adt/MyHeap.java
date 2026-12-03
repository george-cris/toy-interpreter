package interpreter.model.adt;

import interpreter.model.value.IValue;
import interpreter.exceptions.ADTException;
import java.util.Map;
import java.util.HashMap;

public final class MyHeap implements IHeap {
    private Map<Integer,IValue> cells = new HashMap<>();
    private int nextFree = 1;

    public boolean isDefined(int address) { return cells.containsKey(address); }
    public String toString() { return new java.util.TreeMap<>(cells).toString(); }
    public int allocate(IValue value) {
        int address = nextFree++;
        cells.put(address, value);
        return address;
    }
    public IValue get(int address) throws ADTException {
        if (!cells.containsKey(address)) throw new ADTException("address " + address + " is not in the heap");
        return cells.get(address);
    }
    public void update(int address, IValue value) throws ADTException {
        get(address);
        cells.put(address, value);
    }
    public Map<Integer,IValue> getContent() { return Map.copyOf(cells); }
    public void setContent(Map<Integer,IValue> content) { cells = new HashMap<>(content); }
}
