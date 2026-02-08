package agh.ics.oop.model;

import agh.ics.oop.model.util.RandomPositionGenerator;
import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomPositionGeneratorTest {
    @Test
    void shouldGenerateRequestedAmountOfGrass() {
        // Given
        int width = 10;
        int height = 10;
        int grassCount = 15;
        List<Vector2d> occupied = new ArrayList<>();
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount, occupied);

        // When
        int count = 0;
        for (Vector2d ignored : generator) {
            count++;
        }

        // Then
        assertEquals(grassCount, count);
    }

    @Test
    void shouldNotGeneratePositionsThatAreAlreadyOccupied() {
        // Given
        int width = 2;
        int height = 2;
        int grassCount = 2;
        Vector2d occupied1 = new Vector2d(0, 0);
        Vector2d occupied2 = new Vector2d(1, 1);
        List<Vector2d> initialOccupied = List.of(occupied1, occupied2);
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount, initialOccupied);

        // When
        List<Vector2d> results = new ArrayList<>();
        generator.forEach(results::add);

        // Then
        assertFalse(results.contains(occupied1));
        assertFalse(results.contains(occupied2));
        assertEquals(2, results.size());
    }

    @Test
    void shouldReturnOnlyUniquePositions() {
        // Given
        int width = 5;
        int height = 5;
        int grassCount = 25; // filling the whole map
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount, List.of());

        // When
        Set<Vector2d> uniquePositions = new HashSet<>();
        for (Vector2d position : generator) {
            uniquePositions.add(position);
        }

        // Then
        assertEquals(25, uniquePositions.size());
    }

    @Test
    void shouldThrowExceptionWhenMapIsTooSmallForGrassCount() {
        // Given
        int width = 2;
        int height = 1; // total size = 2
        int grassCount = 3;

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                new RandomPositionGenerator(width, height, grassCount, List.of())
        );
    }

    @Test
    void shouldWorkCorrectlyWithLargeMapAndMultipleOccupiedPositions() {
        // Given
        int width = 100;
        int height = 100;
        int grassCount = 10;
        List<Vector2d> initialOccupied = List.of(
                new Vector2d(0, 0),
                new Vector2d(99, 99),
                new Vector2d(50, 50)
        );
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount, initialOccupied);

        // When
        List<Vector2d> results = new ArrayList<>();
        generator.forEach(results::add);

        // Then
        assertEquals(10, results.size());
        for (Vector2d pos : results) {
            assertFalse(initialOccupied.contains(pos));
            assertTrue(pos.getX() >= 0 && pos.getX() < width);
            assertTrue(pos.getY() >= 0 && pos.getY() < height);
        }
    }

}