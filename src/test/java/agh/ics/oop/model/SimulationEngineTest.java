package agh.ics.oop.model;

import agh.ics.oop.model.config.SimulationConfiguration;
import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.map.AbstractWorldMap;
import agh.ics.oop.model.map.ClassicMap;
import agh.ics.oop.model.simulation.SimulationEngine;
import agh.ics.oop.simulation.Simulation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

class SimulationEngineTest {

    private SimulationConfiguration createConfig(int days) {
        return new SimulationConfiguration(
                10, 10,
                10,
                1,
                0,
                0,
                0,
                5,
                days,
                1,
                5,
                2,
                0,
                5,
                0.8);
    }

    @Test
    void runAsyncThreadPoolShouldFinishAllSimulations() throws InterruptedException {
        // given
        int simulationCount = 100;
        List<Simulation<?, ?>> simulations = new ArrayList<>();

        AtomicInteger totalUpdates = new AtomicInteger(0);

        for (int i = 0; i < simulationCount; i++) {
            AbstractWorldMap map = new ClassicMap(10, 10, 0, 0.8);

            map.addObserver(((worldMap, message) -> totalUpdates.incrementAndGet()));

            List<WorldElement> animals = List.of(new Animal());
            simulations.add(new Simulation<>(map, animals, createConfig(2)));
        }

        // then
        SimulationEngine engine = new SimulationEngine(simulations);

        engine.runAsyncInThreadPool();

        engine.awaitSimulationsEnd();

        // when
        Assertions.assertEquals(300, totalUpdates.get());
    }
}