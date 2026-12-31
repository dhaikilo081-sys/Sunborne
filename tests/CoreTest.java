import com.sunborne.flight.FlightPhysics;
import com.sunborne.power.SolarEnergy;
import com.sunborne.power.SolarEnergy.Light;

public class CoreTest {
    static int passed;

    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name);
        passed++;
    }

    public static void main(String[] args) {
        SolarEnergy s = new SolarEnergy();
        s.load(50, 0);
        s.tick(Light.NONE, 0);
        check(s.energy() == 50, "no charging in darkness");
        for (int i = 0; i < 2000; i++) s.tick(Light.DIRECT, 0);
        check(s.energy() == SolarEnergy.OVERLOAD_MAX, "direct sun overloads to the cap");
        for (int i = 0; i < 600 && s.overloaded(); i++) s.tick(Light.NONE, 0);
        check(!s.overloaded() && s.recovery() > 0, "leaving overload starts recovery");
        s.load(1, 0);
        s.tick(Light.NONE, 5);
        check(s.energy() == 0, "energy never goes negative");

        double[] v = {0, 0, 0};
        v = FlightPhysics.step(v, new double[]{1, 0, 0}, 3, 0.18, false);
        check(Math.abs(v[0] - 0.18) < 1e-9, "acceleration is gradual");
        for (int i = 0; i < 100; i++) v = FlightPhysics.step(v, new double[]{1, 0, 0}, 3, 0.18, false);
        check(Math.abs(v[0] - 3) < 1e-9, "top speed is capped");
        double[] drift = FlightPhysics.step(v, new double[]{0, 0, 0}, 3, 0.18, false);
        double[] brake = FlightPhysics.step(v, new double[]{0, 0, 0}, 3, 0.18, true);
        check(brake[0] < drift[0] && drift[0] < v[0], "brake stops faster than drift");
        for (int i = 0; i < 100; i++) v = FlightPhysics.step(v, new double[]{0, 0, 0}, 3, 0.18, false);
        check(v[0] == 0, "settles into a still hover");
        System.out.println(passed + " checks passed");
    }
}
