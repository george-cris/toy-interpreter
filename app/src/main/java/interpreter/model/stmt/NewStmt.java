package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import java.util.Optional;

public record NewStmt(String name, IExp expression) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) throws MyException {
        var table = state.getSymTable();
        if (!table.isDefined(name)) throw new StatementException("new: " + name + " is not declared");
        if (!(table.lookup(name) instanceof RefValue ref)) throw new StatementException("new: " + name + " is not a reference");
        var value = expression.eval(table, state.getHeap());
        if (!ref.locationType().equals(value.getType()))
            throw new StatementException("new: incompatible value for " + name);
        table.update(name, new RefValue(state.getHeap().allocate(value), ref.locationType()));
        return Optional.empty();
    }
    @Override public String toString() { return "new(" + name + ", " + expression + ")"; }
}
