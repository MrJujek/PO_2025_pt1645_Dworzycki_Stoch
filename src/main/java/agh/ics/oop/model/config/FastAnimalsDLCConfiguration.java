package agh.ics.oop.model.config;

public record FastAnimalsDLCConfiguration(
        int energyThreshold,
        int AdditionalMoveChance,
        int maximumAdditionalMoves
) implements DLCConfiguration {
}
