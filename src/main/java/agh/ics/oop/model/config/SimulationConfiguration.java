package agh.ics.oop.model.config;

public record SimulationConfiguration(
        int mapWidth,
        int mapHeight,
        int initialEnergy,
        int dailyEnergyCost,
        int dailyPlantGrowth,
        int plantCount,
        int animalCount,
        int genomeLength,
        int simulationSpan,
        int eatenEnergy,
        int minBreedingEnergy,
        int breedingCost,
        int minMutations,
        int maxMutations,
        double jungleSpawnProbability
) {
}
