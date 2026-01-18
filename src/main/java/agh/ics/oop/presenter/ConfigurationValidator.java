package agh.ics.oop.presenter;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.util.converter.IntegerStringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Validates configuration fields in the simulation setup.
 * Handles input restrictions, range checking and UI feedback
 * (error styles, button disable).
 */
public class ConfigurationValidator {
    private final Button startButton;
    private final List<ValidatorItem> constraints = new ArrayList<>();

    public ConfigurationValidator(Button startButton) {
        this.startButton = startButton;
    }

    /**
     * Adds an integer constraint to a text field.
     * Should be used only for always active fields.
     *
     * @param field The text field to validate.
     * @param min   The minimum allowed value (inclusive).
     * @param max   The maximum allowed value (inclusive).
     */
    public void addIntConstraint(TextField field, int min, int max) {
        addConditionalIntConstraint(field, min, max, () -> true);
    }

    /**
     * Adds a conditional integer constraint.
     * The validation is only applied if the condition is met.
     * (e.g. checkbox is selected)
     *
     * @param field           The text field to validate.
     * @param min             The minimum allowed value (inclusive).
     * @param max             The maximum allowed value (inclusive).
     * @param activeCondition A supplier that returns true if validation should be active.
     */
    public void addConditionalIntConstraint(TextField field, int min, int max, BooleanSupplier activeCondition) {
        configureNumericTextField(field);
        constraints.add(new ValidatorItem(field, min, max, activeCondition));

        field.textProperty().addListener(((_, _, _) -> validate()));
    }

    /**
     * Validates all registered constraints.
     * Updates field styles and the start button state.
     */
    public void validate() {
        boolean isValid = true;

        for (ValidatorItem item : constraints) {
            if (item.activeCondition().getAsBoolean()) {
                isValid &= validateField(item.field(), item.min(), item.max());
            } else {
                setErrorStyle(item.field(), false);
            }
        }

        startButton.setDisable(!isValid);
    }

    private void configureNumericTextField(TextField textField) {
        TextFormatter<Integer> formatter = new TextFormatter<>(
                new IntegerStringConverter() {
                    @Override
                    public Integer fromString(String s) {
                        return (s == null || s.isEmpty()) ? 0 : Integer.parseInt(s);
                    }
                },
                !textField.getText().isEmpty() ? Integer.parseInt(textField.getText()) : 0,
                change -> change.getControlNewText().matches("\\d*") ? change : null
        );

        textField.setTextFormatter(formatter);
    }

    private boolean validateField(TextField field, int min, int max) {
        try {
            int value = Integer.parseInt(field.getText());

            if (value < min || value > max) {
                setErrorStyle(field, true);
                return false;
            } else {
                setErrorStyle(field, false);
                return true;
            }
        } catch (NumberFormatException e) {
            setErrorStyle(field, true);
            return false;
        }
    }

    private void setErrorStyle(TextField field, boolean error) {
        if (error) {
            if (!field.getStyleClass().contains("text-field-error")) {
                field.getStyleClass().add("text-field-error");
            }
        } else {
            field.getStyleClass().remove("text-field-error");
        }
    }
}
