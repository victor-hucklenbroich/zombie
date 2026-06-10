package de.victorhucklenbroich.zombie.weapons;

import de.victorhucklenbroich.zombie.actors.Decoy;
import de.victorhucklenbroich.zombie.actors.Player;
import de.victorhucklenbroich.zombie.actors.Zombie;
import de.victorhucklenbroich.zombie.items.Explosion;
import de.victorhucklenbroich.zombie.util.ImageUtil;
import de.victorhucklenbroich.zombie.util.SoundUtil;
import greenfoot.*;

import java.util.List;

public final class Grenade extends Actor {
    private static final String SPRITE = "items/grenade/grenade.png";
    private static final int FUSE = 90;
    private static final int BLAST_RADIUS = 160;
    private static final int DAMAGE = 60;
    private static final int FLASH_TINT = 120;

    private static final double THROW_SPEED = 25.0;
    private static final double FRICTION = 0.90;
    private static final double BOUNCE = 0.6;

    private int fuse = FUSE;
    private int blinkTimer = 0;
    private boolean tinted = false;
    private double x, y, vx, vy;
    private final GreenfootSound explosion;

    public Grenade(final int rotation) {
        setImage(SPRITE);
        explosion = SoundUtil.load("weapons/grenade.mp3", 50);
        final double rad = Math.toRadians(rotation);
        vx = Math.cos(rad) * THROW_SPEED;
        vy = Math.sin(rad) * THROW_SPEED;
    }

    @Override
    protected void addedToWorld(final World world) {
        x = getX();
        y = getY();
    }

    public void act() {
        fuse--;
        travel();
        blink();
        if(fuse <= 0) {
            explode();
        }
    }

    private void travel() {
        x += vx;
        y += vy;
        bounceOffWalls();
        setLocation((int) Math.round(x), (int) Math.round(y));
        bounceOffEntities();
        vx *= FRICTION;
        vy *= FRICTION;
    }

    private void bounceOffWalls() {
        final int w = getWorld().getWidth();
        final int h = getWorld().getHeight();
        if(x < 0) {
            x = 0;
            vx = -vx * BOUNCE;
        } else if(x > w - 1) {
            x = w - 1;
            vx = -vx * BOUNCE;
        }
        if(y < 0) {
            y = 0;
            vy = -vy * BOUNCE;
        } else if(y > h - 1) {
            y = h - 1;
            vy = -vy * BOUNCE;
        }
    }

    private void bounceOffEntities() {
        Actor hit = getOneIntersectingObject(Zombie.class);
        if(hit == null) {
            hit = getOneIntersectingObject(Decoy.class);
        }
        if(hit == null) {
            return;
        }
        double dx = x - hit.getX();
        double dy = y - hit.getY();
        double len = Math.hypot(dx, dy);
        if(len < 1) {
            dx = -vx;
            dy = -vy;
            len = Math.max(1, Math.hypot(dx, dy));
        }
        final double speed = Math.hypot(vx, vy) * BOUNCE;
        vx = dx / len * speed;
        vy = dy / len * speed;
        x += vx;
        y += vy;
        setLocation((int) Math.round(x), (int) Math.round(y));
    }

    private void blink() {
        final int interval = Math.max(2, fuse / 6);
        blinkTimer++;
        if(blinkTimer >= interval) {
            tinted = !tinted;
            setImage(tinted ? ImageUtil.tintRed(SPRITE, FLASH_TINT) : new GreenfootImage(SPRITE));
            blinkTimer = 0;
        }
    }

    private void explode() {
        explosion.play();
        final World world = getWorld();
        for(final Zombie zombie : world.getObjects(Zombie.class)) {
            if(inRange(zombie)) {
                zombie.takeDamage(DAMAGE);
            }
        }
        for(final Decoy decoy : world.getObjects(Decoy.class)) {
            if(inRange(decoy)) {
                decoy.takeDamage(DAMAGE);
            }
        }
        final List<Player> players = world.getObjects(Player.class);
        if(!players.isEmpty() && inRange(players.get(0))) {
            players.get(0).takeDamage(DAMAGE);
        }
        world.addObject(new Explosion(), getX(), getY());
        world.removeObject(this);
    }

    private boolean inRange(final Actor actor) {
        return Math.hypot(actor.getX() - getX(), actor.getY() - getY()) <= BLAST_RADIUS;
    }
}
