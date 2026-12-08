package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import java.util.Optional;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

public class WriteHeapStmt implements IStmt { // rule S12
    private final String varName;
    private final IExp expression;

    public WriteHeapStmt(String varName, IExp expression) {
        this.varName = varName;
        this.expression = expression;
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IDictionary<String, IValue> symTable = state.getSymTable();
        if (!symTable.isDefined(varName)) {
            throw new StatementException("wH: " + varName + " is not declared");
        }
        if (!(symTable.lookup(varName) instanceof RefValue reference)) {
            throw new StatementException("wH: " + varName + " is not a reference");
        }
        if (!state.getHeap().isDefined(reference.getAddress())) {
            throw new StatementException("wH: address " + reference.getAddress()
                    + " is not in the heap");
        }

        IValue value = expression.eval(symTable, state.getHeap());
        if (!value.getType().equals(reference.getLocationType())) {
            throw new StatementException("wH: " + expression + " has type " + value.getType()
                    + ", expected " + reference.getLocationType());
        }

        state.getHeap().update(reference.getAddress(), value);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + expression + ")";
    }
}
