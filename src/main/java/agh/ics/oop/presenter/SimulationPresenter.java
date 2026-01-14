package agh.ics.oop.presenter;

import agh.ics.oop.Simulation;
import agh.ics.oop.model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimulationPresenter implements MapChangeListener {
    private static final double CELL_WIDTH = 40.0;
    private static final double CELL_HEIGHT = 40.0;

    private static final double OFFSET = 40.0;

    @FXML
    private Label moveInfoLabel;
    @FXML
    private Canvas mapCanvas;
    @FXML
    private Button simulationPauseButton;
    @FXML
    private Label animalCountLabel;
    @FXML
    private Label plantCountLabel;
    @FXML
    private Label freeFieldsLabel;
    @FXML
    private Label mostPopularGenotypeLabel;
    @FXML
    private Label avgEnergyLabel;
    @FXML
    private Label avgLifespanLabel;

    private WorldMap<WorldElement, Vector2d> worldMap;
    private SimulationConfiguration configuration;
    private FastAnimalsDLCConfiguration fastDLCConfiguration;
    private Simulation<WorldElement, Vector2d> simulation;

    private SimulationEngine engine;
    private boolean allPaused = false;

    public void setWorldMap(WorldMap<WorldElement, Vector2d> worldMap) {
        this.worldMap = worldMap;
    }

    public void setFastDLCConfiguration(FastAnimalsDLCConfiguration simulationConfiguration) {
        this.fastDLCConfiguration = simulationConfiguration;
    }

    public void setConfiguration(SimulationConfiguration configuration) {
        this.configuration = configuration;
    }

    public void runSimulation() {
        if (configuration == null) {
            return;
        }
        List<WorldElement> animals;
        if (fastDLCConfiguration == null) {
            animals = Stream.generate(() -> {
                Vector2d position = new Vector2d((int) (Math.random() * configuration.mapWidth()), (int) (Math.random() * configuration.mapHeight()));
                Genotype genotype = new Genotype(configuration.genomeLength());
                return new Animal(position, genotype, configuration.initialEnergy(), configuration.dailyEnergyCost());
            }).limit(configuration.animalCount()).collect(Collectors.toList());
        } else {
            animals = Stream.generate(() -> {
                Vector2d position = new Vector2d((int) (Math.random() * configuration.mapWidth()), (int) (Math.random() * configuration.mapHeight()));
                Genotype genotype = new Genotype(configuration.genomeLength());
                return new FastAnimal(position, genotype, configuration.initialEnergy(), configuration.dailyEnergyCost(), fastDLCConfiguration.energyThreshold(), fastDLCConfiguration.AdditionalMoveChance(), fastDLCConfiguration.maximumAdditionalMoves());
            }).limit(configuration.animalCount()).collect(Collectors.toList());
        }
        simulation = new Simulation<>(worldMap, animals, configuration);

        engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();
    }

    @FXML
    private void onSimulationPauseClicked() {
        allPaused = !allPaused;
        engine.setAllPaused(allPaused);
        if (allPaused) {
            simulationPauseButton.setText(">");
        } else {
            simulationPauseButton.setText("||");
        }
    }

    public void drawMap() {
        if (worldMap == null) {
            return;
        }

        Boundary bounds = worldMap.getCurrentBounds();
        double minX = bounds.lowerLeft().getX();
        double minY = bounds.lowerLeft().getY();
        double maxX = bounds.upperRight().getX();
        double maxY = bounds.upperRight().getY();

        double cols = maxX - minX + 1;
        double rows = maxY - minY + 1;

        double mapWidth = cols * CELL_WIDTH + OFFSET;
        double mapHeight = rows * CELL_HEIGHT + OFFSET;

        mapCanvas.setWidth(mapWidth);
        mapCanvas.setHeight(mapHeight);

        GraphicsContext gc = mapCanvas.getGraphicsContext2D();

        clearGrid(gc, mapWidth, mapHeight);
        drawAxis(gc, minX, maxY, cols, rows);
        drawGridLines(gc, mapWidth, mapHeight, cols, rows);
        drawObjects(gc, minX, minY);
    }

    private void clearGrid(GraphicsContext gc, double width, double height) {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, width, height);
    }

    private void drawAxis(GraphicsContext gc, double minX, double maxY, double cols, double rows) {
        configureFont(gc, Color.BLACK);

        for (int i = 0; i < cols; i++) {
            double x = OFFSET + i * CELL_WIDTH + CELL_WIDTH / 2;
            double y = OFFSET / 2;

            int label = (int) (minX + i);
            gc.fillText(Integer.toString(label), x, y);
        }

        for (int i = 0; i < rows; i++) {
            double x = OFFSET / 2;
            double y = OFFSET + i * CELL_HEIGHT + CELL_HEIGHT / 2;

            int label = (int) (maxY - i);
            gc.fillText(Integer.toString(label), x, y);
        }

        gc.fillText("y\\x", OFFSET / 2, OFFSET / 2);
    }

    private void drawGridLines(GraphicsContext gc, double width, double height, double cols, double rows) {
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1.);

        for (int i = 0; i <= cols; i++) {
            double x = i * CELL_WIDTH + OFFSET;
            gc.strokeLine(x, OFFSET, x, height);
        }

        for (int i = 0; i <= rows; i++) {
            double y = i * CELL_HEIGHT + OFFSET;
            gc.strokeLine(OFFSET, y, width, y);
        }
    }

    private void drawObjects(GraphicsContext gc, double minX, double minY) {
        configureFont(gc, Color.RED);

        Genotype popularGenotype = null;
        if (simulation != null) {
            popularGenotype = simulation.getMostPopularGenotype();
        }

        for (WorldElement element : worldMap.getElements()) {
            Vector2d position = element.getPosition();

            double drawX = (position.getX() - minX) * CELL_WIDTH + OFFSET;
            double drawY = (position.getY() - minY) * CELL_HEIGHT + OFFSET;

            if (element instanceof Animal animal) {
                if (popularGenotype != null && popularGenotype.equals(animal.getGenotype())) {
                    gc.setFill(Color.GOLD);
                    gc.fillOval(drawX, drawY, CELL_WIDTH, CELL_HEIGHT);
                }
                gc.setFill(Color.RED);
            } else {
                gc.setFill(Color.GREEN);
            }

            gc.fillText(element.toString(), drawX + CELL_WIDTH / 2, drawY + CELL_HEIGHT / 2);
        }
    }

    private void configureFont(GraphicsContext gc, Color color) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setFont(new Font("Monospaced", 16));
        gc.setFill(color);
    }

    @Override
    public void mapChanged(WorldMap<?, ?> worldMap, String message) {
        Platform.runLater(() -> {
            drawMap();
            moveInfoLabel.setText(message);
            updateStats();
        });
    }

    private void updateStats() {
        if (simulation == null) {
            return;
        }

        if (animalCountLabel != null)
            animalCountLabel.setText(String.valueOf(simulation.getAnimalCount()));
        if (plantCountLabel != null)
            plantCountLabel.setText(String.valueOf(simulation.getPlantCount()));
        if (freeFieldsLabel != null)
            freeFieldsLabel.setText(String.valueOf(simulation.getFreeFieldCount()));

        if (mostPopularGenotypeLabel != null) {
            Genotype popular = simulation.getMostPopularGenotype();
            mostPopularGenotypeLabel.setText(popular != null ? popular.toString() : "-");
        }

        if (avgEnergyLabel != null)
            avgEnergyLabel.setText(String.format("%.2f", simulation.getAverageEnergy()));
        if (avgLifespanLabel != null)
            avgLifespanLabel.setText(String.format("%.2f", simulation.getAverageLifespan()));

    }
}
