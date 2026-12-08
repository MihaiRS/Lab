package interpreter.model;

import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrgStateTest {
    @Test
    void ofCreatesAStateWithAnEmptyHeapAndTheProgramOnTheStack() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.getHeap().getContent().isEmpty());
        assertEquals(1, state.getExeStack().toList().size());
    }

    @Test
    void idsAreDistinct() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void aStateIsNotCompletedUntilItsStackIsEmpty() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());

        state.getExeStack().pop();

        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepExecutesTheTopStatementAndCreatesNoThread() throws Exception {
        PrgState state = PrgState.of(new VarDeclStmt("x", new IntType()));

        Optional<PrgState> created = state.oneStep();

        assertEquals(Optional.empty(), created);
        assertEquals(new IntValue(0), state.getSymTable().lookup("x"));
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepOnAnEmptyStackThrows() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();

        assertThrows(StatementException.class, state::oneStep);
    }

    @Test
    void screenAndLogStringsStartWithTheId() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.toString().startsWith("Id: " + state.getId() + "\n"));
        assertEquals("Id: " + state.getId(), state.toLogString().lines().findFirst().orElseThrow());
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
