package de.victorhucklenbroich.zombie.items;

import greenfoot.*;

public final class Straw extends FadingObject {
    private int opacity;
    private final byte fadingSpeed;

    public Straw(final byte fadingSpeed) {
        setImage("items/decoy/straw.png");
        opacity = 255;
        this.fadingSpeed = fadingSpeed;
    }

    public void act() {
        fade(fadingSpeed);
    }

    @Override
    protected int getOpacity() {
        return opacity;
    }

    @Override
    protected void setOpacity(final int opacity) {
        this.opacity = opacity;
    }

    @Override
    protected int getCounter() {
        return opacity;
    }

    @Override
    void setCounter(int counter) {
        return;
    }
}
