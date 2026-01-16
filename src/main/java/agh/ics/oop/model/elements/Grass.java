package agh.ics.oop.model.elements;

import agh.ics.oop.model.util.Vector2d;

public class Grass implements WorldElement {
    private final Vector2d position;

    public Grass() {
        this.position = new Vector2d(2, 2);
    }

    public Grass(Vector2d position) {
        this.position = position;
    }

    @Override
    public Vector2d getPosition() {
        return this.position;
    }

    @Override
    public String toString() {
        return "*";
    }
}
