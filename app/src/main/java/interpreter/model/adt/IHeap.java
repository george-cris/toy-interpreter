package interpreter.model.adt;

import interpreter.model.value.IValue;
import interpreter.exceptions.ADTException;
import java.util.Map;

public interface IHeap {
    boolean isDefined(int address);
    int allocate(IValue value);
    IValue get(int address) throws ADTException;
    void update(int address, IValue value) throws ADTException;
    Map<Integer,IValue> getContent();
    void setContent(Map<Integer,IValue> content);
}
