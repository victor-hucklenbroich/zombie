package de.victorhucklenbroich.zombie.ui;

import de.victorhucklenbroich.zombie.util.DataUtil;
import greenfoot.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Coins extends UIElement {
    private static final Logger LOG = LoggerFactory.getLogger(Coins.class);

    public static int amount;

    public Coins() {
        super("");
        amount = DataUtil.progress.getInt("coins");
        setImage("ui/coins.png");
    }

    public void act() {
        updateImage();
    }

    private void updateImage() {
        final GreenfootImage coinImage = getImage();
        coinImage.setColor(Color.WHITE);
        coinImage.setFont(new Font("Helvetica", false, false, 45));
        coinImage.drawString("" + amount, 75, 50);
    }

    public static void setCoins(final int updatedAmount) {
        amount = updatedAmount;
        DataUtil.progress.put("coins", amount);
        DataUtil.updateProgress();
        LOG.debug("Coins updated to {}", amount);
    }
}
