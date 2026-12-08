package interpreter.controller;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControllerTest {
    @TempDir
    Path dir;

    private Repository repositoryFor(PrgState state) {
        return new Repository(state, dir.resolve("log.txt").toString());
    }

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        new Controller(repositoryFor(state), false).allStep(); // display off
        return state;
    }

    private long countLines(String text) throws Exception {
        return Files.readAllLines(dir.resolve("log.txt")).stream().filter(text::equals).count();
    }

    private List<IValue> out(PrgState state) {
        return state.getOut().toList();
    }

    // ---- A2 and A3 examples
    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        assertEquals(new IntValue(18), run(Examples.EX2).getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        assertEquals(new IntValue(2), run(Examples.EX3).getOut().get(0));
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");

        PrgState state = run(Examples.fileExample(in.toString()));

        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithAnEmptyFilePrintsZeros() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");

        PrgState state = run(Examples.fileExample(in.toString()));

        assertEquals(new IntValue(0), state.getOut().get(0));
        assertEquals(new IntValue(0), state.getOut().get(1));
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState state = run(Examples.EX5);

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(5), state.getOut().get(0));
    }

    // ---- the log file
    @Test
    void logFileContainsTheSectionsInOrder() throws Exception {
        run(Examples.EX1);

        String log = Files.readString(dir.resolve("log.txt"));
        int id = log.indexOf("Id:");
        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");
        int e = log.indexOf("Heap:");
        assertTrue(0 <= id && id < a && a < b && b < c && c < d && d < e);
    }

    @Test
    void logFileHoldsTwoStatesPerStep() throws Exception {
        run(Examples.EX1); // 5 statements: the state before and after every step

        assertEquals(10L, countLines("ExeStack:"));
    }

    // ---- one step of one thread (moved from the controller to PrgState)
    @Test
    void oneStepExecutesNextStatement() throws Exception {
        PrgState state = PrgState.of(new VarDeclStmt("x", new IntType()));

        state.oneStep();

        assertEquals(new IntValue(0), state.getSymTable().lookup("x"));
    }

    @Test
    void oneStepOnEmptyStackThrows() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();

        assertThrows(StatementException.class, () -> state.oneStep());
    }

    // ---- A4 examples
    @Test
    void example6LeavesTheExpectedHeapSymTableAndOut() throws Exception {
        PrgState state = run(Examples.EX6);

        assertEquals(Map.of(1, new IntValue(20), 2, new RefValue(1, new IntType())),
                state.getHeap().getContent());
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new RefValue(2, new RefType(new IntType())), state.getSymTable().lookup("a"));
        assertEquals(List.of(new RefValue(1, new IntType()), new RefValue(2, new RefType(new IntType()))),
                out(state));
    }

    @Test
    void example7Prints20And25() throws Exception {
        assertEquals(List.of(new IntValue(20), new IntValue(25)), out(run(Examples.EX7)));
    }

    @Test
    void example8WritesTheHeapAndPrints20And35() throws Exception {
        PrgState state = run(Examples.EX8);

        assertEquals(List.of(new IntValue(20), new IntValue(35)), out(state));
        assertEquals(Map.of(1, new IntValue(30)), state.getHeap().getContent());
    }

    @Test
    void example9Prints20BecauseTheCollectorIsSafe() throws Exception {
        assertEquals(List.of(new IntValue(20)), out(run(Examples.EX9)));
    }

    @Test
    void example9KeepsAllThreeLocations() throws Exception {
        assertEquals(Set.of(1, 2, 3), run(Examples.EX9).getHeap().getContent().keySet());
    }

    @Test
    void example10CountsDownFromFourToZero() throws Exception {
        assertEquals(
                List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                out(run(Examples.EX10)));
    }

    @Test
    void garbageIsRemovedBetweenTheRounds() throws Exception {
        // Ref int v; new(v, 20); new(v, 30); nop: location 1 is garbage; the collector runs
        // before the round that executes nop, so it is gone at the end
        IStmt program = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))),
                                new NopStmt())));

        PrgState state = run(program);

        assertEquals(Map.of(2, new IntValue(30)), state.getHeap().getContent());
    }

    // ---- A5: the scheduler
    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState finished = PrgState.of(new NopStmt());
        finished.getExeStack().pop();
        Controller controller = new Controller(repositoryFor(running), false);

        List<PrgState> remaining = controller.removeCompletedPrg(List.of(running, finished));

        assertEquals(1, remaining.size());
        assertSame(running, remaining.get(0));
    }

    @Test
    void example11GivesTheResultOfTheLab() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        Repository repository = repositoryFor(main);

        new Controller(repository, false).allStep();

        // the order of the prints of two threads may vary: compare without the order
        assertEquals(Set.of(10, 30, 32), intsOf(main.getOut().toList()));
        assertEquals(4, main.getOut().size());
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());
        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), main.getSymTable().lookup("a"));

        PrgState child = repository.getPrgList().get(0); // the last round: only the child is left
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), child.getSymTable().lookup("a"));
    }

    private Set<Integer> intsOf(List<IValue> values) {
        Set<Integer> result = new HashSet<>();
        for (IValue value : values) {
            result.add(((IntValue) value).getVal());
        }
        return result;
    }

    @Test
    void example11LogsTheStatesOfTwoThreads() throws Exception {
        run(Examples.EX11);

        Set<String> ids = new HashSet<>();
        for (String line : Files.readAllLines(dir.resolve("log.txt"))) {
            if (line.startsWith("Id: ")) {
                ids.add(line);
            }
        }
        assertEquals(2, ids.size());
    }

    @Test
    void aFailureInAThreadIsReportedAsAnInterpreterException() {
        // the child prints an undeclared variable: the error happens in a worker thread
        IStmt program = new ForkStmt(new PrintStmt(new VarExp("x")));

        assertThrows(ExpressionException.class, () -> run(program));
    }

    @Test
    void theGarbageCollectorKeepsALocationReachableOnlyFromAChildThread() throws Exception {
        // Ref int a; new(a, 20); fork(nop; nop; print(rH(a))); new(a, 30)
        // the main thread overwrites a: location 1 is referred to only by the SymTable of the child
        IStmt child = new CompStmt(new NopStmt(),
                new CompStmt(new NopStmt(),
                        new PrintStmt(new ReadHeapExp(new VarExp("a")))));
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(20))),
                        new CompStmt(new ForkStmt(child),
                                new NewStmt("a", new ValueExp(new IntValue(30))))));

        PrgState state = run(program);

        assertEquals(List.of(new IntValue(20)), out(state));
    }
}
