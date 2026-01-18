package agh.ics.oop.presenter.charts;

import agh.ics.oop.model.statistics.DailyStat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StatisticsHistory {
    private final List<DailyStat> statsHistory = new ArrayList<>();

    public void addDay(DailyStat stat) {
        statsHistory.add(stat);
    }

    public List<DailyStat> getAllStats() {
        return Collections.unmodifiableList(statsHistory);
    }

    public void clear() {
        statsHistory.clear();
    }
}
