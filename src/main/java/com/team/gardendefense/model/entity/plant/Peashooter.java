package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.model.entity.projectile.Pea;
import com.team.gardendefense.model.entity.projectile.Projectile;
import com.team.gardendefense.utils.Constants;

public class Peashooter extends ShooterPlant {

    public Peashooter(int col, int row) {
        super(col, row, Constants.HP_PEASHOOTER, "Peashooter_full.png");
        setAnimation("PeaShooterSingle.reanim");
    }

    @Override
    public int getCost() {
        return Constants.COST_PEASHOOTER;
    }

    @Override
    protected int getFireRate() {
        return Constants.RATE_PEASHOOTER;
    }

    @Override
    protected float getRange() {
        return Constants.RANGE_PEASHOOTER;
    }

    @Override
    protected int getShotDelay() {
        return 11;
    }

    @Override
    protected Projectile createProjectile(float startX, float startY, float targetX, float targetY) {
        return new Pea(startX, startY, targetX, targetY,
                Constants.DMG_PEASHOOTER, Constants.SPEED_PEA, false);
    }
}
