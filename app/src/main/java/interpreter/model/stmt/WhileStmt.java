package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.*;
import interpreter.exceptions.*;

public record WhileStmt(IExp condition, IStmt body) implements IStmt {
    public PrgState execute(PrgState state) throws MyException {
        if (!(condition.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue result))
            throw new StatementException("while expects a boolean condition");
        if (result.getValue()) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }
        return state;
    }
    public String toString() { return "while (" + condition + ") " + body; }
}
