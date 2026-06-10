package de.victorhucklenbroich.zombie.ui;

import greenfoot.*;

public class Label extends Actor {
    private String text;

    public Label(final String prefix) {
        text = prefix;
        final int stringLength = (text.length() + 2) * 10;
        setImage(new GreenfootImage(stringLength, 16));
        updateImage();
    }

    private void updateImage() {
        final GreenfootImage image = getImage();
        image.clear();
        image.setFont(new Font("Helvetica", true, false, 12));
        image.setColor(Color.WHITE);
        image.drawString(text, 1, 12);
    }

    protected GreenfootImage getStringAsImage(final String string) {
        final GreenfootImage image = new GreenfootImage((string.length() + 2) * 10, 16);
        image.setFont(new Font("Tahoma", true, false, 12));
        image.setColor(Color.WHITE);
        image.drawString(string, 1, 12);
        return image;
    }
}
