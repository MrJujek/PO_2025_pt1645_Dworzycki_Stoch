package agh.ics.oop.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class AnimalTest {
    private final MoveValidator<Vector2d> validator = new MoveValidator<>() {
        @Override
        public boolean canMoveTo(Vector2d pos) {
            return pos.precedes(new Vector2d(4, 4)) && pos.follows(new Vector2d(0, 0));
        }
    };

    @Test
    void isAtDefaultPosition() {
        //given
        Animal defaultAnimal = new Animal();

        //then
        Assertions.assertTrue(defaultAnimal.isAt(new Vector2d(2, 2)));
    }

    @Test
    void isAtChangedPosition() {
        //given
        Animal defaultAnimal = new Animal(new Vector2d(3, 4));

        //then
        Assertions.assertTrue(defaultAnimal.isAt(new Vector2d(3, 4)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardToTheLeft() {
        //given
        Genotyope genotyope = new Genotyope(new ArrayList<Integer>(List.of(6)));
        Animal animal = new Animal(new Vector2d(0, 2),genotyope);

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(0, 2)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardUp() {
        //given
        Genotyope genotyope = new Genotyope(new ArrayList<Integer>(List.of(2)));
        Animal animal = new Animal(MapDirection.WEST, new Vector2d(0, 4),genotyope);

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(0, 4)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardToTheRight() {
        //given
        Genotyope genotyope = new Genotyope(new ArrayList<Integer>(List.of(2)));

        Animal animal = new Animal(new Vector2d(4, 2),genotyope);

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(4, 2)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardDown() {
        //given
        Genotyope genotyope = new Genotyope(new ArrayList<Integer>(List.of(6)));
        Animal animal = new Animal(MapDirection.WEST, new Vector2d(2, 0),genotyope);

        //then
        animal.move(validator);


        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(2, 0)));
    }

    @Test
    void turnAnimalAndMoveForward() {
        //given
        Genotyope genotyope = new Genotyope(new ArrayList<Integer>(List.of(7)));
        Animal animal = new Animal(MapDirection.WEST, new Vector2d(2, 2),genotyope);

        //then
        animal.move(validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(1, 1)));
    }

}