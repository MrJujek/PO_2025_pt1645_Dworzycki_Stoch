package agh.ics.oop.model.elements;

import agh.ics.oop.model.map.Boundary;
import agh.ics.oop.model.map.WorldMap;
import agh.ics.oop.model.util.MoveValidator;
import agh.ics.oop.model.util.Vector2d;

import java.util.List;

public class FastAnimal extends Animal {
    private final int energyThreshold;
    private final double AdditionalMoveChance;
    private final int maximumAdditionalMoves;

    public FastAnimal(Vector2d position, Genotype genotype, int energy, int dailyEnergyCost, int energyThreshold, double AdditionalMoveChance, int maximumAdditionalMoves) {
        this.maximumAdditionalMoves = maximumAdditionalMoves + 1;
        this.AdditionalMoveChance = AdditionalMoveChance;
        this.energyThreshold = energyThreshold;

        super(new Spawner()
                .setPosition(position)
                .setGenotype(genotype)
                .setEnergy(energy)
                .setDailyEnergyCost(dailyEnergyCost));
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
                if (Math.random() > this.AdditionalMoveChance) {
                    break;
                }
            }
        }

        this.energy -= this.dailyEnergyCost;
    }
}
