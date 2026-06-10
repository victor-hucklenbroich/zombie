package de.victorhucklenbroich.zombie.weapons;

public final class PistolBullet extends Bullet {
    public PistolBullet(final int direction, final int speed) {
        super(direction, speed);
        setImage("player/pistol/bullet.png");
    }
    
    @Override
    public void act() {
        super.act();
    }
}
