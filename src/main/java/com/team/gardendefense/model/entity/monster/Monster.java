package com.team.gardendefense.model.entity.monster;
import java.awt.Graphics2D;
import java.util.List;
import java.awt.Rectangle;
import java.awt.Image;
import java.awt.AlphaComposite;
import com.team.gardendefense.utils.ImageLoader;
import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.entity.coin.CoinType;
import com.team.gardendefense.model.entity.plant.Plant;
import com.team.gardendefense.model.level.Waypoint;
import com.team.gardendefense.system.LootTable;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.view.renderer.Reanim;

public abstract class Monster {
    public static final int MAX_DEATH_TIMER = 80; // khoảng 1,3 giây mờ dần khi chết

    protected float x, y;
    protected int health;
    protected int maxHealth;
    protected Plant attackTarget = null;
    protected Waypoint[] waypoints;
    protected int waypointIndex = 1; // đứng ở điểm 0, đi tới điểm 1
    protected Image image;

    protected boolean facingRight = false;
    protected boolean isMiniBoss = false;
    protected int freezeTimer = 0;
    protected boolean completelyFrozen = false;

    // Trạng thái rơi tay, rơi đầu và mờ dần khi chết
    protected boolean armDropped = false;
    protected boolean lostArm = false;
    protected boolean headDropped = false;
    protected boolean lostHead = false;
    protected boolean dying = false;
    protected int deathTimer = MAX_DEATH_TIMER;
    protected float deathAlpha = 1.0f;
    protected boolean deadFinished = false;
    protected boolean rewardGranted = false;

    public Monster(Waypoint[] waypoints, int maxHealth, String imageName) {
        this.waypoints = waypoints;
        if (waypoints != null && waypoints.length > 0) {
            this.x = waypoints[0].col * Constants.TILE_SIZE;
            this.y = waypoints[0].row * Constants.TILE_SIZE;
        } else {
            this.x = -Constants.TILE_SIZE;
            this.y = 0;
        }
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.image = ImageLoader.getImage("src/main/resources/assets/images/" + imageName);
    }

    // Mỗi loại zombie tự quyết định cách di chuyển và tấn công (đa hình)
    public abstract void update(GameManager gm);

    public float getX() { return x; }
    public float getY() { return y; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public boolean isMiniBoss() { return isMiniBoss; }
    public boolean isDying() { return dying; }
    public boolean isFacingRight() { return facingRight; }
    public Plant getAttackTarget() { return attackTarget; }

    public void setAttackTarget(Plant target) {
        this.attackTarget = target;
    }

    /** Đẩy zombie lùi lại (dùng khi bị xe cắt cỏ hoặc hiệu ứng hất văng). */
    public void moveBy(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

    protected Reanim animation;
    protected double animationTicks;

    protected void setAnimation(String fileName) {
        animation = Reanim.load(fileName);
    }

    protected void advanceAnimation(double speedMultiplier) {
        animationTicks += speedMultiplier;
    }
    
    public void draw(Graphics2D g) {
        boolean rendered = false;
        if (animation != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (facingRight) {
                g2.translate(2.0 * (x + Constants.TILE_SIZE / 2.0), 0);
                g2.scale(-1, 1);
            }
            if (deathAlpha < 1.0f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, deathAlpha))));
            }
            // Scale and offset adjusted so the zombie stays strictly on the dirt road without overflowing into grass,
            // aligned on the exact same ground baseline (Y = 57) as plants.
            String clip = dying ? "death" : (attackTarget == null ? "walk" : "eat");
            rendered = animation.draw(g2, x + 10, y - 11, 0.55f, clip, animationTicks, true, lostArm, lostHead);
            g2.dispose();
        }
        if (!rendered && image != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (deathAlpha < 1.0f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, deathAlpha))));
            }
            int w = Constants.TILE_SIZE - 12;
            int h = Constants.TILE_SIZE - 7;
            int drawX = (int)x + 6;
            int drawY = (int)y + (57 - h);
            // Base image faces left. If moving right, flip horizontally
            if (facingRight) {
                g2.drawImage(image, drawX + w, drawY, -w, h, null);
            } else {
                g2.drawImage(image, drawX, drawY, w, h, null);
            }
            g2.dispose();
        }

        if (freezeTimer > 0 && !dying) {
            drawFreezeEffect(g);
        }
    }

    protected void drawFreezeEffect(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int cx = (int) x + Constants.TILE_SIZE / 2;
        int cy = (int) y + Constants.TILE_SIZE / 2;
        int bw = Constants.TILE_SIZE - 8;
        int bh = Constants.TILE_SIZE + 6;
        int bx = cx - bw / 2;
        int by = cy - bh / 2 - 2;

        if (completelyFrozen) {
            // Khối băng pha lê 3D bọc kín zombie
            g2.setColor(new java.awt.Color(160, 220, 255, 115));
            g2.fillRoundRect(bx, by, bw, bh, 14, 14);

            g2.setColor(new java.awt.Color(230, 250, 255, 220));
            g2.drawRoundRect(bx, by, bw, bh, 14, 14);

            // Các vệt phản quang pha lê & tia nứt băng
            g2.setColor(new java.awt.Color(255, 255, 255, 170));
            g2.drawLine(bx + 6, by + 6, bx + 18, by + 18);
            g2.drawLine(bx + 8, by + 6, bx + 24, by + 12);
            g2.drawLine(bx + bw - 10, by + 8, bx + bw - 20, by + 22);

            // Bông tuyết lấp lánh trên đỉnh khối băng (vẽ vector)
            g2.setColor(new java.awt.Color(220, 245, 255));
            g2.drawLine(cx, by - 6, cx, by);
            g2.drawLine(cx - 3, by - 3, cx + 3, by - 3);
            g2.drawLine(cx - 2, by - 5, cx + 2, by - 1);
            g2.drawLine(cx - 2, by - 1, cx + 2, by - 5);
        } else {
            // Lớp sương lạnh buốt & hào quang xanh nhạt khi bị làm chậm
            g2.setColor(new java.awt.Color(64, 164, 255, 60));
            g2.fillRoundRect(bx + 4, by + 4, bw - 8, bh - 8, 12, 12);

            g2.setColor(new java.awt.Color(135, 206, 250, 180));
            g2.fillOval(bx + 4, by + 10, 4, 4);
        }
        g2.dispose();
    }

    public void takeDamage(int amount) { health -= amount; }
    public boolean isDead() { return health <= 0; }
    public boolean isAlive() { return health > 0 && !dying; }
    public boolean isCompletelyDead() { return deadFinished; }

    public void handleDeathSequence(GameManager gm) {
        if (!dying) {
            dying = true;
            attackTarget = null;
            deathTimer = MAX_DEATH_TIMER;
            deathAlpha = 1.0f;

            if (!headDropped) {
                headDropped = true;
                lostHead = true;
                if (gm != null) {
                    gm.spawnZombieLimb(ZombieLimb.createHead(x, y, facingRight));
                }
            }

            if (!rewardGranted && gm != null) {
                rewardGranted = true;
                gm.addSun(Constants.ZOMBIE_KILL_REWARD);
                CoinType drop = LootTable.rollDrop(isMiniBoss, false);
                if (drop != null) {
                    gm.spawnCoin(x + 20, y + 20, drop);
                }
            }
        }

        deathTimer--;
        deathAlpha = Math.max(0.0f, (float) deathTimer / MAX_DEATH_TIMER);
        advanceAnimation(0.8);
        if (deathTimer <= 0) {
            deadFinished = true;
        }
    }
    public abstract Rectangle getBounds();

    /** Zombie đã đi hết đường hoặc ra khỏi bản đồ thì người chơi thua. */
    public boolean hasReachedEnd(int mapWidth, int mapHeight) {
        if (x >= mapWidth || y >= mapHeight) {
            return true;
        }
        if (waypoints != null && waypoints.length > 0 && waypointIndex >= waypoints.length) {
            Waypoint last = waypoints[waypoints.length - 1];
            float endX = last.col * Constants.TILE_SIZE;
            return x > endX + 25;
        }
        return false;
    }

    /** Bỏ mục tiêu đã chết, rồi tìm cây đang chạm vào để cắn. */
    public void chooseAttackTarget(List<Plant> plants) {
        if (attackTarget != null && (attackTarget.isDead() || !plants.contains(attackTarget))) {
            attackTarget = null;
        }
        if (attackTarget != null) {
            return;
        }
        for (Plant plant : plants) {
            if (!plant.isDead() && getBounds().intersects(plant.getBounds())) {
                attackTarget = plant;
                return;
            }
        }
    }

    public void applyFreeze() {
        applyFreeze(Constants.FREEZE_DURATION, false);
    }

    public void applyFreeze(int duration, boolean fullImmobilize) {
        this.freezeTimer = Math.max(this.freezeTimer, duration);
        if (fullImmobilize) {
            this.completelyFrozen = true;
        }
    }

    public boolean isFrozen() {
        return freezeTimer > 0;
    }

    public void moveAlongWaypoints(float currentSpeed) {
        if (waypoints == null || waypointIndex >= waypoints.length) { 
            x += currentSpeed; 
            facingRight = true;
            return; 
        }
        
        float targetX = waypoints[waypointIndex].col * Constants.TILE_SIZE;
        float targetY = waypoints[waypointIndex].row * Constants.TILE_SIZE;
        float dx = targetX - x; float dy = targetY - y;
        
        if (dx > 0) facingRight = true;
        else if (dx < 0) facingRight = false;
        
        float dist = (float)Math.hypot(dx, dy);
        
        if (dist <= currentSpeed) {
            x = targetX; y = targetY; waypointIndex++; 
        } else {
            x += (dx / dist) * currentSpeed; y += (dy / dist) * currentSpeed;
        }
    }
}
