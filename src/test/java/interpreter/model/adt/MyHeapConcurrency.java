package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses() throws Exception {
        IHeap heap = new MyHeap();
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Integer>> calls = new ArrayList<>();
            for (int i = 0; i < 10_000; i++) {
                int n = i;
                calls.add(() -> heap.allocate(new IntValue(n)));
            }
            executor.invokeAll(calls); // waits for all the tasks
        } finally {
            executor.shutdown();
        }

        assertEquals(10_000, heap.getContent().size()); // no allocation is lost
        assertTrue(heap.isDefined(1));
        assertTrue(heap.isDefined(10_000));
        assertFalse(heap.isDefined(10_001));
    }
}
