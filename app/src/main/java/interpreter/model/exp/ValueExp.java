package interpreter.model.exp;
import interpreter.model.adt.*;
import interpreter.model.value.*;
import interpreter.exceptions.*;
public final class ValueExp implements IExp {
    private final IValue value;
    public ValueExp(IValue value) { this.value = value; }
    public IValue eval(IDictionary<String,IValue> table, IHeap heap) { return value; }
    public String toString() { return value.toString(); }
}
