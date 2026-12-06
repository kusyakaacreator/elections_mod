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
        int buttonWidth = buttonWidth();
        int totalWidth = buttonWidth * 6 + 5 * 4;
        int x = (width - totalWidth) / 2;
        int y = height - 76;
        String[] labels = {"Ⅱ", "x1", "x2", "x3", "x4", "x5"};
        for (int i = 0; i < labels.length; i++) {
            final int speedChoice = i;
            addRenderableWidget(Button.builder(Component.literal(labels[i]), b -> {
                ModNetwork.setSpeed(speedChoice);
                ClientEvents.speed = speedChoice;
            }).bounds(x + i * (buttonWidth + 4), y + 34, buttonWidth, 24).build());
        }
    }

    private int buttonWidth() {
        return Math.min(76, Math.max(34, (width - 48) / 6));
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
        int buttonWidth = buttonWidth();
        int totalWidth = buttonWidth * 6 + 5 * 4;
        int panelLeft = (width - totalWidth - 24) / 2;
        g.fill(panelLeft, y, panelLeft + totalWidth + 24, y + 70, 0xF0182634);
        g.fill(width / 2 - 137, y, width / 2 + 137, y + 2, 0xFF67C6D9);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.time"), width / 2, y + 9, 0xFFEAF2F5);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.day_rate"), width / 2, y + 22, 0xFF9FB5C0);
        super.render(g, mouseX, mouseY, partialTick);
        int firstButtonX = (width - totalWidth) / 2;
        for (int i = 0; i < 6; i++) {
            int x = firstButtonX + i * (buttonWidth + 4);
            if (ClientEvents.speed == i) g.fill(x, height - 42 + slide, x + buttonWidth, height - 40 + slide, 0xFF67C6D9);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
