package com.team.gardendefense.view.ui;

import com.team.gardendefense.utils.ImageLoader;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Locale;

public final class WalletDisplay {
    private static final Image BAR_IMAGE =
            trimTransparentEdges(ImageLoader.getImage("src/main/resources/assets/images/choicebar2.png"));
    private static final Image MONEY_BAG_IMAGE =
            ImageLoader.getImage("src/main/resources/assets/images/moneybag.png");

    private WalletDisplay() {}

    public static Rectangle draw(Graphics2D g, int coins, int rightX, int y, int height) {
        String amount = "$ " + String.format(Locale.US, "%,d", coins);
        Font font = new Font("Arial", Font.BOLD, Math.max(11, Math.round(height * 0.4f)));
        FontMetrics metrics = g.getFontMetrics(font);
        int textWidth = metrics.stringWidth(amount);
        int textOffset = Math.round(height * 1.05f);
        int paddingRight = Math.round(height * 0.32f);
        int width = Math.max(Math.round(height * 3.65f), textOffset + textWidth + paddingRight);
        int x = rightX - width;

        if (BAR_IMAGE != null) {
            g.drawImage(BAR_IMAGE, x, y, width, height, null);
        }

        int bagWidth = Math.round(height * 0.82f);
        int bagHeight = Math.round(height * 0.76f);
        if (MONEY_BAG_IMAGE != null) {
            g.drawImage(MONEY_BAG_IMAGE, x + Math.round(height * 0.1f),
                    y + (height - bagHeight) / 2, bagWidth, bagHeight, null);
        }

        g.setFont(font);
        g.setColor(new Color(255, 220, 50));
        g.drawString(amount, x + textOffset, y + (height - metrics.getHeight()) / 2 + metrics.getAscent());
        return new Rectangle(x, y, width, height);
    }

    public static int getMoneyBagCenterX(Rectangle bounds) {
        return bounds.x + Math.round(bounds.height * 0.51f);
    }

    private static Image trimTransparentEdges(Image source) {
        if (!(source instanceof BufferedImage)) return source;

        BufferedImage image = (BufferedImage) source;
        int minX = image.getWidth();
        int minY = image.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < minX || maxY < minY) return source;
        return image.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }
}
