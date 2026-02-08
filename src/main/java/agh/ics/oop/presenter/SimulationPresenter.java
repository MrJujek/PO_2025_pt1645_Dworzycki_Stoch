package agh.ics.oop.presenter;

import agh.ics.oop.model.config.*;
import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.FastAnimal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.simulation.DayChangeListener;
import agh.ics.oop.model.simulation.SimulationEngine;
import agh.ics.oop.model.statistics.DailyStat;
import agh.ics.oop.model.util.AnimalComparator;
import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.presenter.charts.SimulationChartPresenter;
import agh.ics.oop.simulation.Simulation;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimulationPresenter implements DayChangeListener {
    @FXML
    private Label animalActiveGenLabel;
    @FXML
    private Label animalDescendantsCountLabel;
    @FXML
    private Label animalDiedAtLabel;
    @FXML
    private Label animalPlantsEatenLabel;
    @FXML
    private Label animalEnergyLabel;
    @FXML
    private Label animalAgeLabel;
    @FXML
    private Label animalChildCountLabel;
    @FXML
    private Label animalGenotypeLabel;
    @FXML
    private Label dayLabel;
    @FXML
    private Pane mapContainer;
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
    @FXML
    private VBox chartContainer;
    @FXML
    private MenuButton metricMenuButton;
    @FXML
    private LineChart<Number, Number> statsChart;
    @FXML
    private Slider simulationSpeedSlider;

    private WorldMap<WorldElement, Vector2d> worldMap;
    private SimulationConfiguration configuration;
    private FastAnimalsDLCConfiguration fastDLCConfiguration;

    private CSVExportDLCConfiguration CSVExportDLCConfig;
    private ChartsDLCConfiguration ChartsDLCConfiguration;

    private Simulation<WorldElement, Vector2d> simulation;
    private SimulationEngine engine;
    private boolean allPaused = false;

    private SimulationChartPresenter chartPresenter;
    private MapRenderer mapRenderer;
    private Animal selectedAnimal;

    public void setWorldMap(WorldMap<WorldElement, Vector2d> worldMap) {
        this.worldMap = worldMap;
    }

    public void setFastDLCConfiguration(FastAnimalsDLCConfiguration simulationConfiguration) {
        this.fastDLCConfiguration = simulationConfiguration;
    }

    public void setGraphicsDLCConfiguration(GraphicsDLCConfiguration graphicsDLCConfiguration) {
        if (mapRenderer != null) {
            mapRenderer.setGraphicsDLCConfiguration(graphicsDLCConfiguration);
        }
    }

    public void setAnimalEnergyBarDLCConfiguration(AnimalEnergyBarDLCConfiguration animalEnergyBarDLCConfiguration) {
        if (mapRenderer != null) {
            mapRenderer.setAnimalEnergyBarDLCConfiguration(animalEnergyBarDLCConfiguration);
        }
    }

    public void setCSVExportDLCConfig(CSVExportDLCConfiguration CSVExportDLCConfig) {
        this.CSVExportDLCConfig = CSVExportDLCConfig;
    }

    public void setChartDLCConfiguration(ChartsDLCConfiguration ChartDLCConfig) {
        this.ChartsDLCConfiguration = ChartDLCConfig;

        if (chartPresenter != null) {
            chartPresenter.setConfiguration(ChartDLCConfig);
        }
    }

    public void setConfiguration(SimulationConfiguration configuration) {
        this.configuration = configuration;

        if (mapRenderer != null) {
            mapRenderer.setConfiguration(configuration);
        }
    }

    @FXML
    public void initialize() {
        mapRenderer = new MapRenderer(mapCanvas);

        chartPresenter = new SimulationChartPresenter(chartContainer, metricMenuButton, statsChart);

        mapCanvas.widthProperty().bind(mapContainer.widthProperty());
        mapCanvas.heightProperty().bind(mapContainer.heightProperty());

        mapCanvas.widthProperty().addListener((_, _, _) -> drawMap());
        mapCanvas.heightProperty().addListener((_, _, _) -> drawMap());

        simulationSpeedSlider.valueProperty().addListener((_, _, newVal) -> {
            if (simulation != null) {
                int delay = 1010 - newVal.intValue();
                simulation.setDelay(delay);
            }
        });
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

                return new Animal.Spawner()
                        .setPosition(position)
                        .setGenotype(genotype)
                        .setEnergy(configuration.initialEnergy())
                        .setDailyEnergyCost(configuration.dailyEnergyCost())
                        .spawn();

            }).limit(configuration.animalCount()).collect(Collectors.toList());

        } else {
            animals = Stream.generate(() -> {
                Vector2d position = new Vector2d((int) (Math.random() * configuration.mapWidth()), (int) (Math.random() * configuration.mapHeight()));
                Genotype genotype = new Genotype(configuration.genomeLength());
                return new FastAnimal.Spawner()
                        .setEnergyThreshold(fastDLCConfiguration.energyThreshold())
                        .setAdditionalMoveChance(fastDLCConfiguration.additionalMoveChance())
                        .setMaximumAdditionalMoves(fastDLCConfiguration.maximumAdditionalMoves())
                        .setPosition(position)
                        .setGenotype(genotype)
                        .setEnergy(configuration.initialEnergy())
                        .setDailyEnergyCost(configuration.dailyEnergyCost())
                        .spawn();

            }).limit(configuration.animalCount()).collect(Collectors.toList());
        }

        simulation = new Simulation<>(worldMap, animals, configuration);
        simulation.addObserver(this);
        
        if (CSVExportDLCConfig != null) {
            simulation.enableStatisticsSaver();
        }

        engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();

        if (ChartsDLCConfiguration != null) {
            chartPresenter.initialize();
        }
    }

    public void stopSimulation() {
        if (engine != null) {
            engine.terminate();
        }
    }

    @FXML
    private void onMapClicked(MouseEvent event) {
        final double PADDING = 20.0;

        int x = (int) event.getX();
        int y = (int) event.getY();

        double availableWidth = mapCanvas.getWidth() - 2 * PADDING;
        double availableHeight = mapCanvas.getHeight() - 2 * PADDING;

        Boundary bounds = worldMap.getCurrentBounds();
        int minX = bounds.lowerLeft().getX();
        int minY = bounds.lowerLeft().getY();
        int maxX = bounds.upperRight().getX();
        int maxY = bounds.upperRight().getY();

        int cols = maxX - minX + 1;
        int rows = maxY - minY + 1;

        double cellSize = Math.min(availableWidth / cols, availableHeight / rows);

        double mapPixelWidth = cols * cellSize;
        double mapPixelHeight = rows * cellSize;

        double offsetX = (mapCanvas.getWidth() - mapPixelWidth) / 2;
        double offsetY = (mapCanvas.getHeight() - mapPixelHeight) / 2;

        x -= (int) offsetX;
        y -= (int) offsetY;
        y = (int) mapPixelHeight - y;

        Vector2d cellId = new Vector2d(Math.floorDiv(x, (int) cellSize), Math.floorDiv(y, (int) cellSize));

        List<WorldElement> objects = simulation.getObjectsAt(cellId);
        List<Animal> filteredAnimals = objects.stream().filter(element -> element instanceof Animal)
                .map(e -> (Animal) e)
                .sorted(new AnimalComparator().reversed()).toList();

        if (!filteredAnimals.isEmpty()) {
            selectedAnimal = filteredAnimals.getFirst();
        } else {
            selectedAnimal = null;
        }

        drawMap();
        updateStats();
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
        if (mapRenderer != null) {
            mapRenderer.render(worldMap, simulation, selectedAnimal);
        }
    }

    @Override
    public void dayChanged() {
        Platform.runLater(() -> {
            drawMap();
            dayLabel.setText("Day: " + simulation.getCurrentDay());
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

        if (ChartsDLCConfiguration != null && chartPresenter != null) {
            int day = simulation.getCurrentDay();
            int animals = simulation.getAnimalCount();
            int plants = simulation.getPlantCount();
            int freeFields = simulation.getFreeFieldCount();
            double energy = simulation.getAverageEnergy();
            double lifespan = simulation.getAverageLifespan();

            DailyStat stat = new DailyStat(day, animals, plants, freeFields, energy, lifespan);

            chartPresenter.onNewData(stat);
        }
        if (selectedAnimal != null) {
            animalAgeLabel.setText(String.valueOf(selectedAnimal.getAge()));
            animalEnergyLabel.setText(String.valueOf(selectedAnimal.getEnergy()));
            animalGenotypeLabel.setText(String.valueOf(selectedAnimal.getGenotype()));
            animalChildCountLabel.setText(String.valueOf(selectedAnimal.getChildren()));
            animalDescendantsCountLabel.setText(String.valueOf(selectedAnimal.getDescendants()));
            animalPlantsEatenLabel.setText(String.valueOf(selectedAnimal.getPlantsEaten()));
            animalActiveGenLabel.setText(String.valueOf(selectedAnimal.getActiveGen()));
            if (selectedAnimal.isDead() && Objects.equals(animalDiedAtLabel.getText(), "-")) {
                animalDiedAtLabel.setText(String.valueOf(simulation.getCurrentDay()));
            }

        } else {
            animalAgeLabel.setText("");
            animalEnergyLabel.setText("");
            animalGenotypeLabel.setText("");
            animalChildCountLabel.setText("");
            animalDescendantsCountLabel.setText("");
            animalPlantsEatenLabel.setText("");
            animalActiveGenLabel.setText("");
            animalDiedAtLabel.setText("-");
        }
    }
}
