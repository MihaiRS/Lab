package interpreter.model.value;

import interpreter.model.type.IType;
import interpreter.model.type.RefType;

import java.util.Objects;

public class RefValue implements IValue {
    private final int address;
    private final IType locationType;

    public RefValue(int address, IType locationType) {
        this.address = address;
        this.locationType = locationType;
    }

    public int getAddress() {
        return address;
    }

    public IType getLocationType() {
        return locationType;
    }

    @Override
    public IType getType() {
        return new RefType(locationType);
    }

    @Override
    public String toString() {
        return "(" + address + ", " + locationType + ")";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof RefValue other
                && address == other.address
                && locationType.equals(other.locationType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(address, locationType);
    }
}
