package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.repository.IRepository;
import interpreter.exceptions.MyException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;
    private final PrintStream output;
    private ExecutorService executor;
    public Controller(IRepository repo, boolean displayFlag) { this(repo, displayFlag, System.out); }
    public Controller(IRepository repo, boolean displayFlag, PrintStream output) {
        this.repo = repo; this.displayFlag = displayFlag; this.output = output;
    }
    public void setDisplayFlag(boolean flag) { displayFlag = flag; }
    public List<PrgState> removeCompletedPrg(List<PrgState> programs) {
        return programs.stream().filter(PrgState::isNotCompleted).collect(Collectors.toCollection(ArrayList::new));
    }
    public void oneStepForAllPrg(List<PrgState> programs) throws MyException, InterruptedException {
        for (PrgState program : programs) repo.logPrgStateExec(program);
        List<Callable<Optional<PrgState>>> tasks = programs.stream()
                .<Callable<Optional<PrgState>>>map(program -> program::oneStep).toList();
        List<PrgState> children = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(tasks)) {
            try {
                future.get().ifPresent(children::add);
            } catch (ExecutionException error) {
                Throwable cause = error.getCause();
                if (cause instanceof MyException me) throw me;
                if (cause instanceof RuntimeException re) throw re;
                throw new MyException("unexpected error: " + cause);
            }
        }
        programs.addAll(children);
        for (PrgState program : programs) {
            repo.logPrgStateExec(program);
            if (displayFlag) output.println(program + "\n");
        }
        repo.setPrgList(programs);
    }
    private void collectGarbage(List<PrgState> programs) {
        if (programs.isEmpty()) return;
        List<IValue> values = programs.stream().flatMap(p -> p.getSymTable().toMap().values().stream()).toList();
        IHeap heap = programs.getFirst().getHeap();
        heap.setContent(GarbageCollector.safeGarbageCollector(
                GarbageCollector.getAddrFromSymTable(values), heap.getContent()));
    }
    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> programs = removeCompletedPrg(repo.getPrgList());
            if (displayFlag && !programs.isEmpty()) output.println(programs.getFirst() + "\n");
            while (!programs.isEmpty()) {
                collectGarbage(programs);
                oneStepForAllPrg(programs);
                programs = removeCompletedPrg(repo.getPrgList());
            }
        } finally { executor.shutdownNow(); }
    }
}
