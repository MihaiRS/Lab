package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForkStmtTest {
    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        AssignStmt body = new AssignStmt("v", new ValueExp(new IntValue(32)));

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());               // shared
        assertSame(parent.getOut(), child.getOut());                 // shared
        assertSame(parent.getFileTable(), child.getFileTable());     // shared
        assertNotSame(parent.getSymTable(), child.getSymTable());    // a copy

        child.oneStep(); // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void theChildStartsWithTheBodyAsItsOnlyStatement() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        IStmt body = new NopStmt();

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertSame(body, child.getExeStack().pop());
        assertTrue(child.getExeStack().isEmpty());
    }

    @Test
    void aChangeInTheParentIsNotSeenByTheChild() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();

        new AssignStmt("v", new ValueExp(new IntValue(5))).execute(parent);

        assertEquals(new IntValue(5), parent.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), child.getSymTable().lookup("v"));
    }

    @Test
    void forkDoesNotTouchTheStackOfTheParent() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());

        new ForkStmt(new NopStmt()).execute(parent);

        assertEquals(1, parent.getExeStack().toList().size());
    }

    @Test
    void forkPrintsAsForkOfItsBody() {
        assertEquals("fork(nop)", new ForkStmt(new NopStmt()).toString());
    }
}
