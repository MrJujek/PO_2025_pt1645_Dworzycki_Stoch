package agh.ics.oop;

import agh.ics.oop.model.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

class SimulationTest {
    private AbstractWorldMap map;

    @BeforeEach
    void setUp() {
        map = new GrassField(10);
    }

    @Test
    void simulateTwoAnimalsWithoutMoves() {
        //given
        String[] args = {};
        List<MoveDirection> directions = OptionsParser.parse(args);
        List<WorldElement> animals = Stream.of(new Vector2d(2, 2), new Vector2d(3, 4)).map(Animal::new).collect(Collectors.toList());

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, directions);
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
        String[] args = {"f", "b", "r", "l", "f", "f", "r", "r","r","r", "f", "f", "f", "f", "f", "f", "f", "f"};
        List<MoveDirection> directions = OptionsParser.parse(args);
        List<WorldElement> animals = Stream.of(new Vector2d(2, 2)).map(Animal::new).collect(Collectors.toList());

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, directions);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Animal animal1 = (Animal) animalsAfterSimulation.getFirst();


        Assertions.assertTrue(animal1.isAt(new Vector2d(2, -4)));
        Assertions.assertEquals(MapDirection.SOUTH, animal1.getDirection());
    }

    @Test
    void simulateThreeAnimalsWithMoves() {
        //given
        String[] args = {"f", "b", "r", "l", "f", "f", "r", "r", "f", "f", "f", "f", "f", "f", "f", "f"};
        List<MoveDirection> directions = OptionsParser.parse(args);
        List<WorldElement> animals = Stream.of(new Vector2d(2, 2), new Vector2d(1, 0), new Vector2d(4, 4)).map(Animal::new).collect(Collectors.toList());

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, directions);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Animal animal1 = (Animal) animalsAfterSimulation.get(0);
        Animal animal2 = (Animal) animalsAfterSimulation.get(1);
        Animal animal3 = (Animal) animalsAfterSimulation.get(2);

        Assertions.assertTrue(animal1.isAt(new Vector2d(2, 6)));
        Assertions.assertEquals(MapDirection.NORTH, animal1.getDirection());
        Assertions.assertTrue(animal2.isAt(new Vector2d(3, 2)));
        Assertions.assertEquals(MapDirection.NORTHEAST, animal2.getDirection());
        Assertions.assertTrue(animal3.isAt(new Vector2d(8, 8)));
        Assertions.assertEquals(MapDirection.NORTHEAST, animal3.getDirection());
    }

    @Test
    void simulateNoAnimals() {
        //given
        String[] args = {"f", "b", "r", "l", "f", "f", "r", "r", "f", "f", "f", "f", "f", "f", "f", "f"};
        List<MoveDirection> directions = OptionsParser.parse(args);
        List<WorldElement> animals = List.of();

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, directions);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Assertions.assertTrue(animalsAfterSimulation.isEmpty());
    }

    @Test
    void testAnimalPlacementOnOccupiedPosition() {
        //given
        List<WorldElement> animals = Stream.of(new Vector2d(2, 2), new Vector2d(2, 2)).map(Animal::new).collect(Collectors.toList());

        String[] args = {};
        List<MoveDirection> directions = OptionsParser.parse(args);

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, directions);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Animal animal1 = (Animal) animalsAfterSimulation.getFirst();

        Assertions.assertEquals(1, animalsAfterSimulation.size());
        Assertions.assertTrue(animal1.isAt(new Vector2d(2, 2)));
        Assertions.assertNotNull(map.objectAt(new Vector2d(2, 2)));
    }

    @Test
    void testAnimalsCannotOccupySamePositionAfterMove() {
        //given
        List<WorldElement> animals = Stream.of(new Vector2d(2, 2), new Vector2d(2, 3)).map(Animal::new).collect(Collectors.toList());

        String[] args = {"f", "b"};
        List<MoveDirection> directions = OptionsParser.parse(args);

        //when
        Simulation<WorldElement, Vector2d> simulation = new Simulation<>(map, animals, directions);
        simulation.run();

        List<WorldElement> animalsAfterSimulation = simulation.getObjects();

        //then
        Animal animal1 = (Animal) animalsAfterSimulation.get(0);
        Animal animal2 = (Animal) animalsAfterSimulation.get(1);

        Assertions.assertTrue(animal1.isAt(new Vector2d(2, 2)));
        Assertions.assertTrue(animal2.isAt(new Vector2d(2, 3)));
    }
}