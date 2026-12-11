package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.ParliamentColors;

import dev.kusyaka.elections_mod.network.ModNetwork.CandidateState;
import dev.kusyaka.elections_mod.world.WorldCalendar;
import dev.kusyaka.elections_mod.network.ModNetwork.ElectionWatchEntry;
import dev.kusyaka.elections_mod.network.ModNetwork.ElectionWatchListS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.SpectatorElectionS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.WorldSyncS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.ParliamentSyncS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.ParliamentPartyState;
import dev.kusyaka.elections_mod.network.ModNetwork.OpenPublicityS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.AutonomyStateS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.AutonomyCandidateState;
import dev.kusyaka.elections_mod.network.ModNetwork.DebateStateS2CPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ClientEvents {
    private static volatile String pendingScreen = "";
    private static final Queue<DecisionRequest> pendingDecisions = new ConcurrentLinkedQueue<>();
    public static volatile String date = "01.01.2000";
    public static volatile int speed = 1;
    public static volatile String playerName = "";
    public static volatile int playerAge = 35;
    public static volatile int rating = 50;
    public static volatile int parliamentSeats = 180;
    public static volatile boolean parliamentaryElectionActive;
    public static volatile boolean parliamentaryElectionPending;
    public static volatile boolean parliamentaryElectionCompleted;
    public static volatile int parliamentaryElectionTicks;
    public static volatile String parliamentaryElectionDate = "01.01.2000";
    public static volatile String electionMenuPresidentialDate = "01.01.2004";
    public static volatile long electionMenuDaysUntilPresidential;
    public static volatile boolean electionMenuPresidentialActive;
    public static volatile boolean electionMenuPresidentialRegistrationOpen;
    public static volatile List<ParliamentPartyState> parliamentParties = List.of();
    public static volatile String challengeOpponent = "";
    public static volatile int challengeOpponentSupport;
    public static volatile int challengePlayerSupport;
    public static volatile int debateState = 3;
    public static volatile String debateOpponent = "";
    public static volatile String debateParty = "";
    public static volatile String debateOpponentTwo = "";
    public static volatile String debatePartyTwo = "";
    public static volatile int debateTicks;
    public static volatile int debateRound;
    public static volatile int debateScore;
    public static volatile int debateAnsweredMask;
    public static volatile int debateStep;
    public static volatile int debateTopicClosedRound = -1;
    public static volatile int debatePlayerSupport = 50;
    public static volatile int debateOpponentSupport = 25;
    public static volatile int debateOpponentTwoSupport = 25;
    public static volatile String debatePlayerTrend = "50";
    public static volatile String debateOpponentTrend = "25";
    public static volatile String debateOpponentTwoTrend = "25";
    public static volatile String debateResult = "";
    public static volatile boolean debatePlayerInitiated;
    public static volatile String debateLastBotReplyKey = "";
    /** True when the debate was opened from the Parties item and Esc should return there. */
    public static volatile boolean returnToPartiesAfterDebate;
    public static volatile int[] debateTopics = {0, 1, 2};
    public static volatile boolean playerFemale;
    public static volatile String playerPortrait = "";
    public static volatile String playerIdeology = "";
    public static volatile String playerParty = "";
    public static volatile String officeRole = "president";
    public static volatile String nextElectionDate = "01.01.2004";
    public static volatile long daysUntilElection = 1461;
    public static volatile int electionInviteTicks;
    public static volatile boolean playerHoldsOffice;
    public static volatile boolean npcsEnabled = true;
    public static volatile boolean aiVotesEnabled = true;
    public static volatile boolean hasVoted;
    public static volatile boolean electionActive;
    public static volatile boolean secondRound;
    public static volatile int electionTicks;
    public static volatile List<CandidateState> candidates = List.of();
    public static volatile boolean spectatingElection;
    public static volatile String spectatorNation = "";
    public static volatile List<ElectionWatchEntry> electionWatchEntries = List.of();
    public static volatile List<WorldCalendar.JoinableCountry> joinableCountries = List.of();
    public static volatile CompoundTag partyDirectory = new CompoundTag();
    public static volatile CompoundTag newsDirectory = new CompoundTag();
    public static volatile boolean newsNotificationsEnabled = true;
    public static volatile boolean dailyPublicityAvailable;
    public static volatile boolean campaignPublicityAvailable;
    public static volatile boolean dailyPublicityWindowOpen;
    public static volatile boolean campaignPublicityWindowOpen;
    public static volatile boolean promisesAvailable;
    public static volatile boolean initiativesAvailable;
    public static volatile boolean promisesWindowOpen;
    public static volatile boolean initiativesWindowOpen;
    public static volatile long daysUntilDailyPublicity;
    public static volatile long daysUntilCampaignPublicity;
    public static volatile long daysUntilPromises;
    public static volatile long daysUntilInitiatives;
    public static volatile int publicityRating = 50;
    public static volatile boolean yugoslaviaSplit;
    public static volatile String autonomyRegion = "";
    public static volatile String autonomyNextDate = "";
    public static volatile long autonomyDaysUntilNext;
    public static volatile boolean autonomyElectionActive;
    public static volatile boolean autonomyCanInfluence;
    public static volatile boolean autonomyAlreadyInfluenced;
    public static volatile List<AutonomyCandidateState> autonomyCandidates = List.of();
    /** All regions which have become independent in this world; used by the nation picker. */
    public static volatile List<String> independentRegions = List.of();
    /** Regions the current player may switch to from their present host country. */
    public static volatile List<String> autonomySwitchableRegions = List.of();
    private static volatile String pendingReferendumRegion = "";

    public static void requestScreen(String screen) {
        if (screen.equals("setup") || screen.equals("newlife_setup") || screen.equals("creator")) pendingDecisions.clear();
        pendingScreen = screen;
    }
    public static void requestJoinableCountries(List<WorldCalendar.JoinableCountry> countries) {
        joinableCountries=countries==null?List.of():List.copyOf(countries);pendingScreen="join_countries";
    }
    public static void requestElectionMenu(String presidentialDate, long daysUntilPresidential,
                                           boolean presidentialActive, boolean presidentialRegistrationOpen,
                                           String parliamentDate, boolean parliamentPending,
                                           boolean parliamentActive, boolean parliamentCompleted) {
        electionMenuPresidentialDate = presidentialDate == null ? "—" : presidentialDate;
        electionMenuDaysUntilPresidential = Math.max(0, daysUntilPresidential);
        electionMenuPresidentialActive = presidentialActive;
        electionMenuPresidentialRegistrationOpen = presidentialRegistrationOpen;
        parliamentaryElectionDate = parliamentDate == null ? "—" : parliamentDate;
        parliamentaryElectionPending = parliamentPending;
        parliamentaryElectionActive = parliamentActive;
        parliamentaryElectionCompleted = parliamentCompleted;
        pendingScreen = "elections";
    }

    public static void requestElectionWatchList(List<ElectionWatchEntry> entries) {
        electionWatchEntries = entries == null ? List.of() : List.copyOf(entries);
        pendingScreen = "election_watch";
    }

    public static void updateSpectatorElection(SpectatorElectionS2CPacket packet) {
        spectatorNation = packet.nation();
        spectatingElection = packet.active();
        date = packet.date();
        electionActive = packet.active();
        secondRound = packet.secondRound();
        electionTicks = packet.ticks();
        officeRole = packet.officeRole();
        candidates = packet.candidates();
        if (packet.openScreen() && packet.active()) pendingScreen = "election";
        if (!packet.active() && Minecraft.getInstance().screen instanceof ElectionScreen) {
            pendingScreen = "";
            Minecraft.getInstance().setScreen(null);
        }
    }

    public static void requestReferendum(String region) {
        pendingReferendumRegion = region == null ? "" : region;
        pendingScreen = "referendum";
    }

    public static void updateAutonomyState(AutonomyStateS2CPacket packet) {
        autonomyRegion = packet.region() == null ? "" : packet.region();
        autonomyNextDate = packet.nextDate() == null ? "" : packet.nextDate();
        autonomyDaysUntilNext = Math.max(0, packet.daysUntilNext());
        autonomyElectionActive = packet.electionActive();
        autonomyCanInfluence = packet.canInfluence();
        autonomyAlreadyInfluenced = packet.alreadyInfluenced();
        autonomyCandidates = List.copyOf(packet.candidates());
        independentRegions = List.copyOf(packet.independentRegions());
        autonomySwitchableRegions = List.copyOf(packet.switchableRegions());
        if (packet.openScreen()) pendingScreen = "autonomy";
    }

    public static void requestDecision(boolean campaign, int publicityChoice) {
        if (!campaign) return; // Legacy random PR prompts are disabled in 0.6.2.
        if (Minecraft.getInstance().screen instanceof DecisionScreen screen && screen.isCampaign() == campaign) return;
        if (pendingDecisions.stream().noneMatch(request -> request.campaign() == campaign)) {
            pendingDecisions.add(new DecisionRequest(campaign, publicityChoice));
        }
    }

    public static Component partyDisplayName(String id) {
        if (id == null || id.isBlank()) return Component.translatable("parties.unknown");
        net.minecraft.nbt.ListTag parties = partyDirectory.getList("parties", 10);
        for (int i = 0; i < parties.size(); i++) {
            CompoundTag party = parties.getCompound(i);
            if (!party.getString("id").equals(id)) continue;
            String customNameKey = party.getString("customNameKey");
            if (!customNameKey.isBlank()) return Component.translatable(customNameKey);
        }
        if (id.startsWith("party.elections_mod.")) return Component.translatable(id);
        if (id.startsWith("partyset:")) {
            String[] parts = id.split(":");
            if (parts.length == 3) {
                try {
                    int suffix = Integer.parseInt(parts[2]);
                    return Component.translatable("party.elections_mod.prefix." + parts[1]).append(" ")
                            .append(Component.translatable("party.elections_mod.suffix." + suffix));
                } catch (NumberFormatException ignored) { }
            }
        }
        return Component.literal(id);
    }


    public static int partyColor(String partyId) {
        if (partyId == null || partyId.isBlank()) return ParliamentColors.color(7);
        net.minecraft.nbt.ListTag parties = partyDirectory.getList("parties", 10);
        for (int i = 0; i < parties.size(); i++) {
            CompoundTag party = parties.getCompound(i);
            if (party.getString("id").equals(partyId)) {
                return ParliamentColors.color(party.getInt("parliamentColor"));
            }
        }
        return ParliamentColors.color(Math.floorMod(partyId.hashCode(), ParliamentColors.size()));
    }

    public static void updatePartyDirectory(CompoundTag directory) {
        partyDirectory = directory == null ? new CompoundTag() : directory.copy();
        pendingScreen = "parties";
    }

    public static void refreshPartyDirectory(CompoundTag directory) {
        partyDirectory = directory == null ? new CompoundTag() : directory.copy();
    }

    public static void updateNews(CompoundTag directory, boolean notificationsEnabled) {
        newsDirectory = directory == null ? new CompoundTag() : directory.copy();
        newsNotificationsEnabled = notificationsEnabled;
        if (!(Minecraft.getInstance().screen instanceof NewsScreen)) pendingScreen = "news";
    }

    public static void updatePublicityMenu(OpenPublicityS2CPacket packet) {
        dailyPublicityAvailable = packet.dailyAvailable();
        campaignPublicityAvailable = packet.campaignAvailable();
        dailyPublicityWindowOpen = packet.dailyWindowOpen();
        campaignPublicityWindowOpen = packet.campaignWindowOpen();
        promisesAvailable = packet.promisesAvailable();
        initiativesAvailable = packet.initiativesAvailable();
        promisesWindowOpen = packet.promisesWindowOpen();
        initiativesWindowOpen = packet.initiativesWindowOpen();
        daysUntilDailyPublicity = Math.max(0, packet.daysUntilDaily());
        daysUntilCampaignPublicity = Math.max(0, packet.daysUntilCampaign());
        daysUntilPromises = Math.max(0, packet.daysUntilPromises());
        daysUntilInitiatives = Math.max(0, packet.daysUntilInitiatives());
        publicityRating = Math.max(0, Math.min(100, packet.rating()));
        pendingScreen = "publicity";
    }

    private record DecisionRequest(boolean campaign, int publicityChoice) {}

    public static void updateWorld(WorldSyncS2CPacket packet) {
        if (spectatingElection) return;
        date = packet.date();
        speed = packet.speed();
        npcsEnabled = packet.npcsEnabled();
        aiVotesEnabled = packet.aiVotesEnabled();
        playerName = packet.playerName();
        playerAge = packet.playerAge();
        rating = packet.rating();
        parliamentSeats = packet.parliamentSeats();
        playerFemale = packet.playerFemale();
        playerPortrait = packet.playerPortrait();
        playerIdeology = packet.playerIdeology();
        playerParty = packet.playerParty();
        yugoslaviaSplit = packet.yugoslaviaSplit();
        officeRole = packet.officeRole();
        nextElectionDate = packet.nextElectionDate();
        daysUntilElection = packet.daysUntilElection();
        if (daysUntilElection == 0) pendingDecisions.removeIf(DecisionRequest::campaign);
        electionInviteTicks = packet.electionInviteTicks();
        playerHoldsOffice = packet.playerHoldsOffice();
        hasVoted = packet.hasVoted();
        electionActive = packet.active();
        secondRound = packet.secondRound();
        electionTicks = packet.ticks();
        candidates = packet.candidates();
    }

    public static void setElectionChallenge(String opponent, int opponentSupport, int playerSupport) {
        challengeOpponent = opponent == null ? "" : opponent;
        challengeOpponentSupport = Math.max(0, Math.min(100, opponentSupport));
        challengePlayerSupport = Math.max(0, Math.min(100, playerSupport));
    }

    public static void updateDebate(DebateStateS2CPacket packet) {
        debateState = packet.state();
        debateOpponent = packet.opponent() == null ? "" : packet.opponent();
        debateParty = packet.party() == null ? "" : packet.party();
        debateOpponentTwo = packet.opponentTwo() == null ? "" : packet.opponentTwo();
        debatePartyTwo = packet.partyTwo() == null ? "" : packet.partyTwo();
        debateTicks = Math.max(0, packet.ticks());
        debateRound = Math.max(0, Math.min(2, packet.round()));
        debateScore = Math.max(0, Math.min(24, packet.score()));
        debateAnsweredMask = Math.max(0, Math.min((1 << 12) - 1, packet.answeredMask()));
        debateStep = Math.max(0, Math.min(12, packet.step()));
        debateTopicClosedRound = Math.max(-1, Math.min(2, packet.topicClosedRound()));
        debatePlayerSupport = Math.max(0, Math.min(100, packet.playerSupport()));
        debateOpponentSupport = Math.max(0, Math.min(100, packet.opponentSupport()));
        debateOpponentTwoSupport = Math.max(0, Math.min(100, packet.opponentTwoSupport()));
        debatePlayerTrend = packet.playerTrend() == null ? "" : packet.playerTrend();
        debateOpponentTrend = packet.opponentTrend() == null ? "" : packet.opponentTrend();
        debateOpponentTwoTrend = packet.opponentTwoTrend() == null ? "" : packet.opponentTwoTrend();
        debateResult = packet.result() == null ? "" : packet.result();
        debatePlayerInitiated = packet.playerInitiated();
        debateLastBotReplyKey = packet.lastBotReply() == null ? "" : packet.lastBotReply();
        int[] parsedTopics = {0, 1, 2};
        try {
            String[] values = (packet.topics() == null ? "0,1,2" : packet.topics()).split(",");
            for (int i = 0; i < Math.min(3, values.length); i++) parsedTopics[i] = Math.max(0, Math.min(7, Integer.parseInt(values[i])));
        } catch (NumberFormatException ignored) { }
        debateTopics = parsedTopics;
        if (packet.openScreen()) {
            // Keep the current Parties tab as the return destination when the debate
            // invitation or resume action was opened from that screen. Do not overwrite
            // it when the player accepts an invitation from an already-open debate.
            if (!(Minecraft.getInstance().screen instanceof DebateScreen)) {
                returnToPartiesAfterDebate = Minecraft.getInstance().screen instanceof PartiesScreen;
            }
            pendingScreen = "debate";
        }
    }

    public static void updateParliament(ParliamentSyncS2CPacket packet) {
        parliamentaryElectionActive = packet.active();
        parliamentaryElectionCompleted = !packet.active() && !packet.parties().isEmpty();
        parliamentaryElectionTicks = packet.ticks();
        parliamentSeats = packet.seats();
        parliamentaryElectionDate = packet.date();
        parliamentParties = List.copyOf(packet.parties());
        if (!packet.active() && Minecraft.getInstance().screen instanceof ParliamentElectionScreen) {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @SubscribeEvent
    public void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        pendingScreen = "";
        pendingDecisions.clear();
        joinableCountries=List.of();
        pendingReferendumRegion = "";
        autonomyRegion = "";
        autonomyNextDate = "";
        autonomyDaysUntilNext = 0;
        autonomyElectionActive = false;
        autonomyCanInfluence = false;
        autonomyAlreadyInfluenced = false;
        autonomyCandidates = List.of();
        independentRegions = List.of();
        autonomySwitchableRegions = List.of();
        yugoslaviaSplit = false;
        playerName = "";
        playerPortrait = "";
        playerIdeology = "";
        playerParty = "";
        debateState = 3;
        debateOpponent = "";
        debateParty = "";
        debateOpponentTwo = "";
        debatePartyTwo = "";
        debateTicks = 0;
        debateRound = 0;
        debateScore = 0;
        debateAnsweredMask = 0;
        debateStep = 0;
        debateTopicClosedRound = -1;
        debateOpponentTwo = "";
        debatePartyTwo = "";
        debatePlayerSupport = 50;
        debateOpponentSupport = 25;
        debateOpponentTwoSupport = 25;
        debatePlayerTrend = "50";
        debateOpponentTrend = "25";
        debateOpponentTwoTrend = "25";
        debateResult = "";
        debatePlayerInitiated = false;
        debateLastBotReplyKey = "";
        electionActive = false;
        spectatingElection = false;
        spectatorNation = "";
        electionWatchEntries = List.of();
        candidates = List.of();
        partyDirectory = new CompoundTag();
        newsDirectory = new CompoundTag();
        newsNotificationsEnabled = true;
        dailyPublicityAvailable = false;
        campaignPublicityAvailable = false;
        dailyPublicityWindowOpen = false;
        campaignPublicityWindowOpen = false;
        promisesAvailable = false;
        initiativesAvailable = false;
        promisesWindowOpen = false;
        initiativesWindowOpen = false;
        daysUntilDailyPublicity = 0;
        daysUntilCampaignPublicity = 0;
        daysUntilPromises = 0;
        daysUntilInitiatives = 0;
        publicityRating = 50;
        parliamentaryElectionActive = false;
        parliamentaryElectionPending = false;
        parliamentaryElectionCompleted = false;
        parliamentaryElectionTicks = 0;
        parliamentParties = List.of();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        if (pendingScreen.isEmpty()) {
            if (minecraft.screen == null && !pendingDecisions.isEmpty()) {
                DecisionRequest request = pendingDecisions.remove();
                minecraft.setScreen(new DecisionScreen(request.campaign(), request.publicityChoice()));
            }
            return;
        }
        String screen = pendingScreen;
        pendingScreen = "";
        switch (screen) {
            case "setup" -> minecraft.setScreen(new StartMenuScreen());
            case "join_countries" -> minecraft.setScreen(new JoinCountrySelectionScreen());
            case "newlife_setup" -> minecraft.setScreen(new StartMenuScreen(true));
            case "creator" -> minecraft.setScreen(new CharacterCreatorScreen(false));
            case "election" -> minecraft.setScreen(new ElectionScreen());
            case "parliament" -> minecraft.setScreen(new ParliamentElectionScreen());
            case "elections" -> minecraft.setScreen(new ElectionsMenuScreen());
            case "election_watch" -> minecraft.setScreen(new ElectionWatchListScreen());
            case "challenge" -> minecraft.setScreen(new ElectionChallengeScreen());
            case "debate" -> minecraft.setScreen(new DebateScreen());
            case "time" -> minecraft.setScreen(new TimeSpeedOverlay());
            case "rating" -> minecraft.setScreen(new RatingOverlay());
            case "parties" -> minecraft.setScreen(new PartiesScreen());
            case "news" -> minecraft.setScreen(new NewsScreen());
            case "publicity" -> minecraft.setScreen(new PublicityScreen());
            case "referendum" -> minecraft.setScreen(new ReferendumScreen(pendingReferendumRegion));
            case "autonomy" -> minecraft.setScreen(new AutonomyElectionScreen());
        }
    }

    @SubscribeEvent
    public void onHud(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int right = screenWidth - 10;
        int dateWidth = Math.min(205, Math.max(124, screenWidth * 34 / 100));
        if (!playerName.isBlank()) {
            // Compact identity card in the upper-left corner. It no longer expands
            // across the centre of the game view or competes with the calendar card.
            int cardLeft = 8;
            int cardTop = 8;
            int cardWidth = Math.max(96, Math.min(224, screenWidth - dateWidth - 30));
            int cardHeight = 50;
            graphics.fill(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight, 0xD91B2635);
            graphics.fill(cardLeft, cardTop, cardLeft + 2, cardTop + cardHeight, 0xFF67C6D9);
            PortraitTextures.blit(graphics, playerPortrait, playerFemale, cardLeft + 7, cardTop + 9, 32, 32);
            int textX = cardLeft + 45;
            int maxTextWidth = Math.max(48, cardWidth - 52);
            var font = Minecraft.getInstance().font;
            graphics.drawString(font, font.plainSubstrByWidth(playerName, maxTextWidth),
                    textX, cardTop + 6, 0xFFEAF2F5, false);
            Component ideology = playerIdeology.isBlank() ? Component.translatable("hud.elections_mod.unknown_ideology")
                    : Component.translatable("ideology.elections_mod." + playerIdeology);
            Component party = resolveHudParty(playerParty);
            if (playerHoldsOffice) {
                party = party.copy().append(Component.literal(" · ")).append(Component.translatable("office.elections_mod." + officeRole));
            }
            String secondLine = Component.translatable("hud.elections_mod.age", playerAge).getString()
                    + " · " + ideology.getString();
            graphics.drawString(font, font.plainSubstrByWidth(secondLine, maxTextWidth),
                    textX, cardTop + 19, 0xFF9FB5C0, false);
            graphics.drawString(font, font.plainSubstrByWidth(party.getString(), maxTextWidth),
                    textX, cardTop + 33, 0xFFFFD66E, false);
        }
        graphics.fill(right - dateWidth, 8, right, 36, 0xD91B2635);
        graphics.fill(right - dateWidth, 8, right - dateWidth + 2, 36, 0xFF67C6D9);
        graphics.drawString(Minecraft.getInstance().font, date, right - dateWidth + 9, 10, 0xFFEAF2F5, false);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("hud.elections_mod.next_election", nextElectionDate, daysUntilElection),
                right - dateWidth + 9, 22, 0xFF9FB5C0, false);
        if (electionInviteTicks > 0) {
            Component invitation = Component.translatable("hud.elections_mod.election_invitation");
            int panelWidth = Math.min(screenWidth - 16, Math.max(260, Minecraft.getInstance().font.width(invitation) + 24));
            int left = (screenWidth - panelWidth) / 2;
            int top = screenHeight - 78;
            graphics.fill(left, top, left + panelWidth, top + 39, 0xF01B2C3B);
            graphics.fill(left, top + 37, left + panelWidth, top + 39, 0xFF70C6D8);
            graphics.drawCenteredString(Minecraft.getInstance().font, invitation, screenWidth / 2, top + 6, 0xFFF3F7F9);
            int seconds = (electionInviteTicks + 19) / 20;
            graphics.drawCenteredString(Minecraft.getInstance().font,
                    Component.translatable("hud.elections_mod.election_invitation_timer", seconds),
                    screenWidth / 2, top + 21, 0xFF9FB5C0);
        }
    }

    private static Component resolveHudParty(String id) {
        return partyDisplayName(id);
    }

}
