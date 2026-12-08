package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;

import java.util.Optional;

public class ForkStmt implements IStmt { // rule S14
    private final IStmt statement;

    public ForkStmt(IStmt statement) {
        this.statement = statement;
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        PrgState child = new PrgState(
                new MyStack<>(),              // its own stack
                state.getSymTable().copy(),   // a copy: not shared
                state.getOut(),               // shared
                state.getFileTable(),         // shared
                state.getHeap(),              // shared
                statement);                   // the program of the child
        return Optional.of(child);
    }

    @Override
    public String toString() {
        return "fork(" + statement + ")";
    }
}
