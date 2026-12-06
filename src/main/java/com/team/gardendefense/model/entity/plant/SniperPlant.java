package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.model.entity.projectile.Pea;
import com.team.gardendefense.model.entity.projectile.Projectile;
import com.team.gardendefense.utils.Constants;

public class SniperPlant extends ShooterPlant {

    public SniperPlant(int col, int row) {
        super(col, row, Constants.HP_SNIPER, "SniperPlant_full.png");
    }

    @Override
    public int getCost() {
        return Constants.COST_SNIPER;
    }

    @Override
    protected int getFireRate() {
        return Constants.RATE_SNIPER;
    }

    @Override
    protected float getRange() {
        return Constants.RANGE_SNIPER;
    }

    @Override
    protected int getShotDelay() {
        return 5;
    }

    @Override
    protected int getVerticalMuzzleOffset() {
        return 18;
    }

    @Override
    protected Projectile createProjectile(float startX, float startY, float targetX, float targetY) {
        return new Pea(startX, startY, targetX, targetY,
                Constants.DMG_SNIPER, Constants.SPEED_SNIPER_PEA, false);
    }
}
