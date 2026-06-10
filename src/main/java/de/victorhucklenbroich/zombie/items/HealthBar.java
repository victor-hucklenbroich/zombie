package de.victorhucklenbroich.zombie.items;

import de.victorhucklenbroich.zombie.actors.Damageable;
import greenfoot.*;

public final class HealthBar extends Actor {
    private final Actor owner;
    private final Damageable stats;
    private final int barWidth, barHeight, yOffset;

    public <T extends Actor & Damageable> HealthBar(final T owner, final int barWidth, final int barHeight, final int yOffset) {
        this.owner = owner;
        this.stats = owner;
        this.barWidth = barWidth;
        this.barHeight = barHeight;
        this.yOffset = yOffset;
        render();
    }

    public void act() {
        if(owner.getWorld() == null) {
            getWorld().removeObject(this);
            return;
        }
        setLocation(owner.getX(), owner.getY() - yOffset);
        render();
    }

    private void render() {
        final GreenfootImage image = new GreenfootImage(barWidth + 2, barHeight + 2);
        final double pct = Math.max(0, stats.getHealth()) / (double) stats.getMaxHealth();
        image.setColor(Color.BLACK);
        image.fillRect(0, 0, barWidth + 2, barHeight + 2);
        image.setColor(Color.RED);
        image.fillRect(1, 1, barWidth, barHeight);
        image.setColor(Color.GREEN);
        image.fillRect(1, 1, (int) Math.round(barWidth * pct), barHeight);
        setImage(image);
    }
}
