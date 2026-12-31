package com.sunborne.power;

/** Pure energy rules (no Minecraft imports, so they can be unit tested). */
public final class SolarEnergy {
    public static final float MAX = 100f;
    public static final float OVERLOAD_MAX = 125f;
    public static final int RECOVERY_TICKS = 200;

    private float energy = MAX;
    private int recovery = 0;

    public enum Light { DIRECT, RAIN, SHADE_DAY, NONE }

    public float energy() { return energy; }
    public int recovery() { return recovery; }
    public boolean overloaded() { return energy > MAX; }

    public void load(float e, int r) {
        energy = Math.max(0, Math.min(OVERLOAD_MAX, e));
        recovery = Math.max(0, Math.min(RECOVERY_TICKS, r));
    }

    /** Advances one tick. drain is the energy spent this tick. */
    public void tick(Light light, float drain) {
        boolean wasOver = overloaded();
        float gain = switch (light) {
            case DIRECT -> 0.15f;
            case RAIN -> 0.05f;
            case SHADE_DAY -> 0.02f;
            case NONE -> 0f;
        };
        if (recovery > 0) {
            recovery--;
            gain *= 0.5f;
        }
        // Only direct sun, outside recovery, can push past normal capacity.
        float cap = (light == Light.DIRECT && recovery == 0) ? OVERLOAD_MAX : MAX;
        if (energy < cap) energy = Math.min(cap, energy + gain);
        // Stored overload bleeds away when out of direct sun.
        if (energy > MAX && light != Light.DIRECT) energy -= 0.05f;
        energy = Math.max(0, energy - drain);
        if (wasOver && !overloaded()) recovery = RECOVERY_TICKS;
    }
}
