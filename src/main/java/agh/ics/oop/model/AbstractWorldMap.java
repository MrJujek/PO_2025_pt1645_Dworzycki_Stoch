package agh.ics.oop.model;

import agh.ics.oop.model.util.MapVisualizer;

import java.util.*;

public abstract class AbstractWorldMap implements WorldMap<WorldElement, Vector2d> {
    protected final Map<Vector2d, Animal> animals = new HashMap<>();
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
    public void place(WorldElement element) throws IncorrectPositionException {
        if (element instanceof Animal animal) {
            Vector2d position = animal.getPosition();

            if (!canMoveTo(position)) {
                throw new IncorrectPositionException(position);
            }

            animals.put(position, animal);

            mapChanged("Placed animal at " + position);
        }
    }

    @Override
    public void remove(WorldElement element) {
        if (element instanceof Animal animal) {
            Vector2d position = animal.getPosition();
            if (animals.get(position).equals(animal)) {
                animals.remove(position);
                mapChanged("Removed animal at " + position);
            }
        }
    }

    @Override
    public void move(WorldElement element) {
        if (element instanceof Animal animal) {
            Vector2d oldPosition = animal.getPosition();
            MapDirection oldDirection = animal.getDirection();

            if (!animals.containsKey(oldPosition) || animals.get(oldPosition) != animal) {
                return;
            }

            animal.move(this);

            Vector2d newPosition = animal.getPosition();
            MapDirection newDirection = animal.getDirection();

            if (!oldPosition.equals(newPosition)) {
                animals.remove(oldPosition);
                animals.put(newPosition, animal);

                mapChanged("Moved animal from " + oldPosition + " to " + newPosition);
            } else if (!oldDirection.equals(newDirection)) {
                mapChanged("Animal turned from " + oldDirection + " to " + newDirection);
            }
        }
    }

    @Override
    public boolean isOccupied(Vector2d position) {
        return objectAt(position) != null;
    }

    @Override
    public WorldElement objectAt(Vector2d position) {
        return animals.get(position);
    }

    @Override
    public Collection<WorldElement> getElements() {
        return new ArrayList<>(animals.values());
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
