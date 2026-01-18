package agh.ics.oop.model.config;

public record FastAnimalsDLCConfiguration(
        int energyThreshold,
        double AdditionalMoveChance,
        int maximumAdditionalMoves
) implements DLCConfiguration {
}
