package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

public class WhileStmt implements IStmt {
    private final IExp condition;
    private final IStmt body;

    public WhileStmt(IExp condition, IStmt body) {
        this.condition = condition;
        this.body = body;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        IValue value = condition.eval(state.getSymTable(), state.getHeap());
        if (!(value instanceof BoolValue condValue)) {
            throw new StatementException("while: condition " + condition + " is not a boolean");
        }

        if (condValue.getVal()) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }
        return state;
    }

    @Override
    public String toString() {
        return "(while (" + condition + ") " + body + ")";
    }
}
