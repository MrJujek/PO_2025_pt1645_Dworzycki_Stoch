package agh.ics.oop.presenter.charts;

import agh.ics.oop.model.config.ChartsDLCConfiguration;
import agh.ics.oop.model.statistics.DailyStat;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulationChartPresenter {
    private final VBox chartContainer;
    private final MenuButton metricMenuButton;
    private final LineChart<Number, Number> statsChart;

    private final StatisticsHistory history;
    private final List<String> availableMetrics = List.of("Animals", "Plants", "Free Fields", "Avg Energy", "Avg Lifespan");
    private final Map<String, XYChart.Series<Number, Number>> activeSeries = new HashMap<>();
    private ChartsDLCConfiguration configuration;

    public SimulationChartPresenter(VBox chartContainer, MenuButton metricMenuButton, LineChart<Number, Number> statsChart) {
        this.chartContainer = chartContainer;
        this.metricMenuButton = metricMenuButton;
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

        for (String metric : availableMetrics) {
            CheckMenuItem item = new CheckMenuItem(metric);

            item.selectedProperty().addListener((_, _, newValue) -> {
                if (newValue) {
                    addSeries(metric);
                } else {
                    removeSeries(metric);
                }
            });

            metricMenuButton.getItems().add(item);
        }

        ((CheckMenuItem) metricMenuButton.getItems().getFirst()).setSelected(true);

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

    private void addSeries(String metric) {
        if (activeSeries.containsKey(metric)) {
            return;
        }

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(metric);
        activeSeries.put(metric, series);
        statsChart.getData().add(series);

        for (DailyStat stat : history.getAllStats()) {
            Number value = getMetricValue(stat, metric);

            series.getData().add(new XYChart.Data<>(stat.day(), value));
        }
    }

    private void removeSeries(String metric) {
        XYChart.Series<Number, Number> series = activeSeries.remove(metric);

        if (series != null) {
            statsChart.getData().remove(series);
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

        if (statsChart.getXAxis() instanceof NumberAxis xAxis) {
            if (stat.day() + 5 > xAxis.getUpperBound()) {
                xAxis.setUpperBound(Math.min(stat.day() + 5, configuration.simulationSpan()));
                xAxis.setTickUnit(Math.max(1, xAxis.getUpperBound() / 15));
            }
        }

        for (var entry : activeSeries.entrySet()) {
            String metric = entry.getKey();
            XYChart.Series<Number, Number> series = entry.getValue();
            Number value = getMetricValue(stat, metric);

            series.getData().add(new XYChart.Data<>(stat.day(), value));
        }
    }
}
