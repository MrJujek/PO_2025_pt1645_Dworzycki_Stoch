package agh.ics.oop;

import agh.ics.oop.model.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

class SimulationTest {
    private AbstractWorldMap map;

    @BeforeEach
    void setUp() {
        map = new ClassicMap(10,10,10,0.8);
    }

    @Test
    void simulateTwoAnimalsWithoutMoves() {
        //given
        List<WorldElement> animals = Stream.of(new Vector2d(2, 2), new Vector2d(3, 4)).map(Animal::new).collect(Collectors.toList());

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, 0,1);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Animal animal1 = (Animal) animalsAfterSimulation.get(0);
        Animal animal2 = (Animal) animalsAfterSimulation.get(1);

        Assertions.assertTrue(animal1.isAt(new Vector2d(2, 2)));
        Assertions.assertEquals(MapDirection.NORTH, animal1.getDirection());
        Assertions.assertTrue(animal2.isAt(new Vector2d(3, 4)));
        Assertions.assertEquals(MapDirection.NORTH, animal2.getDirection());
    }

    @Test
    void simulateOneAnimalWithMoves() {
        //given
        Genotype genotype = new Genotype(new ArrayList<Integer>(List.of(0,0,4,0)));
        Animal animal = new Animal(new Vector2d(0, 0), genotype);
        List<WorldElement> animals = new ArrayList<WorldElement>(List.of(animal));

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, 4,1);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Animal animal1 = (Animal) animalsAfterSimulation.getFirst();


        Assertions.assertTrue(animal1.isAt(new Vector2d(0, 0)));
        Assertions.assertEquals(MapDirection.SOUTH, animal1.getDirection());
    }

    @Test
    void simulateNoAnimals() {
        //given
        List<WorldElement> animals = new ArrayList<>();

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, 10,1);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Assertions.assertTrue(animalsAfterSimulation.isEmpty());
    }

    @Test
    void AnimalPlacementOnOccupiedPosition() {
        //given
        Genotype genotype = new Genotype(new ArrayList<>(List.of(0)));
        Animal animal1 = new Animal(new Vector2d(2, 2), genotype);
        Animal animal2 = new Animal(new Vector2d(2, 2), genotype);

        List<WorldElement> animals = new ArrayList<>(List.of(animal1, animal2));

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, 1,1);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Assertions.assertEquals(1, animalsAfterSimulation.size());
        Animal animal = (Animal) animalsAfterSimulation.getFirst();

        Assertions.assertTrue(animal.isAt(new Vector2d(2, 3)));
        Assertions.assertNotNull(map.objectAt(new Vector2d(2, 3)));
    }

    @Test
    void AnimalsCannotOccupySamePositionAfterMove() {
        //given
        Genotype genotype1 = new Genotype(new ArrayList<>(List.of(0)));
        Animal animal1 = new Animal(new Vector2d(2, 2), genotype1);

        Genotype genotype2 = new Genotype(new ArrayList<>(List.of(4)));
        Animal animal2 = new Animal(new Vector2d(2, 3), genotype2);

        List<WorldElement> animals = new ArrayList<>(List.of(animal1, animal2));

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, 1,1);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Animal animal1After = (Animal) animalsAfterSimulation.get(0);
        Animal animal2After = (Animal) animalsAfterSimulation.get(1);

        Assertions.assertTrue(animal1After.isAt(new Vector2d(2, 2)));
        Assertions.assertTrue(animal2After.isAt(new Vector2d(2, 3)));
    }

}