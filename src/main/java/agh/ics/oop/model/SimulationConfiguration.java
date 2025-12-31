package agh.ics.oop.model;

public record SimulationConfiguration(
        int mapWidth,
        int mapHeight,
        int startEnergy,
        int dailyEnergyCost,
        int dailyPlantGrowth,
        int plantCount,
        int animalCount,
        int genomeLength,
        int daysCount,
        double jungleSpawnProbability
) {
}
