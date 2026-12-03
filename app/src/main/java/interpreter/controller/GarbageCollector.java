package interpreter.controller;

import java.util.*;
import java.util.stream.Collectors;
import interpreter.model.value.*;

public final class GarbageCollector {
    private GarbageCollector() {}

    public static Set<Integer> getAddrFromSymTable(Collection<IValue> values) {
        return values.stream().filter(RefValue.class::isInstance).map(RefValue.class::cast)
                .map(RefValue::address).collect(Collectors.toSet());
    }
    public static Set<Integer> reachableAddresses(Set<Integer> roots, Map<Integer,IValue> heap) {
        Set<Integer> seen = new HashSet<>();
        var pending = new ArrayDeque<>(roots);
        while (!pending.isEmpty()) {
            int address = pending.pop();
            if (!heap.containsKey(address) || !seen.add(address)) continue;
            if (heap.get(address) instanceof RefValue ref) pending.push(ref.address());
        }
        return seen;
    }
    public static Map<Integer,IValue> unsafeGarbageCollector(Set<Integer> roots, Map<Integer,IValue> heap) {
        return keep(roots, heap);
    }
    public static Map<Integer,IValue> safeGarbageCollector(Set<Integer> roots, Map<Integer,IValue> heap) {
        return keep(reachableAddresses(roots, heap), heap);
    }
    private static Map<Integer,IValue> keep(Set<Integer> addresses, Map<Integer,IValue> heap) {
        return heap.entrySet().stream().filter(e -> addresses.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
