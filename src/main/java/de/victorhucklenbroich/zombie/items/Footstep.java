package de.victorhucklenbroich.zombie.items;

import greenfoot.GreenfootImage;

public final class Footstep extends FadingObject {
    public enum Origin {
        player, zombie
    }

    private static int orientation = 0;
    public static int lastStepRotation;

    private int opacity, counter;
    private final int fadingSpeed;

    public Footstep(final int rotation, final int fadingSpeed, final Origin origin, final double scale) {
        setImage("player/footstep_" + orientation + ".png");
        if(scale != 1.0) {
            final GreenfootImage image = getImage();
            image.scale(
                    Math.max(1, (int) Math.round(image.getWidth() * scale)),
                    Math.max(1, (int) Math.round(image.getHeight() * scale))
            );
        }
        if(orientation == 0) {
            orientation++;
        } else {
            orientation--;
        }
        opacity = 100;
        counter = 0;
        this.fadingSpeed = fadingSpeed;
        getImage().setTransparency(opacity);
        int offset = 0;
        if(origin == Origin.player) {
            switch(lastStepRotation) {
                case 0:
                    if(rotation == 90) {
                        offset = -45;
                    } else if(rotation == 270) {
                        offset = -315;
                    }
                    break;
                case 90:
                    if(rotation == 0) {
                        offset = 45;
                    } else if(rotation == 180) {
                        offset = -45;
                    }
                    break;
                case 180:
                    if(rotation == 90) {
                        offset = 45;
                    } else if(rotation == 270) {
                        offset = -45;
                    }
                    break;
                case 270:
                    if(rotation == 0) {
                        offset = -45;
                    } else if(rotation == 180) {
                        offset = 45;
                    }
                    break;
                default:
                    break;
            }
            lastStepRotation = rotation;
        }
        setRotation(rotation + offset);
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
    protected void setCounter(final int counter) {
        this.counter = counter;
    }
}
