package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Two-column publicity picker. Selecting an idea is staged; only Done submits it. */
public class PublicityScreen extends Screen {
    private boolean campaignTab;
    private int page;
    private int selectedAction = -1;
    private boolean selectedCampaign;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int listTop;
    private int rowHeight;
    private int columnWidth;
    private int columnGap;
    private Button dailyTab;
    private Button campaignTabButton;
    private Button previousButton;
    private Button doneButton;
    private Button nextButton;

    public PublicityScreen() {
        super(Component.translatable("screen.elections_mod.publicity_menu"));
        campaignTab = !ClientEvents.dailyPublicityAvailable && ClientEvents.campaignPublicityAvailable;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(700, Math.max(296, width - 20));
        panelHeight = Math.min(430, Math.max(250, height - 16));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        int tabWidth = (panelWidth - 28) / 2;
        dailyTab = addRenderableWidget(Button.builder(Component.translatable("publicity.elections_mod.daily_tab"), b -> {
            campaignTab = false; page = 0; selectedAction = -1; rebuildWidgets();
        }).bounds(panelLeft + 10, panelTop + 32, tabWidth, 20).build());
        campaignTabButton = addRenderableWidget(Button.builder(Component.translatable("publicity.elections_mod.campaign_tab"), b -> {
            campaignTab = true; page = 0; selectedAction = -1; rebuildWidgets();
        }).bounds(panelLeft + 18 + tabWidth, panelTop + 32, tabWidth, 20).build());

        listTop = panelTop + 112;
        int footerY = panelTop + panelHeight - 31;
        int listBottom = footerY - 12;
        rowHeight = Math.max(14, Math.min(29, (listBottom - listTop - 12) / 5));
        columnGap = 8;
        columnWidth = (panelWidth - 28 - columnGap) / 2;
        int count = campaignTab ? 30 : 50;
        String category = campaignTab ? "campaign" : "daily";
        boolean available = campaignTab ? ClientEvents.campaignPublicityAvailable : ClientEvents.dailyPublicityAvailable;
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 2; column++) {
                final int index = page * 10 + row * 2 + column;
                if (index >= count) continue;
                int x = panelLeft + 10 + column * (columnWidth + columnGap);
                int y = listTop + row * (rowHeight + 3);
                Button option = Button.builder(Component.translatable("publicity.elections_mod." + category + "." + index), b -> {
                    selectedAction = index;
                    selectedCampaign = campaignTab;
                }).bounds(x, y, columnWidth, rowHeight).build();
                option.active = available;
                addRenderableWidget(option);
            }
        }

        int footerWidth = (panelWidth - 28) / 3;
        int footerGap = 4;
        previousButton = addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.previous_page"), b -> {
            page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(panelLeft + 10, footerY, footerWidth, 20).build());
        doneButton = addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            if (selectedAction >= 0 && selectedCampaign == campaignTab) {
                ModNetwork.sendToServer(new ModNetwork.PublicityActionC2SPacket(selectedCampaign, selectedAction));
                minecraft.setScreen(null);
            } else {
                onClose();
            }
        }).bounds(panelLeft + 10 + footerWidth + footerGap, footerY, footerWidth, 20).build());
        nextButton = addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.next_page"), b -> {
            int maxPage = campaignTab ? 2 : 4;
            page = Math.min(maxPage, page + 1);
            rebuildWidgets();
        }).bounds(panelLeft + 10 + (footerWidth + footerGap) * 2, footerY, footerWidth, 20).build());
        previousButton.active = page > 0;
        nextButton.active = page < (campaignTab ? 2 : 4);
        doneButton.active = selectedAction >= 0 && selectedCampaign == campaignTab;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD90A111B);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xF0182634);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 3, 0xFF67C6D9);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.publicity_menu"),
                width / 2, panelTop + 11, 0xFFEAF2F5);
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
        graphics.drawWordWrap(font, status, panelLeft + 12, panelTop + 73,
                panelWidth - 24, available ? 0xFF8FD3B0 : 0xFFE5C879);

        if (selectedAction >= page * 10 && selectedAction < page * 10 + 10 && selectedCampaign == campaignTab) {
            int local = selectedAction - page * 10;
            int row = local / 2;
            int col = local % 2;
            int x = panelLeft + 8 + col * (columnWidth + columnGap);
            int y = listTop + row * (rowHeight + 3) - 2;
            graphics.fill(x, y, x + columnWidth + 4, y + rowHeight + 4, 0xFF67C6D9);
        }
        dailyTab.active = campaignTab;
        campaignTabButton.active = !campaignTab;
        previousButton.active = page > 0;
        nextButton.active = page < (campaignTab ? 2 : 4);
        doneButton.active = selectedAction >= 0 && selectedCampaign == campaignTab;
        graphics.drawCenteredString(font, Component.translatable("publicity.elections_mod.page", page + 1, campaignTab ? 3 : 5),
                width / 2, panelTop + panelHeight - 43, 0xFF9FB5C0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
