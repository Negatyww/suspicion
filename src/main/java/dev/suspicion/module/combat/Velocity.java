package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;

public class Velocity extends Module {
    private final DoubleSetting reduction = add(new DoubleSetting("Reduction", "Redukcja knockbacku (%)", 80.0, 10.0, 100.0));

    public Velocity() {
        super("Velocity", Category.COMBAT);
    }

    public double factor() {
        return 1.0 - reduction.getValue() / 100.0;
    }
}
