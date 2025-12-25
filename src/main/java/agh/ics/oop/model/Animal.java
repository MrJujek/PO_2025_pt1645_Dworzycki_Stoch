package agh.ics.oop.model;

public class Animal implements WorldElement {
    private MapDirection direction;
    private Vector2d position;
    final private Genotyope genotyope;

    public Animal() {
        this.direction = MapDirection.NORTH;
        this.position = new Vector2d(2, 2);
        this.genotyope = new Genotyope(8);
    }

    public Animal(Vector2d position) {
        this.direction = MapDirection.NORTH;
        this.position = position;
        this.genotyope = new Genotyope(8);;
    }
    public Animal(Vector2d position,Genotyope genotyope) {
        this.direction = MapDirection.NORTH;
        this.position = position;
        this.genotyope = genotyope;
    }

    public Animal(MapDirection direction, Vector2d position,Genotyope genotyope) {
        this.direction = direction;
        this.position = position;
        this.genotyope = genotyope;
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

    public void move(MoveValidator<Vector2d> validator) {
        int nextGene = this.genotyope.getNextGene();
        for(int i=0;i<nextGene;i++) {
            direction = direction.next();
        }
        Vector2d moveVector = direction.toUnitVector();
        if(validator.canMoveTo(position.add(moveVector))) {
            this.position = position.add(moveVector);
        }
    }
}