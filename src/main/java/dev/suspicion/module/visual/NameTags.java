package dev.suspicion.module.visual;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;

public class NameTags extends Module {
    private final DoubleSetting range = add(new DoubleSetting("Range", "Zasieg (bloki)", 64.0, 8.0, 256.0));

    public NameTags() {
        super("NameTags", Category.VISUALS);
    }

    public double getRange() {
        return range.getValue();
    }
}
