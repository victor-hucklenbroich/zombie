package de.victorhucklenbroich.zombie.items;

import greenfoot.*;

public abstract class FadingObject extends Actor {
    abstract int getOpacity();

    abstract void setOpacity(int opacity);

    abstract int getCounter();

    abstract void setCounter(int counter);

    protected void fade(final int speed) {
        if(getCounter() >= 25) {
            setOpacity(getOpacity() - 1);
            getImage().setTransparency(getOpacity());
            setCounter(0);
        } else {
            setCounter(getCounter() + speed);
        }
        if(getOpacity() <= 25) {
            getWorld().removeObject(this);
        }
    }
}
