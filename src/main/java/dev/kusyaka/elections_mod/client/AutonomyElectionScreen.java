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

    private int panelWidth() { return Math.min(680, width - 24); }
    private int panelLeft() { return (width - panelWidth()) / 2; }
    private int panelTop() { return Math.max(18, (height - 430) / 2); }

    @Override
    protected void init() {
        int left = panelLeft();
        int top = panelTop();
        int panelW = panelWidth();
        int cardW = (panelW - 42) / 2;
        List<AutonomyCandidateState> candidates = ClientEvents.autonomyCandidates;
        for (int i = 0; i < candidates.size() && i < 4; i++) {
            final int index = i;
            int col = i % 2;
            int row = i / 2;
            int x = left + 14 + col * (cardW + 14);
            int y = top + 92 + row * 112;
            Button support = Button.builder(Component.translatable("screen.elections_mod.autonomy_support"),
                    button -> {
                        ModNetwork.sendToServer(new ModNetwork.AutonomyInfluenceC2SPacket(index));
                        onClose();
                    }).bounds(x + cardW - 116, y + 73, 108, 22).build();
            support.active = ClientEvents.autonomyCanInfluence;
            addRenderableWidget(support);
        }

        int switchY = top + 328;
        for (int i = 0; i < ClientEvents.autonomySwitchableRegions.size() && i < 3; i++) {
            String region = ClientEvents.autonomySwitchableRegions.get(i);
            int buttonWidth = Math.min(200, (panelW - 34) / Math.max(1, ClientEvents.autonomySwitchableRegions.size()));
            int x = left + 14 + i * (buttonWidth + 6);
            addRenderableWidget(Button.builder(Component.translatable("screen.elections_mod.autonomy_switch",
                    Component.translatable("region.elections_mod." + region)), button -> {
                ModNetwork.sendToServer(new ModNetwork.SwitchToIndependentRegionC2SPacket(region));
                onClose();
            }).bounds(x, switchY, buttonWidth, 24).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("menu.elections_mod.exit"), button -> onClose())
                .bounds(width / 2 - 70, top + 382, 140, 22).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xD90B111A);
        int left = panelLeft();
        int top = panelTop();
        int panelW = panelWidth();
        g.fill(left, top, left + panelW, top + 414, 0xF0182634);
        g.fill(left, top, left + panelW, top + 3, 0xFF67C6D9);
        g.drawCenteredString(font, title, width / 2, top + 13, 0xFFF0F6F8);
        g.drawCenteredString(font, Component.translatable("region.elections_mod." + ClientEvents.autonomyRegion),
                width / 2, top + 34, 0xFFFFD66E);

        if (ClientEvents.autonomyElectionActive) {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_active"),
                    width / 2, top + 52, 0xFFB8C9D1);
        } else if (!ClientEvents.autonomySwitchableRegions.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_independent"),
                    width / 2, top + 52, 0xFF8DD59B);
        } else {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_next", ClientEvents.autonomyNextDate,
                    ClientEvents.autonomyDaysUntilNext), width / 2, top + 52, 0xFFB8C9D1);
        }

        List<AutonomyCandidateState> candidates = ClientEvents.autonomyCandidates;
        int cardW = (panelW - 42) / 2;
        for (int i = 0; i < candidates.size() && i < 4; i++) {
            AutonomyCandidateState candidate = candidates.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = left + 14 + col * (cardW + 14);
            int y = top + 76 + row * 112;
            g.fill(x, y, x + cardW, y + 102, 0xFF202F3B);
            g.fill(x, y, x + 3, y + 102, candidate.separatist() ? 0xFFE07070 : 0xFF67BBD0);
            var face = PortraitTextures.location(candidate.portrait(), candidate.female());
            g.blit(face, x + 10, y + 10, 0, 0, 42, 42, 210, 210);
            g.drawString(font, font.plainSubstrByWidth(candidate.name(), cardW - 68), x + 60, y + 11, 0xFFF0F5F7);
            g.drawString(font, Component.translatable(candidate.platformKey()), x + 60, y + 27,
                    candidate.separatist() ? 0xFFFF9A8D : 0xFF9FC6D3);
            if (candidate.separatist()) {
                g.drawString(font, Component.translatable("screen.elections_mod.autonomy_self_nominated"),
                        x + 10, y + 58, 0xFFFFA18F);
            }
            g.drawString(font, Component.translatable("screen.elections_mod.autonomy_support_value", candidate.support()),
                    x + 10, y + 82, 0xFFE4EDF0);
        }
        if (ClientEvents.autonomyAlreadyInfluenced) {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_influence_used"),
                    width / 2, top + 305, 0xFFFFD66E);
        } else if (ClientEvents.autonomyElectionActive && !ClientEvents.autonomyCanInfluence) {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_cannot_influence"),
                    width / 2, top + 305, 0xFFB8C9D1);
        }
        if (!ClientEvents.autonomySwitchableRegions.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("screen.elections_mod.autonomy_switch_hint"),
                    width / 2, top + 312, 0xFF8DD59B);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
