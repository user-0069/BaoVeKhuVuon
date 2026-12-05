package com.team.gardendefense.system;

import java.awt.Color;

/** Dòng chữ nổi lên rồi mờ dần, dùng để báo +xu, +nắng hoặc thông báo ngắn. */
public class FloatingText {
    public static final Color DEFAULT_COLOR = new Color(255, 225, 30);
    private static final int LIFETIME = 60; // 1 giây

    private final String text;
    private final Color color;
    private float x;
    private float y;
    private int life = LIFETIME;

    public FloatingText(String text, float x, float y, Color color) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color != null ? color : DEFAULT_COLOR;
    }

    public void update() {
        y -= 0.8f;
        life--;
    }

    public boolean isDead() {
        return life <= 0;
    }

    public String getText() { return text; }
    public float getX() { return x; }
    public float getY() { return y; }

    /** Màu chữ đã kèm độ trong suốt theo thời gian còn lại. */
    public Color getFadedColor() {
        int alpha = Math.max(0, life * 255 / LIFETIME);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
