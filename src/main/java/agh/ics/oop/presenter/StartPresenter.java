package agh.ics.oop.presenter;

import agh.ics.oop.model.config.*;
import agh.ics.oop.model.map.AbstractWorldMap;
import agh.ics.oop.model.map.ClassicMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class StartPresenter {
    private final ArrayList<DLCConfiguration> DLCConfigurations = new ArrayList<>();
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
    private TextField energyThreshold;
    @FXML
    private TextField AdditionalMoveChance;
    @FXML
    private TextField maximumAdditionalMoves;
    @FXML
    private CheckBox FastAnimalsDLC;
    @FXML
    private CheckBox GraphicsDLC;
    @FXML
    private CheckBox EnergyBarDLC;
    @FXML
    private CheckBox CSVExportDLC;
    @FXML
    private CheckBox ChartsDLC;
    @FXML
    private Button startButton;
    @FXML
    private Button saveConfigButton;
    @FXML
    private Button loadConfigButton;

    @FXML
    public void initialize() {
        ConfigurationValidator validator = new ConfigurationValidator(startButton);

        validator.addIntConstraint(mapWidth, 5, 200);
        validator.addIntConstraint(mapHeight, 5, 200);
        validator.addIntConstraint(initialEnergy, 0, 10000);
        validator.addIntConstraint(dailyEnergyCost, 0, 1000);
        validator.addIntConstraint(dailyPlantGrowth, 0, 1000);
        validator.addIntConstraint(plantCount, 0, 10000);
        validator.addIntConstraint(animalCount, 0, 10000);
        validator.addIntConstraint(genomeLength, 1, 100);
        validator.addIntConstraint(simulationSpan, 1, 100000);
        validator.addIntConstraint(eatenEnergy, 0, 1000);
        validator.addIntConstraint(minBreedingEnergy, 0, 10000);
        validator.addIntConstraint(breedingCost, 0, 10000);
        validator.addIntConstraint(minMutations, 0, 100);
        validator.addIntConstraint(maxMutations, 0, 100);
        validator.addIntConstraint(jungleSpawnProbability, 0, 100);

        validator.addConditionalIntConstraint(energyThreshold, 0, 10000, FastAnimalsDLC::isSelected);
        validator.addConditionalIntConstraint(AdditionalMoveChance, 0, 100, FastAnimalsDLC::isSelected);
        validator.addConditionalIntConstraint(maximumAdditionalMoves, 0, 100, FastAnimalsDLC::isSelected);

        FastAnimalsDLC.selectedProperty().addListener(((_, _, _) -> validator.validate()));

        validator.validate();
    }

    @FXML
    private void onSimulationStartClicked() {
        DLCConfigurations.clear();
        try {
            if (FastAnimalsDLC.isSelected()) {
                FastAnimalsDLCConfiguration FastConfig = createFastAnimalsDLCConfiguration();
                DLCConfigurations.add(FastConfig);
            }

            if (EnergyBarDLC.isSelected()) {
                DLCConfigurations.add(new AnimalEnergyBarDLCConfiguration());
            }

            if (GraphicsDLC.isSelected()) {
                GraphicsDLCConfiguration graphicsConfig = new GraphicsDLCConfiguration();
                DLCConfigurations.add(graphicsConfig);
            }

            if (CSVExportDLC.isSelected()) {
                DLCConfigurations.add(new CSVExportDLCConfiguration());
            }

            if (ChartsDLC.isSelected()) {
                DLCConfigurations.add(new ChartsDLCConfiguration());
            }

            SimulationConfiguration configuration = createSimulationConfiguration();

            ClassicMap map = new ClassicMap(configuration.mapWidth(), configuration.mapHeight(), configuration.plantCount(), configuration.jungleSpawnProbability());

            startSimulationWindow(map, configuration, DLCConfigurations);

        } catch (IllegalArgumentException | IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Configuration Error");
            alert.setHeaderText("Invalid input data");
            alert.setContentText("Please check the correctness of the input data:\n" + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void onSaveConfigClicked(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Wybierz miejsce zapisu konfiguracji");

        fileChooser.setInitialFileName("config.json");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Pliki JSON", "*.json")
        );


        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                mapper.writeValue(file, new SaveConfigDLCConfiguration(createSimulationConfiguration(),
                        createFastAnimalsDLCConfiguration(),
                        EnergyBarDLC.isSelected(),
                        ChartsDLC.isSelected(),
                        FastAnimalsDLC.isSelected(),
                        CSVExportDLC.isSelected(),
                        GraphicsDLC.isSelected()));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private FastAnimalsDLCConfiguration createFastAnimalsDLCConfiguration() {
        return new FastAnimalsDLCConfiguration(
                Integer.parseInt(energyThreshold.getText()),
                ((double) Integer.parseInt(AdditionalMoveChance.getText()) / 100),
                Integer.parseInt(maximumAdditionalMoves.getText()));
    }

    @FXML
    private void onLoadConfigClicked(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Wybierz plik konfiguracji");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Pliki JSON", "*.json")
        );
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();

                SaveConfigDLCConfiguration config = mapper.readValue(file, SaveConfigDLCConfiguration.class);
                FastAnimalsDLC.setSelected(config.fastAnimalsDLC());
                EnergyBarDLC.setSelected(config.animalEnergyBarDLC());
                GraphicsDLC.setSelected(config.graphicsDLC());
                CSVExportDLC.setSelected(config.CSVExportDLC());
                ChartsDLC.setSelected(config.chartDLC());
                SimulationConfiguration simulationConfiguration = config.simulationConfiguration();
                mapWidth.setText(String.valueOf(simulationConfiguration.mapWidth()));
                mapHeight.setText(String.valueOf(simulationConfiguration.mapHeight()));
                initialEnergy.setText(String.valueOf(simulationConfiguration.initialEnergy()));
                dailyEnergyCost.setText(String.valueOf(simulationConfiguration.dailyEnergyCost()));
                dailyPlantGrowth.setText(String.valueOf(simulationConfiguration.dailyPlantGrowth()));
                plantCount.setText(String.valueOf(simulationConfiguration.plantCount()));
                animalCount.setText(String.valueOf(simulationConfiguration.animalCount()));
                genomeLength.setText(String.valueOf(simulationConfiguration.genomeLength()));
                simulationSpan.setText(String.valueOf(simulationConfiguration.simulationSpan()));
                eatenEnergy.setText(String.valueOf(simulationConfiguration.eatenEnergy()));
                minBreedingEnergy.setText(String.valueOf(simulationConfiguration.minBreedingEnergy()));
                breedingCost.setText(String.valueOf(simulationConfiguration.breedingCost()));
                minMutations.setText(String.valueOf(simulationConfiguration.minMutations()));
                maxMutations.setText(String.valueOf(simulationConfiguration.maxMutations()));
                FastAnimalsDLCConfiguration fastAnimalsDLCConfiguration = config.fastAnimalsDLCConfiguration();
                energyThreshold.setText(String.valueOf(fastAnimalsDLCConfiguration.energyThreshold()));
                AdditionalMoveChance.setText(String.valueOf(fastAnimalsDLCConfiguration.additionalMoveChance() * 100));
                maximumAdditionalMoves.setText(String.valueOf(fastAnimalsDLCConfiguration.maximumAdditionalMoves()));


            } catch (IOException e) {
                System.err.println("Błąd wczytywania: " + e.getMessage());
            }
        }
    }

    private SimulationConfiguration createSimulationConfiguration() {
        return new SimulationConfiguration(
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
    }

    private void startSimulationWindow(AbstractWorldMap map, SimulationConfiguration configuration, ArrayList<DLCConfiguration> DLCConfigurations) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
        BorderPane viewRoot = loader.load();

        SimulationPresenter presenter = loader.getController();

        presenter.setWorldMap(map);
        presenter.setConfiguration(configuration);
        for (DLCConfiguration DLCConfiguration : DLCConfigurations) {
            switch (DLCConfiguration) {
                case FastAnimalsDLCConfiguration fastDLCConfig -> presenter.setFastDLCConfiguration(fastDLCConfig);
                case GraphicsDLCConfiguration graphicsDLCConfig ->
                        presenter.setGraphicsDLCConfiguration(graphicsDLCConfig);
                case AnimalEnergyBarDLCConfiguration animalEnergyBarConfiguration ->
                        presenter.setAnimalEnergyBarDLCConfiguration(animalEnergyBarConfiguration);
                case CSVExportDLCConfiguration CSVExportDLCConfig ->
                        presenter.setCSVExportDLCConfig(CSVExportDLCConfig);
                case ChartsDLCConfiguration ChartsDLCConfig -> presenter.setChartDLCConfiguration(ChartsDLCConfig);
            }
        }

        map.addObserver(presenter);

        Stage stage = new Stage();
        configureStage(stage, viewRoot);
        stage.show();

        stage.setOnCloseRequest(_ -> presenter.stopSimulation());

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
