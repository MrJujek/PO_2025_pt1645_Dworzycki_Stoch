package agh.ics.oop.model.elements;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Genotype {
    private final List<Integer> genotype;
    private int activeGene = 0;

    public int getActiveGene() {
        return genotype.get(activeGene);
    }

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

    public Genotype(Genotype mother, Genotype father, int motherEnergy, int fatherEnergy, int numMutations) {
        int genotypeSize = mother.genotype.size();
        Random rand = new Random();

        int totalEnergy = motherEnergy + fatherEnergy;
        int motherShare = (int) (((double) motherEnergy / totalEnergy) * genotypeSize);
        if (motherShare == 0) motherShare = 1;
        if (motherShare >= genotypeSize) motherShare = genotypeSize - 1;

        boolean motherLeftSide = rand.nextBoolean();
        List<Integer> newGenotype = new ArrayList<>();

        if (motherLeftSide) {
            newGenotype.addAll(mother.genotype.subList(0, motherShare));
            newGenotype.addAll(father.genotype.subList(motherShare, genotypeSize));
        } else {
            newGenotype.addAll(father.genotype.subList(0, genotypeSize - motherShare));
            newGenotype.addAll(mother.genotype.subList(genotypeSize - motherShare, genotypeSize));
        }

        List<Integer> mutationIndices = new ArrayList<>();
        while (mutationIndices.size() < numMutations) {
            int idx = rand.nextInt(genotypeSize);
            if (!mutationIndices.contains(idx)) {
                mutationIndices.add(idx);
            }
        }

        for (int idx : mutationIndices) {
            newGenotype.set(idx, rand.nextInt(8));
        }

        this.genotype = newGenotype;
    }

    public List<Integer> getGenotype() {
        return new ArrayList<>(genotype);
    }

    public int getNextGene() {
        if (activeGene < genotype.size() - 1) {
            return genotype.get(activeGene++);
        } else {
            activeGene = 0;
            return genotype.getFirst();
        }
    }

    @Override
    public String toString() {
        return genotype.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Genotype genotype1 = (Genotype) o;
        return genotype.equals(genotype1.genotype);
    }

    @Override
    public int hashCode() {
        return genotype.hashCode();
    }
}
