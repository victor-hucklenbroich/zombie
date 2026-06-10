package de.victorhucklenbroich.zombie.items;

import greenfoot.*;

public final class Explosion extends Actor {
    private static final int FRAME_COUNT = 7;
    private static final int FRAME_INTERVAL = 3;

    private final String[] frames;
    private int frameIndex = 0;
    private int timer = 0;

    public Explosion() {
        frames = new String[FRAME_COUNT];
        for(int i = 0; i < FRAME_COUNT; i++) {
            frames[i] = "items/grenade/explosion_" + String.format("%02d", i) + ".png";
        }
        setImage(frames[0]);
    }

    public void act() {
        timer++;
        if(timer < FRAME_INTERVAL) {
            return;
        }
        timer = 0;
        frameIndex++;
        if(frameIndex >= FRAME_COUNT) {
            getWorld().addObject(new Shatter((byte)4), getX(), getY());
            getWorld().removeObject(this);
            return;
        }
        setImage(frames[frameIndex]);
    }
}
