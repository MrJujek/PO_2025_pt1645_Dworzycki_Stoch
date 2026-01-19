package agh.ics.oop.model.elements;

import agh.ics.oop.model.enums.MapDirection;
import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.util.MoveValidator;
import agh.ics.oop.model.util.Vector2d;

import java.util.ArrayList;
import java.util.List;

public class Animal implements WorldElement {
    final protected Genotype genotype;
    protected MapDirection direction;
    protected Vector2d position;
    protected int energy;
    protected int dailyEnergyCost;
    protected int descendants = 0;
    protected int plantsEaten = 0;
    protected List<Animal> parents;

    protected int children = 0;
    protected int age = 0;

    public Animal(Spawner spawner) {
        this.direction = spawner.direction;
        this.position = spawner.position;
        this.genotype = spawner.genotype;
        this.energy = spawner.energy;
        this.dailyEnergyCost = spawner.dailyEnergyCost;
        this.parents = spawner.parents;
    }

    @Override
    public Vector2d getPosition() {
        return this.position;
    }

    @Override
    public String toString() {
        return this.direction.toString().substring(0, 1);
    }

    public boolean isAt(Vector2d position) {
        return this.position.equals(position);
    }

    public MapDirection getDirection() {
        return this.direction;
    }

    public int getEnergy() {
        return this.energy;
    }

    public int getAge() {
        return this.age;
    }

    public int getChildren() {
        return this.children;
    }

    public boolean isDead() {
        return this.energy <= 0;
    }

    public void incrementChildren() {
        this.children++;
        incrementDescendants();
    }

    public void incrementDescendants() {
        this.descendants++;
        parents.forEach(Animal::incrementDescendants);
    }

    public void incrementAge() {
        this.age++;
    }

    public void eat(int energy) {
        this.energy += energy;
        this.plantsEaten++;
    }

    public int getDescendants() {
        return this.descendants;
    }

    public int getPlantsEaten() {
        return this.plantsEaten;
    }

    public void subtractEnergy(int energy) {
        this.energy -= energy;
    }

    public Genotype getGenotype() {
        return this.genotype;
    }

    public int getDailyEnergyCost() {
        return this.dailyEnergyCost;
    }

    public int getActiveGen() {
        return genotype.getActiveGene();
    }

    public void move(MoveValidator<Vector2d> validator) {
        int nextGene = this.genotype.getNextGene();
        for (int i = 0; i < nextGene; i++) {
            direction = direction.next();
        }

        Vector2d moveVector = direction.toUnitVector();
        Vector2d nextPos = position.add(moveVector);

        if (validator instanceof WorldMap<?, ?> map) {
            Boundary bounds = map.getCurrentBounds();

            if (nextPos.getY() > bounds.upperRight().getY() || nextPos.getY() < bounds.lowerLeft().getY()) {
                direction = direction.reverse();
                nextPos = position;
            } else {
                if (nextPos.getX() > bounds.upperRight().getX()) {
                    nextPos = new Vector2d(bounds.lowerLeft().getX(), nextPos.getY());
                } else if (nextPos.getX() < bounds.lowerLeft().getX()) {
                    nextPos = new Vector2d(bounds.upperRight().getX(), nextPos.getY());
                }
            }
        }

        if (validator.canMoveTo(nextPos)) {
            this.position = nextPos;
        }

        this.energy -= this.dailyEnergyCost;
    }

    public boolean canBreed(int minBreedingEnergy) {
        return this.energy >= minBreedingEnergy;
    }

    public static class Spawner {
        protected Genotype genotype = new Genotype(8);
        protected MapDirection direction = MapDirection.NORTH;
        protected Vector2d position = new Vector2d(2, 2);
        protected int energy = 10;
        protected int dailyEnergyCost = 1;
        protected List<Animal> parents = new ArrayList<>(2);

        public Spawner() {
        }

        public Spawner setGenotype(Genotype genotype) {
            this.genotype = genotype;
            return this;
        }

        public Spawner setDirection(MapDirection direction) {
            this.direction = direction;
            return this;
        }

        public Spawner setPosition(Vector2d position) {
            this.position = position;
            return this;
        }

        public Spawner setEnergy(int energy) {
            this.energy = energy;
            return this;
        }

        public Spawner setParents(Animal p1, Animal p2) {
            this.parents.add(p1);
            this.parents.add(p2);
            return this;
        }

        public Spawner setDailyEnergyCost(int dailyEnergyCost) {
            this.dailyEnergyCost = dailyEnergyCost;
            return this;
        }

        public Animal spawn() {
            if (dailyEnergyCost < 0 || energy <= 0) {
                throw new IllegalStateException("Error: Energy cannot be negative!");
            }

            return new Animal(this);
        }
    }
}