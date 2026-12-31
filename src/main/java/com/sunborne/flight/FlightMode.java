package com.sunborne.flight;

/** Speeds are blocks per tick. */
public enum FlightMode {
    PRECISION(0.15, 0.04, 0.02f),
    NORMAL(0.6, 0.06, 0.04f),
    FAST(1.4, 0.10, 0.12f),
    SUPERSONIC(3.0, 0.18, 0.35f);

    public final double maxSpeed;
    public final double acceleration;
    public final float drain;

    FlightMode(double maxSpeed, double acceleration, float drain) {
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.drain = drain;
    }

    public FlightMode next() { return values()[(ordinal() + 1) % values().length]; }

    public static FlightMode byIndex(int i) {
        return i >= 0 && i < values().length ? values()[i] : NORMAL;
    }
}
