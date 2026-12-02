package interpreter.model;

import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrgStateTest {
    @Test
    void ofCreatesAStateWithAnEmptyHeapAndTheProgramOnTheStack() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.getHeap().getContent().isEmpty());
        assertEquals(1, state.getExeStack().toList().size());
    }

    @Test
    void logStringEndsWithTheHeapSectionWithSortedAddresses() {
        PrgState state = PrgState.of(new NopStmt());
        state.getHeap().allocate(new IntValue(20));
        state.getHeap().allocate(new IntValue(30));

        List<String> lines = state.toLogString().lines().toList();

        int heapIndex = lines.indexOf("Heap:");
        assertTrue(lines.indexOf("FileTable:") < heapIndex);
        assertEquals("1 --> 20", lines.get(heapIndex + 1));
        assertEquals("2 --> 30", lines.get(heapIndex + 2));
    }
}
