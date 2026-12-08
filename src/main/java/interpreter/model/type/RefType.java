package interpreter.model.type;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

public class RefType implements IType {
    private final IType inner;

    public RefType(IType inner) {
        this.inner = inner;
    }

    public IType getInner() {
        return inner;
    }

    @Override
    public IValue defaultValue() {
        return new RefValue(0, inner); // address 0 is null
    }

    @Override
    public String toString() {
        return "Ref(" + inner + ")";
    }

    // Recursive: Ref(Ref(int)) equals Ref(Ref(int)) but not Ref(int).
    @Override
    public boolean equals(Object obj) {
        return obj instanceof RefType other && inner.equals(other.inner);
    }

    @Override
    public int hashCode() {
        return 31 * inner.hashCode() + 1;
    }
}
