package com.team.gardendefense.model.entity.projectile;

import com.team.gardendefense.utils.ImageLoader;

import java.awt.Rectangle;

/** Đạn đậu do cây bắn ra. Đạn băng (freeze) làm chậm zombie. */
public class Pea extends Projectile {
    private final boolean freeze;

    public Pea(float startX, float startY, float targetX, float targetY, int damage, float speed, boolean freeze) {
        super(startX, startY, targetX, targetY, damage, speed);
        this.freeze = freeze;
        if (freeze) {
            this.image = ImageLoader.getImage("src/main/resources/assets/images/ProjectileSnowPea.png");
        } else {
            this.image = ImageLoader.getImage("src/main/resources/assets/images/ProjectilePea.png");
        }
    }

    @Override
    public boolean isEnemy() {
        return false;
    }

    @Override
    public boolean isFreeze() {
        return freeze;
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x - 8, (int) y - 8, 16, 16);
    }
}
