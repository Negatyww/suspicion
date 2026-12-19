package dev.suspicion.module.movement;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;

public class Timer extends Module {
    private final DoubleSetting speed = add(new DoubleSetting("Speed", "Mnoznik czasu", 1.5, 1.0, 5.0));

    public Timer() {
        super("Timer", Category.MOVEMENT);
    }

    public double speed() {
        return speed.getValue();
    }
}
