package dev.suspicion.module.visual;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;

public class Esp3D extends Module {
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg (bloki)", 64.0, 8.0, 256.0));

    public Esp3D() {
        super("3D ESP", Category.VISUALS);
    }

    public double getRange() {
        return range.getValue();
    }
}
