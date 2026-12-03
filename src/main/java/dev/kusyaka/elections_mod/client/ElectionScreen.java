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
        int bannerY = -54 + Math.min(54, age * 8);
        g.fill(width / 2 - 190, bannerY, width / 2 + 190, bannerY + 42, 0xF01B2C3B);
        g.fill(width / 2 - 190, bannerY + 40, width / 2 + 190, bannerY + 42, 0xFF70C6D8);
        g.drawCenteredString(font, Component.translatable("election.elections_mod.begin"), width / 2, bannerY + 15, 0xFFF3F7F9);
        int panelTop = 90;
        g.fill(width / 2 - 230, panelTop, width / 2 + 230, height - 30, 0xE91A2734);
        g.drawString(font, Component.translatable("election.elections_mod.round",
                Component.literal(ClientEvents.secondRound ? "2" : "1")), width / 2 - 210, panelTop + 14, 0xFF78CCDD, false);
        int seconds = Math.max(0, ClientEvents.electionTicks / 20);
        g.drawString(font, Component.translatable("election.elections_mod.time",
                Component.literal("%02d:%02d".formatted(seconds / 60, seconds % 60))), width / 2 + 143, panelTop + 14, 0xFFE6EDF0, false);
        int rowY = panelTop + 43;
        int graphX = width / 2 + 10;
        for (int i = 0; i < ClientEvents.candidates.size(); i++) {
            CandidateState candidate = ClientEvents.candidates.get(i);
            int y = rowY + i * 38;
            drawPortrait(g, width / 2 - 210, y - 4, candidate.female());
            g.drawString(font, candidate.name() + (candidate.player() ? " ★" : ""), width / 2 - 174, y, 0xFFE9F0F3, false);
            g.drawString(font, Component.translatable("ideology.elections_mod." + candidate.ideology()), width / 2 - 174, y + 12, 0xFF9FB5C0, false);
            int percent = (int)Math.round(candidate.support() * 100);
            g.fill(graphX, y + 3, graphX + 154, y + 14, 0xFF2A3A48);
            g.fill(graphX, y + 3, graphX + Math.max(2, (int)(154 * candidate.support())), y + 14, candidate.player() ? 0xFF57B9CD : 0xFF7C8D9A);
            g.drawString(font, percent + "%", graphX + 160, y + 4, 0xFFEAF1F3, false);
        }
        g.drawCenteredString(font, Component.literal(ClientEvents.date), width / 2, height - 46, 0xFF97ADB8);
    }

    private void drawPortrait(GuiGraphics g, int x, int y, boolean female) {
        g.blit(female ? ALEX_FACE : STEVE_FACE, x, y, 25, 30, 0, 0, 64, 64, 64, 64);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
