package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class Vector2dTest {
    @Test
    void equalsChecksVectorWithSameValues() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(1, 2);

        //when
        boolean result = v.equals(v2);

        //then
        Assertions.assertTrue(result);
    }

    @Test
    void equalsChecksVectorWithDifferentValues() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(1, 3);

        //when
        boolean result = v.equals(v2);

        //then
        Assertions.assertFalse(result);
    }

    @Test
    void equalsChecksVectorWithNullValues() {
        //give
        Vector2d v = new Vector2d(1, 2);

        //when
        boolean result = v.equals(null);

        //then
        Assertions.assertFalse(result);
    }

    @Test
    void equalsChecksVectorWithSameVector() {
        //give
        Vector2d v = new Vector2d(1, 2);

        //when
        boolean result = v.equals(v);

        //then
        Assertions.assertTrue(result);
    }

    @Test
    void toStringWithPositiveValues() {
        //give
        Vector2d vector = new Vector2d(1, 2);

        //then
        Assertions.assertEquals("(1, 2)", vector.toString());
    }

    @Test
    void toStringWithNegativeValues() {
        //give
        Vector2d vector = new Vector2d(-1, -2);

        //then
        Assertions.assertEquals("(-1, -2)", vector.toString());
    }

    @Test
    void toStringWithMixedValues() {
        //give
        Vector2d vector = new Vector2d(-1, 2);

        //then
        Assertions.assertEquals("(-1, 2)", vector.toString());
    }

    @Test
    void precedesChecksVectorWithSameValues() {
        //give
        Vector2d v = new Vector2d(0, 0);
        Vector2d v2 = new Vector2d(0, 0);

        //then
        Assertions.assertTrue(v.precedes(v2));
    }

    @Test
    void precedesChecksVectorWithDifferentValues() {
        //give
        Vector2d v = new Vector2d(0, 0);
        Vector2d v2 = new Vector2d(0, 1);

        //then
        Assertions.assertTrue(v.precedes(v2));
    }

    @Test
    void precedesChecksVectorWithSameVector() {
        //give
        Vector2d v = new Vector2d(0, 0);

        //then
        Assertions.assertTrue(v.precedes(v));
    }

    @Test
    void followsChecksVectorWithSameValues() {
        //give
        Vector2d v = new Vector2d(0, 0);
        Vector2d v2 = new Vector2d(0, 0);

        //then
        Assertions.assertTrue(v.follows(v2));
    }

    @Test
    void followsCheckVectorWithDifferentValues() {
        //give
        Vector2d v = new Vector2d(1, 1);
        Vector2d v2 = new Vector2d(0, 0);

        //then
        Assertions.assertTrue(v.follows(v2));
    }

    @Test
    void followsCheckVectorWithSameVector() {
        //give
        Vector2d v = new Vector2d(0, 0);

        //then
        Assertions.assertTrue(v.follows(v));
    }

    @Test
    void upperRightReturnsSameVector() {
        //give
        Vector2d v = new Vector2d(1, 2);

        //when
        Vector2d v2 = v.upperRight(v);

        //then
        Assertions.assertEquals(v, v2);
    }

    @Test
    void upperRightReturnsVectorWithMaximumValue() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(2, 4);

        //when
        Vector2d v3 = v.upperRight(v2);

        //then
        Assertions.assertEquals(v2, v3);
    }

    @Test
    void upperRightReturnsVectorWithSameValues() {
        //give
        Vector2d v = new Vector2d(1, 2);

        //when
        Vector2d v3 = v.upperRight(v);

        //then
        Assertions.assertEquals(v, v3);
    }

    @Test
    void upperRightReturnsVectorWithPositiveValues() {
        //give
        Vector2d v = new Vector2d(1, -1);
        Vector2d v2 = new Vector2d(-1, 2);

        //when
        Vector2d v3 = v.upperRight(v2);

        //then
        Assertions.assertEquals(new Vector2d(1, 2), v3);
    }

    @Test
    void lowerLeftReturnsSameVector() {
        //give
        Vector2d v = new Vector2d(1, 2);

        //when
        Vector2d v2 = v.lowerLeft(v);

        //then
        Assertions.assertEquals(v, v2);
    }

    @Test
    void lowerLeftReturnsVectorWithMinimumValue() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(2, 4);

        //when
        Vector2d v3 = v.lowerLeft(v2);

        //then
        Assertions.assertEquals(v, v3);
    }

    @Test
    void lowerLeftReturnsVectorWithSameValues() {
        //give
        Vector2d v = new Vector2d(1, 2);

        //when
        Vector2d v3 = v.lowerLeft(v);

        //then
        Assertions.assertEquals(v, v3);
    }

    @Test
    void lowerLeftReturnsVectorWithNegativeValues() {
        //give
        Vector2d v = new Vector2d(1, -1);
        Vector2d v2 = new Vector2d(-1, 2);

        //when
        Vector2d v3 = v.lowerLeft(v2);

        //then
        Assertions.assertEquals(new Vector2d(-1, -1), v3);
    }

    @Test
    void addPositiveVector() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(1, 2);

        //when
        Vector2d v3 = v.add(v2);

        //then
        Assertions.assertEquals(new Vector2d(2, 4), v3);
    }

    @Test
    void addNegativeVector() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(-1, 2);

        //when
        Vector2d v3 = v.add(v2);

        //then
        Assertions.assertEquals(new Vector2d(0, 4), v3);
    }


    @Test
    void subtractVectorsWithSameValues() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(1, 2);

        //when
        Vector2d v3 = v.subtract(v2);

        //then
        Assertions.assertEquals(new Vector2d(0, 0), v3);
    }

    @Test
    void subtractZeroVector() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(0, 0);

        //when
        Vector2d v3 = v.subtract(v2);

        //then
        Assertions.assertEquals(v, v3);
    }

    @Test
    void subtractNegativeVector() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(-5, -5);

        //when
        Vector2d v3 = v.subtract(v2);

        //then
        Assertions.assertEquals(new Vector2d(6, 7), v3);
    }

    @Test
    void subtractPositiveVector() {
        //give
        Vector2d v = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(4, 2);

        //when
        Vector2d v3 = v.subtract(v2);

        //then
        Assertions.assertEquals(new Vector2d(-3, 0), v3);
    }

    @Test
    void oppositeReturnsVectorWithNegativeValues() {
        //give
        Vector2d v = new Vector2d(1, 2);

        //when
        Vector2d v2 = v.opposite();

        //then
        Assertions.assertEquals(new Vector2d(-1, -2), v2);
    }

    @Test
    void oppositeReturnsVectorWithPositiveValues() {
        //give
        Vector2d v = new Vector2d(-1, -2);

        //when
        Vector2d v2 = v.opposite();

        //then
        Assertions.assertEquals(new Vector2d(1, 2), v2);
    }

    @Test
    void oppositeReturnsVectorWithMixedValues() {
        //give
        Vector2d v = new Vector2d(1, -2);

        //when
        Vector2d v2 = v.opposite();

        //then
        Assertions.assertEquals(new Vector2d(-1, 2), v2);
    }

    @Test
    void oppositeReturnsVectorWithZeroValues() {
        //give
        Vector2d v = new Vector2d(0, 0);

        //when
        Vector2d v2 = v.opposite();

        //then
        Assertions.assertEquals(new Vector2d(0, 0), v2);
    }

}