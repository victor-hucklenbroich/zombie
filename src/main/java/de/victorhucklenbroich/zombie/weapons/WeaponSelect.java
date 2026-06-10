package de.victorhucklenbroich.zombie.weapons;

import de.victorhucklenbroich.zombie.ui.Coins;
import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.util.SoundUtil;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.json.JSONObject;

public class WeaponSelect extends Weapon {
    private static final Logger LOG = LoggerFactory.getLogger(WeaponSelect.class);

    public String type;
    public boolean unlocked, selected, init;
    private final int price;
    private final GreenfootSound selectionSound;

    public WeaponSelect(final String type) {
        this.type = type;
        final JSONObject spec = DataUtil.weaponSpecs.get(type);
        price = spec.getInt("price");
        selectionSound = SoundUtil.load("weapons/" + type + "/reload.mp3", 50);
        unlocked = DataUtil.progress.getJSONObject("unlocked").getBoolean(type);
        selected = false;
        if(unlocked) {
            setImage("weapons/" + type + "_unlocked.png");
        } else {
            setImage("weapons/" + type + "_locked.png");
        }
        if(DataUtil.settings.getString("selected").equals(type)) {
            selected = true;
            updateImage();
        }
        init = false;
    }

    public void act() {
        if(Greenfoot.mouseClicked(this)) {
            if(unlocked) {
                Weapon.setValues(type);
                if(DataUtil.soundEnabled()) {
                    selectionSound.play();
                }
                LOG.info("Weapon '{}' selected", type);
            } else if(Coins.amount >= price) {
                unlocked = true;
                selectionSound.play();
                DataUtil.settings.put("selected", type);
                DataUtil.updateSettings();
                DataUtil.progress.getJSONObject("unlocked").put(type, true);
                DataUtil.updateProgress();
                updateImage();
                setLocation(getX(), getY() - 25);
                Coins.setCoins(Coins.amount - price);
                Weapon.setValues(type);
                final World menu = getWorld();
                menu.removeObject(menu.getObjects(Coins.class).get(0));
                menu.addObject(new Coins(), 830, 280);
                LOG.info("Purchased and unlocked weapon '{}' for {} coins", type, price);
            } else {
                LOG.debug("Cannot unlock '{}': have {} coins, need {}", type, Coins.amount, price);
            }
        }
        if(!init) {
            if(!unlocked) {
                setLocation(getX(), getY() + 25);
            }
            init = true;
        }
        updateImage();
    }

    private void updateImage() {
        selected = DataUtil.settings.getString("selected").equals(type);
        if(unlocked && selected) {
            setImage("weapons/" + type + "_selected.png");
        }
        if(unlocked && !selected) {
            setImage("weapons/" + type + "_unlocked.png");
        }
    }
}
