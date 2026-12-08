package interpreter.controller;

import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GarbageCollectorTest {
    // the state of Ex9 after new(v, 30): v -> (3, int), a -> (2, Ref(int))
    private final List<IValue> symTable = List.of(
            new RefValue(3, new IntType()), new RefValue(2, new RefType(new IntType())));
    private final Map<Integer, IValue> heap = Map.of(
            1, new IntValue(20), 2, new RefValue(1, new IntType()),
            3, new IntValue(30), 4, new IntValue(7));

    @Test
    void keepsTheLocationsReachableThroughTheHeap() {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTable);

        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);

        assertEquals(Set.of(1, 2, 3), kept.keySet()); // 4 is garbage, 1 is not
    }

    @Test
    void theUnsafeCollectorLosesLocationOne() {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTable);

        Map<Integer, IValue> kept = GarbageCollector.unsafeGarbageCollector(roots, heap);

        assertEquals(Set.of(2, 3), kept.keySet()); // this is the bug of Ex9
    }

    @Test
    void getAddrFromSymTableIgnoresValuesThatAreNotReferences() {
        Set<Integer> addresses = GarbageCollector.getAddrFromSymTable(
                List.of(new IntValue(5), new RefValue(2, new IntType())));

        assertEquals(Set.of(2), addresses);
    }

    @Test
    void reachableAddressesFollowsAChainOfReferences() {
        Map<Integer, IValue> chain = Map.of(
                1, new RefValue(2, new IntType()),
                2, new RefValue(3, new IntType()),
                3, new IntValue(1),
                4, new IntValue(9));

        assertEquals(Set.of(1, 2, 3), GarbageCollector.reachableAddresses(Set.of(1), chain));
    }

    @Test
    void reachableAddressesTerminatesOnACycle() {
        Map<Integer, IValue> cycle = Map.of(
                1, new RefValue(2, new IntType()),
                2, new RefValue(1, new IntType()));

        assertEquals(Set.of(1, 2), GarbageCollector.reachableAddresses(Set.of(1), cycle));
    }

    @Test
    void anUnreferencedHeapIsEmptiedCompletely() {
        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(Set.of(), heap);

        assertEquals(Map.of(), kept);
    }

    @Test
    void theNullReferenceKeepsNothing() {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(
                List.of(new RefValue(0, new IntType())));

        assertEquals(Map.of(), GarbageCollector.safeGarbageCollector(roots, heap));
    }
}
