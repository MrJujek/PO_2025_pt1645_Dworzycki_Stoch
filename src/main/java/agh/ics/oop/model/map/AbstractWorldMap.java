package agh.ics.oop.model.map;

import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.FastAnimal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.exception.IncorrectPositionException;
import agh.ics.oop.model.simulation.MapChangeListener;
import agh.ics.oop.model.util.AnimalComparator;
import agh.ics.oop.model.util.MapVisualizer;
import agh.ics.oop.model.util.Vector2d;

import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractWorldMap implements WorldMap<WorldElement, Vector2d> {
    protected final Map<Vector2d, List<Animal>> animals = new HashMap<>();
    protected final MapVisualizer visualizer = new MapVisualizer(this);

    private final UUID id = UUID.randomUUID();

    private final List<MapChangeListener> observers = new ArrayList<>();
    private final Random random = new Random();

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

            animals.computeIfAbsent(position, _ -> new ArrayList<>()).add(animal);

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

                animals.computeIfAbsent(newPosition, _ -> new ArrayList<>()).add(animal);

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
    public synchronized List<WorldElement> getElementsAt(Vector2d position) {
        List<Animal> elementsAtPosition = animals.get(position);
        if (elementsAtPosition != null) {
            return new ArrayList<>(elementsAtPosition);
        }
        return new ArrayList<>();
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

    public List<Animal> breedAnimals(int minBreedingEnergy, int breedingCost, int minMutations, int maxMutations) {
        List<Animal> children = new ArrayList<>();

        for (List<Animal> animalsAtPosition : animals.values()) {
            if (animalsAtPosition.size() < 2) {
                continue;
            }

            List<Animal> potentialParents = animalsAtPosition.stream().filter(a -> a.canBreed(minBreedingEnergy)).sorted(new AnimalComparator().reversed()).toList();

            if (potentialParents.size() >= 2) {
                Animal parent1 = potentialParents.get(0);
                Animal parent2 = potentialParents.get(1);

                int childEnergy = breedingCost * 2;

                parent1.subtractEnergy(breedingCost);
                parent2.subtractEnergy(breedingCost);

                int mutations = minMutations + random.nextInt(maxMutations - minMutations + 1);
                Genotype childGenotype = new Genotype(parent1.getGenotype(), parent2.getGenotype(), parent1.getEnergy(), parent2.getEnergy(), mutations);
                Animal child = switch (parent1) {
                    case FastAnimal _ -> new FastAnimal.Spawner()
                            .setMaximumAdditionalMoves(((FastAnimal) parent1).getMaximumAdditionalMoves())
                            .setEnergyThreshold(((FastAnimal) parent1).getEnergyThreshold())
                            .setAdditionalMoveChance(((FastAnimal) parent1).getAdditionalMoveChance())
                            .setPosition(parent1.getPosition())
                            .setGenotype(childGenotype)
                            .setEnergy(childEnergy)
                            .setDailyEnergyCost(parent1.getDailyEnergyCost())
                            .setParents(parent1, parent2)
                            .spawn();
                    default -> new Animal.Spawner()
                            .setPosition(parent1.getPosition())
                            .setGenotype(childGenotype)
                            .setEnergy(childEnergy)
                            .setDailyEnergyCost(parent1.getDailyEnergyCost())
                            .setParents(parent1, parent2)
                            .spawn();
                };


                children.add(child);

                parent1.incrementChildren();
                parent2.incrementChildren();
            }
        }

        return children;
    }
}
