package agh.ics.oop.model;

public interface WorldElement {
    /**
     * @return position of the object.
     */
    Vector2d getPosition();

    /**
     * @return string representation.
     */
    String toString();
}
