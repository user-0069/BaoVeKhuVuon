package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.entity.coin.CoinType;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.utils.ImageLoader;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.util.Random;

/** Hoa cúc vàng: cứ 24 giây nhả 1 đồng xu (85% xu bạc, 15% xu vàng). */
public class Marigold extends Plant {
    private static final Random random = new Random();

    private int timer = 0;
    private Image petalsImg;
    private Image headImg;

    public Marigold(int col, int row) {
        super(col, row, Constants.HP_MARIGOLD, null);
        this.petalsImg = ImageLoader.getImage("src/main/resources/assets/reanim/Marigold_petals.png");
        this.headImg = ImageLoader.getImage("src/main/resources/assets/reanim/Marigold_head.png");
        setAnimation("Marigold.reanim");
    }

    @Override
    public int getCost() {
        return Constants.COST_MARIGOLD;
    }

    @Override
    public void update(GameManager gm) {
        timer++;
        if (timer >= Constants.RATE_MARIGOLD) {
            timer = 0;
            produceCoin(gm);
        }
    }

    private void produceCoin(GameManager gm) {
        // 85% Xu Bạc, 15% Xu Vàng
        CoinType type = (random.nextFloat() < 0.15f) ? CoinType.GOLD : CoinType.SILVER;
        gm.spawnCoin(x + Constants.TILE_SIZE / 2.0f, y + Constants.TILE_SIZE / 2.0f, type);
    }

    @Override
    public void draw(Graphics2D g) {
        int cx = x + 4;
        int cy = y + 4;
        int size = Constants.TILE_SIZE - 8;

        // Phát sáng nhẹ trong 1,5 giây trước khi nhả xu
        if (timer > Constants.RATE_MARIGOLD - 90) {
            float progress = (timer - (Constants.RATE_MARIGOLD - 90)) / 90.0f;
            float pulse = (float) Math.sin(progress * Math.PI);
            int glowSize = (int)(Constants.TILE_SIZE * (0.8f + 0.2f * pulse));
            g.setColor(new Color(255, 220, 80, (int)(pulse * 90)));
            g.fillOval(x + (Constants.TILE_SIZE - glowSize) / 2, y + (Constants.TILE_SIZE - glowSize) / 2, glowSize, glowSize);
        }

        if (animation != null) {
            drawPlantImage(g, Constants.TILE_SIZE);
        } else if (petalsImg != null && headImg != null) {
            g.drawImage(petalsImg, cx, cy, size, size, null);
            g.drawImage(headImg, cx + 8, cy + 8, size - 16, size - 16, null);
        } else {
            // Fallback vẽ bông hoa cúc vàng
            g.setColor(new Color(255, 200, 0));
            g.fillOval(cx, cy, size, size);
            g.setColor(new Color(255, 255, 255));
            g.fillOval(cx + 10, cy + 10, size - 20, size - 20);
        }
    }
}

