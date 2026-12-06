package com.team.gardendefense.view.ui;

import com.team.gardendefense.model.entity.plant.PlantType;
import com.team.gardendefense.utils.ImageLoader;

import java.awt.Image;
import java.awt.Rectangle;

/** Một thẻ bài cây trên thanh chọn cây, có thời gian hồi sau khi trồng. */
public class PlantCard {
    public static final int WIDTH = 54;
    public static final int HEIGHT = 68;

    private final PlantType type;
    private final Image image;
    private final Rectangle rect;
    private int currentCooldown = 0;

    public PlantCard(PlantType type, int x) {
        this.type = type;
        this.rect = new Rectangle(x, 6, WIDTH, HEIGHT);
        this.image = ImageLoader.getImage("src/main/resources/assets/images/" + type.getCardImage());
    }

    public PlantType getType() { return type; }
    public Image getImage() { return image; }
    public Rectangle getRect() { return rect; }
    public int getCost() { return type.getCost(); }
    public int getMaxCooldown() { return type.getCooldown(); }
    public int getCurrentCooldown() { return currentCooldown; }

    public boolean isCoolingDown() {
        return currentCooldown > 0;
    }

    /** Bắt đầu đếm hồi chiêu ngay sau khi trồng cây. */
    public void startCooldown() {
        currentCooldown = type.getCooldown();
    }

    /** Giảm thời gian hồi đi một tick, gọi mỗi khung hình. */
    public void tickCooldown() {
        if (currentCooldown > 0) {
            currentCooldown--;
        }
    }
}
