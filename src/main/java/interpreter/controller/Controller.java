package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

public class Controller {
    private final IRepository repository;
    private final boolean displayFlag;

    public Controller(IRepository repository, boolean displayFlag) {
        this.repository = repository;
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state) throws MyException {
        if (state.getExeStack().isEmpty()) {
            throw new StatementException("The execution stack is empty");
        }
        IStmt current = state.getExeStack().pop();
        return current.execute(state);
    }

    public void allStep() throws MyException {
        PrgState state = repository.getCrtPrg();
        repository.logPrgStateExec();
        display(state);
        while (!state.getExeStack().isEmpty()) {
            oneStep(state);
            repository.logPrgStateExec();     
            collectGarbage(state);
            repository.logPrgStateExec();
            display(state);
        }
    }

    private void collectGarbage(PrgState state) {
        state.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                GarbageCollector.getAddrFromSymTable(state.getSymTable().toMap().values()),
                state.getHeap().getContent()));
    }

    private void display(PrgState state) {
        if (displayFlag) {
            System.out.println(state);
        }
    }
}
