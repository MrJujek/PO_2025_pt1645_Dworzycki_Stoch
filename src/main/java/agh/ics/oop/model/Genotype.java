package agh.ics.oop.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class Genotype {
    private int activeGene = 0;
    private final List<Integer> genotype;

    public Genotype(int numGene) {
        List<Integer> temp = new ArrayList<>();
        Random rand = new Random();
        for (int i = 0; i < numGene; i++) {
            temp.add(rand.nextInt(8));
        }
        this.genotype = temp;
    }

    public Genotype(List<Integer> _genotype) {
        this.genotype = _genotype;
    }

    public int getNextGene() {
        if (activeGene < genotype.size() - 1) {
            return genotype.get(activeGene++);
        } else {
            activeGene = 0;
            return genotype.getFirst();
        }
    }
}
