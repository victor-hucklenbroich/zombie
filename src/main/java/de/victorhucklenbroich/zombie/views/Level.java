package de.victorhucklenbroich.zombie.views;

import de.victorhucklenbroich.zombie.actors.Decoy;
import de.victorhucklenbroich.zombie.actors.Player;
import de.victorhucklenbroich.zombie.actors.Zombie;
import de.victorhucklenbroich.zombie.items.Crate;
import de.victorhucklenbroich.zombie.items.Explosion;
import de.victorhucklenbroich.zombie.items.FadingObject;
import de.victorhucklenbroich.zombie.items.HealthBar;
import de.victorhucklenbroich.zombie.ui.FPSLabel;
import de.victorhucklenbroich.zombie.ui.Message;
import de.victorhucklenbroich.zombie.ui.Text;
import de.victorhucklenbroich.zombie.ui.UIElement;
import de.victorhucklenbroich.zombie.util.DataUtil;
import de.victorhucklenbroich.zombie.util.SoundUtil;
import de.victorhucklenbroich.zombie.weapons.Bullet;
import de.victorhucklenbroich.zombie.weapons.Grenade;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Level extends World {
    private static final Logger LOG = LoggerFactory.getLogger(Level.class);

    public static int wave;

    private boolean init = false;
    private int graceTimer;
    private int zombieTimer, entitiesAdded;
    private int zombieHealth, zombieStrength, zombieCount;
    private double zombieSpeed;
    private final GreenfootSound incoming, cleared;

    public Level() {
        super(1440, 750, 1);
        setPaintOrder(String.class, UIElement.class, HealthBar.class, Explosion.class, Zombie.class, Player.class, Decoy.class, Bullet.class, Crate.class, Grenade.class, FadingObject.class);
        Greenfoot.setSpeed(45);
        wave = 1;
        graceTimer = 175;
        zombieTimer = 0;
        entitiesAdded = 0;
        zombieHealth = 10;
        zombieStrength = 10;
        zombieCount = 10;
        zombieSpeed = 1.0;
        Zombie.pTimer = 0;
        incoming = SoundUtil.load("zombie/spawn.mp3", 50);
        cleared = SoundUtil.load("zombie/clear.mp3", 50);
        if(!init) {
            setBackground("backgrounds/level.png");
            if(DataUtil.showFPS()) {
                addObject(new FPSLabel(), 40, 10);
            }
            addObject(new UIElement("ui/hud"), 1315, 375);
            addObject(new UIElement("ui/forest"), 720, 375);
            addObject(new Message(""), 965, 190);
            addObject(new Text("wave"), 1350, 37);
            addObject(new Text("health"), 1390, 600);
            addObject(new Text("ammo"), 1345, 665);
            addObject(new Text("score"), 1310, 725);
            addObject(new Player(), Greenfoot.getRandomNumber(1040) + 200, Greenfoot.getRandomNumber(350) + 200);
            LOG.info("Level initialised");
        }
    }

    public void act() {
        if(init && getObjects(Zombie.class).isEmpty() && entitiesAdded == zombieCount - zombieCount / 2) {
            init = false;
            Message.setMsg("Wave cleared.");
            if(DataUtil.soundEnabled()) {
                cleared.play();
            }
            LOG.info("Wave {} cleared", wave);
            wave++;
            graceTimer = 1;
            zombieStrength++;
            zombieCount++;
            zombieSpeed += 0.1;
            zombieHealth += 5;
        }
        if(graceTimer == 250) {
            newWave(zombieHealth, zombieStrength, zombieSpeed, zombieCount);
        } else if(graceTimer >= 1) {
            graceTimer++;
        }
        if(init && zombieTimer == 65 && entitiesAdded < zombieCount - zombieCount / 2) {
            if(wave > 1 && Greenfoot.getRandomNumber(20) == 0) {
                spawnMiniZombie(getRandomEdge());
            }
            spawnNormalZombie(getPlayerAdjacentEdge());
            entitiesAdded++;
            zombieTimer = 0;
        } else {
            zombieTimer++;
        }
    }

    public void newWave(final int zombieHealth, final int zombieStrength, final double zombieSpeed, final int zombieCount) {
        if(!init) {
            if(DataUtil.soundEnabled()) {
                incoming.play();
            }
            Message.setMsg("Wave " + wave + " incoming..");
            LOG.info("Spawning wave {}: health={}, strength={}, speed={}",
                    wave, zombieHealth, zombieStrength, zombieSpeed);
            entitiesAdded = 0;
            zombieTimer = 0;
            for(int i = 0; i < zombieCount; i++) {
                spawnNormalZombie(getRandomEdge());
            }
            if((wave % 2) == 0) {
                LOG.info("Even wave {}: spawning mini zombie(s)", wave);
                spawnMiniZombie(getRandomEdge());
                if(wave > 4) {
                    spawnMiniZombie(getRandomEdge());
                }
            }
            if(wave % 5 == 0) {
                LOG.info("Boss wave {}: spawning blue zombie", wave);
                for(int i = 0; i < wave / 5; i++) {
                    spawnBlueZombie(getRandomEdge());
                }
                spawnMiniZombie(getRandomEdge());
                if(wave > 5) {
                    spawnMiniZombie(getRandomEdge());
                }
            }
            init = true;
        }
    }

    private void spawnNormalZombie(final int[] loc) {
        addObject(new Zombie(zombieHealth, zombieStrength, zombieSpeed, false, false), loc[0], loc[1]);
    }

    private void spawnMiniZombie(final int[] loc) {
        addObject(new Zombie(zombieHealth / 2, zombieStrength, Player.movementSpeed * 1.3, false, true), loc[0], loc[1]);
    }

    private void spawnBlueZombie(final int[] loc) {
        addObject(new Zombie(zombieHealth * 3, zombieStrength * 2, zombieSpeed, true, false), loc[0], loc[1]);
    }

    private int[] getRandomEdge() {
        final int edge = Greenfoot.getRandomNumber(4);
        switch(edge) {
            case 0:
                return new int[]{0, Greenfoot.getRandomNumber(750)};
            case 1:
                return new int[]{Greenfoot.getRandomNumber(1440), 0};
            case 2:
                return new int[]{1440, Greenfoot.getRandomNumber(750)};
            case 3:
                return new int[]{Greenfoot.getRandomNumber(1440), 750};
            default:
                return new int[]{0, Greenfoot.getRandomNumber(750)};
        }
    }

    private int[] getPlayerAdjacentEdge() {
        final Player player = (Player) getObjects(Player.class).get(0);
        final int x = player.getX();
        final int y = player.getY();
        final int[] output = new int[2];
        if(x <= 720 && y <= 375) {
            if(x > y) {
                output[0] = x;
                output[1] = 0;
            } else {
                output[0] = 0;
                output[1] = y;
            }
        } else if(x >= 720 && y <= 375) {
            if(x - 720 > y) {
                output[0] = x;
                output[1] = 0;
            } else {
                output[0] = 1440;
                output[1] = y;
            }
        } else if(x <= 720 && y >= 375) {
            if(x > y - 375) {
                output[0] = x;
                output[1] = 750;
            } else {
                output[0] = 0;
                output[1] = y;
            }
        } else if(x >= 720 && y >= 375) {
            if(x > y) {
                output[0] = x;
                output[1] = 750;
            } else {
                output[0] = 1440;
                output[1] = y;
            }
        }
        return output;
    }
}
