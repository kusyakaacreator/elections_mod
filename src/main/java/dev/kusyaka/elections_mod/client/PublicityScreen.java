package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Daily PR, civic promises, public initiatives and election-campaign tools. */
public class PublicityScreen extends Screen {
    private int section;
    private int page;
    private int selectedAction = -1;
    private int selectedSection = -1;
    private int panelLeft, panelTop, panelWidth, panelHeight, listTop, rowHeight, columnWidth, columnGap;
    private Button[] tabs = new Button[4];
    private Button previousButton, doneButton, nextButton;

    public PublicityScreen() {
        super(Component.translatable("screen.elections_mod.publicity_menu"));
        section = !ClientEvents.dailyPublicityAvailable && ClientEvents.campaignPublicityAvailable ? 3 : 0;
    }

    private int sectionCount() { return switch (section) { case 1, 2 -> 12; case 3 -> 30; default -> 50; }; }
    private int maxPage() { return Math.max(0, (sectionCount() - 1) / 10); }
    private boolean campaign() { return section == 3; }
    private String category() { return switch (section) { case 1 -> "promises"; case 2 -> "initiatives"; case 3 -> "campaign"; default -> "daily"; }; }
    private int networkIndex() { return switch (section) { case 1 -> 50 + selectedAction; case 2 -> 62 + selectedAction; default -> selectedAction; }; }
    private boolean sectionAvailable() {
        return switch (section) {
            case 1 -> ClientEvents.promisesAvailable;
            case 2 -> ClientEvents.initiativesAvailable;
            case 3 -> ClientEvents.campaignPublicityAvailable;
            default -> ClientEvents.dailyPublicityAvailable;
        };
    }

    private boolean sectionWindowOpen() {
        return switch (section) {
            case 1 -> ClientEvents.promisesWindowOpen;
            case 2 -> ClientEvents.initiativesWindowOpen;
            case 3 -> ClientEvents.campaignPublicityWindowOpen;
            default -> ClientEvents.dailyPublicityWindowOpen;
        };
    }

    private long daysUntilSectionAvailable() {
        return switch (section) {
            case 1 -> ClientEvents.daysUntilPromises;
            case 2 -> ClientEvents.daysUntilInitiatives;
            case 3 -> ClientEvents.daysUntilCampaignPublicity;
            default -> ClientEvents.daysUntilDailyPublicity;
        };
    }
    private String tabKey(int index) { return switch (index) {
        case 1 -> "publicity.elections_mod.promises_tab";
        case 2 -> "publicity.elections_mod.initiatives_tab";
        case 3 -> "publicity.elections_mod.campaign_tab";
        default -> "publicity.elections_mod.daily_tab";
    }; }

    @Override protected void init() {
        panelWidth = Math.min(760, Math.max(296, width - 20));
        panelHeight = Math.min(450, Math.max(250, height - 16));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        int tabGap = 5;
        int tabWidth = (panelWidth - 25 - tabGap) / 2;
        for (int i = 0; i < 4; i++) {
            final int target = i;
            int col = i % 2, row = i / 2;
            int x = panelLeft + 10 + col * (tabWidth + tabGap);
            int y = panelTop + 31 + row * 23;
            tabs[i] = addRenderableWidget(Button.builder(Component.translatable(tabKey(i)), b -> {
                section = target; page = 0; selectedAction = -1; selectedSection = -1; rebuildWidgets();
            }).bounds(x, y, tabWidth, 20).build());
        }
        listTop = panelTop + 112;
        int footerY = panelTop + panelHeight - 31;
        int listBottom = footerY - 12;
        rowHeight = Math.max(14, Math.min(29, (listBottom - listTop - 12) / 5));
        columnGap = 8;
        columnWidth = (panelWidth - 28 - columnGap) / 2;
        boolean available = sectionAvailable();
        for (int row = 0; row < 5; row++) for (int column = 0; column < 2; column++) {
            final int index = page * 10 + row * 2 + column;
            if (index >= sectionCount()) continue;
            int x = panelLeft + 10 + column * (columnWidth + columnGap);
            int y = listTop + row * (rowHeight + 3);
            Button option = Button.builder(Component.translatable("publicity.elections_mod." + category() + "." + index), b -> {
                selectedAction = index; selectedSection = section;
            }).bounds(x, y, columnWidth, rowHeight).build();
            option.active = available;
            addRenderableWidget(option);
        }
        int footerWidth = (panelWidth - 28) / 3;
        int footerGap = 4;
        previousButton = addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.previous_page"), b -> {
            page = Math.max(0, page - 1); rebuildWidgets();
        }).bounds(panelLeft + 10, footerY, footerWidth, 20).build());
        doneButton = addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            if (selectedAction >= 0 && selectedSection == section && sectionAvailable()) {
                ModNetwork.sendToServer(new ModNetwork.PublicityActionC2SPacket(campaign(), campaign() ? selectedAction : networkIndex()));
                minecraft.setScreen(null);
            } else onClose();
        }).bounds(panelLeft + 10 + footerWidth + footerGap, footerY, footerWidth, 20).build());
        nextButton = addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.next_page"), b -> {
            page = Math.min(maxPage(), page + 1); rebuildWidgets();
        }).bounds(panelLeft + 10 + (footerWidth + footerGap) * 2, footerY, footerWidth, 20).build());
        updateControls();
    }

    private void updateControls() {
        if (tabs[0] == null) return;
        for (int i = 0; i < tabs.length; i++) tabs[i].active = i != section;
        previousButton.active = page > 0;
        nextButton.active = page < maxPage();
        doneButton.active = selectedAction >= 0 && selectedSection == section && sectionAvailable();
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD90A111B);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xF0182634);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 3, 0xFF67C6D9);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.publicity_menu"), width / 2, panelTop + 10, 0xFFEAF2F5);
        graphics.drawString(font, Component.translatable("screen.elections_mod.rating_value", ClientEvents.publicityRating),
                panelLeft + 12, panelTop + 81, 0xFF8FD3B0, false);
        boolean available = sectionAvailable();
        long wait = daysUntilSectionAvailable();
        Component status = available ? Component.translatable("publicity.elections_mod.available")
                : !sectionWindowOpen() && section == 1
                ? Component.translatable("publicity.elections_mod.promises_window_wait", wait)
                : !sectionWindowOpen() && section == 2
                ? Component.translatable("publicity.elections_mod.daily_window_closed")
                : !sectionWindowOpen() && section == 3
                ? Component.translatable("publicity.elections_mod.campaign_window_wait", wait)
                : !sectionWindowOpen() && section == 0
                ? Component.translatable("publicity.elections_mod.daily_window_closed")
                : Component.translatable("publicity.elections_mod.wait", wait);
        graphics.drawWordWrap(font, status, panelLeft + 130, panelTop + 82, panelWidth - 142, available ? 0xFF8FD3B0 : 0xFFE5C879);

        if (selectedAction >= page * 10 && selectedAction < page * 10 + 10 && selectedSection == section) {
            int local = selectedAction - page * 10, row = local / 2, col = local % 2;
            int x = panelLeft + 8 + col * (columnWidth + columnGap);
            int y = listTop + row * (rowHeight + 3) - 2;
            graphics.fill(x, y, x + columnWidth + 4, y + rowHeight + 4, 0xFF67C6D9);
        }
        updateControls();
        graphics.drawCenteredString(font, Component.translatable("publicity.elections_mod.page", page + 1, maxPage() + 1),
                width / 2, panelTop + panelHeight - 43, 0xFF9FB5C0);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
