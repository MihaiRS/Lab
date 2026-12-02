package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

public class ReadHeapExp implements IExp {
    private final IExp expression;

    public ReadHeapExp(IExp expression) {
        this.expression = expression;
    }

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        IValue value = expression.eval(symTable, heap);
        if (!(value instanceof RefValue reference)) {
            throw new ExpressionException("rH: " + expression + " is not a reference");
        }
        if (!heap.isDefined(reference.getAddress())) {
            throw new ExpressionException("rH: address " + reference.getAddress() + " is not in the heap");
        }
        return heap.get(reference.getAddress());
    }

    @Override
    public String toString() {
        return "rH(" + expression + ")";
    }
}
