package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Political directory shown by the Parties item. News are displayed in their own item. */
public class PartiesScreen extends Screen {
    private static final int TAB_COUNT = 6;
    private int selectedTab;
    private int panelLeft;
    private int panelTop;
    private int panelRight;
    private int panelBottom;
    private int contentLeft;
    private int contentRight;
    private int contentTop;
    private int contentBottom;
    private String coalitionTargetId = "";
    private int scrollOffset;
    private final List<Button> tabButtons = new ArrayList<>();
    private Button oppositionButton;
    private Button coalitionTargetButton;
    private Button coalitionButton;
    private Button leaveCoalitionButton;

    public PartiesScreen() {
        super(Component.translatable("screen.elections_mod.parties"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(780, Math.max(320, width - 24));
        int panelHeight = Math.min(450, Math.max(250, height - 24));
        panelLeft = (width - panelWidth) / 2;
        panelRight = panelLeft + panelWidth;
        panelTop = (height - panelHeight) / 2;
        panelBottom = panelTop + panelHeight;
        int tabsWidth = Math.min(190, Math.max(116, panelWidth / 4));
        contentLeft = panelLeft + tabsWidth + 18;
        contentRight = panelRight - 16;
        contentTop = panelTop + 58;
        contentBottom = panelBottom - 72;

        String[] tabKeys = {"parties", "leaders", "ratings", "opposition", "relations", "results"};
        tabButtons.clear();
        for (int i = 0; i < TAB_COUNT; i++) {
            final int tab = i;
            int buttonY = panelTop + 58 + i * 34;
            Button button = Button.builder(Component.translatable("parties_tab.elections_mod." + tabKeys[i]), b -> {
                selectedTab = tab;
                scrollOffset = 0;
                refreshTabButtons();
                refreshActionButtons();
            }).bounds(panelLeft + 10, buttonY, tabsWidth - 18, 28).build();
            tabButtons.add(addRenderableWidget(button));
        }

        int available = Math.max(150, contentRight - contentLeft);
        int gap = 5;
        int first = Math.max(54, (available - gap * 2) / 3);
        int second = Math.max(54, (available - first - gap * 2) / 2);
        int third = Math.max(54, available - first - second - gap * 2);
        int rowY = panelBottom - 63;
        oppositionButton = addRenderableWidget(Button.builder(Component.empty(), b ->
                ModNetwork.sendPoliticalAction(0, ""))
                .bounds(contentLeft, rowY, first, 22).build());
        coalitionTargetButton = addRenderableWidget(Button.builder(Component.empty(), b -> cycleCoalitionTarget())
                .bounds(contentLeft + first + gap, rowY, second, 22).build());
        coalitionButton = addRenderableWidget(Button.builder(Component.translatable("parties.action.coalition"), b -> {
            if (!coalitionTargetId.isBlank()) ModNetwork.sendPoliticalAction(1, coalitionTargetId);
        }).bounds(contentLeft + first + second + gap * 2, rowY, third, 22).build());
        leaveCoalitionButton = addRenderableWidget(Button.builder(Component.translatable("parties.action.leave_coalition"), b ->
                ModNetwork.sendPoliticalAction(2, ""))
                .bounds(contentLeft, rowY + 26, Math.min(178, available), 22).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(panelRight - 88, panelTop + 12, 76, 24).build());
        refreshTabButtons();
        refreshActionButtons();
    }

    private void refreshTabButtons() {
        for (int i = 0; i < tabButtons.size(); i++) tabButtons.get(i).active = i != selectedTab;
    }

    private void refreshActionButtons() {
        boolean show = selectedTab == 3;
        oppositionButton.visible = show;
        coalitionTargetButton.visible = show;
        coalitionButton.visible = show;
        leaveCoalitionButton.visible = show;
        boolean inOpposition = ClientEvents.partyDirectory.getBoolean("playerOpposition");
        oppositionButton.setMessage(Component.translatable(inOpposition
                ? "parties.action.leave_opposition" : "parties.action.join_opposition"));
        leaveCoalitionButton.active = !ClientEvents.partyDirectory.getString("playerCoalition").isBlank();
        String targetName = partyName(findParty(coalitionTargetId));
        coalitionTargetButton.setMessage(Component.translatable("parties.action.coalition_target", targetName));
        coalitionButton.active = !coalitionTargetId.isBlank();
    }

    private List<CompoundTag> parties() {
        List<CompoundTag> result = new ArrayList<>();
        ListTag stored = ClientEvents.partyDirectory.getList("parties", 10);
        for (int i = 0; i < stored.size(); i++) result.add(stored.getCompound(i));
        return result;
    }

    private List<CompoundTag> rivals() {
        String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
        String governmentId = ClientEvents.partyDirectory.getString("currentRulingPartyId");
        return parties().stream().filter(p -> !p.getString("id").equals(ownId)
                && !p.getString("id").equals(governmentId)).toList();
    }

    private CompoundTag findParty(String id) {
        if (id == null || id.isBlank()) return null;
        return parties().stream().filter(p -> p.getString("id").equals(id)).findFirst().orElse(null);
    }

    private void cycleCoalitionTarget() {
        List<CompoundTag> available = rivals();
        if (available.isEmpty()) {
            coalitionTargetId = "";
        } else {
            int current = -1;
            for (int i = 0; i < available.size(); i++) {
                if (available.get(i).getString("id").equals(coalitionTargetId)) current = i;
            }
            coalitionTargetId = available.get((current + 1) % available.size()).getString("id");
        }
        refreshActionButtons();
    }

    private String partyName(CompoundTag party) {
        if (party == null) return Component.translatable("parties.choose_party").getString();
        String id = party.getString("id");
        if (id.startsWith("party.elections_mod.")) return Component.translatable(id).getString();
        String[] parts = id.split(":");
        if (parts.length == 3 && parts[0].equals("partyset")) {
            try {
                int suffix = Integer.parseInt(parts[2]);
                return Component.translatable("party.elections_mod.prefix." + parts[1]).getString() + " "
                        + Component.translatable("party.elections_mod.suffix." + suffix).getString();
            } catch (NumberFormatException ignored) { }
        }
        return id.isBlank() ? Component.translatable("parties.unknown").getString() : id;
    }

    private String ideologyName(CompoundTag party) {
        return Component.translatable("ideology.elections_mod." + party.getString("ideology")).getString();
    }

    private String partyNameById(String id) {
        return id == null || id.isBlank() ? "—" : partyName(findParty(id));
    }

    private int supportPercent(CompoundTag party) {
        return Math.max(0, Math.min(100, (int)Math.round(party.getDouble("support") * 100.0)));
    }

    private int textColorForValue(int value) {
        return value >= 20 ? 0xFF76D6A0 : value <= -20 ? 0xFFE58B8B : 0xFFE5C879;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        refreshActionButtons();
        graphics.fill(0, 0, width, height, 0xD90A111B);
        graphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xF0182634);
        graphics.fill(panelLeft, panelTop, panelRight, panelTop + 3, 0xFF67C6D9);
        graphics.fill(panelLeft + 10, panelTop + 48, panelRight - 10, panelTop + 49, 0xFF365265);
        graphics.fill(panelLeft + 10, panelTop + 48, panelLeft + 13, panelBottom - 12, 0xFF365265);
        graphics.fill(contentLeft - 9, panelTop + 55, contentLeft - 8, panelBottom - 12, 0xFF365265);

        graphics.drawString(font, Component.translatable("screen.elections_mod.parties"), panelLeft + 14,
                panelTop + 15, 0xFFEAF2F5, false);
        String nation = ClientEvents.partyDirectory.getString("nation");
        if (!nation.isBlank()) {
            graphics.drawString(font, Component.translatable("nation.elections_mod." + nation.toLowerCase(java.util.Locale.ROOT)),
                    panelLeft + 14, panelTop + 32, 0xFF91A9B8, false);
        }
        renderSelectedTab(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSelectedTab(GuiGraphics graphics) {
        List<CompoundTag> allParties = parties();
        switch (selectedTab) {
            case 0 -> renderParties(graphics, allParties);
            case 1 -> renderLeaders(graphics, allParties);
            case 2 -> renderRatings(graphics, allParties);
            case 3 -> renderOpposition(graphics, allParties);
            case 4 -> renderRelations(graphics, allParties);
            case 5 -> renderElectionResults(graphics);
            default -> { }
        }
    }

    private void renderHeading(GuiGraphics graphics, String key) {
        graphics.drawString(font, Component.translatable(key), contentLeft, panelTop + 16, 0xFF7ED2E2, false);
    }

    private void renderParties(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.parties");
        int rowY = contentTop;
        int rowHeight = Math.min(42, Math.max(34, (contentBottom - contentTop - 3 * Math.max(0, list.size() - 1)) / Math.max(1, list.size())));
        for (CompoundTag party : list) {
            if (rowY + rowHeight > contentBottom) break;
            drawRow(graphics, rowY, rowHeight);
            graphics.drawString(font, partyName(party), contentLeft + 9, rowY + 5, 0xFFEAF2F5, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentLeft + 9, rowY + 21, 0xFF8FD3B0, false);
            if (party.getBoolean("playerParty")) {
                graphics.drawString(font, Component.translatable("parties.player_party"), contentRight - 83,
                        rowY + 7, 0xFFFFD477, false);
            }
            rowY += rowHeight + 3;
        }
        if (list.isEmpty()) drawEmpty(graphics);
    }

    private void renderLeaders(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.leaders");
        ListTag history = ClientEvents.partyDirectory.getList("candidateHistory", 10);
        int rowHeight = 36;
        int visibleRows = Math.max(1, (contentBottom - contentTop) / rowHeight);
        if (!history.isEmpty()) {
            int start = Math.max(0, history.size() - visibleRows - scrollOffset);
            int end = Math.min(history.size(), start + visibleRows);
            int rowY = contentTop;
            for (int i = end - 1; i >= start; i--) {
                CompoundTag candidate = history.getCompound(i);
                if (rowY + rowHeight > contentBottom) break;
                drawRow(graphics, rowY, rowHeight - 2);
                graphics.blit(PortraitTextures.location(candidate.getString("portrait"), candidate.getBoolean("female")),
                        contentLeft + 5, rowY + 3, 27, 27, 0, 0, 210, 210, 210, 210);
                String party = partyNameById(candidate.getString("party"));
                String name = candidate.getString("name");
                graphics.drawString(font, font.plainSubstrByWidth(name, Math.max(70, contentRight - contentLeft - 175)),
                        contentLeft + 38, rowY + 4, 0xFFEAF2F5, false);
                String marker = candidate.getBoolean("winner") ? Component.translatable("parties.election_winner").getString()
                        : Component.translatable("parties.election_candidate").getString();
                graphics.drawString(font, font.plainSubstrByWidth(party + " · " + marker,
                        Math.max(80, contentRight - contentLeft - 54)), contentLeft + 38, rowY + 17, 0xFF9FB5C0, false);
                int percent = (int)Math.round(candidate.getDouble("support") * 100.0);
                graphics.drawString(font, Component.translatable("parties.candidate_support", percent),
                        contentRight - 55, rowY + 5, candidate.getBoolean("winner") ? 0xFFFFD477 : 0xFF8FD3B0, false);
                rowY += rowHeight;
            }
            graphics.drawString(font, Component.translatable("parties.history_scroll", start + 1, end, history.size()),
                    contentLeft, contentBottom + 8, 0xFF8299A8, false);
            return;
        }

        int rowY = contentTop;
        for (CompoundTag party : list) {
            if (rowY + rowHeight > contentBottom) break;
            drawRow(graphics, rowY, rowHeight - 2);
            graphics.blit(PortraitTextures.location(party.getString("leaderPortrait"), party.getBoolean("leaderFemale")),
                    contentLeft + 5, rowY + 3, 27, 27, 0, 0, 210, 210, 210, 210);
            graphics.drawString(font, partyName(party) + " — " + party.getString("leader"),
                    contentLeft + 38, rowY + 4, 0xFFEAF2F5, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentLeft + 38, rowY + 17, 0xFF8FD3B0, false);
            rowY += rowHeight;
        }
        if (list.isEmpty()) drawEmpty(graphics);
    }

    private void renderRatings(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.ratings");
        list.sort(Comparator.comparingInt((CompoundTag party) -> party.getInt("rating")).reversed());
        int rowY = contentTop;
        int rowHeight = Math.min(36, Math.max(28, (contentBottom - contentTop - 8) / Math.max(1, list.size())));
        int rank = 1;
        for (CompoundTag party : list) {
            if (rowY + rowHeight > contentBottom) break;
            drawRow(graphics, rowY, rowHeight);
            graphics.drawString(font, Component.literal(rank + "."), contentLeft + 8, rowY + 9, 0xFF7ED2E2, false);
            graphics.drawString(font, partyName(party), contentLeft + 30, rowY + 5, 0xFFEAF2F5, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentLeft + 30, rowY + 18, 0xFF8FD3B0, false);
            int rating = Math.max(0, Math.min(100, party.getInt("rating")));
            int barLeft = contentRight - 112;
            graphics.fill(barLeft, rowY + 13, barLeft + 78, rowY + 20, 0xFF283B49);
            graphics.fill(barLeft, rowY + 13, barLeft + 78 * rating / 100, rowY + 20, 0xFF67C6D9);
            graphics.drawString(font, rating + "/100", contentRight - 29, rowY + 9, 0xFFE6EFF3, false);
            rowY += rowHeight + 3;
            rank++;
        }
        if (list.isEmpty()) drawEmpty(graphics);
    }

    private void renderOpposition(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.opposition");
        String rulingId = ClientEvents.partyDirectory.getString("currentRulingPartyId");
        graphics.drawString(font, Component.translatable("parties.current_government", partyName(findParty(rulingId))),
                contentLeft, contentTop - 15, 0xFFFFD477, false);
        int rowY = contentTop + 5;
        int count = 0;
        for (CompoundTag party : list) {
            if (!party.getBoolean("opposition") || rowY + 38 > contentBottom) continue;
            drawRow(graphics, rowY, 35);
            graphics.drawString(font, partyName(party), contentLeft + 8, rowY + 5, 0xFFEAF2F5, false);
            String target = party.getString("oppositionTarget");
            String targetName = target.equals("player") ? Component.translatable("parties.our_party").getString()
                    : partyName(findParty(target));
            graphics.drawString(font, Component.translatable("parties.opposes", targetName),
                    contentLeft + 8, rowY + 19, 0xFFE59B9B, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentRight - 94, rowY + 5, 0xFF8FD3B0, false);
            if (!party.getString("coalitionId").isBlank()) {
                graphics.drawString(font, Component.translatable("parties.in_coalition"), contentRight - 92,
                        rowY + 21, 0xFF7ED2E2, false);
            }
            rowY += 39;
            count++;
        }
        if (count == 0) drawEmpty(graphics);
    }

    private void renderRelations(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.relations");
        int rowY = contentTop;
        int rowHeight = Math.min(36, Math.max(28, (contentBottom - contentTop - 8) / Math.max(1, list.size())));
        for (CompoundTag party : list) {
            if (rowY + rowHeight > contentBottom) break;
            drawRow(graphics, rowY, rowHeight);
            graphics.drawString(font, partyName(party), contentLeft + 9, rowY + 4, 0xFFEAF2F5, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentLeft + 9, rowY + 18, 0xFF8FD3B0, false);
            int relation = Math.max(-100, Math.min(100, party.getInt("relation")));
            String relationText = relation > 20 ? Component.translatable("parties.relation.positive").getString()
                    : relation < -20 ? Component.translatable("parties.relation.negative").getString()
                    : Component.translatable("parties.relation.neutral").getString();
            graphics.drawString(font, relation + "/100", contentRight - 115, rowY + 9, textColorForValue(relation), false);
            graphics.drawString(font, relationText, contentRight - 65, rowY + 9, textColorForValue(relation), false);
            rowY += rowHeight + 3;
        }
        if (list.isEmpty()) drawEmpty(graphics);
    }

    private void renderElectionResults(GuiGraphics graphics) {
        renderHeading(graphics, "parties_tab.elections_mod.results");
        int y = contentTop;
        String presidentialDate = ClientEvents.partyDirectory.getString("latestPresidentialDate");
        if (presidentialDate.isBlank()) presidentialDate = "—";
        String office = ClientEvents.partyDirectory.getString("latestPresidentialOffice");
        String officeName = office.isBlank() ? "—" : Component.translatable("office.elections_mod." + office).getString();
        graphics.drawString(font, Component.translatable("parties.results_presidential", officeName, presidentialDate),
                contentLeft, y, 0xFFFFD477, false);
        y += 15;
        String winner = ClientEvents.partyDirectory.getString("latestPresidentialWinner");
        String opposition = ClientEvents.partyDirectory.getString("latestPresidentialOpposition");
        if (winner.isBlank()) winner = "—";
        if (opposition.isBlank()) opposition = "—";
        String winnerParty = partyNameById(ClientEvents.partyDirectory.getString("latestPresidentialWinnerParty"));
        String oppositionParty = partyNameById(ClientEvents.partyDirectory.getString("latestPresidentialOppositionParty"));
        graphics.drawString(font, Component.translatable("parties.results_winner", winner, winnerParty,
                ClientEvents.partyDirectory.getInt("latestPresidentialWinnerSupport")), contentLeft + 5, y, 0xFF8FD3B0, false);
        y += 13;
        graphics.drawString(font, Component.translatable("parties.results_opposition", opposition, oppositionParty,
                ClientEvents.partyDirectory.getInt("latestPresidentialOppositionSupport")), contentLeft + 5, y, 0xFFE59B9B, false);
        y += 13;
        String nextPresidential = ClientEvents.partyDirectory.getString("latestPresidentialNextDate");
        graphics.drawString(font, Component.translatable("parties.results_next_presidential",
                nextPresidential.isBlank() ? "—" : nextPresidential), contentLeft + 5, y, 0xFF9FB5C0, false);
        y += 21;

        String parliamentDate = ClientEvents.partyDirectory.getString("latestParliamentaryDate");
        graphics.drawString(font, Component.translatable("parties.results_parliamentary",
                parliamentDate.isBlank() ? "—" : parliamentDate), contentLeft, y, 0xFFFFD477, false);
        y += 15;
        ListTag parliament = ClientEvents.partyDirectory.getList("parliamentaryResults", 10);
        int rowHeight = 15;
        int maxRows = Math.max(0, (contentBottom - y) / rowHeight);
        for (int i = 0; i < Math.min(parliament.size(), maxRows); i++) {
            CompoundTag entry = parliament.getCompound(i);
            String name = partyName(findParty(entry.getString("id")));
            String details = Component.translatable("parties.result_party_detail",
                    name, (int)Math.round(entry.getDouble("support") * 100), entry.getInt("seats")).getString();
            graphics.drawString(font, font.plainSubstrByWidth(details, contentRight - contentLeft - 12),
                    contentLeft + 5, y, 0xFFD5E0E5, false);
            y += rowHeight;
        }
        if (parliament.isEmpty()) {
            graphics.drawString(font, Component.translatable("parties.results_no_parliament"),
                    contentLeft + 5, y, 0xFF8299A8, false);
        }
    }

    private void drawRow(GuiGraphics graphics, int y, int rowHeight) {
        graphics.fill(contentLeft, y, contentRight, y + rowHeight, 0xCC213241);
        graphics.fill(contentLeft, y, contentLeft + 2, y + rowHeight, 0xFF42677A);
    }

    private void drawEmpty(GuiGraphics graphics) {
        graphics.drawCenteredString(font, Component.translatable("parties.empty"),
                (contentLeft + contentRight) / 2, contentTop + 28, 0xFF9FB5C0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
