package agh.ics.oop.model.util;

import agh.ics.oop.model.Vector2d;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;

public class RandomPositionGenerator implements Iterable<Vector2d> {
    private final int maxWidth;
    private final int grassCount;

    public RandomPositionGenerator(int maxWidth, int maxHeight, int grassCount) {
        this.maxWidth = maxWidth;
        this.grassCount = grassCount;
    }

    @Override
    public Iterator<Vector2d> iterator() {
        return new RandomPositionIterator();
    }

    private class RandomPositionIterator implements Iterator<Vector2d> {
        private final Random random = new Random();
        private int currentGrassIndex = 0;

        @Override
        public boolean hasNext() {
            return currentGrassIndex < grassCount;
        }

        @Override
        public Vector2d next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            int totalFields = (maxWidth + 1) * (maxWidth + 1);

            int segmentSize = totalFields / grassCount;

            int rangeStart = currentGrassIndex * segmentSize;
            int rangeEnd = rangeStart + segmentSize;

            if (currentGrassIndex == grassCount - 1) {
                rangeEnd = totalFields;
            }

            int randomPosition = rangeStart + random.nextInt(rangeEnd - rangeStart);

            int x = randomPosition % (maxWidth + 1);
            int y = randomPosition / (maxWidth + 1);

            currentGrassIndex++;

            return new Vector2d(x, y);
        }
    }
}
