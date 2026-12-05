package com.team.gardendefense.model.entity.monster;

import com.team.gardendefense.model.level.Waypoint;
import com.team.gardendefense.utils.Constants;

import java.awt.Rectangle;

/** Zombie thường: đi theo đường, gặp cây thì đứng lại cắn. */
public class Zombie extends Monster {

    public Zombie(Waypoint[] waypoints) {
        super(waypoints, Constants.HP_ZOMBIE_RED, "Zombie_full.png");
        setAnimation("Zombie.reanim");
    }

    @Override
    protected float getBaseSpeed() {
        return Constants.SPEED_ZOMBIE_RED;
    }

    @Override
    protected int getBiteDamage() {
        return Constants.DMG_ZOMBIE_RED;
    }

    @Override
    protected int getBiteRate() {
        return Constants.RATE_ZOMBIE_RED_ATK;
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x + 15, (int) y + 10, Constants.TILE_SIZE - 30, Constants.TILE_SIZE - 20);
    }
}
