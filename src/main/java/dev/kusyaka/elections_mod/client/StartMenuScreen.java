package dev.kusyaka.elections_mod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class StartMenuScreen extends Screen {
    private long openedAt;

    public StartMenuScreen() {
        super(Component.translatable("screen.elections_mod.start"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.start"), button ->
                minecraft.setScreen(new CharacterCreatorScreen())).bounds(width / 2 - 95, height / 2 + 55, 190, 32).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderDashboard(graphics);
        int pulse = (int)(Math.sin((System.currentTimeMillis() - openedAt) / 300.0) * 6);
        graphics.drawCenteredString(font, Component.literal("DIPLOMATECRAFT"), width / 2, height / 2 - 45, 0xFFE8F4F7);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.subtitle"), width / 2, height / 2 - 23, 0xFF70C5D8);
        graphics.fill(width / 2 - 72, height / 2 + 3, width / 2 + 72, height / 2 + 5, 0xFF4B90A2);
        graphics.fill(width / 2 - 190, height / 2 - 110, width / 2 - 184, height / 2 + 101, 0xFF33495D);
        graphics.fill(width / 2 + 184, height / 2 - 110, width / 2 + 190, height / 2 + 101, 0xFF33495D);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.fill(width / 2 - 99, height / 2 + 54 + pulse, width / 2 + 99, height / 2 + 56 + pulse, 0x6678D3E5);
    }

    static void renderDashboard(GuiGraphics graphics) {
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        graphics.fill(0, 0, w, h, 0xE90E1722);
        graphics.fill(0, 0, w, 44, 0xF0142230);
        graphics.fill(0, h - 26, w, h, 0xF0142230);
        graphics.fill(20, 54, w - 20, h - 38, 0xAA182633);
        graphics.fill(20, 54, w - 20, 56, 0xFF2E5263);
        graphics.drawString(net.minecraft.client.Minecraft.getInstance().font, "DC // GOVERNANCE", 32, 18, 0xFFA8D4DE, false);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void onClose() {
        if (minecraft.player != null) return;
        super.onClose();
    }
}
