package interpreter.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExamplesTest {
    @Test
    void providesFiveExamplePrograms() {
        assertNotNull(Examples.EX1);
        assertNotNull(Examples.EX2);
        assertNotNull(Examples.EX3);
        assertNotNull(Examples.EX4);
        assertNotNull(Examples.EX5);
    }

    @Test
    void fileExampleUsesTheFileStatementsAndTheGivenName() {
        String text = Examples.fileExample("data.in").toString();

        assertTrue(text.contains("openRFile"));
        assertTrue(text.contains("readFile"));
        assertTrue(text.contains("closeRFile"));
        assertTrue(text.contains("\"data.in\""));
    }

    @Test
    void relationalExampleShowsTheComparisonInInfixForm() {
        assertTrue(Examples.EX5.toString().contains("(a < b)"));
    }

    @Test
    void providesTheHeapAndWhileExamples() {
        assertNotNull(Examples.EX6);
        assertNotNull(Examples.EX7);
        assertNotNull(Examples.EX8);
        assertNotNull(Examples.EX9);
        assertTrue(Examples.EX10.toString().contains("while"));
        assertTrue(Examples.EX8.toString().contains("wH(v, 30)"));
        assertTrue(Examples.EX7.toString().contains("rH(rH(a))"));
    }

    @Test
    void providesTheForkExample() {
        assertNotNull(Examples.EX11);
        assertTrue(Examples.EX11.toString().contains("fork("));
    }
}
