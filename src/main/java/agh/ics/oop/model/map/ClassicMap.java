package agh.ics.oop.model.map;

import agh.ics.oop.model.Boundary;
import agh.ics.oop.model.Vector2d;
import agh.ics.oop.model.elements.Grass;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.util.RandomPositionGenerator;

import java.util.*;

public class ClassicMap extends AbstractWorldMap {
    private final Map<Vector2d, Grass> grasses = new HashMap<>();
    private final Boundary boundary;
    private final double jungleSpawnProbability;
    private final Boundary jungleBoundary;

    public ClassicMap(int mapWidth, int mapHeight, int grassCount, double jungleSpawnProbability) {
        this.boundary = new Boundary(new Vector2d(0, 0), new Vector2d(mapWidth, mapHeight));
        this.jungleBoundary = new Boundary(new Vector2d((int) (mapWidth * 0.4), (int) (mapHeight * 0.4)), new Vector2d((int) (mapWidth * 0.6), (int) (mapHeight * 0.6)));
        this.jungleSpawnProbability = jungleSpawnProbability;
        growPlants(grassCount);
    }

    public Boundary getJungleBoundary() {
        return jungleBoundary;
    }

    @Override
    public synchronized boolean canMoveTo(Vector2d position) {
        return position.follows(boundary.lowerLeft()) && position.precedes(boundary.upperRight());
    }

    @Override
    public synchronized void remove(WorldElement element) {
        if (element instanceof Grass) {
            grasses.remove(element.getPosition());
            mapChanged("Removed grass at " + element.getPosition());
        } else {
            super.remove(element);
        }
    }

    @Override
    public synchronized WorldElement objectAt(Vector2d position) {
        WorldElement animal = super.objectAt(position);
        if (animal != null) {
            return animal;
        }
        return grasses.get(position);
    }

    @Override
    public synchronized List<WorldElement> getElementsAt(Vector2d position) {
        List<WorldElement> objectsAtPos = super.getElementsAt(position);
        Grass grass = grasses.get(position);
        if (grass != null) {
            objectsAtPos.add(grass);
        }
        return objectsAtPos;
    }

    @Override
    public synchronized Collection<WorldElement> getElements() {
        Collection<WorldElement> elements = super.getElements();
        elements.addAll(grasses.values());
        return elements;
    }

    @Override
    public Boundary getCurrentBounds() {
        return boundary;
    }

    public synchronized void growPlants(int plantsToGrow) {
        int jungleGrassCount = 0;
        int plainsGrassCount = 0;

        for (int i = 0; i < plantsToGrow; i++) {
            if (Math.random() < jungleSpawnProbability) {
                jungleGrassCount++;
            } else {
                plainsGrassCount++;
            }
        }

        List<Vector2d> occupiedPlainsSpaces = new ArrayList<>();
        List<Vector2d> occupiedJungleSpaces = new ArrayList<>();

        for (Grass grass : grasses.values()) {
            Vector2d pos = grass.getPosition();
            if (pos.follows(jungleBoundary.lowerLeft()) && pos.precedes(jungleBoundary.upperRight())) {
                occupiedJungleSpaces.add(pos.subtract(jungleBoundary.lowerLeft()));
            } else {
                occupiedPlainsSpaces.add(pos);
            }
        }

        for (int x = jungleBoundary.lowerLeft().getX(); x <= jungleBoundary.upperRight().getX(); x++) {
            for (int y = jungleBoundary.lowerLeft().getY(); y <= jungleBoundary.upperRight().getY(); y++) {
                occupiedPlainsSpaces.add(new Vector2d(x, y));
            }
        }

        int worldWidth = boundary.upperRight().getX() + 1;
        int worldHeight = boundary.upperRight().getY() + 1;
        int jWidth = jungleBoundary.upperRight().getX() - jungleBoundary.lowerLeft().getX() + 1;
        int jHeight = jungleBoundary.upperRight().getY() - jungleBoundary.lowerLeft().getY() + 1;

        int freeJungleSlots = (jWidth * jHeight) - occupiedJungleSpaces.size();
        if (jungleGrassCount > freeJungleSlots) {
            plainsGrassCount += (jungleGrassCount - freeJungleSlots);
            jungleGrassCount = freeJungleSlots;
        }

        int freePlainsSlots = (worldWidth * worldHeight) - occupiedPlainsSpaces.size();
        if (plainsGrassCount > freePlainsSlots) {
            plainsGrassCount = freePlainsSlots;
        }

        RandomPositionGenerator jungleGen = new RandomPositionGenerator(jWidth, jHeight, jungleGrassCount, occupiedJungleSpaces);
        RandomPositionGenerator plainsGen = new RandomPositionGenerator(worldWidth, worldHeight, plainsGrassCount, occupiedPlainsSpaces);

        for (Vector2d localPos : jungleGen) {
            Vector2d globalPos = localPos.add(jungleBoundary.lowerLeft());
            grasses.put(globalPos, new Grass(globalPos));
        }

        for (Vector2d globalPos : plainsGen) {
            grasses.put(globalPos, new Grass(globalPos));
        }
    }
}
