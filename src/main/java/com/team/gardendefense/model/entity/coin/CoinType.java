package com.team.gardendefense.model.entity.coin;

import com.team.gardendefense.utils.Constants;

import java.awt.Color;

/** Các loại xu rơi trên sân: giá trị, kích thước và ảnh của từng loại. */
public enum CoinType {
    SILVER(Constants.COIN_VAL_SILVER, 36, new Color(192, 192, 192), "coin_silver_dollar.png"),
    GOLD(Constants.COIN_VAL_GOLD, 40, new Color(255, 215, 0), "coin_gold_dollar.png"),
    DIAMOND(Constants.COIN_VAL_DIAMOND, 44, new Color(100, 220, 255), "Diamond.png");

    private final int value;
    private final int size;
    private final Color fallbackColor;
    private final String imagePath;

    CoinType(int value, int size, Color fallbackColor, String imageName) {
        this.value = value;
        this.size = size;
        this.fallbackColor = fallbackColor;
        this.imagePath = "src/main/resources/assets/reanim/" + imageName;
    }

    public int getValue() { return value; }
    public int getSize() { return size; }
    public Color getFallbackColor() { return fallbackColor; }
    public String getImagePath() { return imagePath; }
}
