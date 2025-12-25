package agh.ics.oop.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
        Animal animal = new Animal(new Vector2d(0, 2));

        //then
        animal.move(MoveDirection.LEFT, validator);
        animal.move(MoveDirection.FORWARD, validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(0, 2)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardUp() {
        //given
        Animal animal = new Animal(MapDirection.WEST, new Vector2d(0, 4));

        //then
        animal.move(MoveDirection.RIGHT, validator);
        animal.move(MoveDirection.FORWARD, validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(0, 4)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardToTheRight() {
        //given
        Animal animal = new Animal(new Vector2d(4, 2));

        //then
        animal.move(MoveDirection.RIGHT, validator);
        animal.move(MoveDirection.FORWARD, validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(4, 2)));
    }

    @Test
    void turnAndMoveAnimalOutOfBoardDown() {
        //given
        Animal animal = new Animal(MapDirection.WEST, new Vector2d(2, 0));

        //then
        animal.move(MoveDirection.LEFT, validator);
        animal.move(MoveDirection.FORWARD, validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(2, 0)));
    }

    @Test
    void turnAnimalAndMoveForward() {
        //given
        Animal animal = new Animal(MapDirection.WEST, new Vector2d(2, 2));

        //then
        animal.move(MoveDirection.LEFT, validator);
        animal.move(MoveDirection.FORWARD, validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(1, 1)));
    }

    @Test
    void turnAnimalAndMoveBackward() {
        //given
        Animal animal = new Animal(MapDirection.SOUTHWEST, new Vector2d(2, 2));

        //then
        animal.move(MoveDirection.LEFT, validator);
        animal.move(MoveDirection.BACKWARD, validator);

        //when
        Assertions.assertTrue(animal.isAt(new Vector2d(2, 3)));
    }
}