package agh.ics.oop.model;

import agh.ics.oop.model.config.SimulationConfiguration;
import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.elements.Grass;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.map.ClassicMap;
import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.simulation.Simulation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalEatingTest {

    private SimulationConfiguration createConfig() {
        return new SimulationConfiguration(
                10, 10,
                10,
                1,
                0,
                0,
                0,
                5,
                1,
                1,
                5,
                2,
                0,
                5,
                0.8);
    }

    @Test
    void animalShouldEatGrass() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 10, 0);

        // When
        Vector2d targetGrassPos = map.getElements().stream()
                .filter(e -> e instanceof Grass)
                .map(WorldElement::getPosition)
                .filter(p -> p.getY() > 0 && p.getY() < 10)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No suitable grass found"));

        Vector2d animalStartPos = targetGrassPos.subtract(MapDirection.NORTH.toUnitVector());

        Animal animal = new Animal.Spawner()
                .setDirection(MapDirection.NORTH)
                .setPosition(animalStartPos)
                .setGenotype(new Genotype(List.of(0)))
                .setEnergy(10)
                .setDailyEnergyCost(1)
                .spawn();

        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, List.of(animal), createConfig());

        // When
        simulation.run();

        // Then
        assertEquals(targetGrassPos, animal.getPosition());
        assertEquals(10, animal.getEnergy());

        assertInstanceOf(Animal.class, map.objectAt(targetGrassPos));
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
                .filter(p -> p.getY() > 0 && p.getY() < 10)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No suitable grass found"));

        Vector2d startPos = targetGrassPos.subtract(MapDirection.NORTH.toUnitVector());

        Animal strong = new Animal.Spawner()
                .setDirection(MapDirection.NORTH)
                .setPosition(startPos)
                .setGenotype(new Genotype(List.of(0, 0, 0, 0, 0, 0, 0)))
                .setEnergy(20)
                .setDailyEnergyCost(1)
                .spawn();
        Animal weak = new Animal.Spawner()
                .setDirection(MapDirection.NORTH)
                .setPosition(startPos)
                .setGenotype(new Genotype(List.of(0, 0, 0, 0, 0, 0, 0)))
                .setEnergy(5)
                .setDailyEnergyCost(1)
                .spawn();

        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, List.of(strong, weak), createConfig());

        // When
        simulation.run();

        // Then
        assertEquals(20, strong.getEnergy());
        assertEquals(4, weak.getEnergy());
    }
}
