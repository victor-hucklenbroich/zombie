package de.victorhucklenbroich.zombie.actors;

import de.victorhucklenbroich.zombie.items.Bloodstain;
import de.victorhucklenbroich.zombie.items.Crate;
import de.victorhucklenbroich.zombie.items.Footstep;
import de.victorhucklenbroich.zombie.ui.ArmorIcon;
import de.victorhucklenbroich.zombie.ui.Button;
import de.victorhucklenbroich.zombie.ui.ItemSlot;
import de.victorhucklenbroich.zombie.ui.Text;
import de.victorhucklenbroich.zombie.ui.UIElement;
import de.victorhucklenbroich.zombie.ui.Window;
import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.util.ImageUtil;
import de.victorhucklenbroich.zombie.util.SoundUtil;
import de.victorhucklenbroich.zombie.views.Level;
import de.victorhucklenbroich.zombie.weapons.Grenade;
import de.victorhucklenbroich.zombie.weapons.PistolBullet;
import de.victorhucklenbroich.zombie.weapons.RifleBullet;
import de.victorhucklenbroich.zombie.weapons.ShotgunBullet;
import de.victorhucklenbroich.zombie.weapons.Weapon;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class Player extends Actor {
    private static final Logger LOG = LoggerFactory.getLogger(Player.class);
    private static final int DEAD = 555;
    private static final int DAMAGE_FLASH_FRAMES = 2;
    private static final int DAMAGE_TINT = 90;
    public static final int MAX_ARMOR = 3;
    private static final int ARMOR_ICON_X = 1415;
    private static final int ARMOR_ICON_Y = 540;
    private static final int ARMOR_ICON_SPACING = 37;
    private static final int ITEM_SLOT_X = 1390;
    private static final int ITEM_SLOT_Y = 475;
    private static final int DECOY_HEALTH = 200;

    public static int healthRemaining, score, movementSpeed, shotsRemainingTotal, armor;
    public static String heldItem;

    public int shotsRemaining;
    public boolean displayUpdated = false;
    private final byte maxMagazineCapacity;
    private final String weapon;
    private final String[] frames;
    private String currentFrame;
    private int damageFlash = 0;
    private byte frameCounter, stepCounter, shotDelay = 0;
    private boolean init = false;
    private final GreenfootSound gunshot, reload, dryfire, pickup;
    private final GreenfootSound[] footsteps;
    private int footstepIndex = 0;
    private final List<ArmorIcon> armorIcons = new ArrayList<>();
    private ItemSlot itemSlot;

    public Player() {
        healthRemaining = 100;
        movementSpeed = 7 - (int) (0.25 * Weapon.weight);
        weapon = Character.toLowerCase(Weapon.type.charAt(0))
                + (Weapon.type.length() > 1 ? Weapon.type.substring(1) : "");
        maxMagazineCapacity = Weapon.magazineCapacity;
        shotsRemaining = maxMagazineCapacity;
        switch(weapon) {
            case "pistol":
                shotsRemainingTotal = 40;
                break;
            case "shotgun":
                shotsRemainingTotal = 60;
                break;
            case "rifle":
                shotsRemainingTotal = 30;
                break;
            default:
                break;
        }
        score = 0;
        armor = 0;
        heldItem = null;
        frameCounter = 0;
        stepCounter = 93;
        dryfire = SoundUtil.load("weapons/dryfire.mp3", 50);
        gunshot = SoundUtil.load("weapons/" + weapon + "/shot.mp3", 50);
        reload = SoundUtil.load("weapons/" + weapon + "/reload.mp3", 50);
        pickup = SoundUtil.load("player/pickup.mp3", 65);
        footsteps = new GreenfootSound[] {
                SoundUtil.load("player/footstep_1.mp3", 14),
                SoundUtil.load("player/footstep_2.mp3", 14),
                SoundUtil.load("player/footstep_1.mp3", 14),
                SoundUtil.load("player/footstep_2.mp3", 14)
        };
        frames = new String[20];
        for(int i = 0; i < frames.length; i++) {
            frames[i] = "player/" + weapon + "/ani_" + String.format("%02d", i) + ".png";
        }
        setImage(frames[0]);
        currentFrame = frames[0];
        LOG.info("Player spawned: weapon='{}', magazine={}/{}, reserve={}",
                weapon, shotsRemaining, maxMagazineCapacity, shotsRemainingTotal);
    }

    public void act() {
        if(healthRemaining != DEAD) {
            update();
            applyDamageFlash();
            updateDisplay();
        }
    }

    private void update() {
        if(Greenfoot.isKeyDown("W")) {
            setRotation(270);
            move(movementSpeed);
            animate();
        } else if(Greenfoot.isKeyDown("A")) {
            setRotation(180);
            move(movementSpeed);
            animate();
        } else if(Greenfoot.isKeyDown("S")) {
            setRotation(90);
            move(movementSpeed);
            animate();
        } else if(Greenfoot.isKeyDown("D")) {
            setRotation(0);
            move(movementSpeed);
            animate();
        }
        if(Greenfoot.isKeyDown("ESCAPE")) {
            LOG.debug("Escape pressed, ending run");
            healthRemaining = 0;
        }
        if(shotDelay > 0) {
            shotDelay--;
        }
        if(Greenfoot.isKeyDown("SPACE") && shotsRemaining == 0 && shotDelay == 0 && DataUtil.soundEnabled()) {
            dryfire.play();
        }
        if(Greenfoot.isKeyDown("SPACE") && shotsRemaining >= 1 && shotDelay == 0) {
            shoot();
            shotDelay = Weapon.firerate;
        } else if(Greenfoot.isKeyDown("R") && shotsRemaining < Weapon.magazineCapacity) {
            reload();
        }
        if(Greenfoot.isKeyDown("Q") && heldItem != null) {
            useItem();
        }
        if(healthRemaining <= 0 && !init) {
            final World level = getWorld();
            for(int i = 0; i < 4; i++) {
                level.removeObject(level.getObjects(Text.class).get(0));
            }
            level.removeObjects(armorIcons);
            armorIcons.clear();
            armor = 0;
            level.removeObjects(level.getObjects(ItemSlot.class));
            itemSlot = null;
            heldItem = null;
            level.removeObject(level.getObjects(UIElement.class).get(0));
            level.addObject(new Window("ingame"), 720, 375);
            level.addObject(new Button("play", new GreenfootImage("buttons/play_again_0.png"), new GreenfootImage("buttons/play_again_1.png")), 675, 500);
            level.addObject(new Button("menu", new GreenfootImage("buttons/menu_0.png"), new GreenfootImage("buttons/menu_1.png")), 635, 550);
            healthRemaining = DEAD;
            getImage().setTransparency(0);
            level.addObject(new Bloodstain((byte) 0), getX(), getY());
            setLocation(720, 375);
            LOG.info("Player died at wave {} with score {}", Level.wave, score);
            init = true;
        }
        if(getOneObjectAtOffset(0, 0, Crate.class) != null) {
            pickUp((Crate) getOneObjectAtOffset(0, 0, Crate.class));
        }
    }

    private void shoot() {
        if(DataUtil.soundEnabled()) {
            gunshot.play();
        }
        int xOffset, yOffset;
        switch(getRotation()) {
            case 0:
                xOffset = 40;
                yOffset = 16;
                break;
            case 90:
                xOffset = -15;
                yOffset = 34;
                break;
            case 180:
                xOffset = -35;
                yOffset = -16;
                break;
            case 270:
                xOffset = 17;
                yOffset = -70;
                break;
            default:
                xOffset = 0;
                yOffset = 0;
                break;
        }
        switch(weapon) {
            case "pistol":
                getWorld().addObject(new PistolBullet(getRotation(), 27), getX() + xOffset, getY() + yOffset);
                shotsRemaining--;
                break;
            case "shotgun":
                if(shotsRemaining >= 3) {
                    getWorld().addObject(new ShotgunBullet(getRotation(), 20), getX() + xOffset, getY() + yOffset);
                    getWorld().addObject(new ShotgunBullet(getRotation() + 30, 20), getX() + xOffset, getY() + yOffset);
                    getWorld().addObject(new ShotgunBullet(getRotation() - 30, 20), getX() + xOffset, getY() + yOffset);
                    shotsRemaining -= 3;
                } else if(shotsRemaining == 2) {
                    getWorld().addObject(new ShotgunBullet(getRotation(), 20), getX() + xOffset, getY() + yOffset);
                    getWorld().addObject(new ShotgunBullet(getRotation() + 30, 20), getX() + xOffset, getY() + yOffset);
                    shotsRemaining -= 2;
                } else if(shotsRemaining == 1) {
                    getWorld().addObject(new ShotgunBullet(getRotation(), 20), getX() + xOffset, getY() + yOffset);
                    shotsRemaining--;
                }
                break;
            case "rifle":
                getWorld().addObject(new RifleBullet(getRotation(), 32), getX() + xOffset, getY() + yOffset);
                shotsRemaining--;
                break;
            default:
                break;
        }
        LOG.trace("Fired '{}', {} round(s) left in magazine", weapon, shotsRemaining);
        displayUpdated = false;
    }

    private void reload() {
        if(DataUtil.soundEnabled()) {
            reload.play();
        }
        if(shotsRemainingTotal >= Weapon.magazineCapacity) {
            shotsRemainingTotal -= Weapon.magazineCapacity - shotsRemaining;
            shotsRemaining = Weapon.magazineCapacity;
        } else if(shotsRemaining + shotsRemainingTotal <= Weapon.magazineCapacity) {
            shotsRemaining += shotsRemainingTotal;
            shotsRemainingTotal = 0;
        } else if(shotsRemainingTotal <= 0) {
            shotsRemainingTotal = 0;
        } else {
            shotsRemainingTotal -= Weapon.magazineCapacity - shotsRemaining;
            shotsRemaining = Weapon.magazineCapacity;
        }
        LOG.debug("Reloaded: magazine {}/{}, reserve {}", shotsRemaining, Weapon.magazineCapacity, shotsRemainingTotal);
        displayUpdated = false;
    }

    private void animate() {
        currentFrame = frames[frameCounter];
        setImage(currentFrame);
        frameCounter++;
        stepCounter += movementSpeed;
        if(stepCounter >= 65 - movementSpeed * 2) {
            getWorld().addObject(new Footstep(getRotation(), 1, Footstep.Origin.player, 1.0), getX(), getY());
            if(DataUtil.soundEnabled()) {
                footsteps[footstepIndex].play();
                footstepIndex = (footstepIndex + 1) % 4;
            }
            stepCounter = 0;
        }
        if(frameCounter == 19) {
            frameCounter = 0;
        }
    }

    private void updateDisplay() {
        if(!displayUpdated) {
            Text.setValues(Level.wave, healthRemaining, shotsRemaining, score);
            displayUpdated = true;
        }
    }

    public void takeDamage(final int damage) {
        if(init) {
            return;
        }
        damageFlash = DAMAGE_FLASH_FRAMES;
        if(armor > 0) {
            breakArmor();
            LOG.trace("Player hit but armor absorbed it, {} armor remaining", armor);
            return;
        }
        healthRemaining -= damage;
        Text.flash("health", Color.RED);
        LOG.trace("Player took {} damage, {} health remaining", damage, healthRemaining);
        displayUpdated = false;
    }

    private void breakArmor() {
        armor--;
        armorIcons.remove(armorIcons.size() - 1).shatter();
    }

    private void applyDamageFlash() {
        if(damageFlash <= 0 || healthRemaining == DEAD) {
            return;
        }
        damageFlash--;
        if(damageFlash == 0) {
            setImage(currentFrame);
        } else {
            setImage(ImageUtil.tintRed(currentFrame, DAMAGE_TINT));
        }
    }

    private void pickUp(final Crate crate) {
        if(crate.pickedUp) {
            return;
        }
        pickup.play();
        switch(crate.getType()) {
            case "ammo":
                shotsRemainingTotal += ((Level.wave * 10) % 45) + (maxMagazineCapacity < 30 ? maxMagazineCapacity : 2);
                crate.pickedUp = true;
                Text.flash("ammo", Color.GREEN);
                LOG.debug("Picked up ammo crate, reserve now {}", shotsRemainingTotal);
                break;
            case "medi":
                if(healthRemaining + 10 <= 100) {
                    healthRemaining += 10;
                    crate.pickedUp = true;
                    Text.flash("health", Color.GREEN);
                    LOG.debug("Picked up medi crate, health now {}", healthRemaining);
                } else if(healthRemaining < 100) {
                    healthRemaining = 100;
                    crate.pickedUp = true;
                    Text.flash("health", Color.GREEN);
                    LOG.debug("Picked up medi crate, health capped at 100");
                }
                break;
            case "armor":
                if(armor < MAX_ARMOR) {
                    final ArmorIcon icon = new ArmorIcon();
                    getWorld().addObject(icon, ARMOR_ICON_X - armor * ARMOR_ICON_SPACING, ARMOR_ICON_Y);
                    armorIcons.add(icon);
                    armor++;
                    crate.pickedUp = true;
                    LOG.debug("Picked up armor crate, armor now {}", armor);
                }
                break;
            case "decoy", "grenade":
                if(heldItem == null) {
                    heldItem = crate.getType();
                    itemSlot = new ItemSlot(heldItem);
                    getWorld().addObject(itemSlot, ITEM_SLOT_X, ITEM_SLOT_Y);
                    crate.pickedUp = true;
                    LOG.debug("Picked up item '{}'", heldItem);
                }
                break;
            default:
                break;
        }
        displayUpdated = false;
    }

    private void useItem() {
        final World world = getWorld();
        switch(heldItem) {
            case "grenade":
                world.addObject(new Grenade(getRotation()), getX(), getY());
                break;
            case "decoy":
                pickup.play();
                world.addObject(new Decoy(DECOY_HEALTH), getX(), getY());
                break;
            default:
                break;
        }
        LOG.debug("Used item '{}'", heldItem);
        heldItem = null;
        itemSlot.use();
        itemSlot = null;
    }
}
