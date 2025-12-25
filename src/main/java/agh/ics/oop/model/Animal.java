package agh.ics.oop.model;


public class Animal implements WorldElement {
    private MapDirection direction;
    private Vector2d position;
    private int energy = 10;
    final private Genotype genotype;

    private int age = 0;
    private int dailyEnergyCost = 1;

    public Animal() {
        this.direction = MapDirection.NORTH;
        this.position = new Vector2d(2, 2);
        this.genotype = new Genotype(8);
    }

    public Animal(Vector2d position) {
        this.direction = MapDirection.NORTH;
        this.position = position;
        this.genotype = new Genotype(8);
    }

    public Animal(Vector2d position, Genotype genotype) {
        this.direction = MapDirection.NORTH;
        this.position = position;
        this.genotype = genotype;
    }

    public Animal(Vector2d position, Genotype genotype, int energy) {
        this.direction = MapDirection.NORTH;
        this.position = position;
        this.genotype = genotype;
        this.energy = energy;
    }

    public Animal(Vector2d position, Genotype genotype, int energy, int dailyEnergyCost) {
        this.direction = MapDirection.NORTH;
        this.position = position;
        this.genotype = genotype;
        this.energy = energy;
        this.dailyEnergyCost = dailyEnergyCost;
    }

    public Animal(MapDirection direction, Vector2d position, Genotype genotype) {
        this.direction = direction;
        this.position = position;
        this.genotype = genotype;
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

    public boolean isDead() {
        return this.energy <= 0;
    }

    public void incrementAge() {
        this.age++;
    }

    public void move(MoveValidator<Vector2d> validator) {
        int nextGene = this.genotype.getNextGene();
        for (int i = 0; i < nextGene; i++) {
            direction = direction.next();
        }

        Vector2d moveVector = direction.toUnitVector();
        if (validator.canMoveTo(position.add(moveVector))) {
            this.position = position.add(moveVector);
        }

        this.energy -= this.dailyEnergyCost;
    }
}