package agh.ics.oop.model;

public class Animal implements WorldElement {
    private MapDirection direction;
    private Vector2d position;

    public Animal() {
        this.direction = MapDirection.NORTH;
        this.position = new Vector2d(2, 2);
    }

    public Animal(Vector2d position) {
        this.direction = MapDirection.NORTH;
        this.position = position;
    }

    public Animal(MapDirection direction, Vector2d position) {
        this.direction = direction;
        this.position = position;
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

    public void move(MoveDirection direction, MoveValidator<Vector2d> validator) {
        switch (direction) {
            case MoveDirection.RIGHT -> this.direction = this.direction.next();
            case MoveDirection.LEFT -> this.direction = this.direction.previous();
            case MoveDirection.FORWARD -> {
                Vector2d newPos = this.position.add(this.direction.toUnitVector());

                if (validator.canMoveTo(newPos)) {
                    this.position = newPos;
                }
            }
            case MoveDirection.BACKWARD -> {
                Vector2d newPos = this.position.subtract(this.direction.toUnitVector());

                if (validator.canMoveTo(newPos)) {
                    this.position = newPos;
                }
            }
        }
    }
}