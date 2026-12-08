package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repository;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repository, boolean displayFlag) {
        this.repository = repository;
        this.displayFlag = displayFlag;
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList()); // a mutable list
    }

    // One step of every thread, in parallel. The threads created by fork join the next round.
    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList) {
            repository.logPrgStateExec(prg); // before the step
        }

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) { // waits for all
            try {
                future.get().ifPresent(newPrgList::add); // a new thread?
            } catch (ExecutionException e) {             // a statement failed in a worker thread
                if (e.getCause() instanceof MyException me) {
                    throw me;
                }
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);

        for (PrgState prg : prgList) {
            repository.logPrgStateExec(prg); // after the step
        }
        display(prgList);
        repository.setPrgList(prgList);
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repository.getPrgList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList);  // between two rounds: no worker thread is running
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repository.getPrgList());
            }
        } finally {
            executor.shutdownNow(); // also after an error
        }
    }

    // One heap, several SymTables: a location is reachable from the SymTable of ANY thread.
    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList());
        IHeap heap = prgList.get(0).getHeap(); // shared by all threads
        heap.setContent(GarbageCollector.safeGarbageCollector(roots, heap.getContent()));
    }

    private void display(List<PrgState> prgList) {
        if (displayFlag) {
            for (PrgState prg : prgList) {
                System.out.println(prg);
            }
        }
    }
}
