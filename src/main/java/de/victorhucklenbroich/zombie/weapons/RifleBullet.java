package de.victorhucklenbroich.zombie.weapons;

public final class RifleBullet extends Bullet {
    public RifleBullet(final int direction, final int speed) {
        super(direction, speed);
        setImage("player/rifle/bullet.png");
    }
    
    @Override
    public void act() {
        super.act();
    }    
}
