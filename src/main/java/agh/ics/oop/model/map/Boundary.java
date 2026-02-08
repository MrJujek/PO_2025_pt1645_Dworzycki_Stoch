package agh.ics.oop.model.map;

import agh.ics.oop.model.util.Vector2d;

public record Boundary(Vector2d lowerLeft, Vector2d upperRight) {
    int getSize() {
        return (upperRight.getX() - lowerLeft.getX()) * (upperRight.getY() - lowerLeft.getY());
    }
}
