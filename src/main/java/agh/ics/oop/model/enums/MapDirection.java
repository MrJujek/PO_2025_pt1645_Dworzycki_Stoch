package agh.ics.oop.model.enums;

import agh.ics.oop.model.util.Vector2d;

public enum MapDirection {
    NORTH("North", new Vector2d(0, 1)),
    NORTHEAST("Northeast", new Vector2d(1, 1)),
    EAST("East", new Vector2d(1, 0)),
    SOUTHEAST("Southeast", new Vector2d(1, -1)),
    SOUTH("South", new Vector2d(0, -1)),
    SOUTHWEST("Southwest", new Vector2d(-1, -1)),
    WEST("West", new Vector2d(-1, 0)),
    NORTHWEST("Northwest", new Vector2d(-1, 1));

    final private String direction;
    final private Vector2d vector;

    MapDirection(String direction, Vector2d vector) {
        this.direction = direction;
        this.vector = vector;
    }

    @Override
    public String toString() {
        return direction;
    }

    public MapDirection next() {
        MapDirection[] values = MapDirection.values();
        return values[(ordinal() + 1) % values.length];
    }

    public MapDirection previous() {
        MapDirection[] values = MapDirection.values();
        return values[(ordinal() - 1 + values.length) % values.length];
    }

    public MapDirection reverse() {
        MapDirection[] values = MapDirection.values();
        return values[((ordinal() + (values.length / 2)) % values.length)];
    }

    public Vector2d toUnitVector() {
        return vector;
    }
}
