package agh.ics.oop;

import agh.ics.oop.model.MoveDirection;

import java.util.ArrayList;
import java.util.List;

public class OptionsParser {
    public static List<MoveDirection> parse(String[] args) {
        List<MoveDirection> converted = new ArrayList<>();

        for (String arg : args) {
            switch (arg) {
                case "f" -> converted.add(MoveDirection.FORWARD);
                case "r" -> converted.add(MoveDirection.RIGHT);
                case "l" -> converted.add(MoveDirection.LEFT);
                case "b" -> converted.add(MoveDirection.BACKWARD);
                default -> throw new IllegalArgumentException(arg + " is not legal move specification");
            }
        }

        return converted;
    }
}
