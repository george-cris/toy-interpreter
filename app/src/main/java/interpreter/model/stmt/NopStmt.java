package interpreter.model.stmt;
import interpreter.model.PrgState;
import java.util.Optional;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.value.*;
import interpreter.exceptions.*;
public final class NopStmt implements IStmt {

    public NopStmt() {  }
    public Optional<PrgState> execute(PrgState state) throws MyException {
        
        return Optional.empty();
    }
    public String toString() { return "nop"; }
}
