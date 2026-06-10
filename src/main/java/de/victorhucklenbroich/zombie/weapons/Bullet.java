package de.victorhucklenbroich.zombie.weapons;

import greenfoot.*;

public class Bullet extends Actor {
    private final int speed;

    public Bullet(final int direction, final int speed) {
        this.speed = speed;
        setRotation(direction);
    }

    public void act() {
        move(speed);
        if(isAtEdge()) {
            getWorld().removeObject(this);
        }
    }
}
