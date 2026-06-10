package de.victorhucklenbroich.zombie.items;

public final class Shatter extends FadingObject {
    private int opacity;
    private final byte fadingSpeed;

    public Shatter(final byte fadingSpeed) {
        setImage("items/grenade/shatter.png");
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
