package agh.ics.oop.model;

import agh.ics.oop.Simulation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalDeathTest {

    @Test
    void animalShouldDieWhenEnergyIsDepleted() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 0, 0);
        Animal animal = new Animal(new Vector2d(2, 2), new Genotype(List.of(0)), 1, 1);

        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, List.of(animal), 2, 0);

        // When
        simulation.run();

        // Then
        assertTrue(animal.isDead());
        assertFalse(map.isOccupied(animal.getPosition()));
        assertTrue(simulation.getObjects().isEmpty());
    }
}
