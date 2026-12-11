package interpreter;

import interpreter.controller.Controller;
import interpreter.controller.GarbageCollector;
import interpreter.model.PrgState;
import interpreter.model.adt.MyHeap;
import interpreter.model.adt.MyStack;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.IValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class A5Test {
    private PrgState emptyState() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();
        return state;
    }

    @Test void stateIdsAreUniqueAndCompletionTracksTheStack() throws Exception {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        assertNotEquals(first.getId(), second.getId());
        assertTrue(first.isNotCompleted());
        first.getExeStack().pop();
        assertFalse(first.isNotCompleted());
        assertThrows(interpreter.exceptions.StatementException.class, first::oneStep);
    }

    @Test void statementsWithoutForkReturnEmptyOptional() throws Exception {
        PrgState state = emptyState();
        assertTrue(new NopStmt().execute(state).isEmpty());
        assertTrue(new CompStmt(new NopStmt(), new NopStmt()).execute(state).isEmpty());
    }

    @Test void forkCopiesTheSymbolTableAndSharesTheOtherStructures() throws Exception {
        PrgState parent = emptyState();
        parent.getSymTable().put("v", new IntValue(10));
        parent.getHeap().allocate(new IntValue(22));
        var child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        assertNotEquals(parent.getId(), child.getId());
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());
        child.getSymTable().update("v", new IntValue(32));
        assertEquals(new IntValue(10), parent.getSymTable().lookup("v"));
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
    }

    @Test void concurrentHeapAllocationsReceiveDistinctAddresses() {
        MyHeap heap = new MyHeap();
        Set<Integer> addresses = ConcurrentHashMap.newKeySet();
        IntStream.range(0, 2_000).parallel().forEach(i -> addresses.add(heap.allocate(new IntValue(i))));
        assertEquals(2_000, addresses.size());
        assertEquals(2_000, heap.getContent().size());
    }

    @Test void schedulerRemovesOnlyCompletedProgramStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = emptyState();
        Controller controller = new Controller(new Repository(running), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(new ArrayList<>(List.of(running, completed))));
    }

    @Test void ex11ProducesTheExpectedValuesRegardlessOfThreadOrder() throws Exception {
        PrgState state = PrgState.of(Examples.EX11);
        new Controller(new Repository(state), false).allStep();
        Map<Integer, Long> counts = state.getOut().toList().stream().map(IntValue.class::cast)
                .map(IntValue::getValue).collect(java.util.stream.Collectors.groupingBy(v -> v, java.util.stream.Collectors.counting()));
        assertEquals(Map.of(10, 1L, 30, 2L, 32, 1L), counts);
        assertEquals(new IntValue(10), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test void garbageCollectorKeepsLocationsReachableOnlyFromAChild() throws Exception {
        MyHeap heap = new MyHeap();
        int address = heap.allocate(new IntValue(7));
        PrgState parent = emptyState();
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        child.getSymTable().put("r", new RefValue(address, new IntType()));
        var roots = GarbageCollector.getAddrFromSymTable(child.getSymTable().toMap().values());
        assertEquals(Set.of(address), GarbageCollector.safeGarbageCollector(roots, heap.getContent()).keySet());
    }
}
