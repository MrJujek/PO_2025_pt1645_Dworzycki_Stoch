package agh.ics.oop;

import agh.ics.oop.model.IncorrectPositionException;
import agh.ics.oop.model.MoveDirection;
import agh.ics.oop.model.WorldMap;

import java.util.ArrayList;
import java.util.List;

public class Simulation<T, P> implements Runnable {
    final private List<MoveDirection> moves;
    final private List<T> objects;
    final private WorldMap<T, P> map;

    public Simulation(WorldMap<T, P> map, List<T> objectsToPlace, List<MoveDirection> moves) {
        this.moves = moves;
        this.map = map;
        this.objects = new ArrayList<>();

        for (T object : objectsToPlace) {
            try {
                this.map.place(object);
                this.objects.add(object);
            } catch (IncorrectPositionException e) {
                IO.println("Warning: " + e);
            }
        }
    }

    public List<T> getObjects() {
        return objects;
    }

    @Override
    public void run() {
        int movesSize = moves.size();
        int numberOfObjects = this.objects.size();

        if (movesSize == 0 || numberOfObjects == 0) {
            return;
        }

        for (int index = 0; index < movesSize; index++) {
            MoveDirection move = this.moves.get(index);

            T currentObject = this.objects.get(index % numberOfObjects);

            this.map.move(currentObject, move);

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                IO.println("Simulation interrupted");
                break;
            }
        }
    }
}
