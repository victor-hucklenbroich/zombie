package de.victorhucklenbroich.zombie.ui;

import greenfoot.*;

public final class FPSLabel extends Label {
    private long lastCallOfAct;
    private long lastLabelRefresh;

    public FPSLabel() {
        super("");
        final GreenfootImage im = new GreenfootImage(20, 15);
        im.setColor(new Color(0, 0, 0, 150));
        im.fill();
        setImage(im);
        lastCallOfAct = System.currentTimeMillis();
    }

    public void act() {
        if(System.currentTimeMillis() >= lastLabelRefresh + 500) {
            updateImage();
            lastLabelRefresh = System.currentTimeMillis();
        }
        lastCallOfAct = System.currentTimeMillis() + 15;
    }

    private void updateImage() {
        final GreenfootImage im = new GreenfootImage(80, 23);
        im.setColor(new Color(0, 0, 0, 60));
        im.fill();
        im.drawImage(getStringAsImage("FPS: " + ((int) (1000 / (System.currentTimeMillis() - lastCallOfAct + 1)))), 22, 8);
        setImage(im);
    }
}
