package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ElectionChallengeScreen extends Screen {
    public ElectionChallengeScreen() { super(Component.translatable("screen.elections_mod.challenge")); }

    @Override
    protected void init() {
        int panelWidth = Math.min(360, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 + 22;
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.challenge_yes"), button -> {
            ModNetwork.sendToServer(new ModNetwork.ElectionChallengeC2SPacket(true));
            onClose();
        }).bounds(left + 8, top, panelWidth / 2 - 12, 24).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.challenge_no"), button -> {
            ModNetwork.sendToServer(new ModNetwork.ElectionChallengeC2SPacket(false));
            onClose();
        }).bounds(left + panelWidth / 2 + 4, top, panelWidth / 2 - 12, 24).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(360, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 - 72;
        graphics.fill(0, 0, width, height, 0xB8000000);
        graphics.fill(left, top, left + panelWidth, top + 125, 0xF0182634);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFFC18B5A);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFEAF2F5);
        graphics.drawWordWrap(font, Component.translatable("challenge.elections_mod.description",
                Component.literal(ClientEvents.challengeOpponent), ClientEvents.challengeOpponentSupport,
                ClientEvents.challengePlayerSupport), left + 14, top + 34, panelWidth - 28, 0xFFE3E9ED);
        graphics.drawCenteredString(font, Component.translatable("challenge.elections_mod.odds"), width / 2, top + 82, 0xFFFFD18A);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
