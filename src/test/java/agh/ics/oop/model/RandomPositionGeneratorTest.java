package agh.ics.oop.model;

import agh.ics.oop.model.util.RandomPositionGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

class RandomPositionGeneratorTest {

    @Test
    void shouldGenerateExactNumberOfPositions() {
        // given
        int width = 10;
        int height = 10;
        int grassCount = 20;
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount);

        // when
        int generatedCount = 0;
        for (Vector2d position : generator) {
            generatedCount++;
        }

        // then
        Assertions.assertEquals(grassCount, generatedCount);
    }

    @Test
    void shouldGenerateUniquePositions() {
        // given
        int width = 4;
        int height = 4;
        int grassCount = 10;
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount);

        // when
        Set<Vector2d> generatedPositions = new HashSet<>();
        for (Vector2d position : generator) {
            generatedPositions.add(position);
        }

        // then
        Assertions.assertEquals(grassCount, generatedPositions.size());
    }

    @Test
    void shouldGeneratePositionsWithinBounds() {
        // given
        int width = 5;
        int height = 5;
        int grassCount = 10;
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount);
        Vector2d lowerBound = new Vector2d(0, 0);
        Vector2d upperBound = new Vector2d(width, height);

        // when & then
        for (Vector2d position : generator) {
            Assertions.assertTrue(position.follows(lowerBound));
            Assertions.assertTrue(position.precedes(upperBound));
        }
    }

    @Test
    void shouldCoverAllPositionsIdeally() {
        // given
        int width = 2;
        int height = 2;
        int totalFields = 9;

        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, totalFields);

        // when
        Set<Vector2d> generatedPositions = new HashSet<>();
        for (Vector2d position : generator) {
            generatedPositions.add(position);
        }

        // then
        Assertions.assertEquals(totalFields, generatedPositions.size());
        Assertions.assertTrue(generatedPositions.contains(new Vector2d(0, 0)));
        Assertions.assertTrue(generatedPositions.contains(new Vector2d(2, 2)));
    }

    @Test
    void iteratorShouldThrowExceptionWhenExhausted() {
        // given
        int width = 5;
        int height = 5;
        int grassCount = 1;
        RandomPositionGenerator generator = new RandomPositionGenerator(width, height, grassCount);
        Iterator<Vector2d> iterator = generator.iterator();

        // when
        iterator.next();

        // then
        Assertions.assertFalse(iterator.hasNext());
        Assertions.assertThrows(NoSuchElementException.class, iterator::next);
    }
}