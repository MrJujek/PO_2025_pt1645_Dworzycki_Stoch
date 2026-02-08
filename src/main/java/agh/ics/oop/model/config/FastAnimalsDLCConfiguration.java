package agh.ics.oop.model.config;

public record FastAnimalsDLCConfiguration(
        int energyThreshold,
        double additionalMoveChance,
        int maximumAdditionalMoves
) implements DLCConfiguration {
}
