package interpreter.model.value;

import interpreter.model.type.*;

public record RefValue(int address, IType locationType) implements IValue {
    public RefType getType() { return new RefType(locationType); }
    public String toString() { return "(" + address + ", " + locationType + ")"; }
}
