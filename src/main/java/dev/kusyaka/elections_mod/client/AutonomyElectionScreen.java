package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.network.ModNetwork.AutonomyCandidateState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Shows the four candidates in a scheduled autonomy election and the post-independence switch action. */
public final class AutonomyElectionScreen extends Screen {
    public AutonomyElectionScreen() {
        super(Component.translatable("screen.elections_mod.autonomy_title"));
    }

    private int panelWidth() { return Math.min(680, Math.max(220, width - 20)); }
    private int panelHeight() { return Math.min(430, Math.max(220, height - 16)); }
    private int cardHeight() { return Math.max(50, Math.min(94, (panelHeight() - 150) / 2)); }
    private int panelLeft() { return (width - panelWidth()) / 2; }
    private int panelTop() { return (height - panelHeight()) / 2; }

    @Override
    protected void init() {
        int left = panelLeft();
        int top = panelTop();
        int panelW = panelWidth();
        int cardW = (panelW - 42) / 2;
        int cardH = cardHeight();
        List<AutonomyCandidateState> candidates = ClientEvents.autonomyCandidates;
        for (int i = 0; i < candidates.size() && i < 4; i++) {
            final int index = i;
            int col = i % 2;
            int row = i / 2;
            int x = left + 14 + col * (cardW + 14);
            int y = top + 62 + row * (cardH + 6);
            Button support = Button.builder(Component.literal("+"), button -> {
                ModNetwork.sendToServer(new ModNetwork.AutonomyInfluenceC2SPacket(index));
                onClose();
            }).bounds(x + cardW - 24, y + cardH - 22, 18, 18).build();
            support.active = ClientEvents.autonomyCanInfluence;
            addRenderableWidget(support);
        }

        int switchY = top + panelHeight() - 48;
        for (int i = 0; i < ClientEvents.autonomySwitchableRegions.size() && i < 3; i++) {
            String region = ClientEvents.autonomySwitchableRegions.get(i);
            int switchCount = Math.min(3, ClientEvents.autonomySwitchableRegions.size());
            int buttonWidth = Math.min(200, (panelW - 28 - (switchCount - 1) * 4) / Math.max(1, switchCount));
            int x = left + 14 + i * (buttonWidth + 4);
            addRenderableWidget(Button.builder(Component.translatable("screen.elections_mod.autonomy_switch",
                    Component.translatable("region.elections_mod." + region)), button -> {
                ModNetwork.sendToServer(new ModNetwork.SwitchToIndependentRegionC2SPacket(region));
                onClose();
            }).bounds(x, switchY, buttonWidth, 24).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("menu.elections_mod.exit"), button -> onClose())
                .bounds(width / 2 - 60, top + panelHeight() - 21, 120, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xD90B111A);
        int left = panelLeft();
        int top = panelTop();
        int panelW = panelWidth();
        int panelH = panelHeight();
        int cardH = cardHeight();
        g.fill(left, top, left + panelW, top + panelH, 0xF0182634);
        g.fill(left, top, left + panelW, top + 3, 0xFF67C6D9);
        g.drawCenteredString(font, title, width / 2, top + 13, 0xFFF0F6F8);
        g.drawCenteredString(font, Component.translatable("region.elections_mod." + ClientEvents.autonomyRegion),
                width / 2, top + 34, 0xFFFFD66E);

        if (ClientEvents.autonomyElectionActive) {
            Component status = ClientEvents.autonomyAlreadyInfluenced
                    ? Component.translatable("screen.elections_mod.autonomy_influence_used")
                    : ClientEvents.autonomyCanInfluence
                    ? Component.translatable("screen.elections_mod.autonomy_active")
                    : Component.translatable("screen.elections_mod.autonomy_cannot_influence");
            g.drawCenteredString(font, status, width / 2, top + 49, 0xFFB8C9D1);
        } else if (!ClientEvents.autonomySwitchableRegions.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_independent"),
                    width / 2, top + 49, 0xFF8DD59B);
        } else {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_next", ClientEvents.autonomyNextDate,
                    ClientEvents.autonomyDaysUntilNext), width / 2, top + 49, 0xFFB8C9D1);
        }

        List<AutonomyCandidateState> candidates = ClientEvents.autonomyCandidates;
        int cardW = (panelW - 42) / 2;
        for (int i = 0; i < candidates.size() && i < 4; i++) {
            AutonomyCandidateState candidate = candidates.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = left + 14 + col * (cardW + 14);
            int y = top + 62 + row * (cardH + 6);
            g.fill(x, y, x + cardW, y + cardH, 0xFF202F3B);
            g.fill(x, y, x + 3, y + cardH, candidate.separatist() ? 0xFFE07070 : 0xFF67BBD0);
            var face = PortraitTextures.location(candidate.portrait(), candidate.female());
            int faceSize = Math.min(32, cardH - 24);
            g.blit(face, x + 8, y + 7, 0, 0, faceSize, faceSize, 210, 210);
            int textX = x + faceSize + 15;
            g.drawString(font, font.plainSubstrByWidth(candidate.name(), Math.max(40, cardW - faceSize - 22)), textX, y + 7, 0xFFF0F5F7);
            g.drawString(font, font.plainSubstrByWidth(Component.translatable(candidate.platformKey()).getString(),
                    Math.max(40, cardW - faceSize - 22)), textX, y + 21,
                    candidate.separatist() ? 0xFFFF9A8D : 0xFF9FC6D3);
            if (candidate.separatist() && cardH >= 82) {
                g.drawString(font, Component.translatable("screen.elections_mod.autonomy_self_nominated"),
                        x + 8, y + cardH - 35, 0xFFFFA18F);
            }
            String supportText = Component.translatable("screen.elections_mod.autonomy_support_value", candidate.support()).getString();
            g.drawString(font, font.plainSubstrByWidth(supportText, Math.max(30, cardW - 34)),
                    x + 8, y + cardH - 13, 0xFFE4EDF0);
        }
        // Keep the candidate cards clear; the influence status is included in the header
        // and the switch action is self-explanatory from its button label.
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
