package agh.ics.oop.model;

public record FastAnimalsDLCConfiguration(
        int energyThreshold,
        int AdditionalMoveChance,
        int maximumAdditionalMoves
) implements DLCConfiguration {
}
