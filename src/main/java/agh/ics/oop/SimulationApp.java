package agh.ics.oop;

import agh.ics.oop.model.AbstractWorldMap;
import agh.ics.oop.model.Animal;
import agh.ics.oop.model.GrassField;
import agh.ics.oop.model.IncorrectPositionException;
import agh.ics.oop.presenter.SimulationPresenter;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class SimulationApp extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        primaryStage.setTitle("Simulation App");

        primaryStage.show();

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));

        BorderPane viewRoot = loader.load();

        SimulationPresenter presenter = loader.getController();

        AbstractWorldMap map = new GrassField(10);
        map.addObserver(presenter);
        presenter.setWorldMap(map);

        configureStage(primaryStage, viewRoot);

        primaryStage.show();
    }

    /**
     * Helper method to configure the primary stage.
     *
     * @param primaryStage The main window.
     * @param viewRoot     The root node of the scene.
     */
    private void configureStage(Stage primaryStage, BorderPane viewRoot) {
        Scene scene = new Scene(viewRoot);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Simulation App");
        primaryStage.minHeightProperty().bind(viewRoot.minHeightProperty());
        primaryStage.minWidthProperty().bind(viewRoot.minWidthProperty());
    }
}
