package interpreter.model.exp;

import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;

public record ReadHeapExp(IExp expression) implements IExp {
    @Override public IValue eval(IDictionary<String,IValue> table, IHeap heap) throws MyException {
        if (!(expression.eval(table, heap) instanceof RefValue ref))
            throw new ExpressionException("rH: expression is not a reference");
        if (!heap.isDefined(ref.address()))
            throw new ExpressionException("rH: address " + ref.address() + " is not in the heap");
        return heap.get(ref.address());
    }
    @Override public String toString() { return "rH(" + expression + ")"; }
}
