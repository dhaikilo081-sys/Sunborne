package com.sunborne.power;

import com.sunborne.flight.FlightMode;

/** Added to every player by PlayerEntityMixin. */
public interface PowerHolder {
    PowerState sunborne$power();

    final class PowerState {
        public final SolarEnergy solar = new SolarEnergy();
        public boolean flying;
        public FlightMode mode = FlightMode.NORMAL;
    }
}
