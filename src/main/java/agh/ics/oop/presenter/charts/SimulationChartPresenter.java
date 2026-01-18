package agh.ics.oop.presenter.charts;

import agh.ics.oop.model.config.ChartsDLCConfiguration;
import agh.ics.oop.model.statistics.DailyStat;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class SimulationChartPresenter {
    private final VBox chartContainer;
    private final ComboBox<String> metricComboBox;
    private final LineChart<Number, Number> statsChart;

    private final StatisticsHistory history;
    private XYChart.Series<Number, Number> currentSeries;
    private ChartsDLCConfiguration configuration;

    public SimulationChartPresenter(VBox chartContainer, ComboBox<String> metricComboBox, LineChart<Number, Number> statsChart) {
        this.chartContainer = chartContainer;
        this.metricComboBox = metricComboBox;
        this.statsChart = statsChart;
        this.history = new StatisticsHistory();
    }

    public void setConfiguration(ChartsDLCConfiguration configuration) {
        this.configuration = configuration;
    }

    public void initialize() {
        if (configuration == null) {
            return;
        }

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

    private Number getMetricValue(DailyStat stat, String metric) {
        return switch (metric) {
            case "Animals" -> stat.animals();
            case "Plants" -> stat.plants();
            case "Free Fields" -> stat.freeFields();
            case "Avg Energy" -> stat.avgEnergy();
            case "Avg Lifespan" -> stat.avgLifespan();
            default -> 0;
        };
    }

    public void onNewData(DailyStat stat) {
        if (configuration == null) {
            return;
        }

        history.addDay(stat);

        if (currentSeries != null) {
            String metric = metricComboBox.getValue();
            Number value = getMetricValue(stat, metric);

            if (statsChart.getXAxis() instanceof NumberAxis xAxis) {
                if (stat.day() + 5 > xAxis.getUpperBound()) {
                    xAxis.setUpperBound(stat.day() + 5);
                    xAxis.setTickUnit(Math.max(1, xAxis.getUpperBound() / 15));
                }
            }

            currentSeries.getData().add(new XYChart.Data<>(stat.day(), value));
        }
    }

    private void updateChartData() {
        if (currentSeries == null) {
            return;
        }

        currentSeries.getData().clear();
        String metric = metricComboBox.getValue();
        currentSeries.setName(metric);

        for (DailyStat stat : history.getAllStats()) {
            Number value = getMetricValue(stat, metric);

            currentSeries.getData().add(new XYChart.Data<>(stat.day(), value));
        }
    }
}
