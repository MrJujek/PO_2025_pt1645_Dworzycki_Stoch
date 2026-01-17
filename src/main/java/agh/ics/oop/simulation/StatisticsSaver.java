package agh.ics.oop.simulation;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class StatisticsSaver {
    private static final String CSV_HEADER = "Day,Animals,Plants,FreeFields,AvgEnergy,AvgLifespan,MostPopularGenotype";
    private final String filename;

    public StatisticsSaver(UUID mapID) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        this.filename = "simulation_stats_" + mapID + ".csv";
        initializeFile();
    }

    public void saveRecord(int day, int animals, int plants, int freeFields, double avgEnergy, double avgLifespan, String genotype) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            String record = String.format("%d,%d,%d,%d,%.2f,%.2f,%s",
                    day, animals, plants, freeFields, avgEnergy, avgLifespan, genotype);
            writer.write(record);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Could not save statistics record: " + e.getMessage());
        }
    }

    private void initializeFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(CSV_HEADER);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Could not initialize statistics file: " + e.getMessage());
        }
    }
}
