package agh.ics.oop.model;

import agh.ics.oop.model.util.RandomPositionGenerator;

import java.util.*;

public class GrassField extends AbstractWorldMap {
    private final Map<Vector2d, Grass> grasses = new HashMap<>();

    public GrassField(int grassCount) {
        int range = (int) Math.sqrt(grassCount * 10);

        RandomPositionGenerator generator = new RandomPositionGenerator(range, range, grassCount);

        for (Vector2d grassPosition : generator) {
            grasses.put(grassPosition, new Grass(grassPosition));
        }
    }

    @Override
    public boolean canMoveTo(Vector2d position) {
        Object object = super.objectAt(position);
        return !(object instanceof Animal);
    }

    @Override
    public WorldElement objectAt(Vector2d position) {
        WorldElement animal = super.objectAt(position);
        if (animal != null) {
            return animal;
        }
        return grasses.get(position);
    }

    @Override
    public Collection<WorldElement> getElements() {
        Collection<WorldElement> elements = super.getElements();
        elements.addAll(grasses.values());
        return elements;
    }

    @Override
    public Boundary getCurrentBounds() {
        Set<Vector2d> allPositions = new HashSet<>(animals.keySet());
        allPositions.addAll(grasses.keySet());

        if (allPositions.isEmpty()) {
            return new Boundary(new Vector2d(0, 0), new Vector2d(0, 0));
        }

        Vector2d min = null;
        Vector2d max = null;

        for (Vector2d pos : allPositions) {
            if (min == null) {
                min = pos;
                max = pos;
            } else {
                min = min.lowerLeft(pos);
                max = max.upperRight(pos);
            }
        }
        return new Boundary(min, max);
    }
}
