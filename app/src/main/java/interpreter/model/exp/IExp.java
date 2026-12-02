package interpreter.model.exp;
import interpreter.model.adt.*;
import interpreter.model.value.*;
import interpreter.exceptions.*;
public interface IExp { IValue eval(IDictionary<String,IValue> symTable, IHeap heap) throws MyException; }
