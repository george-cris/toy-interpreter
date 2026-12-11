package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;
import java.util.Optional;

public record ForkStmt(IStmt statement) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) {
        PrgState child = new PrgState(new MyStack<>(), state.getSymTable().copy(), state.getOut(),
                state.getFileTable(), state.getHeap(), statement);
        return Optional.of(child);
    }
    @Override public String toString() { return "fork(" + statement + ")"; }
}
