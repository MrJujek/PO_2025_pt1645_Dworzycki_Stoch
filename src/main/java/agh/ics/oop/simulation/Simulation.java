package agh.ics.oop.simulation;

import agh.ics.oop.model.config.SimulationConfiguration;
import agh.ics.oop.model.elements.Animal;
import agh.ics.oop.model.elements.Genotype;
import agh.ics.oop.model.elements.Grass;
import agh.ics.oop.model.elements.WorldElement;
import agh.ics.oop.model.exception.IncorrectPositionException;
import agh.ics.oop.model.map.AbstractWorldMap;
import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.simulation.DayChangeListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Simulation<T, P> implements Runnable {
    final private List<T> objects;
    final private WorldMap<T, P> map;
    final private SimulationConfiguration configuration;
    private final Object lock = new Object();
    private final List<DayChangeListener> observers = new ArrayList<>();
    private volatile boolean paused = false;
    private int deadAnimalCount = 0;
    private int totalDeadAnimalAge = 0;
    private StatisticsSaver statisticsSaver;
    private int currentDay = 0;
    private volatile int delay = 500;

    public Simulation(WorldMap<T, P> map, List<T> objectsToPlace, SimulationConfiguration configuration) {
        this.map = map;
        this.objects = new ArrayList<>();
        this.configuration = configuration;

        for (T object : objectsToPlace) {
            try {
                this.map.place(object);
                this.objects.add(object);
            } catch (IncorrectPositionException e) {
                IO.println("Warning: " + e);
            }
        }
    }

    public void addObserver(DayChangeListener observer) {
        observers.add(observer);
    }

    public void removeObserver(DayChangeListener observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (DayChangeListener observer : observers) {
            observer.dayChanged();
        }
    }

    public int getCurrentDay() {
        return currentDay;
    }

    public List<T> getObjects() {
        return objects;
    }

    @Override
    public void run() {
        int numberOfObjects = this.objects.size();

        if (configuration.simulationSpan() == 0 || numberOfObjects == 0) {
            return;
        }

        IO.println("Simulation started");

        for (int day = 1; day <= configuration.simulationSpan(); day++) {
            this.currentDay = day;

            synchronized (lock) {
                while (paused) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            synchronized (this) {
                deleteDeadAnimals();

                moveAnimals();

                eatGrass();

                breedAnimals();

                growPlants();

                if (statisticsSaver != null) {
                    saveStatistics(day);
                }
                notifyObservers();
            }

            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                IO.println("Simulation interrupted");
                break;
            }
        }

        IO.println("Simulation ended");
    }

    public void setDelay(int delay) {
        this.delay = delay;
    }

    public List<T> getObjectsAt(P position) {
        return map.getElementsAt(position);
    }

    public void deleteDeadAnimals() {
        List<T> deadObjects = new ArrayList<>();

        for (T object : this.objects) {
            if (object instanceof Animal animal && animal.isDead()) {
                this.map.remove(object);
                deadObjects.add(object);
                deadAnimalCount++;
                totalDeadAnimalAge += animal.getAge();
            }
        }
        this.objects.removeAll(deadObjects);
    }

    public void moveAnimals() {
        for (T object : this.objects) {
            this.map.move(object);

            if (object instanceof Animal animal) {
                animal.incrementAge();
            }
        }
    }

    private void eatGrass() {
        for (T element : map.getElements()) {
            if (element instanceof Grass grass) {
                T objectAtPos = map.objectAt((P) grass.getPosition());

                if (objectAtPos instanceof Animal animal) {
                    animal.eat(configuration.eatenEnergy());
                    map.remove(element);
                }
            }
        }
    }

    private void growPlants() {
        map.growPlants(configuration.dailyPlantGrowth());
    }

    private void breedAnimals() {
        if (map instanceof AbstractWorldMap abstractMap) {
            List<Animal> children = abstractMap.breedAnimals(configuration.minBreedingEnergy(), configuration.breedingCost(), configuration.minMutations(), configuration.maxMutations());

            for (Animal child : children) {
                try {
                    this.map.place((T) child);
                    this.objects.add((T) child);
                } catch (IncorrectPositionException e) {
                    IO.println("Warning: " + e);
                }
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

    public synchronized int getAnimalCount() {
        return (int) objects.stream().filter(o -> o instanceof Animal).count();
    }

    public synchronized int getPlantCount() {
        return (int) map.getElements().stream().filter(o -> o instanceof Grass).count();
    }

    public synchronized int getFreeFieldCount() {
        Boundary bounds = map.getCurrentBounds();
        int width = bounds.upperRight().getX() - bounds.lowerLeft().getX() + 1;
        int height = bounds.upperRight().getY() - bounds.lowerLeft().getY() + 1;

        int occupied = (int) map.getElements().stream().map(e -> ((WorldElement) e).getPosition()).distinct().count();
        return width * height - occupied;
    }

    public synchronized Genotype getMostPopularGenotype() {
        return objects.stream()
                .filter(o -> o instanceof Animal)
                .map(o -> ((Animal) o).getGenotype())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public synchronized double getAverageEnergy() {
        return objects.stream()
                .filter(o -> o instanceof Animal)
                .mapToInt(o -> ((Animal) o).getEnergy())
                .average()
                .orElse(0.0);
    }

    public synchronized double getAverageLifespan() {
        int totalAliveAnimalAge = map.getElements().stream().filter(o -> o instanceof Animal).map(o -> ((Animal) o).getAge()).filter(o -> o > 0).mapToInt(Integer::intValue).sum();
        int aliveAnimalCount = (int) map.getElements().stream().filter(o -> o instanceof Animal).count();

        return (double) (totalAliveAnimalAge + totalDeadAnimalAge) / (deadAnimalCount + aliveAnimalCount);
    }

    public void enableStatisticsSaver() {
        this.statisticsSaver = new StatisticsSaver(map.getID());
    }

    private void saveStatistics(int day) {
        Genotype popular = getMostPopularGenotype();

        statisticsSaver.saveRecord(day, getAnimalCount(), getPlantCount(), getFreeFieldCount(), getAverageEnergy(), getAverageLifespan(), popular != null ? popular.toString() : "");
    }
}
