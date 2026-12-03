package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork.CandidateState;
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
        int panelWidth = Math.min(420, width - 24);
        int panelLeft = (width - panelWidth) / 2;
        int panelTop = Math.max(72, (height - 322) / 2);
        int bannerY = -44 + Math.min(44, age * 7);
        g.fill(panelLeft, bannerY, panelLeft + panelWidth, bannerY + 38, 0xF01B2C3B);
        g.fill(panelLeft, bannerY + 36, panelLeft + panelWidth, bannerY + 38, 0xFF70C6D8);
        g.drawCenteredString(font, Component.translatable("election.elections_mod.begin"), width / 2, bannerY + 15, 0xFFF3F7F9);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 288, 0xE91A2734);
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
        for (int i = 0; i < ClientEvents.candidates.size(); i++) {
            CandidateState candidate = ClientEvents.candidates.get(i);
            int y = rowY + i * 39;
            drawPortrait(g, panelLeft + 10, y, candidate.female());
            g.drawString(font, Component.translatable("election.elections_mod.candidate_age",
                    Component.literal(candidate.name() + (candidate.player() ? " ★" : "")), candidate.age()),
                    panelLeft + 43, y + 1, 0xFFE9F0F3, false);
            g.drawString(font, Component.translatable("ideology.elections_mod." + candidate.ideology()),
                    panelLeft + 43, y + 12, 0xFF9FB5C0, false);
            Component party = partyComponent(candidate.party());
            g.drawString(font, Component.translatable("election.elections_mod.party", party),
                    panelLeft + 43, y + 23, 0xFF78A9B7, false);
            int percent = (int)Math.round(candidate.support() * 100);
            g.fill(graphX, y + 7, graphX + barWidth, y + 15, 0xFF2A3A48);
            g.fill(graphX, y + 7, graphX + Math.max(0, (int)(barWidth * candidate.support())), y + 15,
                    candidate.player() ? 0xFF57B9CD : 0xFF7C8D9A);
            g.drawString(font, percent + "%", graphX + barWidth + 5, y + 6, 0xFFEAF1F3, false);
            if (i < ClientEvents.candidates.size() - 1) {
                g.fill(panelLeft + 10, y + 37, panelLeft + panelWidth - 10, y + 38, 0x553F5668);
            }
        }
        g.drawCenteredString(font, Component.literal(ClientEvents.date), width / 2, panelTop + 270, 0xFF97ADB8);
    }

    private Component partyComponent(String party) {
        if (party.startsWith("party.elections_mod.")) return Component.translatable(party);
        if (!party.startsWith("partyset:")) return Component.literal(party);
        String[] parts = party.split(":");
        if (parts.length != 3 || !parts[2].matches("[0-9]")) return Component.literal(party);
        return Component.translatable("party.elections_mod.prefix." + parts[1]).append(" ")
                .append(Component.translatable("party.elections_mod.suffix." + parts[2]));
    }

    private void drawPortrait(GuiGraphics g, int x, int y, boolean female) {
        g.blit(female ? ALEX_FACE : STEVE_FACE, x, y, 25, 30, 0, 0, 64, 64, 64, 64);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
