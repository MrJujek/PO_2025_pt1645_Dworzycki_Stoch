package agh.ics.oop;

import agh.ics.oop.model.config.SimulationConfiguration;
import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.exception.IncorrectPositionException;
import agh.ics.oop.model.map.AbstractWorldMap;
import agh.ics.oop.model.map.ClassicMap;
import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.simulation.Simulation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

class SimulationTest {
    private AbstractWorldMap map;
    private Simulation<WorldElement, Vector2d> simulation;

    private SimulationConfiguration createConfig(int days) {
        return new SimulationConfiguration(
                10, 10,
                10,
                1,
                0,
                0,
                0,
                5,
                days,
                1,
                5,
                2,
                0,
                5,
                0.8);
    }

    @BeforeEach
    void setUp() {
        map = new ClassicMap(10, 10, 10, 0.8);
    }

    @Test
    void simulateTwoAnimalsWithoutMoves() {
        // given
        List<WorldElement> animals = Stream.of(new Vector2d(2, 2), new Vector2d(3, 4))
                .map(pos -> new Animal.Spawner().setPosition(pos).spawn())
                .collect(Collectors.toList());

        // when
        simulation = new Simulation<>(map, animals, createConfig(0));
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        // then
        Animal animal1 = (Animal) animalsAfterSimulation.get(0);
        Animal animal2 = (Animal) animalsAfterSimulation.get(1);

        Assertions.assertTrue(animal1.isAt(new Vector2d(2, 2)));
        Assertions.assertEquals(MapDirection.NORTH, animal1.getDirection());
        Assertions.assertTrue(animal2.isAt(new Vector2d(3, 4)));
        Assertions.assertEquals(MapDirection.NORTH, animal2.getDirection());
    }

    @Test
    void simulateOneAnimalWithMoves() {
        // given
        Genotype genotype = new Genotype(new ArrayList<Integer>(List.of(0, 0, 4, 0)));
        Animal animal = new Animal.Spawner()
                .setPosition(new Vector2d(0, 0))
                .setGenotype(genotype)
                .spawn();

        List<WorldElement> animals = new ArrayList<WorldElement>(List.of(animal));

        // when
        simulation = new Simulation<>(map, animals, createConfig(4));
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        // then
        Animal animal1 = (Animal) animalsAfterSimulation.getFirst();

        Assertions.assertTrue(animal1.isAt(new Vector2d(0, 0)));
        Assertions.assertEquals(MapDirection.SOUTH, animal1.getDirection());
    }

    @Test
    void simulateNoAnimals() {
        // given
        List<WorldElement> animals = new ArrayList<>();

        // when
        simulation = new Simulation<>(map, animals, createConfig(10));
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        // then
        Assertions.assertTrue(animalsAfterSimulation.isEmpty());
    }

    @Test
    void AnimalPlacementOnOccupiedPosition() {
        // given
        Vector2d position = new Vector2d(2, 2);
        Animal animal1 = new Animal.Spawner().setPosition(position).spawn();
        Animal animal2 = new Animal.Spawner().setPosition(position).spawn();

        // when
        try {
            map.place(animal1);
            map.place(animal2);
        } catch (IncorrectPositionException e) {
            e.printStackTrace();
        }

        // then
        Assertions.assertEquals(12, map.getElements().size());
        Assertions.assertNotNull(map.objectAt(position));
    }

    @Test
    void AnimalsCanOccupySamePositionAfterMove() {
        // given
        Animal animal1 = new Animal.Spawner()
                .setDirection(MapDirection.SOUTH)
                .setPosition(new Vector2d(2, 2))
                .setGenotype(new Genotype(List.of(0, 0, 0, 0, 0, 0)))
                .spawn();
        Animal animal2 = new Animal.Spawner()
                .setDirection(MapDirection.NORTH)
                .setPosition(new Vector2d(2, 0))
                .setGenotype(new Genotype(List.of(0, 0, 0, 0, 0, 0)))
                .spawn();

        List<WorldElement> animals = new ArrayList<>(List.of(animal1, animal2));

        // when
        simulation = new Simulation<>(map, animals, createConfig(1));
        simulation.run();

        // then
        Assertions.assertTrue(animal1.isAt(new Vector2d(2, 1)));
        Assertions.assertTrue(animal2.isAt(new Vector2d(2, 1)));
    }
}