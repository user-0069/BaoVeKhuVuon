package com.team.gardendefense.model.entity.monster;

import com.team.gardendefense.model.level.Waypoint;

/** Các loại zombie có thể xuất hiện trong file level JSON, kèm ID tương ứng. */
public enum ZombieType {
    NORMAL(1),
    SHOOTER(2);

    private final int id;

    ZombieType(int id) {
        this.id = id;
    }

    /** Tìm loại zombie theo ID trong file level. Trả về null nếu ID không tồn tại. */
    public static ZombieType fromId(int id) {
        for (ZombieType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return null;
    }

    /** Tạo zombie mới của loại này, bắt đầu từ điểm đầu tiên của đường đi. */
    public Monster create(Waypoint[] waypoints) {
        if (this == SHOOTER) {
            return new ShooterZombie(waypoints);
        }
        return new Zombie(waypoints);
    }
}
