package agh.ics.oop.model;

import java.util.Comparator;

public class AnimalComparator implements Comparator<Animal> {
    @Override
    public int compare(Animal a1, Animal a2) {
        if (a1.getEnergy() != a2.getEnergy()) {
            return Integer.compare(a2.getEnergy(), a1.getEnergy());
        }

        if (a1.getAge() != a2.getAge()) {
            return Integer.compare(a2.getAge(), a1.getAge());
        }

        if (a1.getChildren() != a2.getChildren()) {
            return Integer.compare(a2.getChildren(), a1.getChildren());
        }

        return Integer.compare(System.identityHashCode(a1), System.identityHashCode(a2));
    }
}
