package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.network.ModNetwork.ElectionWatchEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Read-only list of live executive elections in other countries. */
public class ElectionWatchListScreen extends Screen {
    private int scrollOffset;

    public ElectionWatchListScreen() {
        super(Component.translatable("screen.elections_mod.election_watch"));
    }

    private int panelWidth() { return Math.min(width - 24, 620); }
    private int panelHeight() { return Math.min(height - 24, 360); }
    private int panelLeft() { return (width - panelWidth()) / 2; }
    private int panelTop() { return (height - panelHeight()) / 2; }
    private int rowY(int index) { return panelTop() + 44 + index * 31; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99000000);
        int x = panelLeft(), y = panelTop(), w = panelWidth(), h = panelHeight();
        g.fill(x, y, x + w, y + h, 0xF0182634);
        g.fill(x, y, x + w, y + 3, 0xFF67C6D9);
        g.drawCenteredString(font, title, width / 2, y + 13, 0xFFEAF2F5);
        g.drawCenteredString(font, Component.translatable("watch.elections_mod.hint"), width / 2, y + 28, 0xFF9FB5C0);

        var entries = ClientEvents.electionWatchEntries;
        int visibleCount = Math.max(1, (h - 90) / 31);
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, entries.size() - visibleCount)));
        int visible = Math.min(visibleCount, Math.max(0, entries.size() - scrollOffset));
        if (entries.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("watch.elections_mod.empty"),
                    width / 2, y + 82, 0xFFB8C9D1);
        }
        for (int i = 0; i < visible; i++) {
            ElectionWatchEntry entry = entries.get(scrollOffset + i);
            int ry = rowY(i);
            boolean active = "active".equals(entry.status());
            boolean hovered = mouseX >= x + 12 && mouseX <= x + w - 12
                    && mouseY >= ry && mouseY <= ry + 26;
            g.fill(x + 12, ry, x + w - 12, ry + 26,
                    active ? (hovered ? 0xFF2E5666 : 0xFF233E4B) : 0xFF202B35);
            String nationKey = "nation.elections_mod." + entry.nation().toLowerCase(java.util.Locale.ROOT);
            String left = entry.playerName() + " · " + Component.translatable(nationKey).getString();
            g.drawString(font, font.plainSubstrByWidth(left, w - 220), x + 20, ry + 8, 0xFFEAF2F5, false);
            Component status = Component.translatable("watch.elections_mod." + entry.status());
            g.drawString(font, status, x + w - 190, ry + 8,
                    active ? 0xFF85D4A2 : 0xFF9FB5C0, false);
        }
        if (entries.size() > visibleCount) {
            String page = (scrollOffset + 1) + "–" + Math.min(entries.size(), scrollOffset + visibleCount)
                    + " / " + entries.size() + "  ·  ↑↓";
            g.drawCenteredString(font, page, width / 2, y + h - 51, 0xFF9FB5C0);
        }
        int closeY = y + h - 34;
        g.fill(width / 2 - 80, closeY, width / 2 + 80, closeY + 23, 0xFF263744);
        g.drawCenteredString(font, Component.translatable("menu.elections_mod.exit"),
                width / 2, closeY + 7, 0xFFF1F5F7);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int x = panelLeft(), y = panelTop(), w = panelWidth(), h = panelHeight();
        int visibleCount = Math.max(1, (h - 90) / 31);
        int visible = Math.min(visibleCount, Math.max(0, ClientEvents.electionWatchEntries.size() - scrollOffset));
        for (int i = 0; i < visible; i++) {
            int ry = rowY(i);
            if (mouseX >= x + 12 && mouseX <= x + w - 12 && mouseY >= ry && mouseY <= ry + 26) {
                ElectionWatchEntry entry = ClientEvents.electionWatchEntries.get(scrollOffset + i);
                if ("active".equals(entry.status())) {
                    ModNetwork.sendToServer(new ModNetwork.WatchElectionC2SPacket(entry.nation()));
                    onClose();
                }
                return true;
            }
        }
        int closeY = y + h - 34;
        if (mouseX >= width / 2 - 80 && mouseX <= width / 2 + 80
                && mouseY >= closeY && mouseY <= closeY + 23) {
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int visibleCount = Math.max(1, (panelHeight() - 90) / 31);
        int maxOffset = Math.max(0, ClientEvents.electionWatchEntries.size() - visibleCount);
        if (delta < 0) scrollOffset = Math.min(maxOffset, scrollOffset + 1);
        else if (delta > 0) scrollOffset = Math.max(0, scrollOffset - 1);
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
