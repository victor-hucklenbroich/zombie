package de.victorhucklenbroich.zombie.items;

import de.victorhucklenbroich.zombie.actors.Player;
import de.victorhucklenbroich.zombie.weapons.Weapon;
import greenfoot.*;

import java.util.ArrayList;
import java.util.List;

public final class Crate extends Actor {
    private static final int ITEM_DROP_CHANCE = 5;

    private final String type;
    private int lifetime;
    public boolean pickedUp;

    public Crate() {
        type = chooseType();
        setImage("crates/" + type + ".png");
        lifetime = 175;
        pickedUp = false;
    }

    private static String chooseType() {
        if(Player.shotsRemainingTotal < Weapon.magazineCapacity) {
            return "ammo";
        }
        if(Player.heldItem == null && Greenfoot.getRandomNumber(ITEM_DROP_CHANCE) == 0) {
            return Greenfoot.getRandomNumber(2) == 0 ? "grenade" : "decoy";
        }
        final List<String> pool = new ArrayList<>();
        pool.add("ammo");
        if(Player.healthRemaining < 100) {
            pool.add("medi");
        }
        if(Player.armor < Player.MAX_ARMOR) {
            pool.add("armor");
        }
        return pool.get(Greenfoot.getRandomNumber(pool.size()));
    }

    public void act() {
        lifetime--;
        switch(lifetime) {
            case 60, 40, 20, 10:
                getImage().setTransparency(175);
                break;
            case 50, 30, 15:
                getImage().setTransparency(255);
                break;
            default:
                break;
        }
        if(lifetime <= 0 || pickedUp) {
            getWorld().removeObject(this);
        }
    }

    public String getType() {
        return type;
    }
}
