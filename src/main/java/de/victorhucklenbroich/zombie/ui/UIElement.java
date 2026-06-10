package de.victorhucklenbroich.zombie.ui;

import greenfoot.*;

public class UIElement extends Actor {
    public UIElement(final String type) {
        if(!type.isEmpty()) {
            setImage(type + ".png");
        }
    }
}
