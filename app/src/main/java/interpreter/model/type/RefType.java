package interpreter.model.type;

import interpreter.model.value.RefValue;

public record RefType(IType inner) implements IType {
    public RefValue defaultValue() { return new RefValue(0, inner); }
    public String toString() { return "Ref(" + inner + ")"; }
}
