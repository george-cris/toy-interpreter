package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.*;
import interpreter.exceptions.*;

public record WriteHeapStmt(String name, IExp expression) implements IStmt {
    public PrgState execute(PrgState state) throws MyException {
        var table = state.getSymTable();
        if (!table.isDefined(name)) throw new StatementException(name + " is not declared");
        if (!(table.lookup(name) instanceof RefValue ref)) throw new StatementException(name + " is not a reference");
        var heap = state.getHeap();
        if (!heap.isDefined(ref.address())) throw new StatementException("wH: address " + ref.address() + " is not in the heap");
        var value = expression.eval(table, heap);
        if (!ref.locationType().equals(value.getType()))
            throw new StatementException("incompatible value for " + name);
        heap.update(ref.address(), value);
        return state;
    }
    public String toString() { return "wH(" + name + ", " + expression + ")"; }
}
