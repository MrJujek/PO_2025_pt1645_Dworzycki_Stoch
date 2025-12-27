package agh.ics.oop.model;

import agh.ics.oop.Simulation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalEatingTest {

    @Test
    void animalShouldEatGrass() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 10, 0); // 1 grass

        // When
        Vector2d targetGrassPos = map.getElements().stream()
                .filter(e -> e instanceof Grass)
                .map(WorldElement::getPosition)
                .findFirst()
                .orElseThrow();

        Vector2d animalStartPos = targetGrassPos.subtract(MapDirection.NORTH.toUnitVector());

        Animal animal = new Animal(MapDirection.NORTH, animalStartPos, new Genotype(List.of(0)), 10, 1);

        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, List.of(animal), 1, 0);

        // When
        simulation.run();

        // Then
        assertEquals(targetGrassPos, animal.getPosition());
        assertEquals(10, animal.getEnergy()); // 10 - 1 + 1 = 10

        assertFalse(map.objectAt(targetGrassPos) instanceof Grass);
        assertEquals(animal, map.objectAt(targetGrassPos));

        boolean grassExists = map.getElements().stream()
                .anyMatch(e -> e instanceof Grass && e.getPosition().equals(targetGrassPos));
        assertFalse(grassExists);
    }

    @Test
    void strongestAnimalShouldEat() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 10, 0);
        Vector2d targetGrassPos = map.getElements().stream()
                .filter(e -> e instanceof Grass)
                .map(WorldElement::getPosition)
                .findFirst()
                .orElseThrow();

        Vector2d startPos = targetGrassPos.subtract(MapDirection.NORTH.toUnitVector());

        Animal strong = new Animal(MapDirection.NORTH, startPos, new Genotype(List.of(0)), 20, 1);
        Animal weak = new Animal(MapDirection.NORTH, startPos, new Genotype(List.of(0)), 10, 1);

        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, List.of(strong, weak), 1, 0);

        // When
        simulation.run();

        // Then
        assertEquals(20, strong.getEnergy());
        assertEquals(9, weak.getEnergy());
    }
}
