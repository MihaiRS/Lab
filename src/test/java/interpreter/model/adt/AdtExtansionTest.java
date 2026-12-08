package interpreter.model.adt;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.IntConsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AdtConcurrencyTest {
    private static void runConcurrently(int tasks, IntConsumer action) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Void>> calls = new ArrayList<>();
            for (int i = 0; i < tasks; i++) {
                int n = i;
                calls.add(() -> {
                    action.accept(n);
                    return null;
                });
            }
            executor.invokeAll(calls);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void concurrentAddsToAListLoseNothing() throws Exception {
        MyList<Integer> list = new MyList<>();

        runConcurrently(10_000, list::add);

        assertEquals(10_000, list.size());
    }

    @Test
    void concurrentPutsToADictionaryLoseNothing() throws Exception {
        MyDictionary<Integer, Integer> dictionary = new MyDictionary<>();

        runConcurrently(10_000, i -> dictionary.put(i, i));

        assertEquals(10_000, dictionary.toMap().size());
    }

    @Test
    void copyHasTheSameEntries() throws Exception {
        MyDictionary<String, Integer> dictionary = new MyDictionary<>();
        dictionary.put("a", 1);
        dictionary.put("b", 2);

        IDictionary<String, Integer> copy = dictionary.copy();

        assertEquals(dictionary.toMap(), copy.toMap());
    }

    @Test
    void copyIsIndependentOfTheOriginal() throws Exception {
        MyDictionary<String, Integer> dictionary = new MyDictionary<>();
        dictionary.put("a", 1);
        IDictionary<String, Integer> copy = dictionary.copy();

        dictionary.put("b", 2);
        copy.update("a", 99);

        assertFalse(copy.isDefined("b"));
        assertEquals(1, dictionary.lookup("a"));
    }
}
