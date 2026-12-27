package com.zebra;

import com.zebra.modules.KillAura;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private int px, py, pw, ph;

    public MenuScreen() { super(Text.literal("Zebra Client")); }

    @Override
    protected void init() {
        pw = 240; ph = 150;
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;
        int bw = pw - 40, bx = px + 20;
        addDrawableChild(ButtonWidget.builder(auraLabel(), b -> {
            KillAura.enabled = !KillAura.enabled; b.setMessage(auraLabel());
        }).dimensions(bx, py + 34, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(critLabel(), b -> {
            KillAura.critsOnly = !KillAura.critsOnly; b.setMessage(critLabel());
        }).dimensions(bx, py + 60, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> this.close())
            .dimensions(bx, py + ph - 30, bw, 20).build());
    }

    private Text auraLabel() { return Text.literal("KillAura: " + (KillAura.enabled ? "ON" : "OFF")); }
    private Text critLabel() { return Text.literal("Только криты: " + (KillAura.critsOnly ? "ON" : "OFF")); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) { }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(px, py, px + pw, py + ph, 0xFF0B0B0D);
        int c = 0xFF2A2A2A;
        ctx.fill(px, py, px + pw, py + 1, c);
        ctx.fill(px, py + ph - 1, px + pw, py + ph, c);
        ctx.fill(px, py, px + 1, py + ph, c);
        ctx.fill(px + pw - 1, py, px + pw, py + ph, c);
        ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("ZEBRA"), this.width / 2, py + 12, 0xFFFFFF);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
