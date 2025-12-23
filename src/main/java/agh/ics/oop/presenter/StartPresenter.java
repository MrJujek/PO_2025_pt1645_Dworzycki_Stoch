package agh.ics.oop.presenter;

import agh.ics.oop.OptionsParser;
import agh.ics.oop.model.AbstractWorldMap;
import agh.ics.oop.model.GrassField;
import agh.ics.oop.model.MoveDirection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import java.io.IOException;
import java.util.List;

public class StartPresenter {
    @FXML
    private TextField movesTextField;

    @FXML
    private void onSimulationStartClicked() {
        String movesArgs = movesTextField.getText();

        try {
            String[] args = movesArgs.split(" ");
            List<MoveDirection> directions = OptionsParser.parse(args);

            AbstractWorldMap map = new GrassField(10);

            startSimulationWindow(map, directions);

        } catch (IllegalArgumentException e) {
            System.err.println("Error parsing moves: " + e.getMessage());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startSimulationWindow(AbstractWorldMap map, List<MoveDirection> directions) throws IOException{
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane viewRoot = loader.load();

        SimulationPresenter presenter = loader.getController();

        presenter.setWorldMap(map);
        presenter.setDirections(directions);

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
