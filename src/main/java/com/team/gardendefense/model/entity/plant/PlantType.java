package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.utils.Constants;

/**
 * Danh sách các loại cây người chơi có thể chọn trên thanh thẻ bài.
 * Mỗi loại cây có ID (dùng trong file level JSON), giá, thời gian hồi và ảnh thẻ.
 * Peashooter, SniperPlant và SnowPea có thêm bản quay sang trái.
 */
public enum PlantType {
    SUNFLOWER(1, Constants.COST_SUNFLOWER, Constants.CD_SUNFLOWER, "card_sunflower.png", false),
    PEASHOOTER(2, Constants.COST_PEASHOOTER, Constants.CD_PEASHOOTER, "card_peashooter.png", false),
    SNIPER(3, Constants.COST_SNIPER, Constants.CD_SNIPER, "card_sniperplant.png", false),
    WALLNUT(4, Constants.COST_WALLNUT, Constants.CD_WALLNUT, "card_wallnut.png", false),
    SNOWPEA(5, Constants.COST_SNOWPEA, Constants.CD_SNOWPEA, "card_snowpea.png", false),
    CHERRYBOMB(6, Constants.COST_CHERRYBOMB, Constants.CD_CHERRYBOMB, "card_cherrybomb.png", false),
    CHOMPER(7, Constants.COST_CHOMPER, Constants.CD_CHOMPER, "card_chomper.png", false),
    PEASHOOTER_LEFT(8, Constants.COST_PEASHOOTER, Constants.CD_PEASHOOTER, "card_peashooter.png", true),
    SNIPER_LEFT(9, Constants.COST_SNIPER, Constants.CD_SNIPER, "card_sniperplant.png", true),
    SNOWPEA_LEFT(10, Constants.COST_SNOWPEA, Constants.CD_SNOWPEA, "card_snowpea.png", true),
    MARIGOLD(11, Constants.COST_MARIGOLD, Constants.CD_MARIGOLD, "card_marigold.png", false);

    private final int id;
    private final int cost;
    private final int cooldown;
    private final String cardImage;
    private final boolean facingLeft;

    PlantType(int id, int cost, int cooldown, String cardImage, boolean facingLeft) {
        this.id = id;
        this.cost = cost;
        this.cooldown = cooldown;
        this.cardImage = cardImage;
        this.facingLeft = facingLeft;
    }

    public int getId() { return id; }
    public int getCost() { return cost; }
    public int getCooldown() { return cooldown; }
    public String getCardImage() { return cardImage; }
    public boolean isFacingLeft() { return facingLeft; }

    /** Tìm loại cây theo ID trong file level. Trả về null nếu ID không tồn tại. */
    public static PlantType fromId(int id) {
        for (PlantType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return null;
    }

    /** Tạo cây mới của loại này tại ô (col, row). */
    public Plant create(int col, int row) {
        Plant plant;
        switch (this) {
            case SUNFLOWER:
                plant = new Sunflower(col, row);
                break;
            case PEASHOOTER:
            case PEASHOOTER_LEFT:
                plant = new Peashooter(col, row);
                break;
            case SNIPER:
            case SNIPER_LEFT:
                plant = new SniperPlant(col, row);
                break;
            case WALLNUT:
                plant = new WallNut(col, row);
                break;
            case SNOWPEA:
            case SNOWPEA_LEFT:
                plant = new SnowPea(col, row);
                break;
            case CHERRYBOMB:
                plant = new CherryBomb(col, row);
                break;
            case CHOMPER:
                plant = new Chomper(col, row);
                break;
            case MARIGOLD:
                plant = new Marigold(col, row);
                break;
            default:
                throw new IllegalStateException("Chưa hỗ trợ loại cây: " + this);
        }

        if (facingLeft) {
            plant.setDirection(Plant.DIR_LEFT);
        } else {
            plant.setDirection(Plant.DIR_RIGHT);
        }
        return plant;
    }
}
