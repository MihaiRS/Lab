package interpreter.model.value;

import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class RefTest {
    private RefType refInt() {
        return new RefType(new IntType());
    }

    @Test
    void refVariableGetsTheNullReferenceOfItsType() throws Exception {
        PrgState state = PrgState.of(new NopStmt());

        new VarDeclStmt("r", refInt()).execute(state);

        assertEquals(new RefValue(0, new IntType()), state.getSymTable().lookup("r"));
    }

    @Test
    void nestedRefTypesAreComparedRecursively() {
        RefType a = new RefType(refInt());
        RefType b = new RefType(refInt());

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, refInt());
        assertNotEquals(refInt(), new IntType());
    }

    @Test
    void refValueHasTheRefTypeOfItsLocation() {
        assertEquals(refInt(), new RefValue(1, new IntType()).getType());
        assertEquals(new RefType(refInt()), new RefValue(10, refInt()).getType());
    }

    @Test
    void refValuesAreEqualWhenAddressAndTypeAreEqual() {
        assertEquals(new RefValue(2, new IntType()), new RefValue(2, new IntType()));
        assertEquals(new RefValue(2, new IntType()).hashCode(), new RefValue(2, new IntType()).hashCode());
        assertNotEquals(new RefValue(2, new IntType()), new RefValue(3, new IntType()));
    }

    @Test
    void refValuesPrintAsAddressAndType() {
        assertEquals("(1, int)", new RefValue(1, new IntType()).toString());
        assertEquals("(2, Ref(int))", new RefValue(2, refInt()).toString());
    }
}
