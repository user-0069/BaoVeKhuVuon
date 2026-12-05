package com.team.gardendefense.model.entity.plant;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.model.entity.monster.Monster;
import com.team.gardendefense.system.AudioManager;
import com.team.gardendefense.utils.Constants;

import java.awt.Graphics2D;

/** Cây ăn thịt: đớp nuốt chửng 1 zombie ở gần, sau đó phải nhai một lúc mới đớp tiếp được. */
public class Chomper extends Plant {
    private enum State { IDLE, BITING, CHEWING, SWALLOWING }

    private static final int BITE_HIT_FRAME = 13;  // Khung hình miệng khép lại
    private static final int BITE_DURATION = 25;
    private static final int SWALLOW_DURATION = 20;

    private State state = State.IDLE;
    private int stateTimer = 0;
    private Monster biteTarget = null;

    public Chomper(int col, int row) {
        super(col, row, Constants.HP_CHOMPER, "Chomper.png");
        setAnimation("Chomper.reanim");
    }

    @Override
    public int getCost() {
        return Constants.COST_CHOMPER;
    }

    @Override
    public void update(GameManager gm) {
        stateTimer++;
        switch (state) {
            case IDLE:
                findTarget(gm);
                break;
            case BITING:
                updateBite(gm);
                break;
            case CHEWING:
                if (stateTimer >= Constants.CHEW_TIME_CHOMPER) {
                    changeState(State.SWALLOWING);
                }
                break;
            case SWALLOWING:
                if (stateTimer >= SWALLOW_DURATION) {
                    changeState(State.IDLE);
                }
                break;
        }
    }

    private void findTarget(GameManager gm) {
        for (Monster zombie : gm.getZombies()) {
            if (!zombie.isDead() && isInRange(zombie, Constants.RANGE_CHOMPER)) {
                biteTarget = zombie;
                changeState(State.BITING);
                return;
            }
        }
    }

    private void updateBite(GameManager gm) {
        // Zombie chết hoặc biến mất trước khi kịp đớp thì thôi
        if (biteTarget.isDead() || !gm.getZombies().contains(biteTarget)) {
            changeState(State.IDLE);
            return;
        }
        if (stateTimer == BITE_HIT_FRAME) {
            biteTarget.takeDamage(Constants.DMG_CHOMPER);
            AudioManager.getInstance().playChomperBiteSound();
            changeState(State.CHEWING);
        } else if (stateTimer >= BITE_DURATION) {
            changeState(State.IDLE);
        }
    }

    private void changeState(State newState) {
        state = newState;
        stateTimer = 0;
        if (newState == State.IDLE) {
            biteTarget = null;
        }
    }

    @Override
    protected String animationClip() {
        switch (state) {
            case BITING: return "bite";
            case CHEWING: return "chew";
            case SWALLOWING: return "swallow";
            default: return "idle";
        }
    }

    @Override
    protected double animationTime() {
        return state == State.IDLE ? animationTicks : stateTimer;
    }

    @Override
    public void draw(Graphics2D g) {
        if (animation == null) {
            super.draw(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        if (direction == DIR_LEFT) {
            int cx = x + Constants.TILE_SIZE / 2;
            g2.translate(2.0 * cx, 0);
            g2.scale(-1, 1);
        }
        animation.draw(g2, x, y - 9, 0.82f, animationClip(), animationTime(), animationTicks, false);
        g2.dispose();
    }
}
