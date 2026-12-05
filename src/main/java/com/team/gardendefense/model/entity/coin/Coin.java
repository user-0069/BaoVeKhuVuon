package com.team.gardendefense.model.entity.coin;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.system.WalletManager;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.utils.ImageLoader;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.Random;

/**
 * Đồng xu rơi trên sân. Khi mới rơi thì nảy lên, sau đó nằm yên 6 giây chờ nhặt
 * (2 giây cuối nhấp nháy). Khi được nhặt thì bay về ví tiền ở góc màn hình.
 */
public class Coin {
    private enum State { SPAWNING, IDLE, COLLECTING }

    private static final Random random = new Random();

    private float x, y;
    private final CoinType type;
    private State state = State.SPAWNING;

    // Vật lý nảy parabol
    private float vx, vy;
    private float groundY;
    private boolean hasBounced = false;

    private int lifeTimer = 0;

    // Thu nhỏ và bay về UI
    private float targetUIX, targetUIY;
    private float scale = 1.0f;
    private boolean dead = false;

    private final int baseSize;
    private Image sprite;
    private static Image glowImg;

    public Coin(float startX, float startY, CoinType type) {
        this.x = startX;
        this.y = startY;
        this.type = type;
        this.groundY = startY + random.nextInt(25) - 10;
        
        // Vận tốc nảy parabol
        this.vx = (random.nextFloat() * 4.0f) - 2.0f; // Văng sang trái/phải ngẫu nhiên
        this.vy = -7.0f - random.nextFloat() * 2.5f;   // Bắn vọt lên trên

        this.baseSize = type.getSize();
        this.sprite = ImageLoader.getImage(type.getImagePath());
        if (glowImg == null) {
            glowImg = ImageLoader.getImage("src/main/resources/assets/images/CoinGlow.png");
        }
    }

    public void update(GameManager gm) {
        if (dead) return;

        if (state == State.SPAWNING) {
            x += vx;
            y += vy;
            vy += 0.45f; // Trọng lực

            if (y >= groundY) {
                y = groundY;
                if (!hasBounced) {
                    vy = -3.0f; // Nảy nhẹ lần 2
                    vx *= 0.5f;
                    hasBounced = true;
                } else {
                    vx = 0;
                    vy = 0;
                    state = State.IDLE;
                }
            }
        } else if (state == State.IDLE) {
            lifeTimer++;

            // Kiểm tra chuột Hover qua để nhặt tự động
            if (isHovered(gm.getMouseX(), gm.getMouseY())) {
                collect(gm);
            }

            if (lifeTimer >= Constants.COIN_LIFETIME) {
                dead = true; // Despawn
            }
        } else if (state == State.COLLECTING) {
            // Tọa độ mục tiêu là icon ví tiền ở góc phải trên
            targetUIX = gm.getCoinBankTargetX();
            targetUIY = gm.getCoinBankTargetY();

            // Càng xa thì bay càng nhanh, gần tới ví thì chậm lại
            float dx = targetUIX - x;
            float dy = targetUIY - y;
            float dist = (float) Math.hypot(dx, dy);

            float speed = Math.max(12.0f, dist * 0.16f);
            if (dist <= speed || dist < 15.0f) {
                // Đã chạm vào ví tiền!
                WalletManager.getInstance().addCoins(type.getValue(), type, targetUIX, targetUIY);
                dead = true;
            } else {
                x += (dx / dist) * speed;
                y += (dy / dist) * speed;
                // Thu nhỏ dần kích thước khi tiếp cận đích
                scale = Math.max(0.25f, dist / 250.0f);
            }
        }
    }

    public float getX() { return x; }
    public float getY() { return y; }

    public boolean isBeingCollected() {
        return state == State.COLLECTING;
    }

    /** Bắt đầu cho đồng xu bay về ví. */
    public void collect(GameManager gm) {
        if (state == State.COLLECTING || dead) return;
        state = State.COLLECTING;
    }

    public boolean isHovered(int mX, int mY) {
        int radius = baseSize / 2 + 6;
        float dist = (float) Math.hypot(mX - (x + baseSize / 2), mY - (y + baseSize / 2));
        return dist <= radius;
    }

    public boolean isDead() {
        return dead;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, baseSize, baseSize);
    }

    public void draw(Graphics2D g) {
        if (dead) return;

        Graphics2D g2 = (Graphics2D) g.create();

        // 2 giây cuối: nhấp nháy báo hiệu sắp biến mất
        if (state == State.IDLE && lifeTimer >= Constants.COIN_FADE_START) {
            int blink = (lifeTimer / 6) % 2;
            float alpha = (blink == 0) ? 0.35f : 1.0f;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        int drawSize = Math.max(8, (int) (baseSize * scale));
        int spriteWidth = drawSize;
        int spriteHeight = drawSize;
        if (sprite != null && sprite.getWidth(null) > 0 && sprite.getHeight(null) > 0) {
            double fitScale = Math.min(
                    (double) drawSize / sprite.getWidth(null),
                    (double) drawSize / sprite.getHeight(null));
            spriteWidth = Math.max(1, (int) Math.round(sprite.getWidth(null) * fitScale));
            spriteHeight = Math.max(1, (int) Math.round(sprite.getHeight(null) * fitScale));
        }
        int drawX = (int) (x + (baseSize - spriteWidth) / 2.0f);
        int drawY = (int) (y + (baseSize - spriteHeight) / 2.0f);

        // Vẽ bóng đổ dưới đất
        if (state == State.IDLE || state == State.SPAWNING) {
            g2.setColor(new Color(0, 0, 0, 70));
            int shadowW = drawSize;
            int shadowH = drawSize / 3;
            g2.fillOval((int) x, (int) (groundY + baseSize - shadowH / 2), shadowW, shadowH);
        }

        // Vẽ ánh sáng lấp lánh nhẹ nhàng khi nằm trên sân
        if (state == State.IDLE && glowImg != null) {
            float pulse = (float) Math.sin((lifeTimer + x) * 0.08f) * 0.5f + 0.5f;
            Composite oldComp = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f + 0.18f * pulse));
            int glowSize = drawSize + 14;
            g2.drawImage(glowImg, drawX - 7, drawY - 7, glowSize, glowSize, null);
            g2.setComposite(oldComp);
        }

        if (sprite != null) {
            g2.drawImage(sprite, drawX, drawY, spriteWidth, spriteHeight, null);
        } else {
            // Fallback vẽ hình tròn màu vàng/bạc nếu chưa load được ảnh
            g2.setColor(type.getFallbackColor());
            g2.fillOval(drawX, drawY, drawSize, drawSize);
            g2.setColor(Color.WHITE);
            g2.drawOval(drawX, drawY, drawSize, drawSize);
        }

        g2.dispose();
    }
}

