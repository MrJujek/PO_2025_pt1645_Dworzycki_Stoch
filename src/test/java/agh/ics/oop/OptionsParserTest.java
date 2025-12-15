package agh.ics.oop;

import agh.ics.oop.model.MoveDirection;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class OptionsParserTest {

    @Test
    void convertWithNoData() {
        //given
        String[] args = {};
        List<MoveDirection> expected = List.of();

        //when
        List<MoveDirection> converted = OptionsParser.parse(args);

        //then
        Assertions.assertEquals(expected, converted);
    }

    @Test
    void shouldThrowWhenConvertingWithPartiallyWrongData() {
        //given
        String[] args = {"f", "f", "asd", "b", "l", "as", "r"};

        //when & then
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            OptionsParser.parse(args);
        });
    }

    @Test
    void convertWithOnlyCorrectData() {
        //given
        String[] args = {"f", "f", "b", "l", "r"};
        List<MoveDirection> expected = List.of(MoveDirection.FORWARD, MoveDirection.FORWARD, MoveDirection.BACKWARD, MoveDirection.LEFT, MoveDirection.RIGHT);

        //when
        List<MoveDirection> converted = OptionsParser.parse(args);

        //then
        Assertions.assertEquals(expected, converted);
    }

    @Test
    void shouldThrowExceptionForInvalidArgument() {
        // given
        String[] args = {"asd"};

        //when & then
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            OptionsParser.parse(args);
        });
    }
}