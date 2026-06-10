package de.victorhucklenbroich.zombie.views;

import de.victorhucklenbroich.zombie.ui.Button;
import de.victorhucklenbroich.zombie.ui.FPSLabel;
import de.victorhucklenbroich.zombie.ui.Switch;
import de.victorhucklenbroich.zombie.ui.UIElement;
import de.victorhucklenbroich.zombie.ui.Window;
import de.victorhucklenbroich.zombie.util.DataUtil;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Tutorial extends World {
    private static final Logger LOG = LoggerFactory.getLogger(Tutorial.class);

    public Tutorial() {
        super(1440, 750, 1);
        setPaintOrder(String.class, Button.class, Switch.class, Window.class, UIElement.class);
        Greenfoot.setSpeed(45);
        setBackground("backgrounds/level.png");
        if(DataUtil.showFPS()) {
            addObject(new FPSLabel(), 40, 10);
        }
        addObject(new Window("tutorial"), 720, 375);
        addObject(new UIElement("ui/forest"), 720, 375);
        LOG.info("Tutorial screen shown");
    }
}
