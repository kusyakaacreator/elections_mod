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
    private static final int TAB_COUNT = 8;
    private int selectedTab;
    private int panelLeft;
    private int panelTop;
    private int panelRight;
    private int panelBottom;
    private int contentLeft;
    private int contentRight;
    private int contentTop;
    private int contentBottom;
    private String oppositionTargetId = "";
    private String coalitionTargetId = "";
    private String debateTargetId = "";
    private int scrollOffset;
    private final List<Button> tabButtons = new ArrayList<>();
    private Button oppositionButton;
    private Button oppositionTargetButton;
    private Button applyOppositionTargetButton;
    private Button coalitionTargetButton;
    private Button coalitionButton;
    private Button leaveCoalitionButton;
    private Button debateTargetButton;
    private Button debateOfferButton;
    private Button debateResumeButton;

    public PartiesScreen() {
        this(0);
    }

    public PartiesScreen(int initialTab) {
        super(Component.translatable("screen.elections_mod.parties"));
        this.selectedTab = Math.max(0, Math.min(TAB_COUNT - 1, initialTab));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(780, Math.max(220, width - 24));
        int panelHeight = Math.min(450, Math.max(190, height - 24));
        panelLeft = (width - panelWidth) / 2;
        panelRight = panelLeft + panelWidth;
        panelTop = (height - panelHeight) / 2;
        panelBottom = panelTop + panelHeight;
        int tabsWidth = Math.min(190, Math.max(84, panelWidth / 4));
        contentLeft = panelLeft + tabsWidth + 18;
        contentRight = panelRight - 16;
        contentTop = panelTop + 58;
        // Reserve three compact rows for opposition/coalition actions so controls never overlap the list.
        contentBottom = panelBottom - 105;

        String[] tabKeys = {"parties", "leaders", "ratings", "opposition", "relations", "results", "debates", "my_party"};
        tabButtons.clear();
        int tabStep = Math.max(15, (panelHeight - 64) / TAB_COUNT);
        int tabHeight = Math.min(28, Math.max(13, tabStep - 2));
        for (int i = 0; i < TAB_COUNT; i++) {
            final int tab = i;
            int buttonY = panelTop + 54 + i * tabStep;
            Button button = Button.builder(Component.translatable("parties_tab.elections_mod." + tabKeys[i]), b -> {
                selectedTab = tab;
                scrollOffset = 0;
                refreshTabButtons();
                refreshActionButtons();
            }).bounds(panelLeft + 10, buttonY, tabsWidth - 18, tabHeight).build();
            tabButtons.add(addRenderableWidget(button));
        }

        int available = Math.max(64, contentRight - contentLeft);
        int gap = 4;
        int half = Math.max(28, (available - gap) / 2);
        int rowY = panelBottom - 76;
        oppositionButton = addRenderableWidget(Button.builder(Component.empty(), b ->
                ModNetwork.sendPoliticalAction(0, oppositionTargetId))
                .bounds(contentLeft, rowY, half, 21).build());
        oppositionTargetButton = addRenderableWidget(Button.builder(Component.empty(), b -> cycleOppositionTarget())
                .bounds(contentLeft + half + gap, rowY, half, 21).build());
        applyOppositionTargetButton = addRenderableWidget(Button.builder(Component.translatable("parties.action.apply_opposition_target"), b -> {
            if (!oppositionTargetId.isBlank()) ModNetwork.sendPoliticalAction(3, oppositionTargetId);
        }).bounds(contentLeft, rowY + 24, half, 21).build());
        coalitionTargetButton = addRenderableWidget(Button.builder(Component.empty(), b -> cycleCoalitionTarget())
                .bounds(contentLeft + half + gap, rowY + 24, half, 21).build());
        coalitionButton = addRenderableWidget(Button.builder(Component.translatable("parties.action.coalition"), b -> {
            if (!coalitionTargetId.isBlank()) ModNetwork.sendPoliticalAction(1, coalitionTargetId);
        }).bounds(contentLeft, rowY + 48, half, 21).build());
        leaveCoalitionButton = addRenderableWidget(Button.builder(Component.translatable("parties.action.leave_coalition"), b ->
                ModNetwork.sendPoliticalAction(2, ""))
                .bounds(contentLeft + half + gap, rowY + 48, half, 21).build());
        debateTargetButton = addRenderableWidget(Button.builder(Component.empty(), b -> cycleDebateTarget())
                .bounds(contentLeft, rowY, Math.max(80, contentRight - contentLeft), 21).build());
        debateOfferButton = addRenderableWidget(Button.builder(Component.translatable("parties.action.offer_debate"), b -> {
            if (!debateTargetId.isBlank()) ModNetwork.sendPoliticalAction(4, debateTargetId);
        }).bounds(contentLeft, rowY + 24, half, 21).build());
        debateResumeButton = addRenderableWidget(Button.builder(Component.translatable("parties.action.resume_debate"), b ->
                ModNetwork.sendDebateAction(5)).bounds(contentLeft + half + gap, rowY + 24, half, 21).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(panelRight - 88, panelTop + 12, 76, 24).build());
        List<CompoundTag> allTargets = oppositionTargets();
        String governmentId = ClientEvents.partyDirectory.getString("currentRulingPartyId");
        if (allTargets.stream().noneMatch(p -> p.getString("id").equals(oppositionTargetId))) {
            oppositionTargetId = allTargets.stream().anyMatch(p -> p.getString("id").equals(governmentId))
                    ? governmentId : allTargets.isEmpty() ? "" : allTargets.get(0).getString("id");
        }
        List<CompoundTag> initialTargets = coalitionPartners();
        if (initialTargets.stream().noneMatch(p -> p.getString("id").equals(coalitionTargetId))) {
            coalitionTargetId = initialTargets.isEmpty() ? "" : initialTargets.get(0).getString("id");
        }
        List<CompoundTag> debates = debateTargets();
        if (debates.stream().noneMatch(p -> p.getString("id").equals(debateTargetId))) {
            debateTargetId = debates.isEmpty() ? "" : debates.get(0).getString("id");
        }
        refreshTabButtons();
        refreshActionButtons();
    }

    private void refreshTabButtons() {
        for (int i = 0; i < tabButtons.size(); i++) tabButtons.get(i).active = i != selectedTab;
    }

    private void refreshActionButtons() {
        boolean show = selectedTab == 3;
        oppositionButton.visible = show;
        oppositionTargetButton.visible = show;
        applyOppositionTargetButton.visible = show;
        coalitionTargetButton.visible = show;
        coalitionButton.visible = show;
        leaveCoalitionButton.visible = show;
        boolean showDebates = selectedTab == 6;
        debateTargetButton.visible = showDebates;
        debateOfferButton.visible = showDebates;
        debateResumeButton.visible = showDebates;
        CompoundTag debateTarget = findParty(debateTargetId);
        debateTargetButton.setMessage(Component.translatable("parties.action.debate_target", partyName(debateTarget)));
        boolean debateInProgress = ClientEvents.debateState == 0 || ClientEvents.debateState == 1;
        debateOfferButton.active = debateTarget != null && !debateInProgress;
        debateResumeButton.active = debateInProgress || !ClientEvents.debateResult.isBlank();
        boolean inOpposition = ClientEvents.partyDirectory.getBoolean("playerOpposition");
        oppositionButton.setMessage(Component.translatable(inOpposition
                ? "parties.action.leave_opposition" : "parties.action.join_opposition"));
        oppositionTargetButton.setMessage(Component.translatable("parties.action.opposition_target",
                partyName(findParty(oppositionTargetId))));
        coalitionTargetButton.setMessage(Component.translatable("parties.action.coalition_target",
                partyName(findParty(coalitionTargetId))));
        oppositionTargetButton.active = !oppositionTargets().isEmpty();
        oppositionButton.active = inOpposition || (!oppositionTargetId.isBlank() && findParty(oppositionTargetId) != null);
        applyOppositionTargetButton.active = inOpposition && !oppositionTargetId.isBlank()
                && findParty(oppositionTargetId) != null;
        leaveCoalitionButton.active = !ClientEvents.partyDirectory.getString("playerCoalition").isBlank();
        CompoundTag coalitionTarget = findParty(coalitionTargetId);
        coalitionButton.active = coalitionTarget != null
                && !coalitionTarget.getString("id").equals(ClientEvents.partyDirectory.getString("currentRulingPartyId"));
    }

    private List<CompoundTag> parties() {
        List<CompoundTag> result = new ArrayList<>();
        ListTag stored = ClientEvents.partyDirectory.getList("parties", 10);
        for (int i = 0; i < stored.size(); i++) result.add(stored.getCompound(i));
        return result;
    }

    private List<CompoundTag> oppositionTargets() {
        String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
        return parties().stream().filter(p -> !p.getString("id").equals(ownId)).toList();
    }

    private List<CompoundTag> debateTargets() {
        String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
        CompoundTag own = findParty(ownId);
        String coalition = own == null ? "" : own.getString("coalitionId");
        return parties().stream().filter(p -> !p.getString("id").equals(ownId))
                .filter(p -> !p.getBoolean("playerParty"))
                .filter(p -> coalition.isBlank() || !coalition.equals(p.getString("coalitionId")))
                .toList();
    }

    private List<CompoundTag> coalitionPartners() {
        String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
        String governmentId = ClientEvents.partyDirectory.getString("currentRulingPartyId");
        return parties().stream().filter(p -> !p.getString("id").equals(ownId)
                && !p.getString("id").equals(governmentId)).toList();
    }

    private CompoundTag findParty(String id) {
        if (id == null || id.isBlank()) return null;
        return parties().stream().filter(p -> p.getString("id").equals(id)).findFirst().orElse(null);
    }

    private void cycleOppositionTarget() {
        List<CompoundTag> available = oppositionTargets();
        if (available.isEmpty()) {
            oppositionTargetId = "";
        } else {
            int current = -1;
            for (int i = 0; i < available.size(); i++) {
                if (available.get(i).getString("id").equals(oppositionTargetId)) current = i;
            }
            oppositionTargetId = available.get((current + 1) % available.size()).getString("id");
        }
        refreshActionButtons();
    }

    private void cycleDebateTarget() {
        List<CompoundTag> available = debateTargets();
        if (available.isEmpty()) debateTargetId = "";
        else {
            int current = -1;
            for (int i = 0; i < available.size(); i++) if (available.get(i).getString("id").equals(debateTargetId)) current = i;
            debateTargetId = available.get((current + 1) % available.size()).getString("id");
        }
        refreshActionButtons();
    }

    private void cycleCoalitionTarget() {
        List<CompoundTag> available = coalitionPartners();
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
        return ClientEvents.partyDisplayName(party.getString("id")).getString();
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
            case 6 -> renderDebates(graphics, allParties);
            case 7 -> renderMyParty(graphics, allParties);
            default -> { }
        }
    }

    private void renderHeading(GuiGraphics graphics, String key) {
        graphics.drawString(font, Component.translatable(key), contentLeft, panelTop + 16, 0xFF7ED2E2, false);
    }

    private void renderParties(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.parties");
        int rowHeight = 42;
        int visibleRows = Math.max(1, (contentBottom - contentTop) / rowHeight);
        int start = clampScroll(list.size(), visibleRows);
        int end = Math.min(list.size(), start + visibleRows);
        int rowY = contentTop;
        for (int i = start; i < end; i++) {
            CompoundTag party = list.get(i);
            drawRow(graphics, rowY, rowHeight - 2);
            graphics.drawString(font, partyName(party), contentLeft + 9, rowY + 5, 0xFFEAF2F5, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentLeft + 9, rowY + 21, 0xFF8FD3B0, false);
            if (party.getBoolean("playerParty")) {
                graphics.drawString(font, Component.translatable("parties.player_party"), contentRight - 83,
                        rowY + 7, 0xFFFFD477, false);
            }
            rowY += rowHeight;
        }
        drawScrollStatus(graphics, start, end, list.size());
        if (list.isEmpty()) drawEmpty(graphics);
    }

    private List<CompoundTag> leaderEntries() {
        List<CompoundTag> entries = new ArrayList<>();
        ListTag history = ClientEvents.partyDirectory.getList("candidateHistory", 10);
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int i = 0; i < history.size(); i++) {
            CompoundTag candidate = history.getCompound(i).copy();
            entries.add(candidate);
            seen.add(candidate.getString("party") + "|" + candidate.getString("name"));
        }
        // Keep every current party leader in the directory as well, even if that
        // leader has never registered for a presidential election.
        for (CompoundTag party : parties()) {
            String key = party.getString("id") + "|" + party.getString("leader");
            if (seen.contains(key)) continue;
            CompoundTag current = new CompoundTag();
            current.putString("party", party.getString("id"));
            current.putString("name", party.getString("leader"));
            current.putString("portrait", party.getString("leaderPortrait"));
            current.putBoolean("female", party.getBoolean("leaderFemale"));
            current.putDouble("support", party.getDouble("support"));
            current.putBoolean("winner", false);
            current.putBoolean("currentLeader", true);
            entries.add(current);
        }
        return entries;
    }

    private void renderLeaders(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.leaders");
        List<CompoundTag> entries = leaderEntries();
        int rowHeight = 36;
        int visibleRows = Math.max(1, (contentBottom - contentTop) / rowHeight);
        int start = Math.max(0, entries.size() - visibleRows - scrollOffset);
        int end = Math.min(entries.size(), start + visibleRows);
        int rowY = contentTop;
        for (int i = end - 1; i >= start; i--) {
            CompoundTag candidate = entries.get(i);
            drawRow(graphics, rowY, rowHeight - 2);
            graphics.blit(PortraitTextures.location(candidate.getString("portrait"), candidate.getBoolean("female")),
                    contentLeft + 5, rowY + 3, 27, 27, 0, 0, 210, 210, 210, 210);
            String party = partyNameById(candidate.getString("party"));
            String name = candidate.getString("name");
            graphics.drawString(font, font.plainSubstrByWidth(name, Math.max(70, contentRight - contentLeft - 175)),
                    contentLeft + 38, rowY + 4, 0xFFEAF2F5, false);
            String marker = candidate.getBoolean("winner") ? Component.translatable("parties.election_winner").getString()
                    : candidate.getBoolean("currentLeader") ? Component.translatable("parties.current_party_leader").getString()
                    : Component.translatable("parties.election_candidate").getString();
            graphics.drawString(font, font.plainSubstrByWidth(party + " · " + marker,
                    Math.max(80, contentRight - contentLeft - 54)), contentLeft + 38, rowY + 17, 0xFF9FB5C0, false);
            int percent = (int)Math.round(candidate.getDouble("support") * 100.0);
            graphics.drawString(font, Component.translatable("parties.candidate_support", percent),
                    contentRight - 55, rowY + 5, candidate.getBoolean("winner") ? 0xFFFFD477 : 0xFF8FD3B0, false);
            rowY += rowHeight;
        }
        drawScrollStatus(graphics, start, end, entries.size());
        if (entries.isEmpty()) drawEmpty(graphics);
    }

    private void renderRatings(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.ratings");
        list.sort(Comparator.comparingInt((CompoundTag party) -> party.getInt("rating")).reversed());
        int rowHeight = 36;
        int visibleRows = Math.max(1, (contentBottom - contentTop) / rowHeight);
        int start = clampScroll(list.size(), visibleRows);
        int end = Math.min(list.size(), start + visibleRows);
        int rowY = contentTop;
        for (int i = start; i < end; i++) {
            CompoundTag party = list.get(i);
            drawRow(graphics, rowY, rowHeight - 2);
            graphics.drawString(font, Component.literal((i + 1) + "."), contentLeft + 8, rowY + 9, 0xFF7ED2E2, false);
            graphics.drawString(font, font.plainSubstrByWidth(partyName(party), contentRight - contentLeft - 150),
                    contentLeft + 30, rowY + 5, 0xFFEAF2F5, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentLeft + 30, rowY + 18, 0xFF8FD3B0, false);
            int rating = Math.max(0, Math.min(100, party.getInt("rating")));
            int barLeft = contentRight - 112;
            graphics.fill(barLeft, rowY + 13, barLeft + 78, rowY + 20, 0xFF283B49);
            graphics.fill(barLeft, rowY + 13, barLeft + 78 * rating / 100, rowY + 20, 0xFF67C6D9);
            graphics.drawString(font, rating + "/100", contentRight - 29, rowY + 9, 0xFFE6EFF3, false);
            rowY += rowHeight;
        }
        drawScrollStatus(graphics, start, end, list.size());
        if (list.isEmpty()) drawEmpty(graphics);
    }

    private void renderOpposition(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.opposition");
        String rulingId = ClientEvents.partyDirectory.getString("currentRulingPartyId");
        graphics.drawString(font, Component.translatable("parties.current_government", partyName(findParty(rulingId))),
                contentLeft, contentTop - 15, 0xFFFFD477, false);
        List<CompoundTag> opposition = list.stream().filter(p -> p.getBoolean("opposition")).toList();
        int rowHeight = 39;
        int visibleRows = Math.max(1, (contentBottom - contentTop - 5) / rowHeight);
        int start = clampScroll(opposition.size(), visibleRows);
        int end = Math.min(opposition.size(), start + visibleRows);
        int rowY = contentTop + 5;
        for (int i = start; i < end; i++) {
            CompoundTag party = opposition.get(i);
            drawRow(graphics, rowY, 35);
            graphics.drawString(font, font.plainSubstrByWidth(partyName(party), contentRight - contentLeft - 110),
                    contentLeft + 8, rowY + 5, 0xFFEAF2F5, false);
            String target = party.getString("oppositionTarget");
            String targetName = target.equals("player") ? Component.translatable("parties.our_party").getString()
                    : partyName(findParty(target));
            graphics.drawString(font, font.plainSubstrByWidth(Component.translatable("parties.opposes", targetName).getString(),
                    contentRight - contentLeft - 110), contentLeft + 8, rowY + 19, 0xFFE59B9B, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentRight - 94, rowY + 5, 0xFF8FD3B0, false);
            if (!party.getString("coalitionId").isBlank()) {
                graphics.drawString(font, Component.translatable("parties.in_coalition"), contentRight - 92,
                        rowY + 21, 0xFF7ED2E2, false);
            }
            rowY += rowHeight;
        }
        drawScrollStatus(graphics, start, end, opposition.size());
        if (opposition.isEmpty()) drawEmpty(graphics);
    }

    private void renderRelations(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.relations");
        String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
        List<CompoundTag> relations = list.stream().filter(p -> !p.getString("id").equals(ownId)).toList();
        int rowHeight = 36;
        int visibleRows = Math.max(1, (contentBottom - contentTop) / rowHeight);
        int start = clampScroll(relations.size(), visibleRows);
        int end = Math.min(relations.size(), start + visibleRows);
        int rowY = contentTop;
        for (int i = start; i < end; i++) {
            CompoundTag party = relations.get(i);
            drawRow(graphics, rowY, rowHeight - 2);
            graphics.drawString(font, font.plainSubstrByWidth(partyName(party), contentRight - contentLeft - 140),
                    contentLeft + 9, rowY + 4, 0xFFEAF2F5, false);
            graphics.drawString(font, Component.translatable("parties.support", supportPercent(party)),
                    contentLeft + 9, rowY + 18, 0xFF8FD3B0, false);
            int relation = Math.max(-100, Math.min(100, party.getInt("relation")));
            String relationText = relation > 20 ? Component.translatable("parties.relation.positive").getString()
                    : relation < -20 ? Component.translatable("parties.relation.negative").getString()
                    : Component.translatable("parties.relation.neutral").getString();
            graphics.drawString(font, relation + "/100", contentRight - 115, rowY + 9, textColorForValue(relation), false);
            graphics.drawString(font, relationText, contentRight - 65, rowY + 9, textColorForValue(relation), false);
            rowY += rowHeight;
        }
        drawScrollStatus(graphics, start, end, relations.size());
        if (relations.isEmpty()) drawEmpty(graphics);
    }

    private void renderDebates(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.debates");
        CompoundTag own = findParty(ClientEvents.partyDirectory.getString("playerPartyId"));
        CompoundTag target = findParty(debateTargetId);
        int y = contentTop;
        int availableWidth = Math.max(100, contentRight - contentLeft - 8);
        graphics.drawWordWrap(font, Component.translatable("parties.debates.info"), contentLeft + 4, y,
                availableWidth, 0xFFB8C9D1);
        y += 27;
        // Compact cards keep the debate tab readable at GUI scales 2, 3 and 4.
        drawRow(graphics, y, 32);
        graphics.drawString(font, Component.translatable("parties.debates.your_party"), contentLeft + 8, y + 3, 0xFF7ED2E2, false);
        graphics.drawString(font, font.plainSubstrByWidth(own == null ? "—" : partyName(own), availableWidth - 12),
                contentLeft + 8, y + 16, 0xFFEAF2F5, false);
        y += 36;
        drawRow(graphics, y, 32);
        graphics.drawString(font, Component.translatable("parties.debates.opponent"), contentLeft + 8, y + 3, 0xFF7ED2E2, false);
        graphics.drawString(font, font.plainSubstrByWidth(target == null ? Component.translatable("parties.choose_party").getString() : partyName(target),
                availableWidth - 12), contentLeft + 8, y + 16, 0xFFEAF2F5, false);
        y += 38;
        String status = ClientEvents.debateState == 0 ? "pending" : ClientEvents.debateState == 1 ? "active"
                : ClientEvents.debateState == 2 ? ClientEvents.debateResult : "none";
        graphics.drawString(font, Component.translatable("parties.debates.status", Component.translatable("parties.debates.status." + status)),
                contentLeft + 4, y, 0xFFFFD477, false);
        if (debateTargets().isEmpty()) {
            graphics.drawWordWrap(font, Component.translatable("parties.debates.no_targets"), contentLeft + 4, y + 13,
                    availableWidth, 0xFF9FB5C0);
        }
    }

    private void renderMyParty(GuiGraphics graphics, List<CompoundTag> list) {
        renderHeading(graphics, "parties_tab.elections_mod.my_party");
        String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
        CompoundTag own = list.stream().filter(p -> p.getString("id").equals(ownId)).findFirst().orElse(null);
        if (own == null) { drawEmpty(graphics); return; }

        int x = contentLeft;
        int y = contentTop;
        int width = contentRight - contentLeft;
        drawRow(graphics, y, 58);
        graphics.drawString(font, partyName(own), x + 9, y + 7, 0xFFEAF2F5, false);
        graphics.drawString(font, Component.translatable("parties.my_party.ideology", ideologyName(own)),
                x + 9, y + 23, 0xFF9FB5C0, false);
        graphics.drawString(font, Component.translatable("parties.my_party.rating", own.getInt("rating")),
                x + 9, y + 39, 0xFFFFD477, false);
        graphics.drawString(font, Component.translatable("parties.my_party.current_support", supportPercent(own)),
                x + Math.max(120, width / 2), y + 39, 0xFF8FD3B0, false);
        y += 68;

        double last = own.contains("lastElectionSupport") ? own.getDouble("lastElectionSupport") : -1.0;
        double previous = own.contains("previousElectionSupport") ? own.getDouble("previousElectionSupport") : -1.0;
        String lastDate = own.getString("lastElectionDate");
        String previousDate = own.getString("previousElectionDate");
        drawRow(graphics, y, 58);
        graphics.drawString(font, Component.translatable("parties.my_party.last_result"), x + 9, y + 7, 0xFF7ED2E2, false);
        String lastValue = last < 0 ? "—" : Math.round(last * 100) + "%";
        graphics.drawString(font, Component.translatable("parties.my_party.result_line", lastValue,
                lastDate.isBlank() ? "—" : lastDate), x + 9, y + 24, 0xFFEAF2F5, false);
        if (previous >= 0 && last >= 0) {
            int delta = (int)Math.round((last - previous) * 100.0);
            graphics.drawString(font, Component.translatable("parties.my_party.election_change", delta,
                    previousDate.isBlank() ? "—" : previousDate), x + 9, y + 40,
                    delta >= 0 ? 0xFF8FD3B0 : 0xFFE59B9B, false);
        } else {
            graphics.drawString(font, Component.translatable("parties.my_party.no_previous_result"),
                    x + 9, y + 40, 0xFF9FB5C0, false);
        }
        y += 68;

        int lastYearRating = own.contains("previousYearRating") ? own.getInt("previousYearRating") : own.getInt("rating");
        int ratingChange = own.getInt("rating") - lastYearRating;
        int lastYearSupport = own.contains("previousYearSupportPercent")
                ? own.getInt("previousYearSupportPercent") : supportPercent(own);
        int supportChange = supportPercent(own) - lastYearSupport;
        drawRow(graphics, y, 58);
        graphics.drawString(font, Component.translatable("parties.my_party.yearly_change"), x + 9, y + 7, 0xFF7ED2E2, false);
        graphics.drawString(font, Component.translatable("parties.my_party.rating_change", ratingChange),
                x + 9, y + 24, ratingChange >= 0 ? 0xFF8FD3B0 : 0xFFE59B9B, false);
        graphics.drawString(font, Component.translatable("parties.my_party.support_change", supportChange),
                x + 9, y + 40, supportChange >= 0 ? 0xFF8FD3B0 : 0xFFE59B9B, false);
        y += 68;

        graphics.drawString(font, Component.translatable("parties.my_party.parliament_seats", own.getInt("parliamentSeats")),
                x + 4, y, 0xFFEAF2F5, false);
        String position = own.getBoolean("opposition")
                ? Component.translatable("parties.my_party.position_opposition").getString()
                : ownId.equals(ClientEvents.partyDirectory.getString("currentRulingPartyId"))
                    ? Component.translatable("parties.my_party.position_government").getString()
                    : Component.translatable("parties.my_party.position_neutral").getString();
        graphics.drawString(font, Component.translatable("parties.my_party.position", position),
                x + 4, y + 16, 0xFF9FB5C0, false);
        y += 39;
        graphics.drawString(font, Component.translatable("parties.my_party.history"), x + 4, y, 0xFF7ED2E2, false);
        ListTag history = own.getList("electionHistory", 10);
        if (history.isEmpty()) {
            graphics.drawString(font, Component.translatable("parties.my_party.no_history"),
                    x + 4, y + 15, 0xFF9FB5C0, false);
        } else {
            int shown = Math.min(4, history.size());
            for (int i = 0; i < shown; i++) {
                CompoundTag entry = history.getCompound(history.size() - 1 - i);
                String date = entry.getString("date");
                int support = (int)Math.round(entry.getDouble("support") * 100.0);
                int seats = entry.getInt("seats");
                Component historyLine = entry.getString("type").equals("executive")
                        ? Component.translatable("parties.my_party.history_executive", date, support,
                            Component.translatable("office.elections_mod." + entry.getString("office")))
                        : Component.translatable("parties.my_party.history_entry", date, support, seats);
                graphics.drawString(font, historyLine, x + 4, y + 15 + i * 13, 0xFFEAF2F5, false);
            }
        }
    }

    private int clampScroll(int size, int visibleRows) {
        return Math.max(0, Math.min(scrollOffset, Math.max(0, size - visibleRows)));
    }

    private void drawScrollStatus(GuiGraphics graphics, int start, int end, int total) {
        if (total > end - start) {
            graphics.drawString(font, Component.translatable("parties.history_scroll", start + 1, end, total),
                    contentLeft, contentBottom + 4, 0xFF8299A8, false);
        }
    }

    private int resultsListTop() {
        return contentTop + 77;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX < contentLeft || mouseX > contentRight || mouseY < contentTop || mouseY > contentBottom) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        int count;
        int visible;
        switch (selectedTab) {
            case 0 -> {
                count = parties().size();
                visible = Math.max(1, (contentBottom - contentTop) / 42);
            }
            case 1 -> {
                count = leaderEntries().size();
                visible = Math.max(1, (contentBottom - contentTop) / 36);
            }
            case 2 -> {
                count = parties().size();
                visible = Math.max(1, (contentBottom - contentTop) / 36);
            }
            case 3 -> {
                count = (int) parties().stream().filter(p -> p.getBoolean("opposition")).count();
                visible = Math.max(1, (contentBottom - contentTop - 5) / 39);
            }
            case 4 -> {
                String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
                count = (int) parties().stream().filter(p -> !p.getString("id").equals(ownId)).count();
                visible = Math.max(1, (contentBottom - contentTop) / 36);
            }
            case 5 -> {
                count = ClientEvents.partyDirectory.getList("parliamentaryResults", 10).size();
                visible = Math.max(1, (contentBottom - resultsListTop()) / 15);
            }
            case 7 -> {
                String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
                CompoundTag own = parties().stream().filter(p -> p.getString("id").equals(ownId)).findFirst().orElse(null);
                count = own == null ? 0 : own.getList("electionHistory", 10).size();
                visible = Math.max(1, Math.min(4, count));
            }
            default -> { return super.mouseScrolled(mouseX, mouseY, delta); }
        }
        int max = Math.max(0, count - visible);
        scrollOffset = Math.max(0, Math.min(max, scrollOffset - (int)Math.signum(delta) * 2));
        return true;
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
        int visibleRows = Math.max(1, (contentBottom - y) / rowHeight);
        int start = clampScroll(parliament.size(), visibleRows);
        int end = Math.min(parliament.size(), start + visibleRows);
        for (int i = start; i < end; i++) {
            CompoundTag entry = parliament.getCompound(i);
            String name = partyName(findParty(entry.getString("id")));
            String details = Component.translatable("parties.result_party_detail",
                    name, (int)Math.round(entry.getDouble("support") * 100), entry.getInt("seats")).getString();
            graphics.drawString(font, font.plainSubstrByWidth(details, contentRight - contentLeft - 12),
                    contentLeft + 5, y, 0xFFD5E0E5, false);
            y += rowHeight;
        }
        drawScrollStatus(graphics, start, end, parliament.size());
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
