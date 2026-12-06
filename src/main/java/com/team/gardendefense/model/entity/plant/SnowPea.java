package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.model.entity.projectile.Pea;
import com.team.gardendefense.model.entity.projectile.Projectile;
import com.team.gardendefense.utils.Constants;

public class SnowPea extends ShooterPlant {

    public SnowPea(int col, int row) {
        super(col, row, Constants.HP_SNOWPEA, "SnowPea_full.png");
        setAnimation("SnowPea.reanim");
    }

    @Override
    public int getCost() {
        return Constants.COST_SNOWPEA;
    }

    @Override
    protected int getFireRate() {
        return Constants.RATE_SNOWPEA;
    }

    @Override
    protected float getRange() {
        return Constants.RANGE_SNOWPEA;
    }

    @Override
    protected int getShotDelay() {
        return 11;
    }

    // Đạn băng: tham số cuối là true để làm chậm zombie
    @Override
    protected Projectile createProjectile(float startX, float startY, float targetX, float targetY) {
        return new Pea(startX, startY, targetX, targetY,
                Constants.DMG_SNOWPEA, Constants.SPEED_SNOWPEA_PEA, true);
    }
}
