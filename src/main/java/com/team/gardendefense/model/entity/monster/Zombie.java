package com.team.gardendefense.model.entity.monster;
import java.awt.Rectangle;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.level.Waypoint;
import com.team.gardendefense.system.AudioManager;

public class Zombie extends Monster {
    private float baseSpeed = Constants.SPEED_ZOMBIE_RED;
    private float speed = Constants.SPEED_ZOMBIE_RED;
    private int attackTimer = 0;

    public Zombie(Waypoint[] wps) {
        super(wps, Constants.HP_ZOMBIE_RED, "Zombie_full.png");
        setAnimation("Zombie.reanim");
    }

    @Override
    public void update(GameManager gm) {
        if (health <= 0) {
            handleDeathSequence(gm);
            return;
        }

        // Rơi cánh tay khi zombie còn 1 nửa máu
        if (!armDropped && health <= maxHealth / 2) {
            armDropped = true;
            lostArm = true;
            if (gm != null) {
                gm.spawnZombieLimb(ZombieLimb.createArm(x, y, facingRight));
            }
        }

        if (freezeTimer > 0) {
            freezeTimer--;
            if (freezeTimer <= Constants.FREEZE_DURATION) {
                completelyFrozen = false;
            }
            if (completelyFrozen) {
                speed = 0;
                return; // Đóng băng cứng: không di chuyển, không cắn cây
            } else {
                speed = baseSpeed * Constants.FREEZE_SPEED_MULTI;
            }
        } else {
            speed = baseSpeed;
            completelyFrozen = false;
        }
        advanceAnimation(speed / baseSpeed);

        if (attackTarget != null) {
            if (attackTarget.isDead() || (gm != null && !gm.getPlants().contains(attackTarget))) {
                attackTarget = null;
            } else {
                attackTimer++;
                if (attackTimer >= Constants.RATE_ZOMBIE_RED_ATK) { 
                    attackTarget.takeDamage(Constants.DMG_ZOMBIE_RED); 
                    AudioManager.getInstance().playZombieChompSound();
                    attackTimer = 0; 
                }
                return;
            }
        }
        moveAlongWaypoints(speed); 
    }

    @Override public Rectangle getBounds() { return new Rectangle((int)x + 15, (int)y + 10, Constants.TILE_SIZE - 30, Constants.TILE_SIZE - 20); }
}
