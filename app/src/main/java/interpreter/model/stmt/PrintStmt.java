package interpreter.model.stmt;
import interpreter.model.PrgState;
import java.util.Optional;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.value.*;
import interpreter.exceptions.*;
public final class PrintStmt implements IStmt {
    private final IExp exp;
    public PrintStmt(IExp exp) { this.exp = exp; }
    public Optional<PrgState> execute(PrgState state) throws MyException {
        state.getOut().add(exp.eval(state.getSymTable(), state.getHeap()));
        return Optional.empty();
    }
    public String toString() { return "print(" + exp + ")"; }
}
