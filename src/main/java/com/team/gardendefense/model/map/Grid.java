package com.team.gardendefense.model.map;

import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.utils.ImageLoader;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;

/** Bản đồ ô vuông của màn chơi: 0 là cỏ, 1 là đường đất, 2 là chậu cây. */
public class Grid {
    public static final int TILE_GRASS = 0;
    public static final int TILE_PATH = 1;
    public static final int TILE_POT = 2;

    // Màn 1 đến 8 có ảnh nền vẽ sẵn, mỗi ảnh cần dịch xuống một chút cho khớp ô
    private static final int MAP_COUNT = 8;
    private static final int[] BACKGROUND_OFFSET_Y = {12, 0, 12, 12, 16, 16, 12, 8};

    private final int[][] map;
    private final int levelId;
    private Image backgroundImage;
    private Image foregroundImage;

    public Grid(int[][] mapData, int levelId) {
        this.map = mapData;
        this.levelId = levelId;
        loadBackground();
    }

    private void loadBackground() {
        if (levelId < 1 || levelId > MAP_COUNT) {
            return; // Màn tự tạo bằng Level Editor: vẽ ô màu thay cho ảnh nền
        }
        String folder = "src/main/resources/assets/images/";
        backgroundImage = ImageLoader.getImage(folder + "bgmap" + levelId + ".png");
        if (levelId == 2 || levelId == 3) {
            // Hai màn này có thêm lớp cây cối phủ lên trên zombie
            foregroundImage = ImageLoader.getImage(folder + "bgmap" + levelId + "_overlay.png");
        }
    }

    public int getRows() {
        return map.length;
    }

    public int getCols() {
        return map[0].length;
    }

    /** Chỉ được trồng cây trên đường đất hoặc trong chậu. */
    public boolean canPlantAt(int row, int col) {
        if (row < 0 || row >= map.length || col < 0 || col >= map[row].length) {
            return false;
        }
        return map[row][col] == TILE_PATH || map[row][col] == TILE_POT;
    }

    public void drawForeground(Graphics2D g) {
        if (foregroundImage != null) {
            g.drawImage(foregroundImage, 0, 0, getCols() * Constants.TILE_SIZE, getRows() * Constants.TILE_SIZE, null);
        }
    }

    public void draw(Graphics2D g) {
        int totalW = getCols() * Constants.TILE_SIZE;
        int totalH = getRows() * Constants.TILE_SIZE;

        if (backgroundImage != null) {
            int offsetY = BACKGROUND_OFFSET_Y[levelId - 1];
            g.drawImage(backgroundImage, 0, offsetY, totalW, totalH + offsetY, null);
            return;
        }

        g.setColor(new Color(60, 170, 60));
        g.fillRect(0, 0, totalW, totalH);
        int size = Constants.TILE_SIZE;
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length; c++) {
                int x = c * size;
                int y = r * size;
                if (map[r][c] == TILE_PATH) {
                    g.setColor(new Color(210, 180, 140));
                    g.fillRect(x, y, size, size);
                } else if (map[r][c] == TILE_POT) {
                    g.setColor(new Color(238, 232, 170));
                    g.fillRect(x + 8, y + 8, size - 16, size - 16);
                    g.setColor(new Color(139, 137, 100));
                    g.drawRect(x + 8, y + 8, size - 16, size - 16);
                }
            }
        }
    }
}
