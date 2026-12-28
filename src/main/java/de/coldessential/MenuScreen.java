package de.coldessential;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private final List<ItemStack> items = new ArrayList<>();

    public MenuScreen() {
        super(Text.literal("Cold Essential"));
    }

    @Override
    protected void init() {
        // Jede Item-Sorte aus dem Inventar einmal
        LinkedHashMap<String, ItemStack> found = new LinkedHashMap<>();
        var inv = client.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (!s.isEmpty()) found.putIfAbsent(Config.id(s), s);
        }
        items.clear();
        items.addAll(found.values());
        for (int i = 0; i < items.size(); i++) {
            String id = Config.id(items.get(i));
            addSelectableChild(ButtonWidget.builder(Text.empty(), b -> {
                if (!Config.data.lockedItems.remove(id)) Config.data.lockedItems.add(id);
                Config.save();
            }).dimensions(x(i), y(i), 22, 22).build());
        }
        var code = new net.minecraft.client.gui.widget.TextFieldWidget(textRenderer, width - 95, 6, 90, 16, Text.literal("Creator Code"));
        code.setMaxLength(16);
        code.setText(Config.data.creatorCode);
        code.setPlaceholder(Text.literal("Creator Code"));
        code.setChangedListener(v -> {
            Config.data.creatorCode = v;
            Config.save();
        });
        addDrawableChild(code);
        addSelectableChild(ButtonWidget.builder(state(), b -> {
            Config.data.enabled = !Config.data.enabled;
            Config.save();
            b.setMessage(state());
        }).dimensions(width / 2 - 108, height - 34, 105, 20).build());
        addSelectableChild(ButtonWidget.builder(design(), b -> {
            Config.data.theme = (Config.data.theme + 1) % Backgrounds.NAMES.length;
            Config.save();
            b.setMessage(design());
        }).dimensions(width / 2 + 3, height - 34, 105, 20).build());
    }

    private int x(int i) { return width / 2 - 107 + (i % 9) * 24; }
    private int y(int i) { return 55 + (i / 9) * 24; }

    private Text state() {
        return Text.literal("Mod: " + (Config.data.enabled ? "§aAN" : "§cAUS"));
    }

    private Text design() {
        return Text.literal("Design: " + Backgrounds.NAMES[Math.floorMod(Config.data.theme, Backgrounds.NAMES.length)]);
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        Backgrounds.draw(c, width, height, Config.data.theme);
        int l = width / 2 - 118, r = width / 2 + 118;
        box(c, l - 1, 7, r - l + 2, height - 14, 0xFF7FD4FF);
        box(c, l, 8, r - l, height - 16, 0xE0121626);
        c.fillGradient(l + 2, 10, r - 2, 46, 0x604AB8FF, 0x00121626);
    }

    private static void box(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 2, y + h - 2, color);
        c.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    private static boolean over(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void button(DrawContext c, int x, Text text, int mx, int my) {
        int y = height - 34;
        box(c, x, y, 105, 20, over(mx, my, x, y, 105, 20) ? 0xFF7FD4FF : 0xFF3A4668);
        box(c, x + 1, y + 1, 103, 18, 0xFF1D2540);
        c.drawCenteredTextWithShadow(textRenderer, text, x + 52, y + 6, 0xFFFFFFFF);
    }

    // Eigene Pixelschrift: 7 Zeilen je Buchstabe, 5 Bit breit
    private static final String CHARS = "COLDESNTIA";
    private static final int[][] GLYPHS = {
        {14,17,16,16,16,17,14}, {14,17,17,17,17,17,14}, {16,16,16,16,16,16,31}, {30,17,17,17,17,17,30},
        {31,16,16,30,16,16,31}, {15,16,16,14,1,1,30}, {17,25,21,19,17,17,17}, {31,4,4,4,4,4,4},
        {31,4,4,4,4,4,31}, {14,17,17,31,17,17,17}};

    private void title(DrawContext c, int x, int y) {
        String word = "COLD ESSENTIAL";
        int[] shade = {0xFFFFFFFF, 0xFFE4F8FF, 0xFFC4EEFF, 0xFFA0E2FF, 0xFF7CD0FF, 0xFF5AB8F8, 0xFF3F9BEA};
        for (int n = 0; n < word.length(); n++) {
            int g = CHARS.indexOf(word.charAt(n));
            if (g < 0) continue;
            for (int row = 0; row < 7; row++) for (int col = 0; col < 5; col++) {
                if ((GLYPHS[g][row] & (16 >> col)) == 0) continue;
                int px = x + n * 12 + col * 2, py = y + row * 2;
                c.fill(px + 1, py + 1, px + 3, py + 3, 0xFF0B2A55);
                c.fill(px, py, px + 2, py + 2, shade[row]);
            }
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        title(c, width / 2 - 83, 17);
        c.drawCenteredTextWithShadow(textRenderer, "Drop Protection: Item anklicken", width / 2, 39, 0xFF9FB4D8);
        String tip = null;
        for (int i = 0; i < items.size(); i++) {
            boolean locked = Config.data.lockedItems.contains(Config.id(items.get(i)));
            boolean hover = over(mouseX, mouseY, x(i), y(i), 22, 22);
            box(c, x(i), y(i), 22, 22, locked ? 0xFFFF5566 : hover ? 0xFF7FD4FF : 0xFF3A4668);
            box(c, x(i) + 1, y(i) + 1, 20, 20, locked ? 0xFF5A1E2C : 0xFF1D2540);
            c.drawItem(items.get(i), x(i) + 3, y(i) + 3);
            if (hover) tip = items.get(i).getName().getString() + (locked ? " (gesperrt)" : "");
        }
        button(c, width / 2 - 108, state(), mouseX, mouseY);
        button(c, width / 2 + 3, design(), mouseX, mouseY);
        if (tip != null) c.drawCenteredTextWithShadow(textRenderer, tip, width / 2, height - 48, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
