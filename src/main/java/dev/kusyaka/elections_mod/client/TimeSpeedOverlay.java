package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TimeSpeedOverlay extends Screen {
    private int age;

    public TimeSpeedOverlay() { super(Component.translatable("screen.elections_mod.time")); }

    @Override
    protected void init() {
        int panelWidth = 250;
        int x = (width - panelWidth) / 2;
        int y = height - 76;
        for (int i = 1; i <= 3; i++) {
            final int speedChoice = i;
            addRenderableWidget(Button.builder(Component.literal("x" + i), b -> {
                ModNetwork.setSpeed(speedChoice);
                ClientEvents.speed = speedChoice;
            }).bounds(x + 12 + (i - 1) * 76, y + 34, 68, 24).build());
        }
    }

    @Override
    public void tick() {
        age++;
        if (age > 90) onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int slide = Math.max(0, 76 - age * 12);
        int y = height - 76 + slide;
        for (GuiEventListener child : children()) {
            if (child instanceof Button button) button.setY(y + 34);
        }
        g.fill(width / 2 - 137, y, width / 2 + 137, y + 70, 0xF0182634);
        g.fill(width / 2 - 137, y, width / 2 + 137, y + 2, 0xFF67C6D9);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.time"), width / 2, y + 9, 0xFFEAF2F5);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.day_rate"), width / 2, y + 22, 0xFF9FB5C0);
        super.render(g, mouseX, mouseY, partialTick);
        for (int i = 1; i <= 3; i++) {
            int x = width / 2 - 125 + (i - 1) * 76;
            if (ClientEvents.speed == i) g.fill(x, height - 42 + slide, x + 68, height - 40 + slide, 0xFF67C6D9);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
