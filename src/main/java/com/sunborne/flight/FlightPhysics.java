package com.sunborne.flight;

/** Momentum model: velocity eases toward the wanted velocity; releasing input drifts to a hover. */
public final class FlightPhysics {
    private static final double DRAG = 0.90;
    private static final double BRAKE = 0.70;

    private FlightPhysics() {}

    /**
     * @param v    current velocity {x,y,z}
     * @param wish wanted direction {x,y,z}, any length
     * @return the velocity for this tick
     */
    public static double[] step(double[] v, double[] wish, double maxSpeed, double accel, boolean brake) {
        double len = Math.sqrt(wish[0] * wish[0] + wish[1] * wish[1] + wish[2] * wish[2]);
        double[] out = new double[3];
        if (brake || len < 1e-6) {
            double k = brake ? BRAKE : DRAG;
            for (int i = 0; i < 3; i++) out[i] = Math.abs(v[i] * k) < 0.003 ? 0 : v[i] * k;
            return out;
        }
        double[] delta = new double[3];
        for (int i = 0; i < 3; i++) delta[i] = wish[i] / len * maxSpeed - v[i];
        double d = Math.sqrt(delta[0] * delta[0] + delta[1] * delta[1] + delta[2] * delta[2]);
        double s = d > accel ? accel / d : 1;
        for (int i = 0; i < 3; i++) out[i] = v[i] + delta[i] * s;
        return out;
    }
}
