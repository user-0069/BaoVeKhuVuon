package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.utils.Constants;

public class WallNut extends Plant {
    public WallNut(int col, int row) { 
        super(col, row, Constants.HP_WALLNUT, "WallNut_full.png");
        setAnimation("Wallnut.reanim");
    }

    @Override
    public int getCost() {
        return Constants.COST_WALLNUT;
    }

    // Hạt óc chó chỉ đứng chắn đường, không làm gì mỗi khung hình
    @Override
    public void update(GameManager gm) { }
    
}
