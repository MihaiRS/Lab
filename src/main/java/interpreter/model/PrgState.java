package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.IList;
import interpreter.model.adt.IStack;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

public class PrgState {
    private final IStack<IStmt> exeStack;
    private final IDictionary<String, IValue> symTable;
    private final IList<IValue> out;
    private final IDictionary<StringValue, BufferedReader> fileTable;
    private final IHeap heap;
    private final IStmt originalProgram;
    private final int id;

    // Two program states may be created at the same time, by two Java threads:
    // a plain nextId++ could give both the same id, so the counter is atomic.
    private static final AtomicInteger nextId = new AtomicInteger(1);

    public PrgState(IStack<IStmt> exeStack,
                    IDictionary<String, IValue> symTable,
                    IList<IValue> out,
                    IDictionary<StringValue, BufferedReader> fileTable,
                    IHeap heap,
                    IStmt originalProgram) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        this.originalProgram = originalProgram;
        this.id = nextId.getAndIncrement();
        this.exeStack.push(originalProgram);
    }

    public static PrgState of(IStmt program) {
        return new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(),
                new MyDictionary<>(), new MyHeap(), program);
    }

    public int getId() { return id; }

    public IStack<IStmt> getExeStack() { return exeStack; }

    public IDictionary<String, IValue> getSymTable() { return symTable; }

    public IList<IValue> getOut() { return out; }

    public IDictionary<StringValue, BufferedReader> getFileTable() { return fileTable; }

    public IHeap getHeap() { return heap; }

    public IStmt getOriginalProgram() { return originalProgram; }

    public boolean isNotCompleted() {
        return !exeStack.isEmpty();
    }

    // One step of this thread: pop the top statement and execute it.
    // The result is the new thread created by the statement, if any.
    public Optional<PrgState> oneStep() throws MyException {
        if (exeStack.isEmpty()) {
            throw new StatementException("program state stack is empty");
        }
        IStmt currentStatement = exeStack.pop();
        return currentStatement.execute(this);
    }

    @Override
    public String toString() {
        return "Id: " + id + "\n"
                + "ExeStack: " + exeStack + "\n"
                + "SymTable: " + symTable + "\n"
                + "Out: " + out + "\n"
                + "FileTable: " + fileTable.toMap().keySet() + "\n"
                + "Heap: " + new TreeMap<>(heap.getContent()) + "\n";
    }

    public String toLogString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Id: ").append(id).append('\n');
        sb.append("ExeStack:\n");
        exeStack.toList().forEach(stmt -> sb.append(stmt).append('\n'));
        sb.append("SymTable:\n");
        symTable.toMap().forEach((name, value) ->
                sb.append(name).append(" --> ").append(value).append('\n'));
        sb.append("Out:\n");
        out.toList().forEach(value -> sb.append(value).append('\n'));
        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(file -> sb.append(file.getVal()).append('\n'));
        sb.append("Heap:\n");
        // sorted addresses: two logs of the same program are identical
        new TreeMap<>(heap.getContent()).forEach((address, value) ->
                sb.append(address).append(" --> ").append(value).append('\n'));
        return sb.toString();
    }
}
