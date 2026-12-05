package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Lets the player choose one of the 50 daily or 30 pre-election publicity actions. */
public class PublicityScreen extends Screen {
    private boolean campaignTab;
    private int page;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private Button dailyTab;
    private Button campaignTabButton;

    public PublicityScreen() {
        super(Component.translatable("screen.elections_mod.publicity_menu"));
        campaignTab = !ClientEvents.dailyPublicityAvailable && ClientEvents.campaignPublicityAvailable;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(480, width - 16);
        panelLeft = (width - panelWidth) / 2;
        panelHeight = Math.min(height - 16, 340);
        panelTop = (height - panelHeight) / 2;
        int tabWidth = (panelWidth - 28) / 2;
        dailyTab = addRenderableWidget(Button.builder(Component.translatable("publicity.elections_mod.daily_tab"), b -> {
            campaignTab = false; page = 0; rebuildWidgets();
        }).bounds(panelLeft + 10, panelTop + 32, tabWidth, 20).build());
        campaignTabButton = addRenderableWidget(Button.builder(Component.translatable("publicity.elections_mod.campaign_tab"), b -> {
            campaignTab = true; page = 0; rebuildWidgets();
        }).bounds(panelLeft + 18 + tabWidth, panelTop + 32, tabWidth, 20).build());
        int listTop = panelTop + 100;
        int rowHeight = Math.max(12, Math.min(18, (panelHeight - 154) / 10));
        for (int row = 0; row < 10; row++) {
            final int index = page * 10 + row;
            int count = campaignTab ? 30 : 50;
            if (index >= count) break;
            String category = campaignTab ? "campaign" : "daily";
            Button option = Button.builder(Component.translatable("publicity.elections_mod." + category + "." + index), b -> {
                ModNetwork.sendToServer(new ModNetwork.PublicityActionC2SPacket(campaignTab, index));
                minecraft.setScreen(null);
            }).bounds(panelLeft + 10, listTop + row * (rowHeight + 1), panelWidth - 20, rowHeight).build();
            option.active = campaignTab ? ClientEvents.campaignPublicityAvailable : ClientEvents.dailyPublicityAvailable;
            addRenderableWidget(option);
        }
        int footerY = panelTop + panelHeight - 30;
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.previous_page"), b -> {
            page = Math.max(0, page - 1); rebuildWidgets();
        }).bounds(panelLeft + 10, footerY, 104, 20).build()).active = page > 0;
        int closeWidth = 66;
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(panelLeft + (panelWidth - closeWidth) / 2, footerY, closeWidth, 20).build());
        int maxPage = campaignTab ? 2 : 4;
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.next_page"), b -> {
            page = Math.min(maxPage, page + 1); rebuildWidgets();
        }).bounds(panelLeft + panelWidth - 114, footerY, 104, 20).build()).active = page < maxPage;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD90A111B);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xF0182634);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 3, 0xFF67C6D9);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.publicity_menu"),
                width / 2, panelTop + 12, 0xFFEAF2F5);
        graphics.drawString(font, Component.translatable("screen.elections_mod.rating_value", ClientEvents.publicityRating),
                panelLeft + 12, panelTop + 58, 0xFF8FD3B0, false);
        boolean available = campaignTab ? ClientEvents.campaignPublicityAvailable : ClientEvents.dailyPublicityAvailable;
        long wait = campaignTab ? ClientEvents.daysUntilCampaignPublicity : ClientEvents.daysUntilDailyPublicity;
        Component status;
        if (available) status = Component.translatable("publicity.elections_mod.available");
        else if (campaignTab && !ClientEvents.campaignPublicityWindowOpen)
            status = Component.translatable("publicity.elections_mod.campaign_window_wait", wait);
        else if (!campaignTab && !ClientEvents.dailyPublicityWindowOpen)
            status = Component.translatable("publicity.elections_mod.daily_window_closed");
        else status = Component.translatable("publicity.elections_mod.wait", wait);
        graphics.drawWordWrap(font, status, panelLeft + 12, panelTop + 72,
                panelWidth - 24, available ? 0xFF8FD3B0 : 0xFFE5C879);
        dailyTab.active = campaignTab;
        campaignTabButton.active = !campaignTab;
        graphics.drawCenteredString(font, Component.translatable("publicity.elections_mod.page", page + 1, campaignTab ? 3 : 5),
                width / 2, panelTop + panelHeight - 42, 0xFF9FB5C0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
