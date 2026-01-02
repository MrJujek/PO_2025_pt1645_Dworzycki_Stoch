package agh.ics.oop.presenter;

import agh.ics.oop.model.AbstractWorldMap;
import agh.ics.oop.model.ClassicMap;
import agh.ics.oop.model.SimulationConfiguration;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class StartPresenter {
    @FXML
    private TextField mapWidth;
    @FXML
    private TextField mapHeight;
    @FXML
    private TextField initialEnergy;
    @FXML
    private TextField dailyEnergyCost;
    @FXML
    private TextField dailyPlantGrowth;
    @FXML
    private TextField plantCount;
    @FXML
    private TextField animalCount;
    @FXML
    private TextField genomeLength;
    @FXML
    private TextField simulationSpan;
    @FXML
    private TextField eatenEnergy;
    @FXML
    private TextField minBreedingEnergy;
    @FXML
    private TextField breedingCost;
    @FXML
    private TextField minMutations;
    @FXML
    private TextField maxMutations;
    @FXML
    private TextField jungleSpawnProbability;

    @FXML
    private void onSimulationStartClicked() {
        try {
            SimulationConfiguration configuration = new SimulationConfiguration(
                    Integer.parseInt(mapWidth.getText()),
                    Integer.parseInt(mapHeight.getText()),
                    Integer.parseInt(initialEnergy.getText()),
                    Integer.parseInt(dailyEnergyCost.getText()),
                    Integer.parseInt(dailyPlantGrowth.getText()),
                    Integer.parseInt(plantCount.getText()),
                    Integer.parseInt(animalCount.getText()),
                    Integer.parseInt(genomeLength.getText()),
                    Integer.parseInt(simulationSpan.getText()),
                    Integer.parseInt(eatenEnergy.getText()),
                    Integer.parseInt(minBreedingEnergy.getText()),
                    Integer.parseInt(breedingCost.getText()),
                    Integer.parseInt(minMutations.getText()),
                    Integer.parseInt(maxMutations.getText()),
                    (double) Integer.parseInt(jungleSpawnProbability.getText()) / 100
            );

            AbstractWorldMap map = new ClassicMap(configuration.mapWidth(), configuration.mapHeight(), configuration.plantCount(), configuration.jungleSpawnProbability());

            IO.println("Simulation started");

            startSimulationWindow(map, configuration);

        } catch (IllegalArgumentException e) {
            System.err.println("Error parsing configuration: " + e.getMessage());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startSimulationWindow(AbstractWorldMap map, SimulationConfiguration configuration) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane viewRoot = loader.load();

        SimulationPresenter presenter = loader.getController();

        presenter.setWorldMap(map);
        presenter.setConfiguration(configuration);

        map.addObserver(presenter);

        Stage stage = new Stage();
        configureStage(stage, viewRoot);
        stage.show();

        presenter.runSimulation();
    }

    private void configureStage(Stage stage, BorderPane viewRoot) {
        Scene scene = new Scene(viewRoot);

        stage.setScene(scene);
        stage.setTitle("Simulation Window");
        stage.minWidthProperty().bind(viewRoot.minWidthProperty());
        stage.minHeightProperty().bind(viewRoot.minHeightProperty());
    }
}
