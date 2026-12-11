package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import java.util.Optional;

public record WriteHeapStmt(String name, IExp expression) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) throws MyException {
        var table = state.getSymTable();
        if (!table.isDefined(name)) throw new StatementException("wH: " + name + " is not declared");
        if (!(table.lookup(name) instanceof RefValue ref)) throw new StatementException("wH: " + name + " is not a reference");
        if (!state.getHeap().isDefined(ref.address()))
            throw new StatementException("wH: address " + ref.address() + " is not in the heap");
        IValue value = expression.eval(table, state.getHeap());
        if (!ref.locationType().equals(value.getType()))
            throw new StatementException("wH: incompatible value for " + name);
        state.getHeap().update(ref.address(), value);
        return Optional.empty();
    }
    @Override public String toString() { return "wH(" + name + ", " + expression + ")"; }
}
