package dev.suspicion.gui;

import dev.suspicion.config.ConfigManager;
import dev.suspicion.config.Style;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.setting.BooleanSetting;
import dev.suspicion.setting.DoubleSetting;
import dev.suspicion.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SuspicionScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_TOP = 68;
    private static final int TAB_Y = 50;
    private static final int TAB_HEIGHT = 12;

    private static final int SWATCH = 7;
    private static final int SWATCH_GAP = 4;
    private static final int SWATCH_Y = 30;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF9A9A9A;
    private static final int DIM = 0xFF666666;
    private static final int HOVER = 0x1AFFFFFF;

    private final Set<Module> expanded = new HashSet<>();
    private Category selected = Category.COMBAT;
    private int scroll;
    private DoubleSetting draggingSlider;
    private int draggingX;
    private int draggingWidth;
    private Module bindingModule;

    public SuspicionScreen() {
        super(Text.literal("Suspicion"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99000000);

        String title = "SUSPICION";
        context.drawTextWithShadow(textRenderer, title, (width - textRenderer.getWidth(title)) / 2, 12, WHITE);
        drawPalette(context, mouseX, mouseY);
        drawTabs(context, mouseX, mouseY);

        Layout layout = buildLayout();
        int panelHeight = panelHeight(layout);

        drawGlassPanel(context, panelX(), PANEL_TOP, PANEL_WIDTH, panelHeight);

        context.enableScissor(panelX(), PANEL_TOP, panelX() + PANEL_WIDTH, PANEL_TOP + panelHeight);
        for (Row row : layout.rows()) {
            boolean hovered = mouseX >= row.x() && mouseX < row.x() + row.width()
                    && mouseY >= row.y() && mouseY < row.y() + row.height();
            if (hovered) {
                context.fill(row.x() + 4, row.y(), row.x() + row.width() - 4, row.y() + row.height(), HOVER);
            }

            switch (row.kind()) {
                case MODULE -> renderModule(context, row);
                case BOOLEAN -> renderBoolean(context, row);
                case SLIDER -> renderSlider(context, row);
            }
        }
        context.disableScissor();

        String hint = bindingModule != null
                ? "Press a key to bind (Del - clear, Esc - cancel)"
                : "RMB - settings   |   MMB - bind   |   Wheel - scroll   |   RShift / ESC - close";
        context.drawTextWithShadow(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, height - 38, DIM);
    }

    private static void drawGlassPanel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x - 3, y + 3, x + width + 3, y + height + 3, 0x22000000);
        context.fill(x - 1, y + 1, x + width + 1, y + height + 1, 0x33000000);
        context.fillGradient(x, y, x + width, y + height, 0xCC101010, 0x99101010);
        context.fill(x, y, x + width, y + 1, 0x33FFFFFF);
        border(context, x, y, width, height, Style.translucentAccent(0x50));
    }

    private void drawPalette(DrawContext context, int mouseX, int mouseY) {
        int x = swatchStartX();
        for (int i = 0; i < Style.PALETTE.length; i++) {
            int color = Style.PALETTE[i];
            boolean selectedSwatch = i == Style.index();
            boolean hovered = mouseX >= x && mouseX < x + SWATCH && mouseY >= SWATCH_Y && mouseY < SWATCH_Y + SWATCH;

            context.fill(x, SWATCH_Y, x + SWATCH, SWATCH_Y + SWATCH, color);
            if (selectedSwatch || hovered) {
                int outline = selectedSwatch ? WHITE : 0x66FFFFFF;
                context.fill(x - 1, SWATCH_Y - 1, x + SWATCH + 1, SWATCH_Y, outline);
                context.fill(x - 1, SWATCH_Y + SWATCH, x + SWATCH + 1, SWATCH_Y + SWATCH + 1, outline);
                context.fill(x - 1, SWATCH_Y - 1, x, SWATCH_Y + SWATCH + 1, outline);
                context.fill(x + SWATCH, SWATCH_Y - 1, x + SWATCH + 1, SWATCH_Y + SWATCH + 1, outline);
            }
            x += SWATCH + SWATCH_GAP;
        }
    }

    private void drawTabs(DrawContext context, int mouseX, int mouseY) {
        for (Tab tab : buildTabs()) {
            boolean isSelected = tab.category() == selected;
            boolean hovered = mouseX >= tab.x() && mouseX < tab.x() + tab.width()
                    && mouseY >= tab.y() && mouseY < tab.y() + TAB_HEIGHT;

            int color = isSelected ? Style.accent() : (hovered ? WHITE : GRAY);
            context.drawTextWithShadow(textRenderer, tab.category().getLabel(), tab.x() + 6, tab.y(), color);
            if (isSelected) {
                context.fill(tab.x() + 4, tab.y() + 10, tab.x() + tab.width() - 4, tab.y() + 11, Style.accent());
            }
        }
    }

    private List<Tab> buildTabs() {
        List<Tab> tabs = new ArrayList<>();
        int total = 0;
        for (Category category : Category.values()) {
            total += textRenderer.getWidth(category.getLabel()) + 12;
        }
        int x = Math.max(8, (width - total) / 2);
        for (Category category : Category.values()) {
            int tabWidth = textRenderer.getWidth(category.getLabel()) + 12;
            tabs.add(new Tab(category, x, TAB_Y, tabWidth));
            x += tabWidth;
        }
        return tabs;
    }

    private void renderModule(DrawContext context, Row row) {
        Module module = row.module();
        context.drawTextWithShadow(textRenderer, module.getName(), row.x() + 8, row.y() + 4,
                module.isEnabled() ? Style.accent() : GRAY);

        String bind = bindingModule == module ? "..." : module.getKeyBindName();
        if (!bind.isEmpty()) {
            context.drawTextWithShadow(textRenderer, bind,
                    row.x() + row.width() - 38 - textRenderer.getWidth(bind), row.y() + 4, WHITE);
        }

        if (!module.getSettings().isEmpty()) {
            context.drawTextWithShadow(textRenderer, expanded.contains(module) ? "v" : ">",
                    row.x() + row.width() - 30, row.y() + 4, DIM);
        }
        drawCheck(context, row.x() + row.width() - 18, row.y() + 5, module.isEnabled());
    }

    private void renderBoolean(DrawContext context, Row row) {
        BooleanSetting setting = (BooleanSetting) row.setting();
        context.drawTextWithShadow(textRenderer, setting.getName(), row.x() + 16, row.y() + 3, GRAY);
        drawCheck(context, row.x() + row.width() - 18, row.y() + 4, setting.isEnabled());
    }

    private void renderSlider(DrawContext context, Row row) {
        DoubleSetting setting = (DoubleSetting) row.setting();
        String value = format(setting.getValue());

        context.drawTextWithShadow(textRenderer, setting.getName(), row.x() + 16, row.y() + 2, GRAY);
        context.drawTextWithShadow(textRenderer, value,
                row.x() + row.width() - 18 - textRenderer.getWidth(value), row.y() + 2, WHITE);

        int trackX = row.x() + 16;
        int trackWidth = row.width() - 34;
        int trackY = row.y() + 15;
        context.fill(trackX, trackY, trackX + trackWidth, trackY + 2, 0x33FFFFFF);
        int filled = (int) Math.round(trackWidth * setting.getRatio());
        context.fill(trackX, trackY, trackX + filled, trackY + 2, Style.accent());
        context.fill(trackX + filled - 1, trackY - 3, trackX + filled + 2, trackY + 5, Style.accent());
    }

    private static void drawCheck(DrawContext context, int x, int y, boolean on) {
        if (on) {
            context.fill(x, y, x + 7, y + 7, Style.accent());
        } else {
            context.fill(x, y, x + 7, y + 1, DIM);
            context.fill(x, y + 6, x + 7, y + 7, DIM);
            context.fill(x, y, x + 1, y + 7, DIM);
            context.fill(x + 6, y, x + 7, y + 7, DIM);
        }
    }

    private int swatchStartX() {
        int total = Style.PALETTE.length * (SWATCH + SWATCH_GAP) - SWATCH_GAP;
        return (width - total) / 2;
    }

    private int panelX() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int visibleHeight() {
        return Math.max(24, height - 40 - PANEL_TOP);
    }

    private int panelHeight(Layout layout) {
        return Math.min(visibleHeight(), layout.contentHeight() + 16);
    }

    private int maxScroll(Layout layout) {
        return Math.max(0, layout.contentHeight() + 16 - visibleHeight());
    }

    private Layout buildLayout() {
        List<Row> rows = new ArrayList<>();
        int x = panelX();
        int y = PANEL_TOP + 8 - scroll;

        for (Module module : ModuleManager.INSTANCE.getByCategory(selected)) {
            rows.add(new Row(Kind.MODULE, module, null, x + 6, y, PANEL_WIDTH - 12, 16));
            y += 16;
            if (expanded.contains(module)) {
                for (Setting<?> setting : module.getSettings()) {
                    if (setting instanceof BooleanSetting) {
                        rows.add(new Row(Kind.BOOLEAN, module, setting, x + 6, y, PANEL_WIDTH - 12, 14));
                        y += 14;
                    } else if (setting instanceof DoubleSetting) {
                        rows.add(new Row(Kind.SLIDER, module, setting, x + 6, y, PANEL_WIDTH - 12, 22));
                        y += 22;
                    }
                }
            }
        }

        int contentHeight = (y + scroll) - (PANEL_TOP + 8);
        return new Layout(rows, contentHeight);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int swatchX = swatchStartX();
        for (int i = 0; i < Style.PALETTE.length; i++) {
            int x = swatchX + i * (SWATCH + SWATCH_GAP);
            if (mouseX >= x && mouseX < x + SWATCH && mouseY >= SWATCH_Y && mouseY < SWATCH_Y + SWATCH) {
                Style.setIndex(i);
                return true;
            }
        }

        for (Tab tab : buildTabs()) {
            if (mouseX >= tab.x() && mouseX < tab.x() + tab.width()
                    && mouseY >= tab.y() && mouseY < tab.y() + TAB_HEIGHT) {
                selected = tab.category();
                scroll = 0;
                return true;
            }
        }

        Layout layout = buildLayout();
        int panelBottom = PANEL_TOP + panelHeight(layout);
        if (mouseY < PANEL_TOP || mouseY >= panelBottom) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        for (Row row : layout.rows()) {
            if (mouseX < row.x() || mouseX >= row.x() + row.width()
                    || mouseY < row.y() || mouseY >= row.y() + row.height()) {
                continue;
            }
            switch (row.kind()) {
                case MODULE -> {
                    if (button == 2) {
                        bindingModule = row.module();
                    } else if (button == 1 && !row.module().getSettings().isEmpty()) {
                        if (!expanded.remove(row.module())) {
                            expanded.add(row.module());
                        }
                    } else if (button == 0) {
                        row.module().toggle();
                    }
                    return true;
                }
                case BOOLEAN -> {
                    if (button == 0) {
                        ((BooleanSetting) row.setting()).toggle();
                        return true;
                    }
                }
                case SLIDER -> {
                    if (button == 0) {
                        draggingSlider = (DoubleSetting) row.setting();
                        draggingX = row.x() + 16;
                        draggingWidth = row.width() - 34;
                        updateSlider(mouseX);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (mouseX >= panelX() && mouseX < panelX() + PANEL_WIDTH && mouseY >= PANEL_TOP) {
            scroll = (int) MathHelper.clamp(scroll - amount * 16, 0, maxScroll(buildLayout()));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSlider != null) {
            updateSlider(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider != null && button == 0) {
            draggingSlider = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSlider(double mouseX) {
        if (draggingSlider == null) {
            return;
        }
        draggingSlider.setFromRatio((mouseX - draggingX) / draggingWidth);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindingModule = null;
            } else if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                bindingModule.setKeyBind(-1);
                bindingModule = null;
            } else {
                bindingModule.setKeyBind(keyCode);
                bindingModule = null;
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        ConfigManager.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static void border(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y, x + 1, y + height, color);
        context.fill(x + width - 1, y, x + width, y + height, color);
    }

    private enum Kind {
        MODULE, BOOLEAN, SLIDER
    }

    private record Row(Kind kind, Module module, Setting<?> setting, int x, int y, int width, int height) {
    }

    private record Tab(Category category, int x, int y, int width) {
    }

    private record Layout(List<Row> rows, int contentHeight) {
    }
}
