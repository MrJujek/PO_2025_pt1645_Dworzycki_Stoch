package agh.ics.oop.model.config;

public record SaveConfigDLCConfiguration(
        SimulationConfiguration simulationConfiguration,
        FastAnimalsDLCConfiguration fastAnimalsDLCConfiguration,
        boolean animalEnergyBarDLC,
        boolean chartDLC,
        boolean fastAnimalsDLC,
        boolean CSVExportDLC,
        boolean graphicsDLC
) {
}
