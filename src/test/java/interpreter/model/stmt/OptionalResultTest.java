package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

// The statements of A2-A4 change the state they receive but create no thread.
class OptionalResultTest {
    @TempDir
    Path dir;

    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("n", new IntType()).execute(state);
        new VarDeclStmt("r", new RefType(new IntType())).execute(state);
    }

    private void assertNoThread(IStmt statement) throws MyException {
        assertEquals(Optional.empty(), statement.execute(state));
    }

    @Test
    void basicStatementsCreateNoThread() throws MyException {
        assertNoThread(new NopStmt());
        assertNoThread(new VarDeclStmt("x", new IntType()));
        assertNoThread(new AssignStmt("n", new ValueExp(new IntValue(1))));
        assertNoThread(new PrintStmt(new VarExp("n")));
    }

    @Test
    void controlStatementsCreateNoThread() throws MyException {
        assertNoThread(new IfStmt(new ValueExp(new BoolValue(true)), new NopStmt(), new NopStmt()));
        assertNoThread(new CompStmt(new NopStmt(), new NopStmt()));
        assertNoThread(new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt()));
    }

    @Test
    void heapStatementsCreateNoThread() throws MyException {
        assertNoThread(new NewStmt("r", new ValueExp(new IntValue(5))));
        assertNoThread(new WriteHeapStmt("r", new ValueExp(new IntValue(6))));
    }

    @Test
    void fileStatementsCreateNoThread() throws Exception {
        Path file = dir.resolve("numbers.in");
        Files.writeString(file, "7\n");
        ValueExp name = new ValueExp(new StringValue(file.toString()));

        assertNoThread(new OpenRFileStmt(name));
        assertNoThread(new ReadFileStmt(name, "n"));
        assertNoThread(new CloseRFileStmt(name)); // closes the reader: the temp folder can be deleted
    }
}
