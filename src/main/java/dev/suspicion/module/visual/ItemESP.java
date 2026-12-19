package dev.suspicion.module.visual;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;

public class ItemESP extends Module {
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg (bloki)", 32.0, 8.0, 128.0));

    public ItemESP() {
        super("ItemESP", Category.VISUALS);
    }

    public double getRange() {
        return range.getValue();
    }
}
