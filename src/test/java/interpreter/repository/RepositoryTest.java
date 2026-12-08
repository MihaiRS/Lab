package interpreter.repository;

import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryTest {
    @TempDir
    Path dir;

    private Repository repositoryFor(PrgState state) {
        return new Repository(state, dir.resolve("log.txt").toString());
    }

    @Test
    void startsWithOnlyTheMainProgram() {
        PrgState state = PrgState.of(new NopStmt());

        List<PrgState> list = repositoryFor(state).getPrgList();

        assertEquals(1, list.size());
        assertSame(state, list.get(0));
    }

    @Test
    void getPrgListReturnsACopy() {
        Repository repository = repositoryFor(PrgState.of(new NopStmt()));

        repository.getPrgList().clear();

        assertEquals(1, repository.getPrgList().size());
    }

    @Test
    void setPrgListStoresACopy() {
        Repository repository = repositoryFor(PrgState.of(new NopStmt()));
        List<PrgState> replacement = new ArrayList<>(List.of(PrgState.of(new NopStmt()), PrgState.of(new NopStmt())));

        repository.setPrgList(replacement);
        replacement.clear();

        assertEquals(2, repository.getPrgList().size());
    }

    @Test
    void logWritesTheIdAndTheFiveSectionsInOrder() throws Exception {
        Path log = dir.resolve("log.txt");
        PrgState state = PrgState.of(new NopStmt());

        repositoryFor(state).logPrgStateExec(state);

        List<String> lines = Files.readAllLines(log);
        assertEquals("Id: " + state.getId(), lines.get(0));
        assertTrue(lines.indexOf("Id: " + state.getId()) < lines.indexOf("ExeStack:"));
        assertTrue(lines.indexOf("ExeStack:") < lines.indexOf("nop"));
        assertTrue(lines.indexOf("nop") < lines.indexOf("SymTable:"));
        assertTrue(lines.indexOf("SymTable:") < lines.indexOf("Out:"));
        assertTrue(lines.indexOf("Out:") < lines.indexOf("FileTable:"));
        assertTrue(lines.indexOf("FileTable:") < lines.indexOf("Heap:"));
    }

    @Test
    void logAppendsInsteadOfOverwriting() throws Exception {
        Path log = dir.resolve("log.txt");
        PrgState state = PrgState.of(new NopStmt());
        Repository repository = repositoryFor(state);

        repository.logPrgStateExec(state);
        repository.logPrgStateExec(state);

        long sections = Files.readAllLines(log).stream().filter("ExeStack:"::equals).count();
        assertEquals(2L, sections);
    }

    @Test
    void unwritableLogPathThrowsRepositoryException() {
        String path = dir.resolve("no-such-folder").resolve("log.txt").toString();
        PrgState state = PrgState.of(new NopStmt());
        Repository repository = new Repository(state, path);

        assertThrows(RepositoryException.class, () -> repository.logPrgStateExec(state));
    }
}
