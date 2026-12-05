package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork.ParliamentPartyState;
import dev.kusyaka.elections_mod.data.ParliamentColors;
import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class ParliamentElectionScreen extends Screen {
    private int age;
    private Button colorButton;

    @Override protected void init() {
        colorButton = addRenderableWidget(Button.builder(Component.translatable("parliament.elections_mod.change_color"),
                button -> ModNetwork.cycleParliamentColor()).bounds(8, 31, 112, 20).build());
        colorButton.active = ClientEvents.parliamentaryElectionActive
                && ClientEvents.parliamentParties.stream().anyMatch(ParliamentPartyState::playerParty);
    }

    public ParliamentElectionScreen() { super(Component.translatable("screen.elections_mod.parliament")); }

    @Override public void tick() {
        age++;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = width, h = height;
        g.fill(0, 0, w, h, 0xF00C1219);
        g.fill(0, 0, w, 28, 0xF0182634);
        g.fill(0, 28, w, 30, 0xFF67C6D9);
        g.drawCenteredString(font, title, w / 2, 8, 0xFFF1F5F7);
        g.drawCenteredString(font, Component.translatable("parliament.elections_mod.seats", ClientEvents.parliamentSeats), w / 2, 34, 0xFF9FB5C0);
        if (colorButton != null) {
            colorButton.active = ClientEvents.parliamentaryElectionActive
                    && ClientEvents.parliamentParties.stream().anyMatch(ParliamentPartyState::playerParty);
            int playerColor = ClientEvents.parliamentParties.stream().filter(ParliamentPartyState::playerParty)
                    .mapToInt(ParliamentPartyState::colorIndex).findFirst().orElse(0);
            colorButton.setMessage(Component.translatable("parliament.elections_mod.change_color"));
            g.fill(123, 37, 135, 49, ParliamentColors.color(playerColor));
            g.fill(122, 36, 136, 50, 0xFF101A24);
            g.fill(124, 38, 134, 48, ParliamentColors.color(playerColor));
        }

        List<ParliamentPartyState> parties = new ArrayList<>(ClientEvents.parliamentParties);
        parties.sort((a, b) -> Float.compare(b.support(), a.support()));
        int centerWidth = Math.min(184, Math.max(118, w * 43 / 100));
        int centerX = (w - centerWidth) / 2;
        int leftWidth = Math.max(64, centerX - 12);
        int rightX = centerX + centerWidth + 12;
        int rightWidth = Math.max(64, w - rightX - 6);
        int panelTop = 53;
        int panelBottom = h - 38;

        renderSide(g, parties, 0, Math.min(4, parties.size()), 6, panelTop, leftWidth, panelBottom - panelTop, false);
        renderSide(g, parties, Math.min(4, parties.size()), parties.size(), rightX, panelTop, rightWidth, panelBottom - panelTop, true);

        g.fill(centerX, panelTop, centerX + centerWidth, panelBottom, 0xFFEDF0F2);
        g.fill(centerX, panelTop, centerX + centerWidth, panelTop + 2, 0xFF8DA3AD);
        drawSeatDots(g, parties, centerX, panelTop + 11, centerWidth, Math.max(72, panelBottom - panelTop - 48));
        g.drawCenteredString(font, Component.literal(ClientEvents.parliamentaryElectionDate), centerX + centerWidth / 2, panelBottom - 28, 0xFF34444D);

        int seconds = Math.max(0, ClientEvents.parliamentaryElectionTicks / 20);
        String time = ClientEvents.parliamentaryElectionActive
                ? "%02d:%02d".formatted(seconds / 60, seconds % 60)
                : Component.translatable("parliament.elections_mod.completed").getString();
        g.drawCenteredString(font, Component.translatable("parliament.elections_mod.time", time), w / 2, h - 24, 0xFFD4DEE3);
        String leader = parties.isEmpty() ? "—" : parties.get(0).leader();
        g.drawCenteredString(font, Component.translatable("parliament.elections_mod.leader", leader), w / 2, h - 12, 0xFFFFD477);
    }

    private void renderSide(GuiGraphics g, List<ParliamentPartyState> parties, int from, int to, int x, int y, int width, int height, boolean right) {
        int count = Math.max(1, to - from);
        int rowHeight = Math.max(25, Math.min(43, height / count));
        for (int i = from; i < to; i++) {
            ParliamentPartyState party = parties.get(i);
            int rowY = y + (i - from) * rowHeight;
            int color = ParliamentColors.color(party.colorIndex());
            g.fill(x, rowY, x + width, rowY + rowHeight - 2, 0xCC1B2A36);
            g.fill(x, rowY, x + 2, rowY + rowHeight - 2, color);
            int portraitW = Math.min(16, Math.max(10, width / 5));
            int portraitH = Math.min(24, rowHeight - 4);
            int portraitX = right ? x + width - portraitW - 3 : x + 4;
            g.blit(PortraitTextures.location(party.portrait(), party.female()), portraitX, rowY + 2,
                    portraitW, portraitH, 0, 0, 210, 210, 210, 210);
            int textX = right ? x + 3 : portraitX + portraitW + 4;
            int textWidth = Math.max(18, width - portraitW - 9);
            String name = font.plainSubstrByWidth(party.leader(), textWidth);
            g.drawString(font, name, textX, rowY + 3, 0xFFEAF1F4, false);
            int pct = Math.round(party.support() * 100);
            String detail = Component.translatable("parliament.elections_mod.party_seats_detail",
                    partyName(party.partyId()), pct, party.seats()).getString();
            g.drawString(font, font.plainSubstrByWidth(detail, textWidth), textX, rowY + 13, color, false);
        }
    }

    private String partyName(String id) {
        return ClientEvents.partyDisplayName(id).getString();
    }

    private void drawSeatDots(GuiGraphics g, List<ParliamentPartyState> parties, int x, int y, int width, int height) {
        int totalSeats = Math.max(1, ClientEvents.parliamentSeats);
        int cols = Math.max(12, Math.min(24, width / 6));
        int pitchX = Math.max(4, Math.min(6, (width - 12) / cols));
        int rows = (totalSeats + cols - 1) / cols;
        int pitchY = Math.max(4, Math.min(6, (height - 8) / Math.max(1, rows)));
        int index = 0;
        for (int p = 0; p < parties.size(); p++) {
            ParliamentPartyState party = parties.get(p);
            int color = ParliamentColors.color(party.colorIndex());
            for (int seat = 0; seat < party.seats() && index < totalSeats; seat++, index++) {
                int dx = x + 6 + (index % cols) * pitchX;
                int dy = y + 4 + (index / cols) * pitchY;
                g.fill(dx, dy, dx + 3, dy + 3, color);
            }
        }
        // Before final seat allocation, still show a full chamber based on current polling shares.
        while (index < totalSeats) {
            int dx = x + 6 + (index % cols) * pitchX;
            int dy = y + 4 + (index / cols) * pitchY;
            g.fill(dx, dy, dx + 3, dy + 3, 0xFFB8C2C8);
            index++;
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
