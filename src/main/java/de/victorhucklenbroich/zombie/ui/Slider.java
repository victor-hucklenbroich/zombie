package de.victorhucklenbroich.zombie.ui;

import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.views.Menu;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Slider extends UIElement {
    private static final Logger LOG = LoggerFactory.getLogger(Slider.class);
    private static final int WIDTH = 360;
    private static final int HEIGHT = 60;
    private static final int KNOB_RADIUS = 18;

    public final String type;

    public Slider(final String type) {
        super("");
        this.type = type;
        updateImage();
    }

    public void act() {
        if(Greenfoot.mousePressed(this) || Greenfoot.mouseDragged(this)) {
            seekToMouse();
        }
        if(Greenfoot.mouseClicked(this) || Greenfoot.mouseDragEnded(this)) {
            DataUtil.updateSettings();
            LOG.debug("{} set to {}", type, DataUtil.volume());
        }
    }

    private void seekToMouse() {
        final MouseInfo mouse = Greenfoot.getMouseInfo();
        if(mouse == null) {
            return;
        }
        final int left = getX() - WIDTH / 2 + KNOB_RADIUS;
        final int right = getX() + WIDTH / 2 - KNOB_RADIUS;
        final int clampedX = Math.max(left, Math.min(right, mouse.getX()));
        DataUtil.setVolume((clampedX - left) * 100 / (right - left));
        Menu.applyVolume();
        updateImage();
    }

    private void updateImage() {
        final GreenfootImage image = new GreenfootImage(WIDTH, HEIGHT);
        final int cy = HEIGHT / 2;
        final int left = KNOB_RADIUS;
        final int right = WIDTH - KNOB_RADIUS;
        image.setColor(Color.WHITE);
        image.drawLine(left, cy, right, cy);
        image.drawLine(left, cy + 1, right, cy + 1);
        final int knobX = left + (right - left) * DataUtil.volume() / 100;
        image.fillOval(knobX - KNOB_RADIUS, cy - KNOB_RADIUS, KNOB_RADIUS * 2, KNOB_RADIUS * 2);
        setImage(image);
    }
}
