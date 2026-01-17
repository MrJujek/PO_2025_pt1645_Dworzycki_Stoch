package agh.ics.oop.presenter;

import agh.ics.oop.model.config.*;
import agh.ics.oop.model.elements.*;
import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.ClassicMap;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.simulation.MapChangeListener;
import agh.ics.oop.model.simulation.SimulationEngine;
import agh.ics.oop.model.statistics.DailyStat;
import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.simulation.Simulation;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.StringConverter;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimulationPresenter implements MapChangeListener {
    private static final double CELL_WIDTH = 40.0;
    private static final double CELL_HEIGHT = 40.0;

    private static final double OFFSET = 40.0;
    private final Map<MapDirection, Image> borderImages = new HashMap<>();
    private final List<DailyStat> statsHistory = new ArrayList<>();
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
    @FXML
    private VBox chartContainer;
    @FXML
    private ComboBox<String> metricComboBox;
    @FXML
    private LineChart<Number, Number> statsChart;

    private XYChart.Series<Number, Number> currentSeries;
    private Image grassImage;
    private Image steppeImage;
    private Image plantImage;
    private WorldMap<WorldElement, Vector2d> worldMap;
    private SimulationConfiguration configuration;
    private FastAnimalsDLCConfiguration fastDLCConfiguration;
    private GraphicsDLCConfiguration graphicsDLCConfiguration;
    private AnimalEnergyBarDLCConfiguration animalEnergyBarDLCConfiguration;
    private CSVExportDLCConfiguration CSVExportDLCConfig;
    private ChartsDLCConfiguration ChartsDLCConfiguration;

    private Simulation<WorldElement, Vector2d> simulation;
    private SimulationEngine engine;
    private boolean allPaused = false;

    public void setWorldMap(WorldMap<WorldElement, Vector2d> worldMap) {
        this.worldMap = worldMap;
    }

    public void setFastDLCConfiguration(FastAnimalsDLCConfiguration simulationConfiguration) {
        this.fastDLCConfiguration = simulationConfiguration;
    }

    public void setGraphicsDLCConfiguration(GraphicsDLCConfiguration graphicsDLCConfiguration) {
        this.graphicsDLCConfiguration = graphicsDLCConfiguration;
    }

    public void setAnimalEnergyBarDLCConfiguration(AnimalEnergyBarDLCConfiguration animalEnergyBarDLCConfiguration) {
        this.animalEnergyBarDLCConfiguration = animalEnergyBarDLCConfiguration;
    }

    public void setCSVExportDLCConfig(CSVExportDLCConfiguration CSVExportDLCConfig) {
        this.CSVExportDLCConfig = CSVExportDLCConfig;
    }

    public void setChartDLCConfiguration(ChartsDLCConfiguration ChartDLCConfig) {
        this.ChartsDLCConfiguration = ChartDLCConfig;
    }

    public void setConfiguration(SimulationConfiguration configuration) {
        this.configuration = configuration;
    }

    @FXML
    public void initialize() {
        try {
            grassImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/grass.png")));
            steppeImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/steppe.png")));
            plantImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/plant.png")));

            for (MapDirection direction : MapDirection.values()) {
                String filename = switch (direction) {
                    case MapDirection.NORTH -> "border_n.png";
                    case MapDirection.NORTHEAST -> "border_ne.png";
                    case MapDirection.EAST -> "border_e.png";
                    case MapDirection.SOUTHEAST -> "border_se.png";
                    case MapDirection.SOUTH -> "border_s.png";
                    case MapDirection.SOUTHWEST -> "border_sw.png";
                    case MapDirection.WEST -> "border_w.png";
                    case MapDirection.NORTHWEST -> "border_nw.png";
                };

                borderImages.put(direction, new Image(Objects.requireNonNull(getClass().getResourceAsStream("/textures/tilesets/" + filename))));
            }
        } catch (Exception e) {
            System.err.println("Failed to load images: " + e.getMessage());
            e.printStackTrace();
        }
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

        if (CSVExportDLCConfig != null) {
            simulation.enableStatisticsSaver();
        }

        engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();

        if (ChartsDLCConfiguration != null) {
            initializeChart();
        }
    }

    private void initializeChart() {
        chartContainer.setManaged(true);
        chartContainer.setVisible(true);

        metricComboBox.getItems().addAll("Animals", "Plants", "Free Fields", "Avg Energy", "Avg Lifespan");
        metricComboBox.getSelectionModel().select("Animals");
        metricComboBox.setOnAction(_ -> updateChartData());

        currentSeries = new XYChart.Series<>();
        currentSeries.setName("Animals");
        statsChart.getData().add(currentSeries);

        if (statsChart.getXAxis() instanceof NumberAxis xAxis) {
            xAxis.setForceZeroInRange(false);
            xAxis.setAutoRanging(false);
            xAxis.setLowerBound(1);
            xAxis.setUpperBound(20);
            xAxis.setTickUnit(1);
            xAxis.setMinorTickVisible(false);
            xAxis.setTickLabelFormatter(new StringConverter<>() {
                @Override
                public String toString(Number object) {
                    return String.valueOf(object.intValue());
                }

                @Override
                public Number fromString(String string) {
                    return Integer.valueOf(string);
                }
            });
        }
    }

    public void stopSimulation() {
        if (engine != null) {
            engine.terminate();
        }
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

        boolean useImages = graphicsDLCConfiguration != null;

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

        drawBackground(gc, minX, minY, maxX, maxY);
        drawAxis(gc, minX, maxY, cols, rows);
        drawObjects(gc, minX, minY, maxY);
        if (!useImages) {
            drawGridLines(gc, mapWidth, mapHeight, cols, rows);
        }
    }

    private void drawBackground(GraphicsContext gc, double minX, double minY, double maxX, double maxY) {
        configureFont(gc, Color.BLACK);

        Boundary jungleBounds = null;
        if (worldMap instanceof ClassicMap classicMap) {
            jungleBounds = classicMap.getJungleBoundary();
        }

        int jMinX = jungleBounds != null ? jungleBounds.lowerLeft().getX() : Integer.MAX_VALUE;
        int jMinY = jungleBounds != null ? jungleBounds.lowerLeft().getY() : Integer.MAX_VALUE;
        int jMaxX = jungleBounds != null ? jungleBounds.upperRight().getX() : Integer.MIN_VALUE;
        int jMaxY = jungleBounds != null ? jungleBounds.upperRight().getY() : Integer.MIN_VALUE;

        for (int x = (int) minX; x <= maxX; x++) {
            for (int y = (int) minY; y <= maxY; y++) {
                Vector2d pos = new Vector2d(x, y);
                Image bg = steppeImage;

                boolean useImages = graphicsDLCConfiguration != null;

                if (useImages) {
                    if (jungleBounds != null) {
                        if (pos.follows(jungleBounds.lowerLeft()) && pos.precedes(jungleBounds.upperRight())) {
                            bg = grassImage;
                        } else {
                            if (x >= jMinX && x <= jMaxX) {
                                if (y == jMaxY + 1)
                                    bg = borderImages.get(MapDirection.SOUTH);
                                else if (y == jMinY - 1)
                                    bg = borderImages.get(MapDirection.NORTH);
                            } else if (y >= jMinY && y <= jMaxY) {
                                if (x == jMaxX + 1)
                                    bg = borderImages.get(MapDirection.WEST);
                                else if (x == jMinX - 1)
                                    bg = borderImages.get(MapDirection.EAST);
                            } else {
                                if (x == jMaxX + 1 && y == jMaxY + 1)
                                    bg = borderImages.get(MapDirection.SOUTHWEST);
                                else if (x == jMinX - 1 && y == jMaxY + 1)
                                    bg = borderImages.get(MapDirection.SOUTHEAST);
                                else if (x == jMaxX + 1 && y == jMinY - 1)
                                    bg = borderImages.get(MapDirection.NORTHWEST);
                                else if (x == jMinX - 1 && y == jMinY - 1)
                                    bg = borderImages.get(MapDirection.NORTHEAST);
                            }
                        }
                    }
                }

                double drawX = (x - minX) * CELL_WIDTH + OFFSET;
                double drawY = (maxY - y) * CELL_HEIGHT + OFFSET;

                if (useImages && bg != null) {
                    gc.drawImage(bg, drawX, drawY, CELL_WIDTH, CELL_HEIGHT);
                } else {
                    if (jungleBounds != null && pos.follows(jungleBounds.lowerLeft()) && pos.precedes(jungleBounds.upperRight())) {
                        configureFont(gc, Color.FORESTGREEN);
                    } else {
                        configureFont(gc, Color.LIGHTGREEN);
                    }
                    gc.fillRect(drawX, drawY, CELL_WIDTH, CELL_HEIGHT);
                }
            }
        }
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

    private void drawObjects(GraphicsContext gc, double minX, double minY, double maxY) {
        configureFont(gc, Color.RED);

        Genotype popularGenotype = null;
        if (simulation != null) {
            popularGenotype = simulation.getMostPopularGenotype();
        }

        boolean useImages = graphicsDLCConfiguration != null;

        for (WorldElement element : worldMap.getElements()) {
            Vector2d position = element.getPosition();

            double drawX = (position.getX() - minX) * CELL_WIDTH + OFFSET;
            double drawY = (maxY - position.getY()) * CELL_HEIGHT + OFFSET;

            if (element instanceof Animal animal) {
                if (popularGenotype != null && popularGenotype.equals(animal.getGenotype())) {
                    gc.setFill(Color.GOLD);
                    gc.fillOval(drawX, drawY, CELL_WIDTH, CELL_HEIGHT);
                }
                if (animalEnergyBarDLCConfiguration != null) {
                    double energyBar = ((float) animal.getEnergy() / configuration.initialEnergy());
                    if (energyBar <= 0.1) {
                        gc.setFill(Color.RED);
                    } else if (energyBar <= 0.5) {
                        gc.setFill(Color.YELLOW);
                    } else if (energyBar <= 1) {
                        gc.setFill(Color.DARKGREEN);
                    }
                    double barLength = CELL_WIDTH * energyBar + 1;
                    gc.fillRect(drawX, drawY + 2, Math.min(barLength, CELL_WIDTH), 8);
                }
                gc.setFill(Color.RED);
            } else if (element instanceof Grass) {
                if (useImages && plantImage != null) {
                    gc.drawImage(plantImage, drawX, drawY, CELL_WIDTH, CELL_HEIGHT);
                    continue;
                } else {
                    gc.setFill(Color.DARKGREEN);
                }
            } else {
                gc.setFill(Color.BLUE);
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

        if (ChartsDLCConfiguration != null) {
            updateHistoryAndChart();
        }
    }

    private void updateHistoryAndChart() {
        var day = simulation.getCurrentDay();
        int animals = simulation.getAnimalCount();
        int plants = simulation.getPlantCount();
        int freeFields = simulation.getFreeFieldCount();
        double energy = simulation.getAverageEnergy();
        double lifespan = simulation.getAverageLifespan();

        DailyStat stat = new DailyStat(day, animals, plants, freeFields, energy, lifespan);
        statsHistory.add(stat);

        if (currentSeries != null) {
            String metric = metricComboBox.getValue();
            Number value = switch (metric) {
                case "Animals" -> stat.animals();
                case "Plants" -> stat.plants();
                case "Free Fields" -> stat.freeFields();
                case "Avg Energy" -> stat.avgEnergy();
                case "Avg Lifespan" -> stat.avgLifespan();
                default -> 0;
            };

            if (statsChart.getXAxis() instanceof NumberAxis xAxis) {
                if (day + 5 > xAxis.getUpperBound()) {
                    xAxis.setUpperBound(day + 5);
                    xAxis.setTickUnit(Math.max(1, xAxis.getUpperBound() / 15));
                }
            }

            currentSeries.getData().add(new XYChart.Data<>(day, value));
        }
    }

    private void updateChartData() {
        if (currentSeries == null) {
            return;
        }

        currentSeries.getData().clear();
        String metric = metricComboBox.getValue();
        currentSeries.setName(metric);

        for (DailyStat stat : statsHistory) {
            Number value = switch (metric) {
                case "Animals" -> stat.animals();
                case "Plants" -> stat.plants();
                case "Free Fields" -> stat.freeFields();
                case "Avg Energy" -> stat.avgEnergy();
                case "Avg Lifespan" -> stat.avgLifespan();
                default -> 0;
            };
            currentSeries.getData().add(new XYChart.Data<>(stat.day(), value));
        }
    }
}
