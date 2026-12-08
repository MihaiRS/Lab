package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

public interface IStmt {
    // the new thread created by the statement, if any (only fork creates one)
    Optional<PrgState> execute(PrgState state) throws MyException;
}
