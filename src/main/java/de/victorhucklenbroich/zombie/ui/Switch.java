package de.victorhucklenbroich.zombie.ui;

import de.victorhucklenbroich.zombie.util.DataUtil;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Switch extends UIElement {
    private static final Logger LOG = LoggerFactory.getLogger(Switch.class);
    private static final int SIZE = 44;

    public final String type;
    private boolean activated;

    public Switch(final String type) {
        super("");
        this.type = type;
        activated = currentValue();
        updateImage();
    }

    public void act() {
        if(Greenfoot.mouseClicked(this)) {
            activated = !activated;
            apply(activated);
            DataUtil.updateSettings();
            updateImage();
            LOG.debug("Toggled '{}' to {}", type, activated);
        }
    }

    private boolean currentValue() {
        switch(type) {
            case "fps":
                return DataUtil.showFPS();
            case "tutorial":
                return DataUtil.showTutorial();
            default:
                return false;
        }
    }

    private void apply(final boolean value) {
        switch(type) {
            case "fps":
                DataUtil.setShowFPS(value);
                break;
            case "tutorial":
                DataUtil.setShowTutorial(value);
                break;
            default:
                break;
        }
    }

    private void updateImage() {
        final GreenfootImage image = new GreenfootImage(SIZE, SIZE);
        image.setColor(Color.WHITE);
        if(activated) {
            image.fillOval(2, 2, SIZE - 5, SIZE - 5);
        } else {
            image.drawOval(2, 2, SIZE - 5, SIZE - 5);
            image.drawOval(3, 3, SIZE - 7, SIZE - 7);
        }
        setImage(image);
    }
}
