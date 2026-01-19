package agh.ics.oop.model;

import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.util.MoveValidator;
import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class AnimalTest {
    private final MoveValidator<Vector2d> validator = pos -> pos.precedes(new Vector2d(4, 4)) && pos.follows(new Vector2d(0, 0));

    @Test
    void isAtDefaultPosition() {
        //given
        Animal defaultAnimal = new Animal.Spawner().spawn();

        //then
        Assertions.assertTrue(defaultAnimal.isAt(new Vector2d(2, 2)));
    }

    @Test
    void isAtChangedPosition() {
        //given
        Animal defaultAnimal = new Animal.Spawner().setPosition(new Vector2d(3, 4)).spawn();

        //then
        Assertions.assertTrue(defaultAnimal.isAt(new Vector2d(3, 4)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardToTheLeft() {
        //given
        Genotype genotype = new Genotype(new ArrayList<>(List.of(6)));
        Animal animal = new Animal.Spawner().setPosition(new Vector2d(0, 2)).setGenotype(genotype).spawn();

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(0, 2)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardUp() {
        //given
        Genotype genotype = new Genotype(new ArrayList<>(List.of(2)));
        Animal animal = new Animal.Spawner().setDirection(MapDirection.WEST).setPosition(new Vector2d(0, 4)).setGenotype(genotype).spawn();

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(0, 4)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardToTheRight() {
        //given
        Genotype genotype = new Genotype(new ArrayList<>(List.of(2)));

        Animal animal = new Animal.Spawner().setPosition(new Vector2d(4, 2)).setGenotype(genotype).spawn();

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(4, 2)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardDown() {
        //given
        Genotype genotype = new Genotype(new ArrayList<>(List.of(6)));
        Animal animal = new Animal.Spawner().setDirection(MapDirection.WEST).setPosition(new Vector2d(2, 0)).setGenotype(genotype).spawn();

        //then
        animal.move(validator);


        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(2, 0)));
    }

    @Test
    void turnAnimalAndMoveForward() {
        //given
        Genotype genotype = new Genotype(new ArrayList<>(List.of(7)));
        Animal animal = new Animal.Spawner().setDirection(MapDirection.WEST).setPosition(new Vector2d(2, 2)).setGenotype(genotype).spawn();

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(1, 1)));
    }

}