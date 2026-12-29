package pl.dino;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class EditScreen extends Screen {
    private Mod dragged;
    private int offX, offY;

    public EditScreen() { super(Text.literal("DinoClient")); }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("MODY"), b -> client.setScreen(new ModsScreen(this)))
                .dimensions(width / 2 - 50, height / 2 - 10, 100, 20).build());
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, "DinoClient - przeciagaj elementy myszka", width / 2, height / 2 - 28, 0xFF55FF55);
        for (Mod m : Mod.values())
            if (m.hud && m.on) c.fill(m.x - 2, m.y - 2, m.x + m.w + 2, m.y + m.h + 2, 0x40FFFFFF);
        Hud.render(c, client, true);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        for (Mod m : Mod.values()) {
            if (m.hud && m.on && click.x() >= m.x && click.x() <= m.x + m.w && click.y() >= m.y && click.y() <= m.y + m.h) {
                dragged = m;
                offX = (int) click.x() - m.x;
                offY = (int) click.y() - m.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(click, dx, dy);
        dragged.x = Math.max(0, Math.min(width - dragged.w, (int) click.x() - offX));
        dragged.y = Math.max(0, Math.min(height - dragged.h, (int) click.y() - offY));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragged = null;
        return super.mouseReleased(click);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
