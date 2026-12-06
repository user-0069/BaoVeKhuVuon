package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.entity.monster.Monster;
import com.team.gardendefense.system.AudioManager;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.utils.ImageLoader;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;

/** Bom anh đào: trồng xong thì đếm ngược rồi nổ, tiêu diệt mọi zombie trong vùng 3x3. */
public class CherryBomb extends Plant {
    private static final int SWELL_START = 22; // Từ khung hình này bắt đầu phồng lên chuẩn bị nổ

    private int fuseTimer = 0;
    private int blastTimer = 0;
    private boolean exploded = false;

    public CherryBomb(int col, int row) {
        super(col, row, Constants.HP_CHERRYBOMB, "CherryBomb.png");
        setAnimation("CherryBomb.reanim");
    }

    @Override
    public int getCost() {
        return Constants.COST_CHERRYBOMB;
    }

    /** Bom luôn nổ đúng giờ nên zombie không cắn chết được. */
    @Override
    public void takeDamage(int amount) {
    }

    @Override
    public void update(GameManager gm) {
        if (!exploded) {
            fuseTimer++;
            if (fuseTimer >= Constants.DELAY_CHERRYBOMB) {
                explode(gm);
            }
        } else {
            blastTimer++;
            if (blastTimer >= Constants.BOOM_DISPLAY_TIME) {
                health = 0; // Hiệu ứng nổ xong thì xóa cây
            }
        }
    }

    private void explode(GameManager gm) {
        exploded = true;
        AudioManager.getInstance().playCherryBombSound();
        for (Monster zombie : gm.getZombies()) {
            if (isInRange(zombie, Constants.RANGE_CHERRYBOMB)) {
                zombie.takeDamage(Constants.DMG_CHERRYBOMB);
            }
        }
    }

    @Override
    protected String animationClip() {
        return fuseTimer >= SWELL_START ? "explode" : "idle";
    }

    @Override
    protected double animationTime() {
        return fuseTimer >= SWELL_START ? fuseTimer - SWELL_START : animationTicks;
    }

    @Override
    public void draw(Graphics2D g) {
        if (!exploded) {
            if (animation != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                animation.draw(g2, x, y + 5, 0.80f, animationClip(), animationTime(), animationTicks, false);
                g2.dispose();
            } else {
                super.draw(g);
            }
            return;
        }
        drawExplosion(g);
    }

    /** Vòng lửa cam lớn dần và mờ đi, ở giữa là chữ BOOM. */
    private void drawExplosion(Graphics2D g) {
        float progress = blastTimer / (float) Constants.BOOM_DISPLAY_TIME;
        float alpha = Math.max(0f, 1f - progress);
        int cx = x + Constants.TILE_SIZE / 2;
        int cy = y + Constants.TILE_SIZE / 2;
        int radius = (int) (Constants.TILE_SIZE * 1.8f * (0.35f + 0.65f * progress));
        int innerRadius = radius * 2 / 3;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setColor(new Color(255, 69, 0, 180));
        g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g2.setColor(new Color(255, 215, 0, 230));
        g2.fillOval(cx - innerRadius, cy - innerRadius, innerRadius * 2, innerRadius * 2);

        Image boom = ImageLoader.getImage("src/main/resources/assets/images/Boom.png");
        if (boom != null) {
            int boomSize = (int) (Constants.TILE_SIZE * 2.2f);
            g2.drawImage(boom, cx - boomSize / 2, cy - boomSize / 2, boomSize, boomSize, null);
        }
        g2.dispose();
    }
}
