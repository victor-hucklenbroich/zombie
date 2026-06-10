package de.victorhucklenbroich.zombie.views;

import de.victorhucklenbroich.zombie.ui.*;
import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.util.ImageUtil;
import de.victorhucklenbroich.zombie.weapons.WeaponSelect;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Menu extends World {
    private static final Logger LOG = LoggerFactory.getLogger(Menu.class);
    private static final int AMBIENCE_VOLUME = 18;

    private static int imageCount = 0;
    private final static GreenfootSound ambience = new GreenfootSound("ui/ambience.mp3");

    private boolean init = false;
    private final GreenfootImage bgImage = new GreenfootImage("backgrounds/menu.png");

    public Menu() {
        super(1440, 750, 1);
        setPaintOrder(String.class, WeaponSelect.class, Button.class, Switch.class, Slider.class, Coins.class, Window.class, UIElement.class);
        Greenfoot.setSpeed(45);
        if(!init) {
            setBackground(bgImage);
            addObject(new UIElement("ui/title"), 720, 110);
            if(DataUtil.showFPS()) {
                addObject(new FPSLabel(), 40, 10);
            }
            addObject(new Button("play", new GreenfootImage("buttons/play.png"), ImageUtil.invert("buttons/play.png")), 720, 275);
            addObject(new Button("weapons", new GreenfootImage("buttons/weapons.png"), ImageUtil.invert("buttons/weapons.png")), 720, 385);
            addObject(new Button("settings", new GreenfootImage("buttons/settings.png"), ImageUtil.invert("buttons/settings.png")), 720, 495);
            addObject(new Button("quit", new GreenfootImage("buttons/quit.png"), ImageUtil.invert("buttons/quit.png")), 720, 605);
            init = true;
            LOG.info("Main menu initialised");
        }
        applyVolume();
        if(DataUtil.soundEnabled()) {
            ambience.play();
        }
    }

    public void act() {
        animateBackground();
    }

    public static void startGame() {
        ambience.stop();
        if(DataUtil.showTutorial()) {
            Greenfoot.setWorld(new Tutorial());
        } else {
            Greenfoot.setWorld(new Level());
        }
    }

    public static void applyVolume() {
        ambience.setVolume(AMBIENCE_VOLUME * DataUtil.volume() / 100);
    }

    private void animateBackground() {
        imageCount--;
        if(imageCount > bgImage.getWidth()) {
            imageCount = 0;
        }
        final int i = imageCount;
        getBackground().drawImage(bgImage, i, 0);
        getBackground().drawImage(bgImage, i + bgImage.getWidth(), 0);
        imageCount++;
    }

    public static void setImageCount(final int imageCount) {
        Menu.imageCount = imageCount;
    }

    public static int getImageCount() {
        return imageCount;
    }
}
