package agh.ics.oop;

import agh.ics.oop.model.*;

import java.util.ArrayList;
import java.util.List;

public class Simulation<T, P> implements Runnable {
    final private int simulationSpan;
    final private List<T> objects;
    final private WorldMap<T, P> map;
    final private int dailyPlantGrowth;
    private volatile boolean paused = false;
    private final Object lock = new Object();
    final private int eatenEnergy = 1;
    final private int minBreedingEnergy = 5;
    final private int breedingCost = 2;
    final private int minMutations = 0;
    final private int maxMutations = 5;

    public Simulation(WorldMap<T, P> map, List<T> objectsToPlace, int simulationSpan, int dailyPlantGrowth) {
        this.simulationSpan = simulationSpan;
        this.map = map;
        this.objects = new ArrayList<>();
        this.dailyPlantGrowth = dailyPlantGrowth;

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
        int numberOfObjects = this.objects.size();

        if (simulationSpan == 0 || numberOfObjects == 0) {
            return;
        }

        for (int day = 1; day <= simulationSpan; day++) {
            synchronized (lock) {
                while (paused) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            // 1. Delete dead animals
            List<T> deadObjects = new ArrayList<>();
            for (T object : this.objects) {
                if (object instanceof Animal animal && animal.isDead()) {
                    this.map.remove(object);
                    deadObjects.add(object);
                }
            }
            this.objects.removeAll(deadObjects);

            // 2. Move animals
            for (T object : this.objects) {
                this.map.move(object);

                if (object instanceof Animal animal) {
                    animal.incrementAge();
                }
            }

            // 3. Eat grass
            for (T element : map.getElements()) {
                if (element instanceof Grass grass) {
                    T objectAtPos = map.objectAt((P) grass.getPosition());

                    if (objectAtPos instanceof Animal animal) {
                        animal.eat(eatenEnergy);
                        map.remove(element);
                    }
                }
            }

            // 4. Breed animals
            if (map instanceof AbstractWorldMap abstractMap) {
                List<Animal> children = abstractMap.breedAnimals(minBreedingEnergy, breedingCost, minMutations, maxMutations);

                for (Animal child : children) {
                    try {
                        this.map.place((T) child);
                        this.objects.add((T) child);
                    } catch (IncorrectPositionException e) {
                        IO.println("Warning: " + e);
                    }
                }
            }

            // 5. Grow plants
            map.growPlants(dailyPlantGrowth);
            
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                IO.println("Simulation interrupted");
                break;
            }
        }
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
        if (!paused) {
            synchronized (lock) {
                lock.notifyAll();
            }
        }
    }
}
