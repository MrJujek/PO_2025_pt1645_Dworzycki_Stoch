package agh.ics.oop.model;


import agh.ics.oop.model.elements.*;
import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

class FastAnimalTest {

    @Test
    void shouldInitializeCorrectly() {
        // Given
        Vector2d position = new Vector2d(2, 2);
        Genotype genotype = new Genotype(new ArrayList<>(List.of(0)));
        int energy = 10;
        int dailyEnergyCost = 1;
        int energyThreshold = 5;
        float additionalMoveChance = 0.0f;
        int maxAdditionalMoves = 2;

        // When
        Animal animal = new FastAnimal.Spawner()
                .setEnergyThreshold(energyThreshold)
                .setAdditionalMoveChance(additionalMoveChance)
                .setMaximumAdditionalMoves(maxAdditionalMoves)
                .setPosition(position)
                .setDailyEnergyCost(dailyEnergyCost)
                .setEnergy(energy)
                .setGenotype(genotype)
                .spawn();

        // Then
        Assertions.assertEquals(position, animal.getPosition());
        Assertions.assertEquals(energy, animal.getEnergy());
        Assertions.assertInstanceOf(FastAnimal.class, animal);
    }

    @Test
    void shouldMoveOnceWhenEnergyIsLowAndChanceIsZero() {
        // Given
        Vector2d position = new Vector2d(2, 2);
        Genotype genotype = new Genotype(new ArrayList<>(List.of(0))); // NORTH
        int energy = 4;
        int dailyEnergyCost = 1;
        int energyThreshold = 5;
        float additionalMoveChance = 0.0f;
        int maxAdditionalMoves = 5;
        Animal animal = new FastAnimal.Spawner()
                .setEnergyThreshold(energyThreshold)
                .setAdditionalMoveChance(additionalMoveChance)
                .setMaximumAdditionalMoves(maxAdditionalMoves)
                .setPosition(position)
                .setEnergy(energy)
                .setGenotype(genotype)
                .spawn();
        MockMap map = new MockMap(new Boundary(new Vector2d(0, 0), new Vector2d(10, 10)));

        // When
        animal.move(map);

        // Then
        Assertions.assertEquals(new Vector2d(2, 3), animal.getPosition());
        Assertions.assertEquals(energy - dailyEnergyCost, animal.getEnergy());
    }

    @Test
    void shouldMoveMultipleTimesBasedOnEnergy() {
        // Given
        Vector2d position = new Vector2d(2, 2);
        Genotype genotype = new Genotype(new ArrayList<>(List.of(0)));
        int energy = 12;
        int dailyEnergyCost = 1;
        int energyThreshold = 5;
        float additionalMoveChance = 1.0f;
        int maxAdditionalMoves = 5;

        Animal animal = new FastAnimal.Spawner()
                .setEnergyThreshold(energyThreshold)
                .setAdditionalMoveChance(additionalMoveChance)
                .setMaximumAdditionalMoves(maxAdditionalMoves)
                .setPosition(position)
                .setEnergy(energy)
                .setGenotype(genotype)
                .spawn();
        MockMap map = new MockMap(new Boundary(new Vector2d(0, 0), new Vector2d(10, 10)));

        // When
        animal.move(map);

        // Then
        Assertions.assertEquals(new Vector2d(2, 5), animal.getPosition());
        Assertions.assertEquals(energy - dailyEnergyCost, animal.getEnergy());
    }

    @Test
    void shouldLimitMovesByMaxParam() {
        // Given
        Vector2d position = new Vector2d(2, 2);
        Genotype genotype = new Genotype(new ArrayList<>(List.of(0)));
        int energy = 100;
        int dailyEnergyCost = 1;
        int energyThreshold = 5;
        float additionalMoveChance = 1.0f;
        int maxAdditionalMoves = 0;
        Animal animal = new FastAnimal.Spawner()
                .setEnergyThreshold(energyThreshold)
                .setAdditionalMoveChance(additionalMoveChance)
                .setMaximumAdditionalMoves(maxAdditionalMoves)
                .setPosition(position)
                .setDailyEnergyCost(dailyEnergyCost)
                .setEnergy(energy)
                .setGenotype(genotype)
                .spawn();
        MockMap map = new MockMap(new Boundary(new Vector2d(0, 0), new Vector2d(10, 10)));

        // When
        animal.move(map);

        // Then
        Assertions.assertEquals(new Vector2d(2, 4), animal.getPosition());
    }

    @Test
    void shouldDestroyPlantsOnPath() {
        // Given
        Vector2d startPos = new Vector2d(2, 2);
        Genotype genotype = new Genotype(new ArrayList<>(List.of(0))); // NORTH
        int energy = 10;
        int dailyEnergyCost = 1;
        int energyThreshold = 5;
        float additionalMoveChance = 1.0f;
        int maxAdditionalMoves = 3;

        Animal animal = new FastAnimal.Spawner()
                .setEnergyThreshold(energyThreshold)
                .setAdditionalMoveChance(additionalMoveChance)
                .setMaximumAdditionalMoves(maxAdditionalMoves)
                .setDailyEnergyCost(dailyEnergyCost)
                .setPosition(startPos)
                .setEnergy(energy)
                .setGenotype(genotype)
                .spawn();
        MockMap map = new MockMap(new Boundary(new Vector2d(0, 0), new Vector2d(10, 10)));

        Grass grass1 = new Grass(new Vector2d(2, 3));
        Grass grass2 = new Grass(new Vector2d(2, 4));
        Grass grass3 = new Grass(new Vector2d(2, 5));

        map.place(grass1);
        map.place(grass2);
        map.place(grass3);

        // When
        animal.move(map);

        // Then
        Assertions.assertTrue(map.wasRemoved(grass1));
        Assertions.assertTrue(map.wasRemoved(grass2));
        Assertions.assertFalse(map.wasRemoved(grass3));
    }

    @Test
    void shouldStopAndConsumeDoubleEnergyOnCollisionInExtraMove() {
        // Given
        Vector2d startPos = new Vector2d(2, 2);
        Genotype genotype = new Genotype(new ArrayList<>(List.of(0))); // NORTH
        int energy = 10;
        int dailyEnergyCost = 1;
        int energyThreshold = 5;
        float additionalMoveChance = 1.0f;
        int maxAdditionalMoves = 5;

        Animal animal = new FastAnimal.Spawner()
                .setEnergyThreshold(energyThreshold)
                .setAdditionalMoveChance(additionalMoveChance)
                .setMaximumAdditionalMoves(maxAdditionalMoves)
                .setPosition(startPos)
                .setEnergy(energy)
                .setGenotype(genotype)
                .spawn();
        MockMap map = new MockMap(new Boundary(new Vector2d(0, 0), new Vector2d(10, 10)));

        Animal obstacle = new Animal.Spawner().setPosition(new Vector2d(2, 4)).spawn();
        map.place(obstacle);

        // When
        animal.move(map);

        // Then
        Assertions.assertEquals(new Vector2d(2, 4), animal.getPosition());
        Assertions.assertEquals(energy - 2 * dailyEnergyCost, animal.getEnergy());
    }

    private static class MockMap implements WorldMap<WorldElement, Vector2d> {
        private final Boundary bounds;
        private final Map<Vector2d, List<WorldElement>> elements = new HashMap<>();
        private final Set<WorldElement> removedElements = new HashSet<>();

        public MockMap(Boundary bounds) {
            this.bounds = bounds;
        }

        @Override
        public void place(WorldElement object) {
            elements.computeIfAbsent(object.getPosition(), _ -> new ArrayList<>()).add(object);
        }

        @Override
        public void remove(WorldElement object) {
            removedElements.add(object);
            List<WorldElement> list = elements.get(object.getPosition());
            if (list != null) {
                list.remove(object);
                if (list.isEmpty()) {
                    elements.remove(object.getPosition());
                }
            }
        }

        @Override
        public void move(WorldElement object) {
        }

        @Override
        public boolean isOccupied(Vector2d position) {
            List<WorldElement> list = elements.get(position);
            if (list == null || list.isEmpty()) return false;
            return list.stream().anyMatch(e -> !(e instanceof Grass));
        }

        @Override
        public WorldElement objectAt(Vector2d position) {
            List<WorldElement> list = elements.get(position);
            return (list != null && !list.isEmpty()) ? list.getFirst() : null;
        }

        @Override
        public List<WorldElement> getElementsAt(Vector2d position) {
            return elements.getOrDefault(position, new ArrayList<>());
        }

        @Override
        public Collection<WorldElement> getElements() {
            return null; // Not used in tests
        }

        @Override
        public UUID getID() {
            return UUID.randomUUID();
        }

        @Override
        public Boundary getCurrentBounds() {
            return bounds;
        }

        @Override
        public void growPlants(int count) {
        }

        @Override
        public boolean canMoveTo(Vector2d position) {
            return position.follows(bounds.lowerLeft()) && position.precedes(bounds.upperRight());
        }

        public boolean wasRemoved(WorldElement element) {
            return removedElements.contains(element);
        }
    }
}
