package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ReferendumScreen extends Screen {
    private final String region;
    public ReferendumScreen(String region) {
        super(Component.translatable("screen.elections_mod.referendum"));
        this.region = region == null ? "" : region;
    }
    @Override protected void init() {
        int panelWidth = Math.min(360, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 + 8;
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.support_union"), b -> {
            ModNetwork.sendToServer(new ModNetwork.ReferendumVoteC2SPacket(0));
            minecraft.setScreen(null);
        }).bounds(left + 8, top, panelWidth - 16, 22).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.support_independence"), b -> {
            ModNetwork.sendToServer(new ModNetwork.ReferendumVoteC2SPacket(1));
            minecraft.setScreen(null);
        }).bounds(left + 8, top + 27, panelWidth - 16, 22).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.abstain"), b -> {
            ModNetwork.sendToServer(new ModNetwork.ReferendumVoteC2SPacket(2));
            minecraft.setScreen(null);
        }).bounds(left + 8, top + 54, panelWidth - 16, 22).build());
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(380, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 - 72;
        g.fill(0, 0, width, height, 0xA0000000);
        g.fill(left, top, left + panelWidth, top + 164, 0xF0182634);
        g.fill(left, top, left + panelWidth, top + 2, 0xFF67C6D9);
        g.drawCenteredString(font, title, width / 2, top + 10, 0xFFEAF2F5);
        Component regionName = Component.translatable("region.elections_mod." + region);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.referendum_region", regionName),
                width / 2, top + 34, 0xFFFFD66E);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.referendum_prompt"),
                width / 2, top + 54, 0xFFB9C9D0);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.referendum_explain"),
                width / 2, top + 68, 0xFF9FB5C0);
        g.drawCenteredString(font, Component.translatable("screen.elections_mod.referendum_mixed_electorate"),
                width / 2, top + 82, 0xFF9FB5C0);
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
