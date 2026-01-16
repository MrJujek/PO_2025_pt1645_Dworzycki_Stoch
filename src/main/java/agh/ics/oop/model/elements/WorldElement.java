package agh.ics.oop.model.elements;

import agh.ics.oop.model.util.Vector2d;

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
