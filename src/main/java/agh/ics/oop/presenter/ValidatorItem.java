package agh.ics.oop.presenter;

import javafx.scene.control.TextField;

import java.util.function.BooleanSupplier;

public record ValidatorItem(TextField field, int min, int max, BooleanSupplier activeCondition) {
}