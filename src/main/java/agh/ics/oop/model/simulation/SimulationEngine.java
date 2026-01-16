package agh.ics.oop.model.simulation;

import agh.ics.oop.simulation.Simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SimulationEngine {
    private final List<Simulation<?, ?>> simulations;
    private final List<Thread> threads = new ArrayList<>();
    private ExecutorService executorService;

    public SimulationEngine(List<Simulation<?, ?>> simulations) {
        this.simulations = simulations;
    }

    public void runSync() {
        for (Simulation<?, ?> simulation : simulations) {
            simulation.run();
        }
    }

    public void runAsync() {
        for (Simulation<?, ?> simulation : simulations) {
            Thread thread = new Thread(simulation);
            threads.add(thread);
            thread.setDaemon(true);
            thread.start();
        }
    }

    public void runAsyncInThreadPool() {
        executorService = Executors.newFixedThreadPool(10);

        for (Simulation<?, ?> simulation : simulations) {
            executorService.submit(simulation);
        }
    }

    public void setAllPaused(boolean state) {
        for (Simulation<?, ?> sim : simulations) {
            sim.setPaused(state);
        }
    }

    public void awaitSimulationsEnd() throws InterruptedException {
        for (Thread thread : threads) {
            thread.join();
        }

        if (executorService != null) {
            executorService.shutdown();

            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        }
    }

    public void terminate() {
        for (Thread thread : threads) {
            thread.interrupt();
        }
    }
}
