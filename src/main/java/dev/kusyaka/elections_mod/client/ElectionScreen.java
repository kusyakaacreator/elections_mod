package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork.CandidateState;
import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class ElectionScreen extends Screen {
    private static final ResourceLocation STEVE_FACE =
            new ResourceLocation("elections_mod", "textures/gui/portrait_steve_face.png");
    private static final ResourceLocation ALEX_FACE =
            new ResourceLocation("elections_mod", "textures/gui/portrait_alex_face.png");
    private int age;
    private int scrollOffset;

    public ElectionScreen() { super(Component.translatable("screen.elections_mod.election")); }

    @Override
    public void tick() {
        age++;
        if (age > 40 && !ClientEvents.electionActive) onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int alpha = Math.min(160, 50 + age * 3);
        g.fill(0, 0, width, height, (alpha << 24) | 0x00040A10);
        int panelWidth = Math.min(width - 32, Math.max(320, width * 88 / 100));
        int panelHeight = Math.min(height - 24, Math.max(216, height * 78 / 100));
        int panelLeft = (width - panelWidth) / 2;
        int panelTop = (height - panelHeight) / 2;
        int bannerY = -44 + Math.min(44, age * 7);
        g.fill(panelLeft, bannerY, panelLeft + panelWidth, bannerY + 38, 0xF01B2C3B);
        g.fill(panelLeft, bannerY + 36, panelLeft + panelWidth, bannerY + 38, 0xFF70C6D8);
        g.drawCenteredString(font, Component.translatable("election.elections_mod.begin"), width / 2, bannerY + 15, 0xFFF3F7F9);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE91A2734);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 2, 0xFF2E5263);
        g.drawString(font, Component.translatable("election.elections_mod.round",
                Component.literal(ClientEvents.secondRound ? "2" : "1")), panelLeft + 12, panelTop + 11, 0xFF78CCDD, false);
        g.drawString(font, Component.translatable("election.elections_mod.office",
                Component.translatable("office.elections_mod." + ClientEvents.officeRole)),
                panelLeft + 74, panelTop + 11, 0xFFE0E9ED, false);
        int seconds = Math.max(0, ClientEvents.electionTicks / 20);
        g.drawString(font, Component.translatable("election.elections_mod.time",
                Component.literal("%02d:%02d".formatted(seconds / 60, seconds % 60))),
                panelLeft + panelWidth - 125, panelTop + 11, 0xFFE6EDF0, false);
        int rowY = panelTop + 36;
        int graphX = panelLeft + panelWidth - 142;
        int barWidth = 82;
        int rowCount = Math.min(6, ClientEvents.candidates.size());
        int rowAreaBottom = panelTop + panelHeight - 22;
        int rowHeight = rowCount == 0 ? 0 : Math.max(1, (rowAreaBottom - rowY) / rowCount);
        scrollOffset = Math.min(scrollOffset, Math.max(0, ClientEvents.candidates.size() - rowCount));
        for (int i = 0; i < rowCount; i++) {
            CandidateState candidate = ClientEvents.candidates.get(i + scrollOffset);
            int y = rowY + i * rowHeight;
            int lineStep = Math.max(8, Math.min(11, (rowHeight - 2) / 3));
            int textY = y + Math.max(0, (rowHeight - lineStep * 3) / 2);
            int portraitHeight = Math.min(30, Math.max(16, rowHeight - 4));
            drawPortrait(g, panelLeft + 10, y + (rowHeight - portraitHeight) / 2, candidate.portrait(), candidate.female(),
                    portraitHeight, portraitHeight);
            g.drawString(font, Component.translatable("election.elections_mod.candidate_age",
                    Component.literal(candidate.name() + (candidate.player() ? " ★" : "")), candidate.age()),
                    panelLeft + 43, textY, 0xFFE9F0F3, false);
            g.drawString(font, Component.translatable("ideology.elections_mod." + candidate.ideology()),
                    panelLeft + 43, textY + lineStep, 0xFF9FB5C0, false);
            Component party = partyComponent(candidate.party());
            g.drawString(font, Component.translatable("election.elections_mod.party", party),
                    panelLeft + 43, textY + lineStep * 2, 0xFF78A9B7, false);
            int percent = (int)Math.round(candidate.support() * 100);
            int barY = y + rowHeight / 2 - 4;
            g.fill(graphX, barY, graphX + barWidth, barY + 8, 0xFF2A3A48);
            g.fill(graphX, barY, graphX + Math.max(0, (int)(barWidth * candidate.support())), barY + 8,
                    candidate.player() ? 0xFF57B9CD : 0xFF7C8D9A);
            g.drawString(font, percent + "%", graphX + barWidth + 5, barY, 0xFFEAF1F3, false);
            if (i < rowCount - 1) {
                g.fill(panelLeft + 10, y + rowHeight - 1, panelLeft + panelWidth - 10, y + rowHeight, 0x553F5668);
            }
        }
        g.drawCenteredString(font, Component.translatable(ClientEvents.hasVoted
                ? "election.elections_mod.voted" : "election.elections_mod.vote_hint"),
                width / 2, panelTop + panelHeight - 13, 0xFF97ADB8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelWidth = Math.min(width - 32, Math.max(320, width * 88 / 100));
        int panelHeight = Math.min(height - 24, Math.max(216, height * 78 / 100));
        int panelLeft = (width - panelWidth) / 2;
        int panelTop = (height - panelHeight) / 2;
        int rows = Math.min(6, ClientEvents.candidates.size());
        int rowHeight = rows == 0 ? 0 : Math.max(1, (panelHeight - 58) / rows);
        int index = rowHeight == 0 ? -1 : (int)(mouseY - panelTop - 36) / rowHeight;
        if (button == 0 && ClientEvents.electionActive && !ClientEvents.hasVoted
                && mouseX >= panelLeft && mouseX < panelLeft + panelWidth
                && mouseY >= panelTop + 36 && index >= 0 && index < rows
                && index + scrollOffset < ClientEvents.candidates.size()) {
            ModNetwork.sendToServer(new ModNetwork.VoteC2SPacket(ClientEvents.candidates.get(index + scrollOffset).id()));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scrollOffset = Math.max(0, Math.min(Math.max(0, ClientEvents.candidates.size() - 6),
                scrollOffset - (int)Math.signum(delta)));
        return true;
    }

    private Component partyComponent(String party) {
        if (party.startsWith("party.elections_mod.")) return Component.translatable(party);
        if (!party.startsWith("partyset:")) return Component.literal(party);
        String[] parts = party.split(":");
        if (parts.length != 3 || !parts[2].matches("[0-9]{1,2}")) return Component.literal(party);
        return Component.translatable("party.elections_mod.prefix." + parts[1]).append(" ")
                .append(Component.translatable("party.elections_mod.suffix." + parts[2]));
    }

    private void drawPortrait(GuiGraphics g, int x, int y, String portrait, boolean female, int portraitWidth, int portraitHeight) {
        g.blit(PortraitTextures.location(portrait, female), x, y, portraitWidth, portraitHeight, 0, 0, 210, 210, 210, 210);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
