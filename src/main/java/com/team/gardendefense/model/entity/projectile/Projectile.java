package com.team.gardendefense.model.entity.projectile;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;

/**
 * Lớp cha của mọi viên đạn. Đạn bay thẳng từ điểm xuất phát về phía mục tiêu
 * với tốc độ không đổi. Lớp con cho biết đạn là của ai và vùng va chạm.
 */
public abstract class Projectile {
    private static final int DRAW_SIZE = 24;

    protected float x, y;
    protected Image image;
    private final int damage;
    private final float vx, vy;
    private boolean active = true;

    public Projectile(float startX, float startY, float targetX, float targetY, int damage, float speed) {
        this.x = startX;
        this.y = startY;
        this.damage = damage;

        float dx = targetX - startX;
        float dy = targetY - startY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance == 0) {
            distance = 1;
        }
        this.vx = dx / distance * speed;
        this.vy = dy / distance * speed;
    }

    /** true nếu là đạn của zombie (bắn vào cây), false nếu là đạn của cây. */
    public abstract boolean isEnemy();

    public abstract Rectangle getBounds();

    /** Đạn có làm chậm zombie hay không. Mặc định là không. */
    public boolean isFreeze() {
        return false;
    }

    public void move() {
        x += vx;
        y += vy;
    }

    /** Gọi khi đạn trúng mục tiêu: đạn biến mất. */
    public void hit() {
        active = false;
    }

    public void draw(Graphics2D g) {
        if (image != null) {
            g.drawImage(image, (int) x - DRAW_SIZE / 2, (int) y - DRAW_SIZE / 2, DRAW_SIZE, DRAW_SIZE, null);
        }
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public int getDamage() { return damage; }
    public boolean isActive() { return active; }
}
