package com.team.gardendefense.model.entity.monster;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.entity.plant.Plant;
import com.team.gardendefense.model.entity.projectile.ZombieBone;
import com.team.gardendefense.model.level.Waypoint;
import com.team.gardendefense.system.AudioManager;
import com.team.gardendefense.utils.Constants;

import java.awt.Rectangle;

/** Zombie ném xương: vừa đi vừa ném xương vào cây gần nhất trong tầm. */
public class ShooterZombie extends Monster {
    private int throwTimer = 0;

    public ShooterZombie(Waypoint[] waypoints) {
        super(waypoints, Constants.HP_ZOMBIE_SHOOTER, "Zombie_full.png");
        this.isMiniBoss = true;
        setAnimation("Zombie.reanim");
    }

    @Override
    protected float getBaseSpeed() {
        return Constants.SPEED_ZOMBIE_SHOOTER;
    }

    @Override
    protected int getBiteDamage() {
        return Constants.DMG_ZOMBIE_SHOOTER;
    }

    @Override
    protected int getBiteRate() {
        return Constants.RATE_ZOMBIE_SHOOTER;
    }

    @Override
    protected void useSpecialAbility(GameManager gm) {
        Plant target = findClosestPlant(gm);
        if (target == null) {
            return;
        }
        throwTimer++;
        if (throwTimer >= Constants.RATE_ZOMBIE_SHOOTER) {
            gm.addProjectile(new ZombieBone(x + 32, y + 32, target.getX() + 32, target.getY() + 32,
                    Constants.DMG_ZOMBIE_SHOOTER, Constants.SPEED_BONE));
            AudioManager.getInstance().playZombieThrowSound();
            throwTimer = 0;
        }
    }

    private Plant findClosestPlant(GameManager gm) {
        Plant closest = null;
        float minDistance = Constants.RANGE_ZOMBIE_SHOOTER;
        for (Plant plant : gm.getPlants()) {
            if (plant.isDead()) {
                continue;
            }
            float distance = (float) Math.hypot(plant.getX() - x, plant.getY() - y);
            if (distance <= minDistance) {
                minDistance = distance;
                closest = plant;
            }
        }
        return closest;
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x + 15, (int) y + 10, Constants.TILE_SIZE - 30, Constants.TILE_SIZE - 20);
    }
}
