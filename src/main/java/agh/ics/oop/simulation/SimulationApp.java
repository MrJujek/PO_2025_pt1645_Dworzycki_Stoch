package agh.ics.oop.simulation;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class SimulationApp extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("start.fxml"));

        VBox viewRoot = loader.load();

        configureStage(primaryStage, viewRoot);

        primaryStage.show();

        javafx.application.Platform.runLater(() -> {
            primaryStage.setMinWidth(primaryStage.getWidth());
            primaryStage.setMinHeight(primaryStage.getHeight());
        });
    }

    /**
     * Helper method to configure the primary stage.
     *
     * @param primaryStage The main window.
     * @param viewRoot     The root node of the scene.
     */
    private void configureStage(Stage primaryStage, VBox viewRoot) {
        Scene scene = new Scene(viewRoot);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Simulation Configurator");
    }
}
