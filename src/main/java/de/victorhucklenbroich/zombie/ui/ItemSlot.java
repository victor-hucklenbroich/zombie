package de.victorhucklenbroich.zombie.ui;

import greenfoot.*;

public final class ItemSlot extends UIElement {
    private static final int ICON_SIZE = 40;
    private static final int FLASH_FRAMES = 12;
    private static final int BLINK_INTERVAL = 3;

    private final GreenfootImage base;
    private final GreenfootImage flash;
    private int flashing = 0;

    public ItemSlot(final String item) {
        super("ui/item_slot");
        final GreenfootImage slot = getImage();
        final GreenfootImage icon = new GreenfootImage("crates/" + item + ".png");
        icon.scale(ICON_SIZE, ICON_SIZE);
        slot.drawImage(icon,
                (slot.getWidth() - icon.getWidth()) / 2,
                (slot.getHeight() - icon.getHeight()) / 2);
        base = slot;
        flash = new GreenfootImage(base);
        flash.setColor(new Color(255, 255, 255, 170));
        flash.fillRect(0, 0, flash.getWidth(), flash.getHeight());
        setImage(base);
    }

    public void use() {
        flashing = FLASH_FRAMES;
    }

    public void act() {
        if(flashing > 0) {
            flashing--;
            if(flashing == 0) {
                getWorld().removeObject(this);
            } else {
                setImage((flashing / BLINK_INTERVAL) % 2 == 0 ? base : flash);
            }
        }
    }
}
