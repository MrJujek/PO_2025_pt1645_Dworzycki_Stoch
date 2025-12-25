package agh.ics.oop.presenter;

import agh.ics.oop.model.AbstractWorldMap;
import agh.ics.oop.model.GrassField;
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
    private void onSimulationStartClicked() {
        try {
            AbstractWorldMap map = new GrassField(10);

            startSimulationWindow(map, Integer.parseInt(movesTextField.getText()));

        } catch (IllegalArgumentException e) {
            System.err.println("Error parsing moves: " + e.getMessage());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startSimulationWindow(AbstractWorldMap map, int moveCount) throws IOException{
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane viewRoot = loader.load();

        SimulationPresenter presenter = loader.getController();

        presenter.setWorldMap(map);
        presenter.setMoveCount(moveCount);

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
