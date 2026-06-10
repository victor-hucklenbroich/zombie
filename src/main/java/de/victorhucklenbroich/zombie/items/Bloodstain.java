package de.victorhucklenbroich.zombie.items;

import greenfoot.*;

public final class Bloodstain extends FadingObject {
    private int opacity;
    private final byte fadingSpeed;

    public Bloodstain(final byte fadingSpeed) {
        setImage("zombie/bloodstain.png");
        setRotation(Greenfoot.getRandomNumber(360));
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
