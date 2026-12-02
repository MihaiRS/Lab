package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MyHeapTest {
    @Test
    void allocateGivesAddressesOneTwoThree() {
        MyHeap heap = new MyHeap();

        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        assertEquals(3, heap.allocate(new IntValue(30)));
    }

    @Test
    void getReturnsTheStoredValue() throws Exception {
        MyHeap heap = new MyHeap();
        int address = heap.allocate(new IntValue(10));

        assertEquals(new IntValue(10), heap.get(address));
        assertTrue(heap.isDefined(address));
    }

    @Test
    void updateReplacesTheValue() throws Exception {
        MyHeap heap = new MyHeap();
        int address = heap.allocate(new IntValue(10));

        heap.update(address, new IntValue(99));

        assertEquals(new IntValue(99), heap.get(address));
    }

    @Test
    void getOfAMissingAddressThrows() {
        assertThrows(ADTException.class, () -> new MyHeap().get(1));
    }

    @Test
    void updateOfAMissingAddressThrows() {
        assertThrows(ADTException.class, () -> new MyHeap().update(1, new IntValue(1)));
    }

    @Test
    void addressZeroIsNeverDefined() {
        MyHeap heap = new MyHeap();
        heap.allocate(new IntValue(1));

        assertFalse(heap.isDefined(0));
    }

    @Test
    void getContentReturnsACopy() {
        MyHeap heap = new MyHeap();
        heap.allocate(new IntValue(1));

        Map<Integer, IValue> copy = heap.getContent();
        heap.allocate(new IntValue(2));

        assertEquals(1, copy.size());
    }

    @Test
    void setContentReplacesTheContentButAddressesAreNotReused() throws Exception {
        MyHeap heap = new MyHeap();
        heap.allocate(new IntValue(1));
        heap.allocate(new IntValue(2));

        heap.setContent(Map.of());

        assertFalse(heap.isDefined(1));
        assertEquals(3, heap.allocate(new IntValue(3)));
    }
}
