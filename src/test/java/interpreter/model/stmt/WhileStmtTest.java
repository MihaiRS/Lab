package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.controller.Controller;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WhileStmtTest {
    @TempDir
    Path dir;

    private PrgState emptyStackState() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();
        return state;
    }

    // int v; int c; v = n; c = 0; while (v > 0) (v = v - 1; c = c + 1); print(c)
    private PrgState runLoopFor(int n) throws Exception {
        IStmt body = new CompStmt(
                new AssignStmt("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1)))),
                new AssignStmt("c", new ArithExp(ArithOp.ADD, new VarExp("c"), new ValueExp(new IntValue(1)))));
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new VarDeclStmt("c", new IntType()),
                        new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(n))),
                                new CompStmt(new AssignStmt("c", new ValueExp(new IntValue(0))),
                                        new CompStmt(new WhileStmt(
                                                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                                body),
                                                new PrintStmt(new VarExp("c")))))));
        PrgState state = PrgState.of(program);
        new Controller(new Repository(state, dir.resolve("log.txt").toString()), false).allStep();
        return state;
    }

    @Test
    void aTrueConditionPushesTheLoopAndThenTheBody() throws MyException {
        PrgState state = emptyStackState();
        IStmt body = new NopStmt();
        WhileStmt loop = new WhileStmt(new ValueExp(new BoolValue(true)), body);

        loop.execute(state);

        assertSame(body, state.getExeStack().pop());  // the body runs first
        assertSame(loop, state.getExeStack().pop());  // then the loop again
    }

    @Test
    void aFalseConditionLeavesTheStackUntouched() throws MyException {
        PrgState state = emptyStackState();

        new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt()).execute(state);

        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void aNonBooleanConditionThrows() throws MyException {
        PrgState state = emptyStackState();
        WhileStmt loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());

        assertThrows(StatementException.class, () -> loop.execute(state));
    }

    @Test
    void theLoopRunsZeroTimes() throws Exception {
        assertEquals(new IntValue(0), runLoopFor(0).getOut().get(0));
    }

    @Test
    void theLoopRunsOnce() throws Exception {
        assertEquals(new IntValue(1), runLoopFor(1).getOut().get(0));
    }

    @Test
    void theLoopRunsSeveralTimes() throws Exception {
        assertEquals(new IntValue(5), runLoopFor(5).getOut().get(0));
    }
}
