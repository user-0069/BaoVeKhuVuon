package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.entity.monster.Monster;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.utils.ImageLoader;
import com.team.gardendefense.view.renderer.Reanim;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;

public abstract class Plant {
    public static final int DIR_UP = 0;
    public static final int DIR_RIGHT = 1;
    public static final int DIR_DOWN = 2;
    public static final int DIR_LEFT = 3;

    protected int x, y;
    protected int health;
    protected int maxHealth;
    protected Image image;
    protected int direction = DIR_RIGHT;
    protected Reanim animation;
    protected double animationTicks;
    protected int actionTicksRemaining;
    protected int actionDuration;

    public Plant(int col, int row, int maxHealth, String imageName) {
        this.x = col * Constants.TILE_SIZE;
        this.y = row * Constants.TILE_SIZE;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        if (imageName != null) {
            this.image = ImageLoader.getImage("src/main/resources/assets/images/" + imageName);
        }
    }

    // Mỗi loại cây tự quyết định mình làm gì trong một khung hình (đa hình)
    public abstract void update(GameManager gm);

    // Mỗi loại cây tự trả về giá của mình
    public abstract int getCost();

    public int getX() { return x; }
    public int getY() { return y; }

    public void setDirection(int direction) {
        if (direction >= DIR_UP && direction <= DIR_LEFT) {
            this.direction = direction;
        }
    }

    public int getCol() { return x / Constants.TILE_SIZE; }
    public int getRow() { return y / Constants.TILE_SIZE; }
    public void advanceAnimation() {
        animationTicks++;
        if (actionTicksRemaining > 0) actionTicksRemaining--;
    }

    protected void setAnimation(String fileName) {
        animation = Reanim.load(fileName);
    }

    protected void playAction(String clip) {
        actionDuration = animation == null ? 18 : animation.durationTicks(clip);
        actionTicksRemaining = actionDuration;
    }

    protected String animationClip() {
        return actionTicksRemaining > 0 ? "shoot" : "idle";
    }

    protected double animationTime() {
        return actionTicksRemaining > 0 ? actionDuration - actionTicksRemaining : animationTicks;
    }

    public void draw(Graphics2D g) {
        drawPlantImage(g, Constants.TILE_SIZE);
    }

    protected void drawPlantImage(Graphics2D g, int size) {
        drawPlantImage(g, size, true);
    }

    protected void drawPlantImage(Graphics2D g, int size, boolean useAnimation) {
        int cx = x + Constants.TILE_SIZE / 2;
        int cy = y + Constants.TILE_SIZE / 2;

        if (useAnimation && animation != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            turnToDirection(g2, cx, cy);
            // Thu nhỏ và dịch lên để gốc cây nằm cùng đường đáy với zombie (y + 57)
            boolean rendered = animation.draw(g2, x - 2, y - 8, 0.85f,
                    animationClip(), animationTime(), animationTicks, false);
            g2.dispose();
            if (rendered) {
                return;
            }
        }
        if (image == null) {
            return;
        }

        // Cây không có file hoạt ảnh: vẽ ảnh tĩnh, lắc nhẹ và phồng lên khi bắn
        int drawSize = Math.min(size, Constants.TILE_SIZE - 10);
        int drawX = x + (Constants.TILE_SIZE - drawSize) / 2;
        int drawY = y + Constants.TILE_SIZE - drawSize - 7;
        int rootY = y + 57;

        double sway = Math.sin(animationTicks * 0.045 + x) * 0.035;
        double shootScale = 1.0;
        if (actionTicksRemaining > 0) {
            double progress = (actionDuration - actionTicksRemaining) / (double) actionDuration;
            shootScale = 1.0 + 0.08 * Math.sin(progress * Math.PI);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(sway, cx, rootY);
        g2.translate(cx, rootY);
        g2.scale(shootScale, 2.0 - shootScale);
        g2.translate(-cx, -rootY);
        turnToDirection(g2, cx, cy);
        g2.drawImage(image, drawX, drawY, drawSize, drawSize, null);
        g2.dispose();
    }

    /** Xoay hoặc lật hình vẽ theo hướng cây đang nhìn (ảnh gốc nhìn sang phải). */
    private void turnToDirection(Graphics2D g2, int cx, int cy) {
        if (direction == DIR_UP) {
            g2.rotate(-Math.PI / 2, cx, cy);
        } else if (direction == DIR_DOWN) {
            g2.rotate(Math.PI / 2, cx, cy);
        } else if (direction == DIR_LEFT) {
            g2.translate(2.0 * cx, 0);
            g2.scale(-1, 1);
        }
    }

    /** Kiểm tra zombie có nằm trong vùng vuông bán kính rangeInTiles ô quanh cây không. */
    protected boolean isInRange(Monster zombie, float rangeInTiles) {
        float limit = Constants.TILE_SIZE * rangeInTiles;
        return Math.abs(zombie.getX() - x) <= limit && Math.abs(zombie.getY() - y) <= limit;
    }

    /** Vẽ thanh máu phía trên cây khi cây đã bị mất máu. */
    public void drawHealthBar(Graphics2D g) {
        if (health < maxHealth) {
            g.setColor(Color.GREEN);
            g.fillRect(x + 10, y - 5, (Constants.TILE_SIZE - 20) * health / maxHealth, 4);
        }
    }

    public void takeDamage(int amount) { health -= amount; }
    public boolean isDead() { return health <= 0; }
    public Rectangle getBounds() { return new Rectangle(x, y, Constants.TILE_SIZE, Constants.TILE_SIZE); }

    public int getRefundAmount(boolean isGoldenShovel) {
        if (!isGoldenShovel) return 0;
        return getCost() / 2;
    }
}
