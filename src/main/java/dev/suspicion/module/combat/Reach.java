package dev.suspicion.module.combat;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;

public class Reach extends Module {
    private final DoubleSetting extra = add(new DoubleSetting("Extra Range", "Dodatkowy zasieg (bloki)", 1.5, 0.5, 3.0));

    public Reach() {
        super("Reach", Category.COMBAT);
    }

    public double extra() {
        return extra.getValue();
    }
}
