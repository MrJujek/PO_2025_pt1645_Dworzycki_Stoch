package agh.ics.oop.model;

import agh.ics.oop.model.config.SimulationConfiguration;
import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.map.ClassicMap;
import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.simulation.Simulation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnimalDeathTest {

    private SimulationConfiguration createConfig() {
        return new SimulationConfiguration(
                10, 10,
                10,
                1,
                0,
                0,
                0,
                5,
                2,
                1,
                5,
                2,
                0,
                5,
                0.8);
    }

    @Test
    void animalShouldDieWhenEnergyIsDepleted() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 0, 0);
        Animal animal = new Animal.Spawner()
                .setPosition(new Vector2d(2, 2))
                .setGenotype(new Genotype(List.of(0)))
                .setEnergy(1)
                .setDailyEnergyCost(1)
                .spawn();

        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, List.of(animal), createConfig());

        // When
        simulation.run();

        // Then
        assertTrue(animal.isDead());
        assertFalse(map.isOccupied(animal.getPosition()));
        assertTrue(simulation.getObjects().isEmpty());
    }
}
