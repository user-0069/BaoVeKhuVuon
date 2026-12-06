package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.utils.ImageLoader;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;

/** Hoa hướng dương: cứ mỗi RATE_SUNFLOWER khung hình lại tạo thêm nắng cho người chơi. */
public class Sunflower extends Plant {
    private static final int SUN_POP_DURATION = 35;
    private static final int GLOW_DURATION = 50; // Phát sáng 50 khung hình trước khi ra nắng
    private static final Image SUN_IMAGE = ImageLoader.getImage("src/main/resources/assets/images/sunflower_sun.png");

    private int sunTimer = 0;
    private int sunPopTimer = 0;

    public Sunflower(int col, int row) {
        super(col, row, Constants.HP_SUNFLOWER, "Sunflower_full.png");
        setAnimation("SunFlower.reanim");
    }

    @Override
    public int getCost() {
        return Constants.COST_SUNFLOWER;
    }

    @Override
    public void update(GameManager gm) {
        sunTimer++;
        if (sunPopTimer > 0) {
            sunPopTimer--;
        }
        if (sunTimer >= Constants.RATE_SUNFLOWER) {
            gm.addSun(Constants.AMOUNT_SUNFLOWER);
            sunTimer = 0;
            sunPopTimer = SUN_POP_DURATION;
        }
    }

    @Override
    public void draw(Graphics2D g) {
        int glowStart = Constants.RATE_SUNFLOWER - GLOW_DURATION;
        if (sunTimer >= glowStart) {
            drawGlow(g, (sunTimer - glowStart) / (float) GLOW_DURATION);
        }
        drawPlantImage(g, Constants.TILE_SIZE, true);
        if (sunPopTimer > 0) {
            drawRisingSun(g, 1.0f - sunPopTimer / (float) SUN_POP_DURATION);
        }
    }

    /** Vầng sáng vàng to dần rồi nhỏ lại ngay trước khi ra nắng. */
    private void drawGlow(Graphics2D g, float progress) {
        float pulse = (float) Math.sin(progress * Math.PI);
        int cx = x + Constants.TILE_SIZE / 2;
        int cy = y + Constants.TILE_SIZE / 2 - 4;
        int size = (int) (Constants.TILE_SIZE * (0.85f + 0.25f * pulse));
        g.setColor(new Color(255, 220, 50, (int) (pulse * 105)));
        g.fillOval(cx - size / 2, cy - size / 2, size, size);
    }

    /** Mặt trời nhỏ bay lên khỏi bông hoa rồi mờ dần. */
    private void drawRisingSun(Graphics2D g, float progress) {
        int sunSize = (int) (18 + Math.sin(progress * Math.PI) * 4);
        int sunX = x + (Constants.TILE_SIZE - sunSize) / 2;
        int sunY = (int) (y + 14 - progress * 24);
        float alpha = progress < 0.8f ? 1.0f : (1.0f - progress) / 0.2f;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        g2.setColor(new Color(255, 235, 100, 160));
        g2.fillOval(sunX - 3, sunY - 3, sunSize + 6, sunSize + 6);
        if (SUN_IMAGE != null) {
            g2.drawImage(SUN_IMAGE, sunX, sunY, sunSize, sunSize, null);
        } else {
            g2.setColor(new Color(255, 215, 0));
            g2.fillOval(sunX, sunY, sunSize, sunSize);
        }
        g2.dispose();
    }
}
