package agh.ics.oop.model;

import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.map.ClassicMap;
import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnimalBoundaryTest {

    @Test
    void animalShouldWrapAroundRightBoundary() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 0, 0);
        Vector2d startPos = new Vector2d(10, 5);
        Animal animal = new Animal.Spawner()
                .setDirection(MapDirection.EAST)
                .setPosition(startPos)
                .setGenotype(new Genotype(List.of(0)))
                .spawn();

        // When
        animal.move(map);

        // Then
        assertEquals(new Vector2d(0, 5), animal.getPosition());
        assertEquals(MapDirection.EAST, animal.getDirection());
    }

    @Test
    void animalShouldWrapAroundLeftBoundary() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 0, 0);
        Vector2d startPos = new Vector2d(0, 5);
        Animal animal = new Animal.Spawner()
                .setDirection(MapDirection.WEST)
                .setPosition(startPos)
                .setGenotype(new Genotype(List.of(0)))
                .spawn();

        // When
        animal.move(map);

        // Then
        assertEquals(new Vector2d(10, 5), animal.getPosition());
        assertEquals(MapDirection.WEST, animal.getDirection());
    }

    @Test
    void animalShouldBounceOffTopBoundary() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 0, 0);
        Vector2d startPos = new Vector2d(5, 10);
        Animal animal = new Animal.Spawner()
                .setDirection(MapDirection.NORTH)
                .setPosition(startPos)
                .setGenotype(new Genotype(List.of(0)))
                .spawn();

        // When
        animal.move(map);

        // Then
        assertEquals(new Vector2d(5, 10), animal.getPosition());
        assertEquals(MapDirection.SOUTH, animal.getDirection());
    }

    @Test
    void animalShouldBounceOffBottomBoundary() {
        // Given
        ClassicMap map = new ClassicMap(10, 10, 0, 0);
        Vector2d startPos = new Vector2d(5, 0);
        Animal animal = new Animal.Spawner()
                .setDirection(MapDirection.SOUTH)
                .setPosition(startPos)
                .setGenotype(new Genotype(List.of(0)))
                .spawn();

        // When
        animal.move(map);

        // Then
        assertEquals(new Vector2d(5, 0), animal.getPosition());
        assertEquals(MapDirection.NORTH, animal.getDirection());
    }
}
