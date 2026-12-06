package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.entity.monster.Monster;
import com.team.gardendefense.model.entity.projectile.Projectile;

/**
 * Lớp cha cho các cây bắn đạn (Peashooter, SnowPea, SniperPlant).
 * Phần đếm giờ, tìm mục tiêu và bắn được viết chung ở đây.
 * Lớp con chỉ cần cho biết tốc độ bắn, tầm bắn và loại đạn.
 */
public abstract class ShooterPlant extends Plant {
    // Zombie lệch khỏi đường bắn không quá số pixel này thì vẫn tính là cùng hàng
    private static final int LANE_TOLERANCE = 30;
    // Khoảng cách từ đầu nòng tới điểm ngắm, chỉ dùng để xác định hướng bay
    private static final int AIM_DISTANCE = 100;

    private int shootTimer = 0;
    private boolean pendingShot = false;
    private int shotDelay = 0;

    public ShooterPlant(int col, int row, int maxHealth, String imageName) {
        super(col, row, maxHealth, imageName);
    }

    /** Số tick giữa hai lần bắn. */
    protected abstract int getFireRate();

    /** Tầm bắn tính bằng pixel. */
    protected abstract float getRange();

    /** Số tick chờ từ lúc bắt đầu động tác bắn tới lúc viên đạn bay ra. */
    protected abstract int getShotDelay();

    /** Tạo viên đạn riêng của từng loại cây. */
    protected abstract Projectile createProjectile(float startX, float startY, float targetX, float targetY);

    /** Khoảng cách từ tâm cây tới đầu nòng khi bắn lên hoặc xuống. */
    protected int getVerticalMuzzleOffset() {
        return 14;
    }

    /** Khoảng cách từ tâm cây tới đầu nòng khi bắn sang trái hoặc phải. */
    protected int getHorizontalMuzzleOffset() {
        return 18;
    }

    @Override
    public void update(GameManager gm) {
        shootTimer++;

        // Chờ đúng lúc cây há miệng mới cho viên đạn bay ra
        if (pendingShot) {
            shotDelay--;
            if (shotDelay <= 0) {
                pendingShot = false;
                shoot(gm);
            }
        }

        if (shootTimer >= getFireRate() && findTarget(gm) != null) {
            playAction("shoot");
            pendingShot = true;
            shotDelay = getShotDelay();
            shootTimer = 0;
        }
    }

    private void shoot(GameManager gm) {
        float startX = x + 32;
        float startY = y + 20;
        float targetX = startX;
        float targetY = startY;

        if (direction == DIR_UP) {
            targetY -= AIM_DISTANCE;
            startY -= getVerticalMuzzleOffset();
        } else if (direction == DIR_RIGHT) {
            targetX += AIM_DISTANCE;
            startX += getHorizontalMuzzleOffset();
        } else if (direction == DIR_DOWN) {
            targetY += AIM_DISTANCE;
            startY += getVerticalMuzzleOffset();
        } else if (direction == DIR_LEFT) {
            targetX -= AIM_DISTANCE;
            startX -= getHorizontalMuzzleOffset();
        }

        gm.addProjectile(createProjectile(startX, startY, targetX, targetY));
    }

    /** Tìm zombie gần nhất nằm trên đường bắn và trong tầm. */
    private Monster findTarget(GameManager gm) {
        Monster closest = null;
        float minDistance = getRange();

        for (Monster zombie : gm.getZombies()) {
            if (zombie.isDead()) {
                continue;
            }
            float dx = zombie.getX() - x;
            float dy = zombie.getY() - y;
            float distance = -1;

            if (direction == DIR_UP && dy < 0 && Math.abs(dx) < LANE_TOLERANCE) {
                distance = -dy;
            } else if (direction == DIR_RIGHT && dx > 0 && Math.abs(dy) < LANE_TOLERANCE) {
                distance = dx;
            } else if (direction == DIR_DOWN && dy > 0 && Math.abs(dx) < LANE_TOLERANCE) {
                distance = dy;
            } else if (direction == DIR_LEFT && dx < 0 && Math.abs(dy) < LANE_TOLERANCE) {
                distance = -dx;
            }

            if (distance >= 0 && distance <= minDistance) {
                minDistance = distance;
                closest = zombie;
            }
        }
        return closest;
    }
}
