package de.victorhucklenbroich.zombie.weapons;

import de.victorhucklenbroich.zombie.util.DataUtil;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.json.JSONObject;

public abstract class Weapon extends Actor {
    private static final Logger LOG = LoggerFactory.getLogger(Weapon.class);

    public static String type;
    public static byte damage;
    public static byte magazineCapacity;
    public static byte firerate;
    public static float weight;

    static {
        type = DataUtil.settings.getString("selected");
        loadStats(type);
        LOG.info("Default weapon initialised: '{}'", type);
    }

    private static void loadStats(final String weaponType) {
        LOG.debug("Loading stats for weapon '{}'", weaponType);
        final JSONObject spec = DataUtil.weaponSpecs.get(weaponType);
        damage = (byte) spec.getInt("damage");
        magazineCapacity = (byte) spec.getInt("capacity");
        firerate = (byte) spec.getInt("firerate");
        weight = (float) spec.getDouble("weight");
        LOG.trace("Stats for '{}': damage={}, capacity={}, firerate={}, weight={}",
                weaponType, damage, magazineCapacity, firerate, weight);
    }

    public static void setValues(final String type) {
        Weapon.type = type;
        DataUtil.settings.put("selected", type);
        DataUtil.updateSettings();
        loadStats(type);
        LOG.info("Active weapon changed to '{}'", type);
    }
}
