package interpreter.model.exp;

import interpreter.model.adt.*;
import interpreter.model.value.*;
import interpreter.exceptions.*;

public record ReadHeapExp(IExp expression) implements IExp {
    public IValue eval(IDictionary<String,IValue> table, IHeap heap) throws MyException {
        if (!(expression.eval(table, heap) instanceof RefValue ref))
            throw new ExpressionException("rH expects a reference");
        if (!heap.isDefined(ref.address())) throw new ExpressionException("rH: address " + ref.address() + " is not in the heap");
        return heap.get(ref.address());
    }
    public String toString() { return "rH(" + expression + ")"; }
}
