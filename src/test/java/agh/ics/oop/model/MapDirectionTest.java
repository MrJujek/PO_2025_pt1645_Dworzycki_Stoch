package agh.ics.oop.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MapDirectionTest {
    @Test
    void nextAfterNorth() {
        //give
        MapDirection dir = MapDirection.NORTH;
        MapDirection expected = MapDirection.EAST;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void nextAfterEast() {
        //give
        MapDirection dir = MapDirection.EAST;
        MapDirection expected = MapDirection.SOUTH;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void nextAfterSouth() {
        //give
        MapDirection dir = MapDirection.SOUTH;
        MapDirection expected = MapDirection.WEST;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void nextAfterWest() {
        //give
        MapDirection dir = MapDirection.WEST;
        MapDirection expected = MapDirection.NORTH;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void previousBeforeNorth() {
        //give
        MapDirection dir = MapDirection.NORTH;
        MapDirection expected = MapDirection.WEST;

        //when
        MapDirection next = dir.previous();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void previousBeforeWest() {
        //give
        MapDirection dir = MapDirection.WEST;
        MapDirection expected = MapDirection.SOUTH;

        //when
        MapDirection next = dir.previous();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void previousBeforeSouth() {
        //give
        MapDirection dir = MapDirection.SOUTH;
        MapDirection expected = MapDirection.EAST;

        //when
        MapDirection next = dir.previous();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void previousBeforeEast() {
        //give
        MapDirection dir = MapDirection.EAST;
        MapDirection expected = MapDirection.NORTH;

        //when
        MapDirection next = dir.previous();

        //then
        Assertions.assertEquals(expected, next);
    }
}