package de.victorhucklenbroich.zombie.util;

import greenfoot.GreenfootSound;

public final class SoundUtil {

    private SoundUtil() {
    }

    public static GreenfootSound load(final String path, final int baseVolume) {
        final GreenfootSound sound = new GreenfootSound(path);
        sound.setVolume(baseVolume * DataUtil.volume() / 100);
        return sound;
    }
}
