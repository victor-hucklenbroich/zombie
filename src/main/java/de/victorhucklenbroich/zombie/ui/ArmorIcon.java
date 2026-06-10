package de.victorhucklenbroich.zombie.ui;

import de.victorhucklenbroich.zombie.util.ImageUtil;

public final class ArmorIcon extends UIElement {
    private static final String IMAGE = "player/armor.png";
    private static final int FLASH_FRAMES = 12;
    private static final int FLASH_TINT = 110;

    private int breaking = 0;

    public ArmorIcon() {
        super("player/armor");
    }

    public void act() {
        if(breaking > 0) {
            breaking--;
            if(breaking == 0) {
                getWorld().removeObject(this);
            }
        }
    }

    public void shatter() {
        breaking = FLASH_FRAMES;
        setImage(ImageUtil.tintRed(IMAGE, FLASH_TINT));
    }
}
