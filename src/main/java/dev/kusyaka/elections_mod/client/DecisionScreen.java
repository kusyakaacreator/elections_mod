package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class DecisionScreen extends Screen {
    private final boolean campaign;
    private int selection;
    private int page;

    public DecisionScreen(boolean campaign) {
        super(Component.translatable(campaign ? "screen.elections_mod.campaign" : "screen.elections_mod.publicity"));
        this.campaign = campaign;
    }
    public boolean isCampaign() { return campaign; }

    @Override
    public void tick() {
        if (campaign && ClientEvents.daysUntilElection == 0) minecraft.setScreen(null);
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(520, width - 24);
        int left = (width - panelWidth) / 2;
        int rowHeight = Math.min(22, Math.max(14, (height - 90) / 10));
        int top = (height - (rowHeight + 2) * 10 - 62) / 2;
        for (int i = 0; i < 10; i++) {
            int choice = i + page * 10;
            String prefix = campaign && (selection & (1 << choice)) != 0 ? "[✓] " : "[ ] ";
            Component label = Component.literal(prefix).append(Component.translatable(
                    (campaign ? "choice.elections_mod.campaign." : "choice.elections_mod.publicity.") + choice));
            addRenderableWidget(Button.builder(label, b -> {
                if (!campaign) {
                    ModNetwork.sendToServer(new ModNetwork.DecisionC2SPacket(false, choice));
                    minecraft.setScreen(null);
                } else {
                    int bit = 1 << choice;
                    if ((selection & bit) != 0 || Integer.bitCount(selection) < 5) selection ^= bit;
                    rebuildWidgets();
                }
            }).bounds(left + 8, top + 28 + i * (rowHeight + 2), panelWidth - 16, rowHeight).build());
        }
        if (campaign) {
            addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.page"), b -> {
                page = 1 - page;
                rebuildWidgets();
            }).bounds(left + 8, top + 32 + 10 * (rowHeight + 2), panelWidth / 2 - 12, 20).build());
            Button confirm = addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.confirm"), b -> {
                ModNetwork.sendToServer(new ModNetwork.DecisionC2SPacket(true, selection));
                minecraft.setScreen(null);
            }).bounds(left + panelWidth / 2 + 4, top + 32 + 10 * (rowHeight + 2), panelWidth / 2 - 12, 20).build());
            confirm.active = Integer.bitCount(selection) == 5;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(520, width - 24);
        int left = (width - panelWidth) / 2;
        int rowHeight = Math.min(22, Math.max(14, (height - 90) / 10));
        int top = (height - (rowHeight + 2) * 10 - 62) / 2;
        graphics.fill(0, 0, width, height, 0xA0000000);
        graphics.fill(left, top, left + panelWidth, top + (rowHeight + 2) * 10 + 60, 0xF0182634);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF67C6D9);
        graphics.drawCenteredString(font, title, width / 2, top + 7, 0xFFEAF2F5);
        if (campaign) graphics.drawCenteredString(font,
                Component.translatable("screen.elections_mod.campaign_count", Integer.bitCount(selection)),
                width / 2, top + 17, 0xFF9FB5C0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
