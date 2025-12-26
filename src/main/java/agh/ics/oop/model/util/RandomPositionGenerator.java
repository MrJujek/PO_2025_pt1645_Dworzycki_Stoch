package agh.ics.oop.model.util;

import agh.ics.oop.model.Vector2d;
import java.util.*;
import java.util.stream.Collectors;

public class RandomPositionGenerator implements Iterable<Vector2d>, Iterator<Vector2d> {
    private final int maxWidth;
    private final int grassCount;
    private int totalSize;
    private int generatedCount = 0;
    private final Map<Integer, Integer> occupiedPositions = new HashMap<>();
    private final Random random = new Random();

    public RandomPositionGenerator(int maxWidth, int maxHeight, int grassCount, List<Vector2d> initialOccupiedPositions) {
        this.maxWidth = maxWidth;
        this.grassCount = grassCount;
        this.totalSize = maxWidth * maxHeight;

        List<Integer> indicesToRemove = initialOccupiedPositions.stream()
                .map(v -> v.getY() * maxWidth + v.getX())
                .distinct()
                .sorted(Collections.reverseOrder())
                .toList();

        for (int index : indicesToRemove) {
            if (index < totalSize) {
                int lastPosition = totalSize - 1;
                if (index != lastPosition) {
                    int valueAtLast = occupiedPositions.getOrDefault(lastPosition, lastPosition);
                    occupiedPositions.put(index, valueAtLast);
                    occupiedPositions.remove(lastPosition);
                }
                totalSize--;
            }
        }

        if (grassCount > totalSize) throw new IllegalArgumentException();
    }

    @Override
    public Iterator<Vector2d> iterator() {
        return this;
    }

    @Override
    public boolean hasNext() {
        return generatedCount < grassCount;
    }

    @Override
    public Vector2d next() {
        if (!hasNext()) throw new NoSuchElementException();

        int range = totalSize - generatedCount;
        int index = random.nextInt(range);
        int selected = occupiedPositions.getOrDefault(index, index);

        int lastPosition = range - 1;
        int valAtLast = occupiedPositions.getOrDefault(lastPosition, lastPosition);
        occupiedPositions.put(index, valAtLast);

        generatedCount++;
        return new Vector2d(selected % maxWidth, selected / maxWidth);
    }
}