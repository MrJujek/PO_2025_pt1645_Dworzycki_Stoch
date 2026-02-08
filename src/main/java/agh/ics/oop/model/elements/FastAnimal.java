package agh.ics.oop.model.elements;

import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.util.MoveValidator;
import agh.ics.oop.model.util.Vector2d;

import java.util.List;

public class FastAnimal extends Animal {
    private final int energyThreshold;
    private final double additionalMoveChance;
    private final int maximumAdditionalMoves;

    public int getEnergyThreshold() {
        return this.energyThreshold;
    }

    public double getAdditionalMoveChance() {
        return this.additionalMoveChance;
    }

    public int getMaximumAdditionalMoves() {
        return this.maximumAdditionalMoves;
    }

    public FastAnimal(Spawner spawner) {
        super(spawner);
        this.energyThreshold = spawner.energyThreshold;
        this.additionalMoveChance = spawner.additionalMoveChance;
        this.maximumAdditionalMoves = spawner.maximumAdditionalMoves;
    }

    @Override
    public void move(MoveValidator<Vector2d> validator) {
        int nextGene = this.genotype.getNextGene();
        for (int i = 0; i < nextGene; i++) {
            direction = direction.next();
        }

        int moveCount = Math.floorDiv(this.energy, this.energyThreshold) + 1;
        if (validator instanceof WorldMap<?, ?> map) {
            Boundary bounds = map.getCurrentBounds();
            for (int i = 0; i < moveCount; i++) {
                if (maximumAdditionalMoves < i) break;
                Vector2d moveVector = direction.toUnitVector();
                Vector2d nextPos = position.add(moveVector);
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

                if (validator.canMoveTo(nextPos)) {
                    if (i >= 1) {
                        List<WorldElement> objectsAtPos = ((WorldMap<WorldElement, Vector2d>) validator).getElementsAt(position);

                        List<WorldElement> grassesAtPos = objectsAtPos.stream().filter((element) -> element instanceof Grass).toList();
                        if (!grassesAtPos.isEmpty()) {
                            ((WorldMap<WorldElement, ?>) validator).remove(grassesAtPos.getFirst());
                        }

                        if (((WorldMap<?, Vector2d>) validator).isOccupied(nextPos)) {
                            this.energy -= this.dailyEnergyCost;
                            this.position = nextPos;
                            break;
                        }
                    }
                    this.position = nextPos;
                }
                if (Math.random() > this.additionalMoveChance) {
                    break;
                }
            }
        }

        this.energy -= this.dailyEnergyCost;
    }

    public static class Spawner extends Animal.Spawner {
        private int energyThreshold = 50;
        private double additionalMoveChance = 0.5;
        private int maximumAdditionalMoves = 3;

        public Spawner setEnergyThreshold(int energyThreshold) {
            this.energyThreshold = energyThreshold;
            return this;
        }

        public Spawner setAdditionalMoveChance(double chance) {
            this.additionalMoveChance = chance;
            return this;
        }

        public Spawner setMaximumAdditionalMoves(int max) {
            this.maximumAdditionalMoves = max;
            return this;
        }

        @Override
        public FastAnimal spawn() {
            return new FastAnimal(this);
        }
    }
}
