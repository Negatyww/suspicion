package dev.suspicion.module.client;

import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.setting.DoubleSetting;

public class GuiSettings extends Module {
    private final DoubleSetting fontSize = add(new DoubleSetting("Font Size", "Rozmiar czcionki GUI", 10.0, 8.0, 14.0));

    public GuiSettings() {
        super("GUI Settings", Category.CLIENT);
    }

    public int getFontSizeInt() {
        return (int) Math.round(fontSize.getValue());
    }
}
