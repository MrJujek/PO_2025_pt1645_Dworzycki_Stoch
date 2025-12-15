package agh.ics.oop.model;

import agh.ics.oop.Simulation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

class SimulationEngineTest {
    @Test
    void runAsyncThreadPoolShouldFinishAllSimulations() throws InterruptedException {
        //given
        int simulationCount = 100;
        List<Simulation<?, ?>> simulations = new ArrayList<>();
        List<MoveDirection> moves = List.of(MoveDirection.FORWARD, MoveDirection.BACKWARD);

        AtomicInteger totalUpdates = new AtomicInteger(0);

        for (int i = 0; i < simulationCount; i++) {
            AbstractWorldMap map = new GrassField(10);

            map.addObserver(((worldMap, message) -> totalUpdates.incrementAndGet()));

            List<WorldElement> animals = List.of(new Animal());
            simulations.add(new Simulation<>(map, animals, moves));
        }

        //then
        SimulationEngine engine = new SimulationEngine(simulations);

        engine.runAsyncInThreadPool();

        engine.awaitSimulationsEnd();

        //when
        Assertions.assertEquals(300, totalUpdates.get());
    }
}