package de.victorhucklenbroich.zombie.actors;

import de.victorhucklenbroich.zombie.items.HealthBar;
import de.victorhucklenbroich.zombie.items.Straw;
import de.victorhucklenbroich.zombie.util.ImageUtil;
import de.victorhucklenbroich.zombie.weapons.Bullet;
import de.victorhucklenbroich.zombie.weapons.Weapon;
import greenfoot.*;

public final class Decoy extends Actor implements Damageable {
    private static final int FRAME_COUNT = 4;
    private static final int ANIM_INTERVAL = 8;
    private static final int DAMAGE_FLASH_FRAMES = 2;
    private static final int DAMAGE_TINT = 95;
    private static final int BAR_WIDTH = 50;
    private static final int BAR_HEIGHT = 5;
    private static final int BAR_Y_OFFSET = 38;

    private final String[] frames;
    private final int maxHealth;
    private int health;
    private byte frameCounter;
    private int animTimer, damageFlash;

    public Decoy(final int health) {
        this.maxHealth = health;
        this.health = health;
        frames = new String[FRAME_COUNT];
        for(int i = 0; i < FRAME_COUNT; i++) {
            frames[i] = "items/decoy/ani_" + String.format("%02d", i) + ".png";
        }
        frameCounter = 0;
        render(false);
    }

    @Override
    protected void addedToWorld(final World world) {
        world.addObject(new HealthBar(this, BAR_WIDTH, BAR_HEIGHT, BAR_Y_OFFSET), getX(), getY() - BAR_Y_OFFSET);
    }

    public void act() {
        animate();
        if(damageFlash > 0) {
            damageFlash--;
            if(damageFlash == 0) {
                render(false);
            }
        }
        final Actor bullet = getOneIntersectingObject(Bullet.class);
        if(bullet != null) {
            getWorld().removeObject(bullet);
            takeDamage(Weapon.damage);
        }
        if(health <= 0) {
            getWorld().addObject(new Straw((byte) 1), getX(), getY());
            getWorld().removeObject(this);
        }
    }

    public void takeDamage(final int damage) {
        health -= damage;
        damageFlash = DAMAGE_FLASH_FRAMES;
        render(true);
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    private void animate() {
        animTimer++;
        if(animTimer >= ANIM_INTERVAL) {
            frameCounter = (byte) ((frameCounter + 1) % FRAME_COUNT);
            animTimer = 0;
            if(damageFlash == 0) {
                render(false);
            }
        }
    }

    private void render(final boolean hurt) {
        final String frame = frames[frameCounter];
        setImage(hurt ? ImageUtil.tintRed(frame, DAMAGE_TINT) : new GreenfootImage(frame));
    }
}
