package agh.ics.oop.presenter;

import agh.ics.oop.model.AbstractWorldMap;
import agh.ics.oop.model.ClassicMap;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import java.io.IOException;

public class StartPresenter {
    @FXML
    private TextField movesTextField;
    @FXML
    private TextField initialEnergy;
    @FXML
    private TextField dailyEnergyCost;
    @FXML
    private TextField dailyPlantGrowth;

    @FXML
    private void onSimulationStartClicked() {
        try {
            AbstractWorldMap map = new ClassicMap(10,10,10,0.8);
            IO.println("Simulation started");
            startSimulationWindow(map,
                    Integer.parseInt(movesTextField.getText()),
                    Integer.parseInt(initialEnergy.getText()),
                    Integer.parseInt(dailyEnergyCost.getText()),
                    Integer.parseInt(dailyPlantGrowth.getText()));

        } catch (IllegalArgumentException e) {
            System.err.println("Error parsing moves: " + e.getMessage());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startSimulationWindow(AbstractWorldMap map, int moveCount, int initialEnergy, int dailyEnergyCost, int dailyPlantGrowth) throws IOException{
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane viewRoot = loader.load();

        SimulationPresenter presenter = loader.getController();

        presenter.setWorldMap(map);
        presenter.setDaysCount(moveCount);
        presenter.setInitialEnergy(initialEnergy);
        presenter.setDailyEnergyCost(dailyEnergyCost);
        presenter.setDailyPlantGrowth(dailyPlantGrowth);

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
