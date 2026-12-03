package dev.kusyaka.elections_mod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RatingOverlay extends Screen {
    private int age;

    public RatingOverlay() { super(Component.translatable("screen.elections_mod.rating")); }

    @Override
    public void tick() {
        if (++age > 100) onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(280, width - 20);
        int left = (width - panelWidth) / 2;
        int top = height - 76 + Math.max(0, 76 - age * 12);
        graphics.fill(left, top, left + panelWidth, top + 70, 0xF0182634);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF67C6D9);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.rating"), width / 2, top + 12, 0xFFEAF2F5);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.rating_value", ClientEvents.rating),
                width / 2, top + 29, 0xFF9FB5C0);
        graphics.fill(left + 15, top + 48, left + panelWidth - 15, top + 55, 0xFF2A3A48);
        graphics.fill(left + 15, top + 48, left + 15 + (panelWidth - 30) * ClientEvents.rating / 100, top + 55, 0xFF67C6D9);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
