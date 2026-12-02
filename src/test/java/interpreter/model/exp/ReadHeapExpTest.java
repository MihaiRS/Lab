package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReadHeapExpTest {
    private final IDictionary<String, IValue> symTable = new MyDictionary<>();
    private final IHeap heap = new MyHeap();

    @Test
    void readsTheValueStoredAtTheAddress() throws Exception {
        int address = heap.allocate(new IntValue(20));
        symTable.put("v", new RefValue(address, new IntType()));

        assertEquals(new IntValue(20), new ReadHeapExp(new VarExp("v")).eval(symTable, heap));
    }

    @Test
    void readsThroughTwoLevelsOfReferences() throws Exception {
        int inner = heap.allocate(new IntValue(7));
        int outer = heap.allocate(new RefValue(inner, new IntType()));
        symTable.put("a", new RefValue(outer, new interpreter.model.type.RefType(new IntType())));

        IExp expression = new ReadHeapExp(new ReadHeapExp(new VarExp("a")));

        assertEquals(new IntValue(7), expression.eval(symTable, heap));
    }

    @Test
    void anExpressionThatIsNotAReferenceThrows() {
        IExp expression = new ReadHeapExp(new ValueExp(new IntValue(1)));

        assertThrows(ExpressionException.class, () -> expression.eval(symTable, heap));
    }

    @Test
    void anAddressThatIsNotInTheHeapThrows() {
        IExp expression = new ReadHeapExp(new ValueExp(new RefValue(5, new IntType())));

        assertThrows(ExpressionException.class, () -> expression.eval(symTable, heap));
    }

    @Test
    void theNullReferenceThrows() {
        IExp expression = new ReadHeapExp(new ValueExp(new RefValue(0, new IntType())));

        assertThrows(ExpressionException.class, () -> expression.eval(symTable, heap));
    }
}
