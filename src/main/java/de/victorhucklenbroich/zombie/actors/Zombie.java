package de.victorhucklenbroich.zombie.actors;

import de.victorhucklenbroich.zombie.items.Bloodstain;
import de.victorhucklenbroich.zombie.items.Crate;
import de.victorhucklenbroich.zombie.items.Footstep;
import de.victorhucklenbroich.zombie.items.HealthBar;
import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.util.ImageUtil;
import de.victorhucklenbroich.zombie.util.SoundUtil;
import de.victorhucklenbroich.zombie.weapons.Bullet;
import de.victorhucklenbroich.zombie.weapons.Weapon;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class Zombie extends Actor implements Damageable {
    private static final Logger LOG = LoggerFactory.getLogger(Zombie.class);

    private static final int DAMAGE_COOLDOWN = 20;
    private static final double SPEED_RAMP_PER_ACT = 0.0025;
    private static final int DAMAGE_TINT = 95;
    private static final int STEER_INTERVAL = 3;
    private static final int BASELINE_BODY_WIDTH = 75;
    private static final int BLUE_BAR_WIDTH = 70;
    private static final int BLUE_BAR_HEIGHT = 6;
    private static final int BLUE_BAR_Y_OFFSET = 80;
    private static final int SEPARATION_RADIUS = 60;
    private static final double SEPARATION_WEIGHT = 1.6;
    private static final int WALL_MARGIN = 200;
    private static final double TANGENT_WEIGHT = 0.9;
    private static final double FLANK_SPREAD = 1.2;

    public static int pTimer;

    public int health, strength;
    private final int maxHealth;
    private double speed;
    private final double flankOffset;
    private final boolean blueZombie, miniZombie, dropsCrate;
    private final String[] frames;
    private String currentFrame;
    private int damageCooldown, soundTimer, steerTimer;
    private byte frameCounter;
    private double stepCounter, footstepScale;
    private final GreenfootSound idle, bite;

    public Zombie(final int health, final int strength, double movementSpeed, final boolean blueZombie, final boolean miniZombie) {
        this.health = health;
        this.maxHealth = health;
        this.strength = strength;
        this.blueZombie = blueZombie;
        this.miniZombie = miniZombie;
        frameCounter = (byte) Greenfoot.getRandomNumber(15);
        stepCounter = 0;
        damageCooldown = 0;
        steerTimer = Greenfoot.getRandomNumber(STEER_INTERVAL);
        flankOffset = (Greenfoot.getRandomNumber(2001) - 1000) / 1000.0 * FLANK_SPREAD;
        soundTimer = Greenfoot.getRandomNumber(50);
        frames = new String[17];
        if(blueZombie) {
            dropsCrate = true;
            for(int i = 0; i < frames.length; i++) {
                frames[i] = "zombie/blue/ani_" + String.format("%02d", i) + ".png";
            }
        } else if(miniZombie) {
            dropsCrate = false;
            for(int i = 0; i < frames.length; i++) {
                frames[i] = "zombie/mini/ani_" + String.format("%02d", i) + ".png";
            }
        } else {
            final int colorIndex = Greenfoot.getRandomNumber(2);
            dropsCrate = Greenfoot.getRandomNumber(5) == 0;
            for(int i = 0; i < frames.length; i++) {
                frames[i] = "zombie/normal_" + colorIndex + "/ani_" + String.format("%02d", i) + ".png";
            }
        }
        if(!miniZombie && movementSpeed >= Player.movementSpeed) {
            movementSpeed *= 0.85;
        }
        speed = movementSpeed;
        idle = SoundUtil.load("zombie/idle.mp3", 12);
        bite = SoundUtil.load("zombie/bite_" + (Greenfoot.getRandomNumber(2) + 1) + ".mp3", 35);
        setImage(frames[frameCounter]);
        currentFrame = frames[frameCounter];
        footstepScale = getImage().getWidth() / (double) BASELINE_BODY_WIDTH;
        LOG.debug("Spawned {} zombie: health={}, strength={}, speed={}, dropsCrate={}",
                blueZombie ? "blue" : "normal", this.health, this.strength, speed, dropsCrate);
    }

    @Override
    protected void addedToWorld(final World world) {
        if(blueZombie) {
            world.addObject(new HealthBar(this, BLUE_BAR_WIDTH, BLUE_BAR_HEIGHT, BLUE_BAR_Y_OFFSET), getX(), getY() - BLUE_BAR_Y_OFFSET);
        }
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    public void act() {
        final Player player = (Player) getWorld().getObjects(Player.class).get(0);
        final Actor target = chooseTarget(player);
        final boolean touchingTarget = intersects(target);
        followTarget(target);
        animate();
        if(touchingTarget && damageCooldown == 0) {
            if(target instanceof Decoy) {
                ((Decoy) target).takeDamage(strength);
            } else {
                player.takeDamage(strength);
            }
            bite.play();
            damageCooldown = DAMAGE_COOLDOWN;
            LOG.trace("Zombie hit {} for {}", target instanceof Decoy ? "decoy" : "player", strength);
        }
        if(damageCooldown > 0) {
            damageCooldown--;
        }
        if(health <= 0) {
            final World world = getWorld();
            pTimer++;
            Player.score++;
            player.displayUpdated = false;
            if(dropsCrate) {
                dropCrate(blueZombie ? 3 : 1);
            } else {
                Bloodstain bloodstain;
                if(miniZombie) {
                    bloodstain = new Bloodstain((byte) 2);
                    bloodstain.getImage().scale(
                            bloodstain.getImage().getWidth() / 2, bloodstain.getImage().getHeight() / 2
                    );
                } else bloodstain = new Bloodstain((byte) 1);
                world.addObject(bloodstain, getX(), getY());
            }
            LOG.debug("Zombie killed, score now {}", Player.score);
            world.removeObject(this);
        }
        Actor bullet;
        try {
            bullet = getOneIntersectingObject(Bullet.class);
        } catch(final IllegalStateException e) {
            LOG.trace("Zombie no longer in world while checking for bullet hit");
            bullet = null;
        }
        if(bullet != null) {
            getWorld().removeObject(bullet);
            takeDamage(Weapon.damage);
        }
        if(DataUtil.soundEnabled()) {
            soundLoop();
        }
        if(speed < Player.movementSpeed * 1.5) {
            speed += SPEED_RAMP_PER_ACT;
        }
    }

    private void animate() {
        currentFrame = frames[frameCounter];
        setImage(currentFrame);
        frameCounter++;
        if(frameCounter == 16) {
            frameCounter = 0;
        }
        stepCounter += speed;
        if(stepCounter >= 37 - speed * 2) {
            getWorld().addObject(new Footstep(getRotation(), 1, Footstep.Origin.zombie, footstepScale), getX(), getY());
            stepCounter = 0;
        }
    }

    private Actor chooseTarget(final Player player) {
        final List<Decoy> decoys = getWorld().getObjects(Decoy.class);
        if(decoys.isEmpty()) {
            return player;
        }
        Decoy nearest = decoys.get(0);
        double best = Double.MAX_VALUE;
        for(final Decoy decoy : decoys) {
            final double d = Math.hypot(decoy.getX() - getX(), decoy.getY() - getY());
            if(d < best) {
                best = d;
                nearest = decoy;
            }
        }
        return nearest;
    }

    private void followTarget(final Actor target) {
        if(steerTimer <= 0) {
            updateHeading(target);
            steerTimer = STEER_INTERVAL;
        } else {
            steerTimer--;
        }
        move((int) speed);
    }

    private void updateHeading(final Actor target) {
        final double[] pursue = pursuitVector(target);
        final double[] separate = separationVector();
        double dx = pursue[0] + SEPARATION_WEIGHT * separate[0];
        double dy = pursue[1] + SEPARATION_WEIGHT * separate[1];
        if(Math.hypot(dx, dy) < 1e-3) {
            dx = pursue[0];
            dy = pursue[1];
        }
        turnTowards(getX() + (int) Math.round(dx * 20), getY() + (int) Math.round(dy * 20));
    }

    private double[] pursuitVector(final Actor target) {
        final double toPlayerX = target.getX() - getX();
        final double toPlayerY = target.getY() - getY();
        final double[] radial = normalise(toPlayerX, toPlayerY);

        final double[] escape = escapeDirection(target);
        final double cornered = escape[2];
        if(cornered <= 0 || Math.hypot(toPlayerX, toPlayerY) < 1) {
            return radial;
        }

        final double currentBearing = Math.atan2(getY() - target.getY(), getX() - target.getX());
        final double targetBearing = Math.atan2(escape[1], escape[0]) + flankOffset;
        final double diff = Math.atan2(Math.sin(targetBearing - currentBearing), Math.cos(targetBearing - currentBearing));

        final double sign = Math.signum(diff);
        final double[] tangent = normalise(sign * -(getY() - target.getY()), sign * (getX() - target.getX()));

        final double dx = radial[0] + cornered * TANGENT_WEIGHT * tangent[0];
        final double dy = radial[1] + cornered * TANGENT_WEIGHT * tangent[1];
        return normalise(dx, dy);
    }

    private double[] escapeDirection(final Actor target) {
        final int w = getWorld().getWidth();
        final int h = getWorld().getHeight();
        final int px = target.getX();
        final int py = target.getY();
        double wx = 0, wy = 0;
        if(px < WALL_MARGIN) {
            wx += (WALL_MARGIN - px) / (double) WALL_MARGIN;
        }
        if(w - px < WALL_MARGIN) {
            wx -= (WALL_MARGIN - (w - px)) / (double) WALL_MARGIN;
        }
        if(py < WALL_MARGIN) {
            wy += (WALL_MARGIN - py) / (double) WALL_MARGIN;
        }
        if(h - py < WALL_MARGIN) {
            wy -= (WALL_MARGIN - (h - py)) / (double) WALL_MARGIN;
        }
        final double mag = Math.hypot(wx, wy);
        if(mag == 0) {
            return new double[] {0, 0, 0};
        }
        return new double[] {wx / mag, wy / mag, Math.min(mag, 1.0)};
    }

    private double[] separationVector() {
        double sx = 0, sy = 0;
        for(final Zombie other : getObjectsInRange(SEPARATION_RADIUS, Zombie.class)) {
            final double ox = getX() - other.getX();
            final double oy = getY() - other.getY();
            final double d = Math.hypot(ox, oy);
            if(d > 0) {
                sx += ox / (d * d);
                sy += oy / (d * d);
            }
        }
        return normalise(sx, sy);
    }

    private double[] normalise(final double x, final double y) {
        final double len = Math.hypot(x, y);
        if(len == 0) {
            return new double[] {0, 0};
        }
        return new double[] {x / len, y / len};
    }

    private void soundLoop() {
        if(soundTimer == 200) {
            if(Greenfoot.getRandomNumber(10) == 0) {
                idle.play();
                soundTimer = 0;
            }
        } else {
            soundTimer++;
        }
    }

    public void takeDamage(final int damage) {
        health -= damage;
        setImage(ImageUtil.tintRed(currentFrame, DAMAGE_TINT));
    }

    private void dropCrate(final int number) {
        for(int i = 0; i < number; i++) {
            final int random = Greenfoot.getRandomNumber(35) - Greenfoot.getRandomNumber(35);
            getWorld().addObject(new Crate(), getX() + random, getY() + random);
        }
    }
}
