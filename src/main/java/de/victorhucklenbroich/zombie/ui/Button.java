package de.victorhucklenbroich.zombie.ui;

import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.util.SoundUtil;
import de.victorhucklenbroich.zombie.views.Level;
import de.victorhucklenbroich.zombie.views.Menu;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Button extends UIElement {
    private static final Logger LOG = LoggerFactory.getLogger(Button.class);

    public final String type;
    private final GreenfootImage[] images = new GreenfootImage[2];
    private final GreenfootSound button;
    private boolean mouseOver = false;

    public Button(final String type, final GreenfootImage idleImage, final GreenfootImage hoverImage) {
        super("");
        this.type = type;
        images[0] = idleImage;
        images[1] = hoverImage;
        setImage(images[0]);
        button = SoundUtil.load("ui/button.mp3", 45);
    }

    public void act() {
        if(!mouseOver && Greenfoot.mouseMoved(this)) {
            setImage(images[1]);
            mouseOver = true;
        }
        if(mouseOver && Greenfoot.mouseMoved(null) && !Greenfoot.mouseMoved(this)) {
            setImage(images[0]);
            mouseOver = false;
        }
        if(Greenfoot.mouseClicked(this)) {
            if(DataUtil.soundEnabled()) {
                button.play();
            }
            function();
        }
    }

    private void function() {
        LOG.debug("Button '{}' clicked", type);
        switch(type) {
            case "play":
                LOG.info("Starting new game");
                Menu.startGame();
                break;
            case "startGame":
                LOG.info("Tutorial confirmed, starting level");
                Greenfoot.setWorld(new Level());
                break;
            case "menu":
                Menu.setImageCount(0);
                Greenfoot.setWorld(new Menu());
                break;
            case "settings":
                getWorld().addObject(new Window("settings"), 720, 440);
                break;
            case "weapons":
                getWorld().addObject(new Window("weaponSelect"), 720, 440);
                break;
            case "quit":
                LOG.info("Exiting application");
                System.exit(0);
                break;
            case "close", "check":
                LOG.info("Returning to main menu");
                Greenfoot.setWorld(new Menu());
                break;
            default:
                LOG.warn("Unknown button type '{}', returning to main menu", type);
                Greenfoot.setWorld(new Menu());
                break;
        }
    }
}
