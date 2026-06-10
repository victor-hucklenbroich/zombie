package de.victorhucklenbroich.zombie.ui;

import de.victorhucklenbroich.zombie.actors.Player;
import greenfoot.*;
import java.util.HashMap;
import java.util.Map;

public class Text extends UIElement {
    private static final int FLASH_FRAMES = 10;
    private static final Map<String, Color> pendingFlash = new HashMap<>();

    private static String drawWave = "", drawHealth = "", drawAmmo = "", drawScore = "";

    public final String type;
    private Color flashColor = Color.WHITE;
    private int flashTimer = 0;

    public Text(final String type) {
        super("");
        this.type = type;
        setImage(new GreenfootImage(200, 100));
        updateImage();
    }

    public void act() {
        final Color requested = pendingFlash.remove(type);
        if(requested != null) {
            flashColor = requested;
            flashTimer = FLASH_FRAMES;
        }
        if(flashTimer > 0) {
            flashTimer--;
        }
        updateImage();
    }

    public static void setValues(final int wave, final int health, final int ammo, final int score) {
        drawWave = "" + wave;
        drawHealth = "" + health;
        drawAmmo = ammo + "/" + Player.shotsRemainingTotal;
        drawScore = "" + score;
    }

    public static void flash(final String type, final Color color) {
        pendingFlash.put(type, color);
    }

    private void updateImage() {
        String s = "";
        final GreenfootImage img = getImage();
        img.clear();
        img.setColor(flashTimer > 0 ? flashColor : Color.WHITE);
        img.setFont(new Font("Helvetica", false, false, 35));
        switch(type) {
            case "wave":
                s = drawWave;
                break;
            case "health":
                s = drawHealth;
                break;
            case "ammo":
                s = drawAmmo;
                break;
            case "score":
                s = drawScore;
                break;
            default:
                break;
        }
        img.drawString(s, 30, 50);
    }
}
