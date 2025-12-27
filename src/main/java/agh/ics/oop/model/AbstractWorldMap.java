package agh.ics.oop.model;

import agh.ics.oop.model.util.MapVisualizer;

import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractWorldMap implements WorldMap<WorldElement, Vector2d> {
    protected final Map<Vector2d, List<Animal>> animals = new HashMap<>();
    protected final MapVisualizer visualizer = new MapVisualizer(this);

    private final UUID id = UUID.randomUUID();

    private final List<MapChangeListener> observers = new ArrayList<>();

    public void addObserver(MapChangeListener observer) {
        observers.add(observer);
    }

    public void removeObserver(MapChangeListener observer) {
        observers.remove(observer);
    }

    protected void mapChanged(String message) {
        for (MapChangeListener observer : observers) {
            observer.mapChanged(this, message);
        }
    }

    @Override
    public synchronized void place(WorldElement element) throws IncorrectPositionException {
        if (element instanceof Animal animal) {
            Vector2d position = animal.getPosition();

            if (!canMoveTo(position)) {
                throw new IncorrectPositionException(position);
            }

            animals.computeIfAbsent(position, k -> new ArrayList<>()).add(animal);

            mapChanged("Placed animal at " + position);
        }
    }

    @Override
    public synchronized void remove(WorldElement element) {
        if (element instanceof Animal animal) {
            Vector2d position = animal.getPosition();
            List<Animal> animalsAtPosition = animals.get(position);

            if (animalsAtPosition != null) {
                animalsAtPosition.remove(animal);

                if (animalsAtPosition.isEmpty()) {
                    animals.remove(position);
                }

                mapChanged("Removed animal at " + position);
            }
        }
    }

    @Override
    public synchronized void move(WorldElement element) {
        if (element instanceof Animal animal) {
            Vector2d oldPosition = animal.getPosition();
            MapDirection oldDirection = animal.getDirection();

            List<Animal> animalsAtOldPosition = animals.get(oldPosition);
            if (animalsAtOldPosition == null || !animalsAtOldPosition.contains(animal)) {
                return;
            }

            animal.move(this);

            Vector2d newPosition = animal.getPosition();
            MapDirection newDirection = animal.getDirection();

            if (!oldPosition.equals(newPosition)) {
                animalsAtOldPosition.remove(animal);

                if (animalsAtOldPosition.isEmpty()) {
                    animals.remove(oldPosition);
                }

                animals.computeIfAbsent(newPosition, k -> new ArrayList<>()).add(animal);

                mapChanged("Moved animal from " + oldPosition + " to " + newPosition);
            } else if (!oldDirection.equals(newDirection)) {
                mapChanged("Animal turned from " + oldDirection + " to " + newDirection);
            }
        }
    }

    @Override
    public synchronized boolean isOccupied(Vector2d position) {
        return objectAt(position) != null;
    }

    @Override
    public synchronized WorldElement objectAt(Vector2d position) {
        List<Animal> animalsAtPosition = animals.get(position);

        if (animalsAtPosition != null && !animalsAtPosition.isEmpty()) {
            return animalsAtPosition.stream().max(new AnimalComparator()).orElse(null);
        }
        return null;
    }

    @Override
    public synchronized Collection<WorldElement> getElements() {
        return animals.values().stream().flatMap(List::stream).map(animal -> (WorldElement) animal).collect(Collectors.toList());
    }

    @Override
    public String toString() {
        Boundary boundary = getCurrentBounds();
        return visualizer.draw(boundary.lowerLeft(), boundary.upperRight());
    }

    @Override
    public abstract Boundary getCurrentBounds();

    @Override
    public UUID getID() {
        return id;
    }
}
