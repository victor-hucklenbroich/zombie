package de.victorhucklenbroich.zombie.weapons;

public final class ShotgunBullet extends Bullet {
    private static final byte range = 0xC;
    private byte distanceTravelled;
    
    public ShotgunBullet(final int direction, final int speed) {
        super(direction, speed);
        this.distanceTravelled = 0;
        setImage("player/shotgun/bullet.png");
    }
    
    @Override
    public void act() {
        super.act();
        if(distanceTravelled >= range) {
            try {
                getWorld().removeObject(this);
            }
            catch(final NullPointerException e) {
                distanceTravelled++;
            }
        }
        distanceTravelled++;
    }
}
