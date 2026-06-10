package de.victorhucklenbroich.zombie.ui;

import de.victorhucklenbroich.zombie.actors.Player;
import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.util.ImageUtil;
import de.victorhucklenbroich.zombie.views.Level;
import de.victorhucklenbroich.zombie.weapons.WeaponSelect;
import greenfoot.Color;
import greenfoot.Font;
import greenfoot.GreenfootImage;
import greenfoot.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Window extends UIElement {
    private static final Logger LOG = LoggerFactory.getLogger(Window.class);
    private final String type;
    private boolean init;

    public Window(final String type) {
        super("");
        this.type = type;
        setImage("ui/window.png");
        final GreenfootImage windowImage = getImage();
        windowImage.setColor(Color.WHITE);
        windowImage.setFont(new Font("Helvetica", false, false, 45));
        if(type.equals("ingame")) {
            windowImage.drawString("You survived " + (Level.wave - 1) + " waves.", 275, 75);
            windowImage.setFont(new Font("Helvetica", false, false, 35));
            windowImage.drawString("Score: " + Player.score, 280, 170);
            int highscore = DataUtil.progress.getInt("highscore");
            final int coinsEarned = Player.score * 2;
            final int coinsTotal = DataUtil.progress.getInt("coins") + coinsEarned;
            windowImage.drawString("Coins Earned: " + coinsEarned, 280, 250);
            if(Player.score > highscore) {
                highscore = Player.score;
                DataUtil.progress.put("highscore", highscore);
                LOG.info("New highscore: {}", highscore);
            }
            if(coinsEarned != 0) {
                DataUtil.progress.put("coins", coinsTotal);
            }
            DataUtil.updateProgress();
            windowImage.drawString("Highscore: " + highscore, 280, 210);
            LOG.info("Run summary saved: score={}, highscore={}, coinsEarned={}", Player.score, highscore, coinsEarned);
        } else if(type.equals("settings")) {
            final GreenfootImage image = getImage();
            image.scale(image.getWidth() + 80, image.getHeight() + 40);
            setImage(image);
            windowImage.drawString("Show FPS", 285, 100);
            windowImage.drawString("Volume", 285, 285);
            init = false;
        } else if(type.equals("weaponSelect")) {
            final GreenfootImage image = getImage();
            image.scale(image.getWidth() + 80, image.getHeight() + 40);
            setImage(image);
            init = false;
        } else if(type.equals("tutorial")) {
            final GreenfootImage image = getImage();
            image.scale(image.getWidth() + 80, image.getHeight() + 40);
            setImage(image);
            windowImage.setFont(new Font("Helvetica", false, false, 45));
            windowImage.drawString("How to play", 320, 65);
            windowImage.setFont(new Font("Helvetica", false, false, 30));
            windowImage.drawString("W A S D      Move", 215, 150);
            windowImage.drawString("Space          Shoot", 215, 200);
            windowImage.drawString("R                  Reload", 215, 250);
            windowImage.drawString("Q                  Use item", 215, 300);
            windowImage.drawString("Esc              Quit round", 215, 350);
            windowImage.setFont(new Font("Helvetica", false, false, 28));
            windowImage.drawString("Show tutorial", 215, 412);
            init = false;
        }
    }

    public void act() {
        if(!init) {
            final World menu = getWorld();
            if(type.equals("settings")) {
                menu.removeObjects(menu.getObjects(Button.class));
                menu.addObject(new Switch("fps"), 580, 365);
                menu.addObject(new Slider("volume"), 730, 550);
                menu.addObject(new Button("check", new GreenfootImage("buttons/check.png"), ImageUtil.greyTint("buttons/check.png", 85)), 1110, 620);
            } else if(type.equals("weaponSelect")) {
                menu.removeObjects(menu.getObjects(Button.class));
                menu.addObject(new Button("close", new GreenfootImage("buttons/close.png"), ImageUtil.greyTint("buttons/close.png", 85)), 1110, 260);
                menu.addObject(new Coins(), 830, 280);
                menu.addObject(new WeaponSelect("pistol"), 540, 465);
                menu.addObject(new WeaponSelect("shotgun"), 775, 465);
                menu.addObject(new WeaponSelect("rifle"), 1010, 465);
            } else if(type.equals("tutorial")) {
                menu.addObject(new Switch("tutorial"), 715, 552);
                menu.addObject(new Button("startGame", new GreenfootImage("buttons/check.png"), ImageUtil.greyTint("buttons/check.png", 85)), 1100, 552);
            }
            init = true;
        }
    }
}
