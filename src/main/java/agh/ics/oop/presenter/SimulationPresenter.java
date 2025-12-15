package agh.ics.oop.presenter;

import agh.ics.oop.OptionsParser;
import agh.ics.oop.Simulation;
import agh.ics.oop.model.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;

public class SimulationPresenter implements MapChangeListener {
    @FXML
    private Label infoLabel;
    @FXML
    private Label moveInfoLabel;
    @FXML
    private TextField movesTextField;

    private WorldMap<?, ?> worldMap;

    public void setWorldMap(WorldMap<?, ?> worldMap) {
        this.worldMap = worldMap;
    }

    @FXML
    private void onSimulationStartClicked() {
        String movesArgs = movesTextField.getText();
        String[] args = movesArgs.split(" ");
        List<MoveDirection> directions = OptionsParser.parse(args);

        List<Vector2d> positions = List.of(new Vector2d(2, 2), new Vector2d(3, 4));
        List<Animal> animals = positions.stream().map(Animal::new).toList();

        Simulation simulation = new Simulation(worldMap, animals, directions);

        SimulationEngine engine = new SimulationEngine(List.of(simulation));
        engine.runAsync();

    }

    public void drawMap() {
        if (worldMap != null) {
            infoLabel.setText(worldMap.toString());
        }
    }

    @Override
    public void mapChanged(WorldMap<?, ?> worldMap, String message) {
        Platform.runLater(() -> {
            drawMap();
            moveInfoLabel.setText(message);
        });
    }
}
