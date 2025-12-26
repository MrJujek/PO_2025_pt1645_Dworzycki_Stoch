package agh.ics.oop.model;

public record Boundary(Vector2d lowerLeft, Vector2d upperRight) {
    int getSize(){
        return (upperRight.getX()-lowerLeft.getX()) * (upperRight.getY() - lowerLeft.getY());
    }
}
