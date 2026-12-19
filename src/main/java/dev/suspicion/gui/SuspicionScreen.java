package dev.suspicion.gui;

import dev.suspicion.util.Fonts;

import dev.suspicion.config.ConfigManager;
import dev.suspicion.config.Style;
import dev.suspicion.module.Category;
import dev.suspicion.module.Module;
import dev.suspicion.module.ModuleManager;
import dev.suspicion.setting.BooleanSetting;
import dev.suspicion.setting.DoubleSetting;
import dev.suspicion.setting.Setting;
import dev.suspicion.setting.StringSetting;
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
    private static final int MARGIN = 8;
    private static final int COLUMN_GAP = 4;
    private static final int HEADER_Y = 24;
    private static final int ROWS_TOP = 36;
    private static final int SEARCH_WIDTH = 170;
    private static final int SEARCH_HEIGHT = 10;

    private static final int SWATCH = 6;
    private static final int SWATCH_GAP = 4;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF9A9A9A;
    private static final int DIM = 0xFF666666;
    private static final int HOVER = 0x14FFFFFF;

    private final Set<Module> expanded = new HashSet<>();
    private int scroll;
    private String search = "";
    private boolean editingSearch;
    private DoubleSetting draggingSlider;
    private int draggingX;
    private int draggingWidth;
    private Module bindingModule;
    private StringSetting editingText;

    public SuspicionScreen() {
        super(Text.literal("Suspicion"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99000000);

        Fonts.shadow(context, textRenderer, "SUSPICION", 8, 4, Style.accent());
        drawSearch(context);
        drawPalette(context, mouseX, mouseY);

        Layout layout = buildLayout();
        for (Column column : layout.columns()) {
            context.fill(column.x() - 3, HEADER_Y - 4, column.x() + column.width() - 3, height - 10, 0x59000000);
            context.fill(column.x() - 3, HEADER_Y - 4, column.x() + column.width() - 3, HEADER_Y - 3,
                    Style.translucentAccent(0x40));
            Fonts.shadow(context, textRenderer, column.category().getLabel().toUpperCase(Locale.ROOT),
                    column.x(), HEADER_Y, Style.accent());
        }

        context.enableScissor(0, ROWS_TOP - 2, width, height - 12);
        for (Row row : layout.rows()) {
            boolean hovered = mouseX >= row.x() && mouseX < row.x() + row.width()
                    && mouseY >= row.y() && mouseY < row.y() + row.height();
            if (hovered) {
                roundedFill(context, row.x() - 1, row.y(), row.x() + row.width() - 1, row.y() + row.height(), HOVER);
            }
            switch (row.kind()) {
                case MODULE -> renderModule(context, row);
                case BOOLEAN -> renderBoolean(context, row);
                case SLIDER -> renderSlider(context, row);
                case TEXT -> renderText(context, row);
            }
        }
        context.disableScissor();

        String hint;
        if (bindingModule != null) {
            hint = "Press a key to bind (Del - clear, Esc - cancel)";
        } else if (editingSearch || editingText != null) {
            hint = "Type to edit   |   Enter / Esc - done";
        } else {
            hint = "LMB - toggle   |   RMB - settings   |   MMB - bind   |   Wheel - scroll   |   RShift / ESC - close";
        }
        Fonts.shadow(context, textRenderer, hint, (width - Fonts.width(textRenderer, hint)) / 2, height - 9, DIM);
    }

    private void drawSearch(DrawContext context) {
        int x = (width - SEARCH_WIDTH) / 2;
        int y = 3;
        roundedFill(context, x, y, x + SEARCH_WIDTH, y + SEARCH_HEIGHT, 0x66000000);
        border(context, x, y, SEARCH_WIDTH, SEARCH_HEIGHT, editingSearch ? Style.accent() : 0x22FFFFFF);

        String text;
        int color;
        if (search.isEmpty() && !editingSearch) {
            text = "Search...";
            color = DIM;
        } else {
            text = search + (editingSearch ? "_" : "");
            color = WHITE;
        }
        Fonts.shadow(context, textRenderer, text, x + 4, y + 1, color);
    }

    private void drawPalette(DrawContext context, int mouseX, int mouseY) {
        int total = Style.PALETTE.length * (SWATCH + SWATCH_GAP) - SWATCH_GAP;
        int x = width - total - MARGIN;
        int y = 4;
        for (int i = 0; i < Style.PALETTE.length; i++) {
            int color = Style.PALETTE[i];
            boolean selectedSwatch = i == Style.index();
            boolean hovered = mouseX >= x && mouseX < x + SWATCH && mouseY >= y && mouseY < y + SWATCH;

            context.fill(x, y, x + SWATCH, y + SWATCH, color);
            if (selectedSwatch || hovered) {
                int outline = selectedSwatch ? WHITE : 0x66FFFFFF;
                context.fill(x - 1, y - 1, x + SWATCH + 1, y, outline);
                context.fill(x - 1, y + SWATCH, x + SWATCH + 1, y + SWATCH + 1, outline);
                context.fill(x - 1, y - 1, x, y + SWATCH + 1, outline);
                context.fill(x + SWATCH, y - 1, x + SWATCH + 1, y + SWATCH + 1, outline);
            }
            x += SWATCH + SWATCH_GAP;
        }
    }

    private void renderModule(DrawContext context, Row row) {
        Module module = row.module();
        Fonts.shadow(context, textRenderer, module.getName(), row.x() + 2, row.y() + 1,
                module.isEnabled() ? Style.accent() : GRAY);

        String bind = bindingModule == module ? "..." : module.getKeyBindName();
        if (!bind.isEmpty()) {
            int bindX = row.x() + row.width() - 10 - Fonts.width(textRenderer, bind);
            if (bindX > row.x() + 4 + Fonts.width(textRenderer, module.getName()) + 2) {
                Fonts.shadow(context, textRenderer, bind, bindX, row.y() + 1, DIM);
            }
        }

        if (!module.getSettings().isEmpty()) {
            Fonts.shadow(context, textRenderer, expanded.contains(module) ? "-" : "+",
                    row.x() + row.width() - 7, row.y() + 1, DIM);
        }
    }

    private void renderBoolean(DrawContext context, Row row) {
        BooleanSetting setting = (BooleanSetting) row.setting();
        Fonts.shadow(context, textRenderer, setting.getName(), row.x() + 8, row.y() + 1, GRAY);
        drawToggle(context, row.x() + row.width() - 20, row.y() + 2, setting.isEnabled());
    }

    private void renderSlider(DrawContext context, Row row) {
        DoubleSetting setting = (DoubleSetting) row.setting();
        String value = format(setting.getValue());

        Fonts.shadow(context, textRenderer, setting.getName(), row.x() + 8, row.y(), GRAY);
        Fonts.shadow(context, textRenderer, value,
                row.x() + row.width() - 8 - Fonts.width(textRenderer, value), row.y(), WHITE);

        int trackX = row.x() + 8;
        int trackWidth = row.width() - 18;
        int trackY = row.y() + 10;
        roundedFill(context, trackX, trackY, trackX + trackWidth, trackY + 2, 0x33FFFFFF);
        int filled = (int) Math.round(trackWidth * setting.getRatio());
        roundedFill(context, trackX, trackY, trackX + filled, trackY + 2, Style.accent());
        context.fill(trackX + filled - 1, trackY - 2, trackX + filled + 2, trackY + 4, Style.accent());
    }

    private void renderText(DrawContext context, Row row) {
        StringSetting setting = (StringSetting) row.setting();
        boolean editing = editingText == setting;
        Fonts.shadow(context, textRenderer, setting.getName(), row.x() + 8, row.y() + 1, GRAY);

        String value = setting.getValue() + (editing ? "_" : "");
        Fonts.shadow(context, textRenderer, value,
                row.x() + row.width() - 8 - Fonts.width(textRenderer, value), row.y() + 1,
                editing ? Style.accent() : WHITE);
    }

    private static void drawToggle(DrawContext context, int x, int y, boolean on) {
        roundedFill(context, x, y, x + 16, y + 6, on ? Style.accent() : 0xFF3A3A3A);
        int knobX = on ? x + 9 : x + 2;
        context.fill(knobX, y + 1, knobX + 5, y + 5, on ? 0xFF000000 : 0xFFBBBBBB);
    }

    private static void roundedFill(DrawContext context, int x1, int y1, int x2, int y2, int color) {
        if (x2 - x1 < 2 || y2 - y1 < 2) {
            context.fill(x1, y1, x2, y2, color);
            return;
        }
        context.fill(x1 + 1, y1, x2 - 1, y2, color);
        context.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
        context.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
    }

    private int columnWidth(int count) {
        return Math.max(96, (width - MARGIN * 2 - COLUMN_GAP * (count - 1)) / count);
    }

    private int maxScroll(Layout layout) {
        return Math.max(0, layout.maxContentHeight() - (height - 12 - ROWS_TOP));
    }

    private Layout buildLayout() {
        List<Row> rows = new ArrayList<>();
        List<Column> columns = new ArrayList<>();

        Category[] categories = Category.values();
        int columnWidth = columnWidth(categories.length);
        int x = MARGIN;
        int maxContent = 0;
        String query = search.trim().toLowerCase(Locale.ROOT);

        for (Category category : categories) {
            int y = ROWS_TOP - scroll;
            for (Module module : ModuleManager.INSTANCE.getByCategory(category)) {
                if (!query.isEmpty() && !module.getName().toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                rows.add(new Row(Kind.MODULE, module, null, x, y, columnWidth - 4, 11));
                y += 11;
                if (expanded.contains(module)) {
                    for (Setting<?> setting : module.getSettings()) {
                        if (setting instanceof BooleanSetting) {
                            rows.add(new Row(Kind.BOOLEAN, module, setting, x, y, columnWidth - 4, 10));
                            y += 10;
                        } else if (setting instanceof DoubleSetting) {
                            rows.add(new Row(Kind.SLIDER, module, setting, x, y, columnWidth - 4, 16));
                            y += 16;
                        } else if (setting instanceof StringSetting) {
                            rows.add(new Row(Kind.TEXT, module, setting, x, y, columnWidth - 4, 10));
                            y += 10;
                        }
                    }
                }
            }
            int contentHeight = (y + scroll) - ROWS_TOP;
            maxContent = Math.max(maxContent, contentHeight);
            columns.add(new Column(category, x, HEADER_Y, columnWidth, contentHeight));
            x += columnWidth + COLUMN_GAP;
        }
        return new Layout(rows, columns, maxContent);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int total = Style.PALETTE.length * (SWATCH + SWATCH_GAP) - SWATCH_GAP;
        int swatchX = width - total - MARGIN;
        for (int i = 0; i < Style.PALETTE.length; i++) {
            int x = swatchX + i * (SWATCH + SWATCH_GAP);
            if (mouseX >= x && mouseX < x + SWATCH && mouseY >= 4 && mouseY < 4 + SWATCH) {
                Style.setIndex(i);
                return true;
            }
        }

        int searchX = (width - SEARCH_WIDTH) / 2;
        if (mouseX >= searchX && mouseX < searchX + SEARCH_WIDTH
                && mouseY >= 3 && mouseY < 3 + SEARCH_HEIGHT) {
            editingSearch = true;
            editingText = null;
            bindingModule = null;
            return true;
        }
        editingSearch = false;

        for (Row row : buildLayout().rows()) {
            if (mouseX < row.x() || mouseX >= row.x() + row.width()
                    || mouseY < row.y() || mouseY >= row.y() + row.height()
                    || mouseY < ROWS_TOP - 2 || mouseY > height - 12) {
                continue;
            }
            switch (row.kind()) {
                case MODULE -> {
                    if (button == 2) {
                        bindingModule = row.module();
                    } else if (button == 1) {
                        if (!row.module().getSettings().isEmpty()) {
                            if (!expanded.remove(row.module())) {
                                expanded.add(row.module());
                            }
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
                        draggingX = row.x() + 8;
                        draggingWidth = row.width() - 18;
                        updateSlider(mouseX);
                        return true;
                    }
                }
                case TEXT -> {
                    if (button == 0) {
                        editingText = (StringSetting) row.setting();
                        editingSearch = false;
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll = (int) MathHelper.clamp(scroll - amount * 12, 0, maxScroll(buildLayout()));
        return true;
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
        if (editingSearch) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (!search.isEmpty()) {
                    search = search.substring(0, search.length() - 1);
                }
            } else if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
                editingSearch = false;
            }
            return true;
        }
        if (editingText != null) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                String value = editingText.getValue();
                if (!value.isEmpty()) {
                    editingText.setValue(value.substring(0, value.length() - 1));
                }
            } else if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_ESCAPE) {
                editingText = null;
            }
            return true;
        }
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
    public boolean charTyped(char chr, int modifiers) {
        if (editingSearch) {
            if (chr >= 32 && chr != 127) {
                search += chr;
            }
            return true;
        }
        if (editingText != null) {
            if (chr >= 32 && chr != 127 && editingText.getValue().length() < 24) {
                editingText.setValue(editingText.getValue() + chr);
            }
            return true;
        }
        return super.charTyped(chr, modifiers);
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
        MODULE, BOOLEAN, SLIDER, TEXT
    }

    private record Row(Kind kind, Module module, Setting<?> setting, int x, int y, int width, int height) {
    }

    private record Column(Category category, int x, int y, int width, int contentHeight) {
    }

    private record Layout(List<Row> rows, List<Column> columns, int maxContentHeight) {
    }
}
