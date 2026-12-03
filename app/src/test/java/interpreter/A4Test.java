package interpreter;

import interpreter.controller.*;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.exceptions.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class A4Test {
    private final IntType integer = new IntType();
    private final RefType ref = new RefType(integer);
    private final PrgState state = PrgState.of(new NopStmt());
    private final VarExp v = new VarExp("v");

    private ValueExp number(int n) { return new ValueExp(new IntValue(n)); }

    @Test void defaultAndNestedTypes() throws Exception {
        new VarDeclStmt("v", ref).execute(state);
        assertEquals(ref.defaultValue(), state.getSymTable().lookup("v"));
        assertNotEquals(ref, new RefType(ref));
        assertEquals(new RefValue(0, integer), ref.defaultValue());
        assertEquals(new RefType(ref), new RefType(new RefType(new IntType())));
    }

    @Test void heapAddressesAreFreshEvenAfterCollection() throws Exception {
        var heap = state.getHeap();
        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        heap.setContent(Map.of());
        assertEquals(3, heap.allocate(new IntValue(30)));
        assertThrows(ADTException.class, () -> heap.get(1));
        assertThrows(ADTException.class, () -> heap.update(0, new IntValue(1)));
    }

    @Test void heapOperationsValidateBeforeChangingState() throws Exception {
        var allocate = new NewStmt("v", number(10));
        var write = new WriteHeapStmt("v", number(20));
        var read = new ReadHeapExp(v);
        assertThrows(StatementException.class, () -> allocate.execute(state));
        assertThrows(StatementException.class, () -> write.execute(state));
        state.getSymTable().put("v", new IntValue(1));
        assertThrows(StatementException.class, () -> allocate.execute(state));
        assertThrows(StatementException.class, () -> write.execute(state));
        assertThrows(ExpressionException.class, () -> read.eval(state.getSymTable(), state.getHeap()));
        state.getSymTable().update("v", ref.defaultValue());
        assertThrows(ExpressionException.class, () -> read.eval(state.getSymTable(), state.getHeap()));
        assertThrows(StatementException.class, () -> write.execute(state));
        assertThrows(StatementException.class, () -> new NewStmt("v", v).execute(state));
        assertTrue(state.getHeap().getContent().isEmpty());
        allocate.execute(state);
        assertThrows(StatementException.class, () -> new WriteHeapStmt("v", v).execute(state));
        assertEquals(new IntValue(10), read.eval(state.getSymTable(), state.getHeap()));
        write.execute(state);
        assertEquals(new IntValue(20), read.eval(state.getSymTable(), state.getHeap()));
    }

    @Test void collectorsOnExerciseTwo() {
        Map<Integer,IValue> heap = Map.of(1, new IntValue(7), 2, new IntValue(8),
                3, new RefValue(2, integer), 4, new RefValue(1, integer), 5, new RefValue(4, ref));
        var roots = GarbageCollector.getAddrFromSymTable(List.of(new RefValue(3, ref), ref.defaultValue()));
        assertEquals(Set.of(3), GarbageCollector.unsafeGarbageCollector(roots, heap).keySet());
        assertEquals(Set.of(2,3), GarbageCollector.safeGarbageCollector(roots, heap).keySet());
    }

    @Test void collectedCellsDisappearAfterAStep() throws Exception {
        state.getHeap().allocate(new IntValue(7));
        new Controller(new Repository(state), false).allStep();
        assertTrue(state.getHeap().getContent().isEmpty());
    }

    @Test void examplesFromTheMenu() throws Exception {
        String[] expected = {"[(1, int), (2, Ref(int))]", "[20, 25]", "[20, 35]", "[20]", "[4, 3, 2, 1, 0]"};
        for (int i = 6; i <= 10; i++) {
            var program = PrgState.of(Examples.get(i));
            new Controller(new Repository(program), false).allStep();
            assertEquals(expected[i-6], program.getOut().toString());
        }
    }

    @Test void whileCanRunZeroOrOneTime() throws Exception {
        var loop = new WhileStmt(v, new AssignStmt("v", new ValueExp(new BoolValue(false))));
        for (boolean initial : List.of(false, true)) {
            var program = PrgState.of(loop);
            program.getSymTable().put("v", new BoolValue(initial));
            var controller = new Controller(new Repository(program), false);
            controller.oneStep(program);
            assertEquals(!initial, program.getExeStack().isEmpty());
            controller.allStep();
            assertEquals(new BoolValue(false), program.getSymTable().lookup("v"));
        }
        assertThrows(StatementException.class, () -> new WhileStmt(number(1), loop).execute(state));
    }
}
