package agh.ics.oop.model;

import agh.ics.oop.model.enums.MapDirection;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MapDirectionTest {
    @Test
    void nextAfterNorth() {
        //give
        MapDirection dir = MapDirection.NORTH;
        MapDirection expected = MapDirection.NORTHEAST;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void nextAfterNortheast() {
        //give
        MapDirection dir = MapDirection.NORTHEAST;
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
        MapDirection expected = MapDirection.SOUTHEAST;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void nextAfterSoutheast() {
        //give
        MapDirection dir = MapDirection.SOUTHEAST;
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
        MapDirection expected = MapDirection.SOUTHWEST;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void nextAfterSouthwest() {
        //give
        MapDirection dir = MapDirection.SOUTHWEST;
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
        MapDirection expected = MapDirection.NORTHWEST;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void nextAfterNorthWest() {
        //give
        MapDirection dir = MapDirection.NORTHWEST;
        MapDirection expected = MapDirection.NORTH;

        //when
        MapDirection next = dir.next();

        //then
        Assertions.assertEquals(expected, next);
    }

    @Test
    void previousNorth() {
        //given
        MapDirection dir = MapDirection.NORTH;
        MapDirection expected = MapDirection.NORTHWEST;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void previousNorthwest() {
        //given
        MapDirection dir = MapDirection.NORTHWEST;
        MapDirection expected = MapDirection.WEST;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void previousWest() {
        //given
        MapDirection dir = MapDirection.WEST;
        MapDirection expected = MapDirection.SOUTHWEST;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void previousSouthwest() {
        //given
        MapDirection dir = MapDirection.SOUTHWEST;
        MapDirection expected = MapDirection.SOUTH;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void previousSouth() {
        //given
        MapDirection dir = MapDirection.SOUTH;
        MapDirection expected = MapDirection.SOUTHEAST;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void previousSoutheast() {
        //given
        MapDirection dir = MapDirection.SOUTHEAST;
        MapDirection expected = MapDirection.EAST;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void previousEast() {
        //given
        MapDirection dir = MapDirection.EAST;
        MapDirection expected = MapDirection.NORTHEAST;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }

    @Test
    void previousNortheast() {
        //given
        MapDirection dir = MapDirection.NORTHEAST;
        MapDirection expected = MapDirection.NORTH;

        //when
        MapDirection result = dir.previous();

        //then
        Assertions.assertEquals(expected, result);
    }


}