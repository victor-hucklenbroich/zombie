package de.victorhucklenbroich.zombie.ui;

import greenfoot.*;

public class Message extends UIElement {
    public static String drawMessage = "";
    private static boolean msgChanged = false;
    private static int msgTimer = 0;

    public Message(final String message) {
        super("");
        drawMessage = message;
        setImage(new GreenfootImage(1000, 100));
        updateImage();
    }

    public void act() {
        updateImage();
        if(msgChanged) {
            if(msgTimer == 150) {
                setMsg("");
                msgTimer = 0;
                msgChanged = false;
            } else {
                msgTimer++;
            }
        }
    }

    public static void setMsg(final String message) {
        drawMessage = message;
        msgChanged = true;
    }

    private void updateImage() {
        final GreenfootImage messageImage = getImage();
        messageImage.clear();
        messageImage.setColor(Color.BLUE);
        messageImage.setFont(new Font("Helvetica", false, false, 60));
        messageImage.drawString(drawMessage, 30, 50);
    }
}
