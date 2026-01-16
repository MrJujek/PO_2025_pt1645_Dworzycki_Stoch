package agh.ics.oop.model.simulation;

import agh.ics.oop.model.map.WorldMap;

public interface MapChangeListener {
    /**
     * Called when the map state changes.
     *
     * @param worldMap The map that changed.
     * @param message  A description of the change that occurred.
     */
    void mapChanged(WorldMap<?, ?> worldMap, String message);
}
