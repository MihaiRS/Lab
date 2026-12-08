package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import java.util.Optional;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

public class NewStmt implements IStmt { // rule S11
    private final String varName;
    private final IExp expression;

    public NewStmt(String varName, IExp expression) {
        this.varName = varName;
        this.expression = expression;
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IDictionary<String, IValue> symTable = state.getSymTable();
        if (!symTable.isDefined(varName)) {
            throw new StatementException("new: " + varName + " is not declared");
        }
        if (!(symTable.lookup(varName) instanceof RefValue reference)) {
            throw new StatementException("new: " + varName + " is not a reference");
        }

        IValue value = expression.eval(symTable, state.getHeap());
        if (!value.getType().equals(reference.getLocationType())) {
            throw new StatementException("new: " + expression + " has type " + value.getType()
                    + ", expected " + reference.getLocationType());
        }

        int address = state.getHeap().allocate(value);
        symTable.update(varName, new RefValue(address, reference.getLocationType()));
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + expression + ")";
    }
}
