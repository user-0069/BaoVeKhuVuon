package com.team.gardendefense.model.entity.projectile;

import com.team.gardendefense.utils.ImageLoader;

import java.awt.Rectangle;

/** Cục đá do ShooterZombie ném vào cây. */
public class ZombieBone extends Projectile {

    public ZombieBone(float startX, float startY, float targetX, float targetY, int damage, float speed) {
        super(startX, startY, targetX, targetY, damage, speed);
        this.image = ImageLoader.getImage("src/main/resources/assets/reanim/Zombie_hand_rock2.png");
    }

    @Override
    public boolean isEnemy() {
        return true;
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x - 6, (int) y - 4, 12, 8);
    }
}
