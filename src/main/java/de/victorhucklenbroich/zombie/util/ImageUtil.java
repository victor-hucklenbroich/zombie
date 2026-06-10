package de.victorhucklenbroich.zombie.util;

import greenfoot.Color;
import greenfoot.GreenfootImage;

public final class ImageUtil {

    private ImageUtil() {
    }

    public static GreenfootImage tintRed(final String framePath, final int amount) {
        final GreenfootImage image = new GreenfootImage(framePath);
        for(int x = 0; x < image.getWidth(); x++) {
            for(int y = 0; y < image.getHeight(); y++) {
                final Color pixel = image.getColorAt(x, y);
                if(pixel.getAlpha() == 0) {
                    continue;
                }
                final int red = Math.min(255, pixel.getRed() + amount);
                image.setColorAt(x, y, new Color(red, pixel.getGreen(), pixel.getBlue(), pixel.getAlpha()));
            }
        }
        return image;
    }

    public static GreenfootImage invert(final String framePath) {
        final GreenfootImage image = new GreenfootImage(framePath);
        for(int x = 0; x < image.getWidth(); x++) {
            for(int y = 0; y < image.getHeight(); y++) {
                final Color pixel = image.getColorAt(x, y);
                if(pixel.getAlpha() == 0) {
                    continue;
                }
                image.setColorAt(x, y, new Color(255 - pixel.getRed(), 255 - pixel.getGreen(), 255 - pixel.getBlue(), pixel.getAlpha()));
            }
        }
        return image;
    }

    public static GreenfootImage greyTint(final String framePath, final int amount) {
        final GreenfootImage image = new GreenfootImage(framePath);
        for(int x = 0; x < image.getWidth(); x++) {
            for(int y = 0; y < image.getHeight(); y++) {
                final Color pixel = image.getColorAt(x, y);
                if(pixel.getAlpha() == 0) {
                    continue;
                }
                final int r = Math.max(0, pixel.getRed() - amount);
                final int g = Math.max(0, pixel.getGreen() - amount);
                final int b = Math.max(0, pixel.getBlue() - amount);
                image.setColorAt(x, y, new Color(r, g, b, pixel.getAlpha()));
            }
        }
        return image;
    }
}
