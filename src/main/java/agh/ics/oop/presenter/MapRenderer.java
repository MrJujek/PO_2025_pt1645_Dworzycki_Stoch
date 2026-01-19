package agh.ics.oop.presenter;

import agh.ics.oop.model.config.AnimalEnergyBarDLCConfiguration;
import agh.ics.oop.model.config.GraphicsDLCConfiguration;
import agh.ics.oop.model.config.SimulationConfiguration;
import agh.ics.oop.model.elements.*;
import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.ClassicMap;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.util.Vector2d;
import agh.ics.oop.simulation.Simulation;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;

public class MapRenderer {
    private static final double PADDING = 20.0;

    private final Canvas mapCanvas;

    private final MapImageLoader imageLoader = new MapImageLoader();

    private SimulationConfiguration configuration;
    private AnimalEnergyBarDLCConfiguration animalEnergyBarDLCConfiguration;

    private boolean imagesLoaded = false;

    public MapRenderer(Canvas mapCanvas) {
        this.mapCanvas = mapCanvas;
    }

    public void setConfiguration(SimulationConfiguration configuration) {
        this.configuration = configuration;
    }

    public void setGraphicsDLCConfiguration(GraphicsDLCConfiguration graphicsDLCConfiguration) {
        if (graphicsDLCConfiguration != null && !imagesLoaded) {
            imageLoader.initialize();
            imagesLoaded = true;
        }
    }

    public void setAnimalEnergyBarDLCConfiguration(AnimalEnergyBarDLCConfiguration animalEnergyBarDLCConfiguration) {
        this.animalEnergyBarDLCConfiguration = animalEnergyBarDLCConfiguration;
    }

    public void render(WorldMap<WorldElement, Vector2d> worldMap, Simulation<WorldElement, Vector2d> simulation, Animal selectedAnimal) {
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

        double canvasWidth = mapCanvas.getWidth();
        double canvasHeight = mapCanvas.getHeight();

        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvasWidth, canvasHeight);

        double availableWidth = canvasWidth - 2 * PADDING;
        double availableHeight = canvasHeight - 2 * PADDING;

        if (availableWidth <= 0 || availableHeight <= 0) {
            return;
        }

        double cellSize = Math.min(availableWidth / cols, availableHeight / rows);

        double mapPixelWidth = cols * cellSize;
        double mapPixelHeight = rows * cellSize;

        double offsetX = (canvasWidth - mapPixelWidth) / 2;
        double offsetY = (canvasHeight - mapPixelHeight) / 2;

        drawBackground(gc, minX, minY, maxX, maxY, worldMap, cellSize, offsetX, offsetY);
        drawObjects(gc, minX, maxY, worldMap, simulation, selectedAnimal, cellSize, offsetX, offsetY);


        if (!imagesLoaded) {
            drawGridLines(gc, mapPixelWidth, mapPixelHeight, cols, rows, cellSize, offsetX, offsetY);
        }
    }

    private void drawBackground(GraphicsContext gc, double minX, double minY, double maxX, double maxY, WorldMap<WorldElement, Vector2d> worldMap, double cellSize, double offsetX, double offsetY) {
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
                Image bg = imageLoader.getTerrainImage("steppe");

                if (imagesLoaded) {
                    if (jungleBounds != null) {
                        if (pos.follows(jungleBounds.lowerLeft()) && pos.precedes(jungleBounds.upperRight())) {
                            bg = imageLoader.getTerrainImage("grass");
                        } else {
                            if (x >= jMinX && x <= jMaxX) {
                                if (y == jMaxY + 1)
                                    bg = imageLoader.getBorderImage(MapDirection.SOUTH);
                                else if (y == jMinY - 1)
                                    bg = imageLoader.getBorderImage(MapDirection.NORTH);
                            } else if (y >= jMinY && y <= jMaxY) {
                                if (x == jMaxX + 1)
                                    bg = imageLoader.getBorderImage(MapDirection.WEST);
                                else if (x == jMinX - 1)
                                    bg = imageLoader.getBorderImage(MapDirection.EAST);
                            } else {
                                if (x == jMaxX + 1 && y == jMaxY + 1)
                                    bg = imageLoader.getBorderImage(MapDirection.SOUTHWEST);
                                else if (x == jMinX - 1 && y == jMaxY + 1)
                                    bg = imageLoader.getBorderImage(MapDirection.SOUTHEAST);
                                else if (x == jMaxX + 1 && y == jMinY - 1)
                                    bg = imageLoader.getBorderImage(MapDirection.NORTHWEST);
                                else if (x == jMinX - 1 && y == jMinY - 1)
                                    bg = imageLoader.getBorderImage(MapDirection.NORTHEAST);
                            }
                        }
                    }
                }

                double drawX = (x - minX) * cellSize + offsetX;
                double drawY = (maxY - y) * cellSize + offsetY;

                if (imagesLoaded && bg != null) {
                    gc.drawImage(bg, drawX, drawY, cellSize, cellSize);
                } else {
                    if (jungleBounds != null && pos.follows(jungleBounds.lowerLeft()) && pos.precedes(jungleBounds.upperRight())) {
                        configureFont(gc, Color.FORESTGREEN);
                    } else {
                        configureFont(gc, Color.LIGHTGREEN);
                    }
                    gc.fillRect(drawX, drawY, cellSize, cellSize);
                }
            }
        }
    }

    private void drawAxis(GraphicsContext gc, double minX, double maxY, double cols, double rows, double cellSize, double offsetX, double offsetY) {
        gc.setFill(Color.BLACK);

        double labelPadding = 5.0;

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.BOTTOM);

        for (int i = 0; i < cols; i++) {
            double x = offsetX + i * cellSize + cellSize / 2;
            double y = offsetY - labelPadding;

            int label = (int) (minX + i);
            gc.fillText(Integer.toString(label), x, y);
        }

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setTextBaseline(VPos.CENTER);

        for (int i = 0; i < rows; i++) {
            double x = offsetX - labelPadding;
            double y = offsetY + i * cellSize + cellSize / 2;

            int label = (int) (maxY - i);
            gc.fillText(Integer.toString(label), x, y);
        }

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setTextBaseline(VPos.BOTTOM);
        gc.fillText("y\\x", offsetX - labelPadding, offsetY - labelPadding);
    }

    private void drawGridLines(GraphicsContext gc, double width, double height, double cols, double rows, double cellSize, double offsetX, double offsetY) {
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1.);

        for (int i = 0; i <= cols; i++) {
            double x = i * cellSize + offsetX;
            gc.strokeLine(x, offsetY, x, offsetY + height);
        }

        for (int i = 0; i <= rows; i++) {
            double y = i * cellSize + offsetY;
            gc.strokeLine(offsetX, y, offsetX + width, y);
        }
    }

    private void drawObjects(GraphicsContext gc, double minX, double maxY, WorldMap<WorldElement, Vector2d> worldMap, Simulation<WorldElement, Vector2d> simulation, Animal selectedAnimal, double cellSize, double offsetX, double offsetY) {
        configureFont(gc, Color.RED);
        gc.setStroke(Color.RED);
        Genotype popularGenotype = null;
        if (simulation != null) {
            popularGenotype = simulation.getMostPopularGenotype();
        }

        List<WorldElement> elements = new ArrayList<>(worldMap.getElements());

        elements.sort((e1, e2) -> {
            int p1 = e1 instanceof Grass ? 1 : (e1 instanceof Animal ? 3 : 2);
            int p2 = e2 instanceof Grass ? 1 : (e2 instanceof Animal ? 3 : 2);
            return Integer.compare(p1, p2);
        });

        for (WorldElement element : elements) {
            Vector2d position = element.getPosition();

            double drawX = (position.getX() - minX) * cellSize + offsetX;
            double drawY = (maxY - position.getY()) * cellSize + offsetY;

            if (cellSize < 15) {
                if (element instanceof Animal animal) {
                    if (popularGenotype != null && popularGenotype.equals(animal.getGenotype())) {
                        gc.setFill(Color.GOLD);
                    } else {
                        gc.setFill(Color.RED);
                    }
                    gc.fillRect(drawX, drawY, cellSize, cellSize);
                    if (element.equals(selectedAnimal)) {
                        gc.strokeOval(drawX, drawY, cellSize, cellSize);
                    }
                } else if (element instanceof Grass) {
                    gc.setFill(Color.DARKGREEN);
                    gc.fillRect(drawX, drawY, cellSize, cellSize);
                } else {
                    gc.setFill(Color.BLUE);
                    gc.fillRect(drawX, drawY, cellSize, cellSize);
                }
                continue;
            }

            if (element instanceof Animal animal) {
                if (popularGenotype != null && popularGenotype.equals(animal.getGenotype())) {
                    gc.setFill(Color.GOLD);
                    gc.fillOval(drawX, drawY, cellSize, cellSize);
                }
                if (element.equals(selectedAnimal)) {
                    gc.strokeOval(drawX, drawY, cellSize, cellSize);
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

                    double barLength = cellSize * energyBar + 1;
                    gc.fillRect(drawX, drawY + 2, Math.min(barLength, cellSize), 8);
                }

                if (imagesLoaded) {
                    boolean isFast = animal instanceof FastAnimal;
                    Image sprite = imageLoader.getAnimalImage(isFast, animal.getDirection());

                    if (sprite != null) {
                        gc.drawImage(sprite, drawX, drawY, cellSize, cellSize);
                        continue;
                    }
                }

                gc.setFill(Color.RED);

            } else if (element instanceof Grass) {
                if (imagesLoaded && imageLoader.getTerrainImage("plant") != null) {
                    double plantWidth = cellSize * 0.75;
                    double plantHeight = cellSize * 0.75;
                    double plantOffsetX = (cellSize - plantWidth) / 2;
                    double plantOffsetY = (cellSize - plantHeight) / 2;

                    gc.drawImage(imageLoader.getTerrainImage("plant"), drawX + plantOffsetX, drawY + plantOffsetY, plantWidth, plantHeight);
                    continue;
                } else {
                    gc.setFill(Color.DARKGREEN);
                }
            } else {
                gc.setFill(Color.BLUE);
            }

            gc.fillText(element.toString(), drawX + cellSize / 2, drawY + cellSize / 2);
        }
    }

    private void configureFont(GraphicsContext gc, Color color) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setFont(new Font("Monospaced", 16));
        gc.setFill(color);
    }
}
