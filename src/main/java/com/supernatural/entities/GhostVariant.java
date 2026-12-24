
package com.supernatural.entities;

public enum GhostVariant {

    WOMAN(20.0D, 2.0F, 0.25D),
    LITTLE_GIRL(12.0D, 1.0F, 0.20D),
    LITTLE_BOY(16.0D, 2.0F, 0.23D),
    UNKNOWN_CHILD(25.0D, 3.0F, 0.28D),
    DISTORTED_MAN(40.0D, 8.0F, 0.35D);

    private final double health;
    private final float damage;
    private final double speed;

    GhostVariant(double health, float damage, double speed) {
        this.health = health;
        this.damage = damage;
        this.speed = speed;
    }

    public double getHealth() {
        return health;
    }

    public float getDamage() {
        return damage;
    }

    public double getSpeed() {
        return speed;
    }
}
