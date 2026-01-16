package agh.ics.oop.model.map;

import agh.ics.oop.model.Boundary;
import agh.ics.oop.model.IncorrectPositionException;
import agh.ics.oop.model.MoveValidator;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * The interface responsible for interacting with the map of the world.
 * Assumes that MoveDirection class is defined.
 *
 * @param <T> The type of elements stored on the map.
 * @param <P> The type of position used by the map.
 * @author apohllo, idzik, MrJujek
 */
public interface WorldMap<T, P> extends MoveValidator<P> {

    /**
     * Place a new animal on the map.
     *
     * @param object The object to be placed on the map.
     * @throws IncorrectPositionException if the object cannot be placed at its position.
     */
    void place(T object) throws IncorrectPositionException;

    /**
     * Remove an object from the map.
     *
     * @param object The object to be removed.
     */
    void remove(T object);

    /**
     * Moves an object (if it is present on the map) according to specified direction.
     * If the move is not possible, this method has no effect.
     *
     * @param object The object to be moved.
     */
    void move(T object);

    /**
     * Return true if given position on the map is occupied. Should not be
     * confused with canMoveTo since there might be empty positions where the object
     * cannot move.
     *
     * @param position Position to check.
     * @return True if the position is occupied.
     */
    boolean isOccupied(P position);

    /**
     * Return an object at a given position.
     *
     * @param position The position of the object.
     * @return object or null if the position is not occupied.
     */
    T objectAt(P position);

    /**
     * Return a list of elements at a given position.
     *
     * @param position The position to check.
     * @return A list of elements at the position, or an empty list if none.
     */
    List<T> getElementsAt(P position);

    /**
     * @return a collection of all elements on the map.
     */
    Collection<T> getElements();

    /**
     * Returns the unique identifier of the map instance.
     *
     * @return the UUID of the map.
     */
    UUID getID();

    /**
     * Returns the current boundaries of the map.
     *
     * @return A {@link Boundary} object containing the lower-left and upper-right corners.
     */
    Boundary getCurrentBounds();


    /**
     * Adds new plants to the map.
     *
     * @param count Number of plants that will grow.
     */
    void growPlants(int count);
}