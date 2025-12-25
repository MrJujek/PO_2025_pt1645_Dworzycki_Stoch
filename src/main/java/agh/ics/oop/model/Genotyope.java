package agh.ics.oop.model;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class Genotyope {
    private int activeGene = 0;
    private final List<Integer> genotyope;

    public Genotyope(int numGene) {
        var temp = new ArrayList<Integer>();
        Random rand = new Random();
        for  (int i = 0; i < numGene; i++) {
            temp.add(rand.nextInt(8));
        }
        this.genotyope = temp;
    }

    public Genotyope(List<Integer> _genotyope) {
        this.genotyope = _genotyope;
    }

    public int getNextGene(){
        if(activeGene<genotyope.size()-1){
            return  genotyope.get(activeGene++);
        }else{
            activeGene = 0;
            return genotyope.getFirst();
        }
    }
}
