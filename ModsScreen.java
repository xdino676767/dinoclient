package pl.dino;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ModsScreen extends Screen {
    private final Screen parent;
    private final List<ButtonWidget> buttons = new ArrayList<>();
    private String query = "";

    public ModsScreen(Screen parent) {
        super(Text.literal("Mody"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        buttons.clear();
        TextFieldWidget search = new TextFieldWidget(textRenderer, width / 2 - 100, 24, 200, 20, Text.literal("Szukaj"));
        search.setPlaceholder(Text.literal("Szukaj moda..."));
        search.setText(query);
        search.setChangedListener(s -> { query = s; refresh(); });
        addDrawableChild(search);
        setInitialFocus(search);
        refresh();
        addDrawableChild(ButtonWidget.builder(Text.literal("Wroc"), b -> close())
                .dimensions(width / 2 - 50, height - 26, 100, 20).build());
    }

    private void refresh() {
        buttons.forEach(this::remove);
        buttons.clear();
        int i = 0;
        for (Mod m : Mod.values()) {
            if (!m.label.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;
            ButtonWidget b = ButtonWidget.builder(label(m), btn -> {
                m.on = !m.on;
                btn.setMessage(label(m));
            }).dimensions(width / 2 - 155 + (i % 2) * 160, 52 + (i / 2) * 24, 150, 20).build();
            buttons.add(addDrawableChild(b));
            i++;
        }
    }

    private Text label(Mod m) { return Text.literal(m.label + (m.on ? ": §aON" : ": §cOFF")); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Mody DinoClient", width / 2, 10, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
