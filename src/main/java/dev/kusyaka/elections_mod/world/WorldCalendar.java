package dev.kusyaka.elections_mod.world;

import com.mojang.logging.LogUtils;
import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.data.PoliticalDemographics;
import dev.kusyaka.elections_mod.data.NationElectionData;
import dev.kusyaka.elections_mod.data.PortraitData;
import dev.kusyaka.elections_mod.data.PublicityData;
import dev.kusyaka.elections_mod.data.ParliamentColors;
import dev.kusyaka.elections_mod.data.PartyFormationSchedule;
import dev.kusyaka.elections_mod.data.PostWarPoliticianData;
import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.network.ModNetwork.OpenElectionS2CPacket;
import dev.kusyaka.elections_mod.network.ModNetwork.WorldSyncS2CPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.joml.Vector3f;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import org.slf4j.Logger;

public class WorldCalendar extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DATA_NAME = NationCalendarKey.LEGACY_KEY;
    /** Country namespace bound to this SavedData instance; blank only for legacy saves. */
    private String calendarNationKey = "";
    private static final int ELECTION_DURATION_TICKS = 20 * 60 * 3;
    private static final int ELECTION_REGISTRATION_TICKS = 20 * 10; // 10-second registration window
    private static final int DEBATE_DURATION_TICKS = DebateMath.DURATION_TICKS;
    private static final int DEBATE_STEP_TICKS = DebateMath.STEP_TICKS;
    private LocalDate date = LocalDate.of(2000, 1, 1);
    private int speed = 1;
    private int dayTicks;
    private int syncTicks;
    // Defensive guard: calendar/election timers must never process the same server tick twice.
    private int lastProcessedServerTick = Integer.MIN_VALUE;
    private boolean electionActive;
    private boolean secondRoundPending;
    private LocalDate secondRoundDate = date;
    private boolean secondRound;
    private boolean hasElectionCompleted;
    private boolean electionInvitationIssued;
    private int electionTicks;
    private int electionInviteTicks;
    private LocalDate nextElection = date.plusYears(4);
    private boolean playerHoldsOffice;
    private String officeHolderUuid = "";
    private String officeRole = "president";
    // The election winner does not take office immediately: inauguration is one month later.
    private boolean inaugurationPending;
    private LocalDate inaugurationDate = date;
    private String presidentElectUuid = "";
    private String presidentElectName = "";
    private String presidentElectPartyId = "";
    private String presidentElectRole = "president";
    private LocalDate electionStartDate = date;
    private final List<Candidate> candidates = new ArrayList<>();
    private final Map<UUID, CompoundTag> playerProfiles = new HashMap<>();
    private final Set<UUID> registeredCandidates = new LinkedHashSet<>();
    // Tracks everyone who entered this election, including candidates removed by an incident.
    // A candidate may never cast a voter ballot in the same election or its runoff.
    private final Set<UUID> electionParticipants = new LinkedHashSet<>();
    private final Map<UUID, UUID> playerVotes = new LinkedHashMap<>();
    private final List<CompoundTag> botLeaders = new ArrayList<>();
    // The political roster belongs to the current in-game life and persists with the world save.
    private final List<CompoundTag> politicalParties = new ArrayList<>();
    private String politicalRosterNation = "";
    private String politicalGenerationId = "";
    private boolean npcsEnabled = true;
    private boolean npcSettingInitialized;
    private boolean aiVotesEnabled = true;
    private boolean aiVotesSettingInitialized;
    private LocalDate nextPartyFormationCheckDate = LocalDate.of(2010, 1, 1);
    private String currentRulingPartyId = "";
    /** The incumbent at the start of the current political roster, followed by elected successors. */
    private String initialPresidentName = "";
    private String initialPresidentPartyId = "";
    private final List<CompoundTag> politicalNews = new ArrayList<>();
    private String newsNotificationCountDate = "2000-01-01";
    private int newsNotificationCount;
    private LocalDate nextInternationalNewsDate = LocalDate.of(2000, 2, 15);
    private int parliamentSeatCount = 180;
    private int targetPartyCount = 8;
    private boolean signaturesRequired = true;
    private boolean parliamentaryElectionPending;
    private LocalDate parliamentaryElectionDate = date;
    private LocalDate nextParliamentaryElectionDate = date.plusYears(4);
    private boolean parliamentaryCycleInitialized;
    private boolean parliamentaryElectionActive;
    private int parliamentaryElectionTicks;
    private final List<CompoundTag> parliamentaryResults = new ArrayList<>();
    // Historical presidential candidates are retained so every participant remains
    // visible in the political directory after the live ballot is closed.
    private final List<CompoundTag> presidentialCandidateHistory = new ArrayList<>();
    private String latestPresidentialDate = "";
    private String latestPresidentialNextDate = "";
    private String latestPresidentialWinner = "";
    private String latestPresidentialWinnerParty = "";
    private String latestPresidentialOpposition = "";
    private String latestPresidentialOppositionParty = "";
    private String latestPresidentialOffice = "president";
    private int latestPresidentialWinnerSupport;
    private int latestPresidentialOppositionSupport;
    private String latestExecutiveResultDate = "";
    private String latestExecutiveResultWinner = "";
    private String latestExecutiveResultOffice = "president";
    private int latestExecutiveResultSupport;
    private final Set<UUID> latestExecutiveElectionParticipants = new LinkedHashSet<>();
    /** Connected foreign-country players currently watching this country's live election. */
    private final Set<UUID> electionSpectators = new LinkedHashSet<>();
    private String latestParliamentaryDate = "";
    private String latestParliamentaryNextDate = "";

    // Per-country roll markers: multiplayer profiles may represent several nations in one world.
    private boolean separatistReferendumRollDone;
    private final Set<String> referendumNationsRolled = new LinkedHashSet<>();
    private boolean separatistReferendumScheduled;
    private boolean separatistReferendumActive;
    private boolean separatistReferendumResolved;
    private String separatistReferendumRegion = "";
    private String separatistReferendumHostNation = "";
    private LocalDate separatistReferendumDate = date;
    private LocalDate separatistReferendumCloseDate = date;
    private int separatistReferendumBaseUnity = 50;
    // The simulated electorate includes local residents and citizens from the rest of the host country.
    private int separatistReferendumLocalUnity = 50;
    private int separatistReferendumOtherCitizensUnity = 50;
    private int separatistReferendumUnityBonus;
    private int separatistReferendumIndependenceBonus;
    private boolean separatistReferendumFromQueue;
    private final List<CompoundTag> scheduledRegionalReferendums = new ArrayList<>();
    private final Set<UUID> separatistReferendumVoters = new LinkedHashSet<>();
    private final Set<String> independentRegions = new LinkedHashSet<>();
    // Separate, recurring four-candidate elections for Crimea, Gagauzia and Vojvodina.
    private String autonomyRegion = "";
    private String autonomyHostNation = "";
    private int autonomyIntervalYears;
    private LocalDate autonomyNextElectionDate = date.plusYears(4);
    private LocalDate autonomyElectionEndDate = date;
    private boolean autonomyElectionActive;
    private final List<CompoundTag> autonomyCandidates = new ArrayList<>();
    private final Set<UUID> autonomyInfluencers = new LinkedHashSet<>();
    private String autonomyLastWinner = "";
    private int autonomyLastWinnerSupport;
    private boolean yugoslaviaSplit;

    private boolean macedoniaWarPending;
    private boolean macedoniaWarHasStarted;
    private LocalDate macedoniaWarDate = date;
    private LocalDate macedoniaWarEndDate = date;
    private boolean macedoniaWarResolved;
    private boolean postWarOutcomeKnown;
    private boolean postWarOccupied;
    private boolean postWarPoliticianEligible;
    private boolean postWarPoliticianFormed;
    private LocalDate postWarElectionDate = date;
    private LocalDate postWarFormationDate = date;

    /** Legacy/default calendar used before a player has selected a country. */
    public static WorldCalendar get(Level level) {
        return get(level, "UNASSIGNED");
    }

    /** Returns the independent political calendar for one playable country. */
    public static WorldCalendar get(Level level, String nation) {
        if (!(level instanceof ServerLevel serverLevel)) throw new IllegalStateException("Calendar is only available on the server");
        final String safeNation;
        try {
            safeNation = NationCalendarKey.normalizeNation(nation);
        } catch (IllegalArgumentException invalidNation) {
            LOGGER.warn("Refusing to open a political calendar for an unknown nation ID: {}", nation);
            return get(level);
        }
        if (safeNation.equals("UNASSIGNED")) {
            return serverLevel.getServer().overworld().getDataStorage()
                    .computeIfAbsent(WorldCalendar::load, WorldCalendar::new, DATA_NAME);
        }

        // The namespace is part of the SavedData key, not a shared world-wide election flag.
        // Different countries therefore get independent election, party, and parliament state.
        WorldCalendar master = get(level);
        String dataKey = NationCalendarKey.storageKey(safeNation);
        WorldCalendar calendar = serverLevel.getServer().overworld().getDataStorage().computeIfAbsent(
                WorldCalendar::load,
                () -> {
                    // Migrate the previous single-calendar save into the first matching
                    // nation calendar instead of discarding its current elections and parties.
                    if (master.politicalRosterNation.equals(safeNation) && !master.politicalParties.isEmpty()) {
                        WorldCalendar migrated = WorldCalendar.load(master.save(new CompoundTag()));
                        migrated.restrictLegacyCalendarToNation(safeNation);
                        migrated.calendarNationKey = safeNation;
                        return migrated;
                    }
                    WorldCalendar created = new WorldCalendar();
                    created.copyClockFrom(master);
                    created.calendarNationKey = safeNation;
                    created.politicalRosterNation = safeNation;
                    try {
                        PoliticalData.Nation parsed = PoliticalData.Nation.valueOf(safeNation);
                        NationElectionData.Profile electionProfile = NationElectionData.forNation(parsed);
                        created.nextElection = created.date.plusYears(electionProfile.leadershipTermYears());
                        created.nextParliamentaryElectionDate = created.date.plusYears(electionProfile.parliamentTermYears());
                        created.parliamentSeatCount = electionProfile.parliamentSeats();
                    } catch (IllegalArgumentException ignored) {
                        created.nextElection = created.date.plusYears(4);
                    }
                    return created;
                }, dataKey);

        // Backward-compatible binding for country calendars saved before the explicit key
        // field was added. A mismatched roster is rejected instead of leaking another
        // country's completed-election state into this calendar.
        if (calendar.calendarNationKey.isBlank()) {
            if (!calendar.politicalRosterNation.isBlank()
                    && !calendar.politicalRosterNation.equals(safeNation)) {
                throw new IllegalStateException("Election calendar key mismatch: requested " + safeNation
                        + " but saved roster belongs to " + calendar.politicalRosterNation);
            }
            calendar.calendarNationKey = safeNation;
            calendar.setDirty();
        }
        if (!calendar.calendarNationKey.equals(safeNation)
                || (!calendar.politicalRosterNation.isBlank()
                && !calendar.politicalRosterNation.equals(safeNation))) {
            throw new IllegalStateException("Refusing to share election state between " + safeNation
                    + " and " + calendar.calendarNationKey);
        }
        WorldCalendarIndex.get(level).register(safeNation);
        return calendar;
    }

    public static WorldCalendar getForPlayer(ServerPlayer player) {
        CompoundTag profile = player.getPersistentData().getCompound("elections_mod_profile");
        if (!profile.getBoolean("complete")) return get(player.level());
        return get(player.level(), profile.getString("nation"));
    }

    /** Called by the server tick handler; includes every saved country and the legacy clock. */
    public static List<WorldCalendar> getAll(Level level) {
        List<WorldCalendar> calendars = new ArrayList<>();
        calendars.add(get(level));
        for (String nation : WorldCalendarIndex.get(level).nations()) {
            if (!nation.equals("UNASSIGNED")) calendars.add(get(level, nation));
        }
        return calendars;
    }

    public boolean isJoinableCountry() {
        return !calendarNationKey.isBlank() && !"UNASSIGNED".equals(calendarNationKey)
                && calendarNationKey.equals(politicalRosterNation)
                && playerProfiles.values().stream().anyMatch(profile -> profile.getBoolean("complete")
                && calendarNationKey.equals(profile.getString("nation")));
    }
    public static List<JoinableCountry> joinableCountries(Level level) {
        WorldCalendar legacy=get(level); PoliticalData.Nation legacyNation=parseNationId(legacy.politicalRosterNation);
        if(legacyNation!=null&&!legacy.politicalParties.isEmpty()&&legacy.playerProfiles.values().stream()
                .anyMatch(profile->profile.getBoolean("complete")&&legacyNation.name().equals(profile.getString("nation"))))
            get(level,legacyNation.name());
        return getAll(level).stream().filter(WorldCalendar::isJoinableCountry)
                .map(cal->new JoinableCountry(cal.calendarNationKey,cal.countryGovernmentSystem()))
                .sorted(Comparator.comparing(JoinableCountry::nation)).toList();
    }
    public String countryGovernmentSystem() {
        String saved=playerProfiles.entrySet().stream().filter(e->e.getValue().getBoolean("complete")
                &&calendarNationKey.equals(e.getValue().getString("nation")))
                .sorted(Comparator.comparing(e->e.getKey().toString())).map(e->e.getValue().getString("governmentSystem"))
                .filter(v->"presidential_parliamentary".equals(v)||"parliamentary_presidential".equals(v)).findFirst().orElse("");
        return saved.isBlank()?NationElectionData.forNation(parseNation(calendarNationKey)).defaultGovernmentSystem():saved;
    }
    public int targetPartyCount(){return targetPartyCount;}
    public boolean signaturesRequired(){return signaturesRequired;}
    public record JoinableCountry(String nation,String governmentSystem){}

    private void copyClockFrom(WorldCalendar source) {
        this.date = source.date;
        this.speed = source.speed;
        this.dayTicks = source.dayTicks;
        this.syncTicks = source.syncTicks;
        this.lastProcessedServerTick = Integer.MIN_VALUE;
    }

    private void restrictLegacyCalendarToNation(String nation) {
        playerProfiles.entrySet().removeIf(entry ->
                !entry.getValue().getBoolean("complete")
                        || !entry.getValue().getString("nation").equals(nation));
        Set<UUID> allowedPlayers = new LinkedHashSet<>(playerProfiles.keySet());
        registeredCandidates.retainAll(allowedPlayers);
        electionParticipants.retainAll(allowedPlayers);
        latestExecutiveElectionParticipants.retainAll(allowedPlayers);
        playerVotes.keySet().retainAll(allowedPlayers);

        botLeaders.removeIf(leader -> !leader.getString("nation").equals(nation));
        Set<UUID> allowedNpcIds = botLeaders.stream()
                .filter(leader -> leader.hasUUID("id")).map(leader -> leader.getUUID("id"))
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        Set<String> allowedPartyIds = new LinkedHashSet<>();
        for (CompoundTag party : politicalParties) {
            if (party.getBoolean("playerParty")) {
                if (allowedPlayers.stream().anyMatch(id -> id.toString().equals(party.getString("ownerUuid")))) {
                    allowedPartyIds.add(party.getString("id"));
                }
            } else if (botLeaders.stream().anyMatch(leader -> leader.getString("party").equals(party.getString("id")))) {
                allowedPartyIds.add(party.getString("id"));
            }
        }
        politicalParties.removeIf(party -> !allowedPartyIds.contains(party.getString("id")));
        parliamentaryResults.removeIf(result -> !allowedPartyIds.contains(result.getString("id")));
        candidates.removeIf(candidate -> candidate.player()
                ? !allowedPlayers.contains(parseUuid(candidate.playerUuid()))
                : !allowedNpcIds.contains(candidate.id()));
        Set<UUID> allowedCandidateIds = candidates.stream().map(Candidate::id)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        playerVotes.entrySet().removeIf(entry -> !allowedCandidateIds.contains(entry.getValue()));
        presidentialCandidateHistory.removeIf(entry -> {
            String playerId = entry.getString("playerUuid");
            if (!playerId.isBlank()) return !allowedPlayers.contains(parseUuid(playerId));
            return !allowedPartyIds.contains(entry.getString("party"));
        });
        politicalNews.removeIf(entry -> !entry.getString("originNation").isBlank()
                && !entry.getString("originNation").equals(nation));
        scheduledRegionalReferendums.removeIf(entry -> !entry.getString("hostNation").equals(nation));
        if (!separatistReferendumHostNation.isBlank() && !separatistReferendumHostNation.equals(nation)) {
            resetReferendumState();
        }
        if (!autonomyHostNation.isBlank() && !autonomyHostNation.equals(nation)) {
            resetAutonomyElectionState();
        }
        if (!allowedPartyIds.contains(currentRulingPartyId)) {
            currentRulingPartyId = politicalParties.stream()
                    .max(Comparator.comparingInt(party -> party.getInt("rating")))
                    .map(party -> party.getString("id")).orElse("");
        }
        politicalRosterNation = nation;
        if (playerProfiles.isEmpty()) {
            politicalParties.clear();
            botLeaders.clear();
            candidates.clear();
            registeredCandidates.clear();
            electionParticipants.clear();
            playerVotes.clear();
            electionActive = false;
            secondRoundPending = false;
            hasElectionCompleted = false;
        }
        setDirty();
    }

    private static UUID parseUuid(String value) {
        try { return value == null || value.isBlank() ? new UUID(0L, 0L) : UUID.fromString(value); }
        catch (IllegalArgumentException exception) { return new UUID(0L, 0L); }
    }

    public static WorldCalendar load(CompoundTag tag) {
        WorldCalendar calendar = new WorldCalendar();
        calendar.calendarNationKey = tag.getString("calendarNationKey");
        calendar.date = readSavedDate(tag, "date", LocalDate.of(2000, 1, 1));
        calendar.electionStartDate = calendar.date;
        calendar.nextElection = calendar.date.plusYears(4);
        // Speed 0 is pause; 1..5 are fast rates and 6 is the slightly slower standard rate.
        int savedSpeed = tag.contains("speed") ? tag.getInt("speed") : 1;
        calendar.speed = savedSpeed == 6 ? 6 : Math.max(0, Math.min(5, savedSpeed));
        calendar.dayTicks = CalendarRateMath.migrateProgress(tag.getInt("dayTicks"), tag.getInt("calendarVersion"));
        calendar.electionActive = tag.getBoolean("electionActive");
        calendar.secondRoundPending = tag.getBoolean("secondRoundPending");
        calendar.secondRoundDate = readSavedDate(tag, "secondRoundDate", calendar.date);
        calendar.secondRound = tag.getBoolean("secondRound");
        calendar.hasElectionCompleted = tag.getBoolean("hasElectionCompleted");
        calendar.electionInvitationIssued = tag.getBoolean("electionInvitationIssued");
        calendar.electionTicks = tag.getInt("electionTicks");
        calendar.electionInviteTicks = Math.max(0, tag.getInt("electionInviteTicks"));
        ListTag registered = tag.getList("registeredCandidates", 8);
        for (int i = 0; i < registered.size(); i++) {
            try {
                calendar.registeredCandidates.add(UUID.fromString(registered.getString(i)));
            } catch (IllegalArgumentException exception) {
                LOGGER.warn("Skipping invalid registered candidate UUID: {}", registered.getString(i));
            }
        }
        ListTag participants = tag.getList("electionParticipants", 8);
        for (int i = 0; i < participants.size(); i++) {
            try {
                calendar.electionParticipants.add(UUID.fromString(participants.getString(i)));
            } catch (IllegalArgumentException exception) {
                LOGGER.warn("Skipping invalid election participant UUID: {}", participants.getString(i));
            }
        }
        // Backward compatibility for worlds saved while candidates were still registered.
        calendar.electionParticipants.addAll(calendar.registeredCandidates);
        CompoundTag storedVotes = tag.getCompound("playerVotes");
        for (String id : storedVotes.getAllKeys()) {
            try {
                calendar.playerVotes.put(UUID.fromString(id), UUID.fromString(storedVotes.getString(id)));
            } catch (IllegalArgumentException exception) {
                LOGGER.warn("Skipping invalid saved vote for {}", id);
            }
        }
        calendar.playerHoldsOffice = tag.getBoolean("playerHoldsOffice");
        calendar.officeHolderUuid = tag.getString("officeHolderUuid");
        if (tag.contains("officeRole")) calendar.officeRole = tag.getString("officeRole");
        calendar.inaugurationPending = tag.getBoolean("inaugurationPending");
        calendar.inaugurationDate = readSavedDate(tag, "inaugurationDate", calendar.date);
        calendar.presidentElectUuid = tag.getString("presidentElectUuid");
        calendar.presidentElectName = tag.getString("presidentElectName");
        calendar.presidentElectPartyId = tag.getString("presidentElectPartyId");
        if (tag.contains("presidentElectRole")) calendar.presidentElectRole = tag.getString("presidentElectRole");
        calendar.electionStartDate = readSavedDate(tag, "electionStartDate", calendar.date);
        calendar.nextElection = readSavedDate(tag, "nextElection", calendar.date.plusYears(4));
        ListTag list = tag.getList("candidates", 10);
        for (int i = 0; i < list.size(); i++) calendar.candidates.add(Candidate.load(list.getCompound(i)));
        ListTag leaders = tag.getList("botLeaders", 10);
        for (int i = 0; i < leaders.size(); i++) calendar.botLeaders.add(leaders.getCompound(i).copy());
        ListTag parties = tag.getList("politicalParties", 10);
        for (int i = 0; i < parties.size(); i++) {
            CompoundTag party = parties.getCompound(i).copy();
            if (!party.contains("parliamentColor")) party.putInt("parliamentColor", i % ParliamentColors.size());
            party.putInt("parliamentColor", Math.floorMod(party.getInt("parliamentColor"), ParliamentColors.size()));
            if (!party.contains("parliamentColorLocked")) party.putBoolean("parliamentColorLocked", true);
            calendar.politicalParties.add(party);
        }
        calendar.politicalRosterNation = tag.getString("politicalRosterNation");
        // Migrate a legacy world with one global roll marker to its saved roster nation.
        if (calendar.referendumNationsRolled.isEmpty() && calendar.separatistReferendumRollDone
                && !calendar.politicalRosterNation.isBlank()) {
            calendar.referendumNationsRolled.add(calendar.politicalRosterNation);
        }
        // Older saves without explicit election schedule fields inherit the selected nation's profile.
        if (!tag.contains("nextElection")) calendar.nextElection = calendar.date.plusYears(calendar.leadershipTermYears());
        if (!tag.contains("nextParliamentaryElectionDate")) {
            calendar.nextParliamentaryElectionDate = calendar.date.plusYears(calendar.parliamentTermYears());
        }
        calendar.politicalGenerationId = tag.getString("politicalGenerationId");
        calendar.npcsEnabled = !tag.contains("npcsEnabled") || tag.getBoolean("npcsEnabled");
        calendar.aiVotesEnabled = !tag.contains("aiVotesEnabled") || tag.getBoolean("aiVotesEnabled");
        calendar.aiVotesSettingInitialized = tag.contains("aiVotesSettingInitialized")
                ? tag.getBoolean("aiVotesSettingInitialized") : !calendar.politicalParties.isEmpty();
        calendar.npcSettingInitialized = tag.contains("npcSettingInitialized")
                ? tag.getBoolean("npcSettingInitialized") : !calendar.politicalParties.isEmpty();
        calendar.nextPartyFormationCheckDate = readSavedDate(tag, "nextPartyFormationCheckDate", calendar.date.plusYears(10));
        calendar.currentRulingPartyId = tag.getString("currentRulingPartyId");
        calendar.initialPresidentName = tag.getString("initialPresidentName");
        calendar.initialPresidentPartyId = tag.getString("initialPresidentPartyId");
        if (calendar.currentRulingPartyId.isBlank() && !calendar.politicalParties.isEmpty()) {
            calendar.currentRulingPartyId = calendar.politicalParties.stream()
                    .filter(party -> !party.getBoolean("playerParty"))
                    .max(Comparator.comparingInt(party -> party.getInt("rating")))
                    .map(party -> party.getString("id")).orElse("");
        }
        for (CompoundTag party : calendar.politicalParties) {
            if (!party.contains("coalitionId")) party.putString("coalitionId", "");
            if (party.getBoolean("opposition") && !calendar.currentRulingPartyId.isBlank()
                    && !party.getString("id").equals(calendar.currentRulingPartyId)) {
                party.putString("oppositionTarget", calendar.currentRulingPartyId);
            }
        }
        ListTag news = tag.getList("politicalNews", 10);
        for (int i = 0; i < news.size(); i++) calendar.politicalNews.add(news.getCompound(i).copy());
        if (tag.contains("newsNotificationCountDate")) calendar.newsNotificationCountDate = tag.getString("newsNotificationCountDate");
        calendar.newsNotificationCount = Math.max(0, Math.min(3, tag.getInt("newsNotificationCount")));
        calendar.nextInternationalNewsDate = readSavedDate(tag, "nextInternationalNewsDate", calendar.date.plusDays(45));
        calendar.parliamentSeatCount = tag.contains("parliamentSeatCount")
                ? Math.max(40, Math.min(650, tag.getInt("parliamentSeatCount"))) : 180;
        calendar.targetPartyCount = tag.contains("targetPartyCount")
                ? Math.max(2, Math.min(20, tag.getInt("targetPartyCount"))) : 8;
        calendar.signaturesRequired = !tag.contains("signaturesRequired") || tag.getBoolean("signaturesRequired");
        calendar.parliamentaryElectionPending = tag.getBoolean("parliamentaryElectionPending");
        calendar.parliamentaryElectionDate = calendar.date;
        calendar.parliamentaryElectionDate = readSavedDate(tag, "parliamentaryElectionDate", calendar.date);
        calendar.nextParliamentaryElectionDate = readSavedDate(tag, "nextParliamentaryElectionDate", calendar.date.plusYears(4));
        calendar.parliamentaryCycleInitialized = tag.getBoolean("parliamentaryCycleInitialized");
        calendar.parliamentaryElectionActive = tag.getBoolean("parliamentaryElectionActive");
        calendar.parliamentaryElectionTicks = Math.max(0, tag.getInt("parliamentaryElectionTicks"));
        ListTag parliament = tag.getList("parliamentaryResults", 10);
        for (int i = 0; i < parliament.size(); i++) {
            CompoundTag result = parliament.getCompound(i).copy();
            CompoundTag sourceParty = calendar.politicalParties.stream()
                    .filter(party -> party.getString("id").equals(result.getString("id"))).findFirst().orElse(null);
            int fallbackColor = sourceParty == null ? i : sourceParty.getInt("parliamentColor");
            if (!result.contains("parliamentColor")) result.putInt("parliamentColor", fallbackColor);
            result.putInt("parliamentColor", Math.floorMod(result.getInt("parliamentColor"), ParliamentColors.size()));
            calendar.parliamentaryResults.add(result);
        }
        ListTag presidentialHistory = tag.getList("presidentialCandidateHistory", 10);
        for (int i = 0; i < presidentialHistory.size(); i++) {
            calendar.presidentialCandidateHistory.add(presidentialHistory.getCompound(i).copy());
        }
        calendar.latestPresidentialDate = tag.getString("latestPresidentialDate");
        calendar.latestPresidentialNextDate = tag.getString("latestPresidentialNextDate");
        calendar.latestPresidentialWinner = tag.getString("latestPresidentialWinner");
        calendar.latestPresidentialWinnerParty = tag.getString("latestPresidentialWinnerParty");
        calendar.latestPresidentialOpposition = tag.getString("latestPresidentialOpposition");
        calendar.latestPresidentialOppositionParty = tag.getString("latestPresidentialOppositionParty");
        calendar.latestPresidentialOffice = tag.contains("latestPresidentialOffice")
                ? tag.getString("latestPresidentialOffice") : "president";
        calendar.latestPresidentialWinnerSupport = tag.getInt("latestPresidentialWinnerSupport");
        calendar.latestPresidentialOppositionSupport = tag.getInt("latestPresidentialOppositionSupport");
        calendar.latestExecutiveResultDate = tag.getString("latestExecutiveResultDate");
        calendar.latestExecutiveResultWinner = tag.getString("latestExecutiveResultWinner");
        calendar.latestExecutiveResultOffice = tag.contains("latestExecutiveResultOffice")
                ? tag.getString("latestExecutiveResultOffice") : "president";
        calendar.latestExecutiveResultSupport = Math.max(0, Math.min(100, tag.getInt("latestExecutiveResultSupport")));
        ListTag lastExecutiveParticipants = tag.getList("latestExecutiveElectionParticipants", 8);
        for (int i = 0; i < lastExecutiveParticipants.size(); i++) {
            try { calendar.latestExecutiveElectionParticipants.add(UUID.fromString(lastExecutiveParticipants.getString(i))); }
            catch (IllegalArgumentException exception) { LOGGER.warn("Skipping invalid latest election participant UUID: {}", lastExecutiveParticipants.getString(i)); }
        }
        calendar.latestParliamentaryDate = tag.getString("latestParliamentaryDate");
        calendar.latestParliamentaryNextDate = tag.getString("latestParliamentaryNextDate");
        calendar.separatistReferendumRollDone = tag.getBoolean("separatistReferendumRollDone");
        ListTag referendumNations = tag.getList("referendumNationsRolled", 8);
        for (int i = 0; i < referendumNations.size(); i++) {
            String nationName = referendumNations.getString(i);
            if (!nationName.isBlank()) calendar.referendumNationsRolled.add(nationName);
        }
        calendar.separatistReferendumScheduled = tag.getBoolean("separatistReferendumScheduled");
        calendar.separatistReferendumActive = tag.getBoolean("separatistReferendumActive");
        calendar.separatistReferendumResolved = tag.getBoolean("separatistReferendumResolved");
        calendar.separatistReferendumRegion = tag.getString("separatistReferendumRegion");
        calendar.separatistReferendumHostNation = tag.getString("separatistReferendumHostNation");
        calendar.separatistReferendumDate = readSavedDate(tag, "separatistReferendumDate", calendar.date);
        calendar.separatistReferendumCloseDate = readSavedDate(tag, "separatistReferendumCloseDate", calendar.date);
        calendar.separatistReferendumBaseUnity = Math.max(0, Math.min(100, tag.getInt("separatistReferendumBaseUnity")));
        calendar.separatistReferendumLocalUnity = tag.contains("separatistReferendumLocalUnity")
                ? Math.max(0, Math.min(100, tag.getInt("separatistReferendumLocalUnity"))) : calendar.separatistReferendumBaseUnity;
        calendar.separatistReferendumOtherCitizensUnity = tag.contains("separatistReferendumOtherCitizensUnity")
                ? Math.max(0, Math.min(100, tag.getInt("separatistReferendumOtherCitizensUnity"))) : calendar.separatistReferendumBaseUnity;
        calendar.separatistReferendumUnityBonus = Math.max(0, Math.min(ReferendumMath.MAX_GOVERNMENT_BONUS, tag.getInt("separatistReferendumUnityBonus")));
        calendar.separatistReferendumIndependenceBonus = Math.max(0, Math.min(ReferendumMath.MAX_GOVERNMENT_BONUS, tag.getInt("separatistReferendumIndependenceBonus")));
        calendar.separatistReferendumFromQueue = tag.getBoolean("separatistReferendumFromQueue");
        ListTag regionalReferendums = tag.getList("scheduledRegionalReferendums", 10);
        for (int i = 0; i < regionalReferendums.size(); i++) {
            calendar.scheduledRegionalReferendums.add(regionalReferendums.getCompound(i).copy());
        }
        ListTag referendumVoters = tag.getList("separatistReferendumVoters", 8);
        for (int i = 0; i < referendumVoters.size(); i++) {
            try { calendar.separatistReferendumVoters.add(UUID.fromString(referendumVoters.getString(i))); }
            catch (IllegalArgumentException exception) { LOGGER.warn("Skipping invalid referendum voter UUID: {}", referendumVoters.getString(i)); }
        }
        ListTag independent = tag.getList("independentRegions", 8);
        for (int i = 0; i < independent.size(); i++) calendar.independentRegions.add(independent.getString(i));
        calendar.autonomyRegion = tag.getString("autonomyRegion");
        calendar.autonomyHostNation = tag.getString("autonomyHostNation");
        calendar.autonomyIntervalYears = Math.max(0, Math.min(10, tag.getInt("autonomyIntervalYears")));
        calendar.autonomyNextElectionDate = readSavedDate(tag, "autonomyNextElectionDate", calendar.date);
        calendar.autonomyElectionEndDate = readSavedDate(tag, "autonomyElectionEndDate", calendar.date);
        calendar.autonomyElectionActive = tag.getBoolean("autonomyElectionActive");
        ListTag autonomyList = tag.getList("autonomyCandidates", 10);
        for (int i = 0; i < autonomyList.size() && i < AutonomyElectionMath.CANDIDATE_COUNT; i++) {
            calendar.autonomyCandidates.add(autonomyList.getCompound(i).copy());
        }
        ListTag autonomyInfluencers = tag.getList("autonomyInfluencers", 8);
        for (int i = 0; i < autonomyInfluencers.size(); i++) {
            try { calendar.autonomyInfluencers.add(UUID.fromString(autonomyInfluencers.getString(i))); }
            catch (IllegalArgumentException exception) { LOGGER.warn("Skipping invalid autonomy influencer UUID: {}", autonomyInfluencers.getString(i)); }
        }
        calendar.autonomyLastWinner = tag.getString("autonomyLastWinner");
        calendar.autonomyLastWinnerSupport = Math.max(0, Math.min(100, tag.getInt("autonomyLastWinnerSupport")));
        calendar.yugoslaviaSplit = tag.getBoolean("yugoslaviaSplit");
        calendar.macedoniaWarPending = tag.getBoolean("macedoniaWarPending");
        calendar.macedoniaWarHasStarted = tag.getBoolean("macedoniaWarHasStarted");
        calendar.macedoniaWarDate = readSavedDate(tag, "macedoniaWarDate", calendar.date);
        calendar.macedoniaWarEndDate = readSavedDate(tag, "macedoniaWarEndDate", calendar.date);
        calendar.macedoniaWarResolved = tag.getBoolean("macedoniaWarResolved");
        calendar.postWarOutcomeKnown = tag.getBoolean("postWarOutcomeKnown");
        calendar.postWarOccupied = tag.getBoolean("postWarOccupied");
        calendar.postWarPoliticianEligible = tag.getBoolean("postWarPoliticianEligible");
        calendar.postWarPoliticianFormed = tag.getBoolean("postWarPoliticianFormed");
        calendar.postWarElectionDate = readSavedDate(tag, "postWarElectionDate", calendar.date);
        calendar.postWarFormationDate = readSavedDate(tag, "postWarFormationDate", calendar.date);
        CompoundTag profiles = tag.getCompound("playerProfiles");
        for (String id : profiles.getAllKeys()) {
            try {
                calendar.playerProfiles.put(UUID.fromString(id), profiles.getCompound(id).copy());
            } catch (IllegalArgumentException exception) {
                LOGGER.warn("Skipping invalid player profile UUID in election world data: {}", id);
            }
        }
        // 0.5.2 merges pre-2006 Serbia/Montenegro entries into Yugoslavia. Older worlds
        // already past the requested 2006 split keep the two separate selector entries.
        boolean migratedNationData = false;
        if (!calendar.yugoslaviaSplit) {
            boolean historicalSplitAlreadyPassed = !calendar.date.isBefore(LocalDate.of(2006, 5, 21));
            if (historicalSplitAlreadyPassed) {
                calendar.yugoslaviaSplit = true;
                migratedNationData = true;
            } else {
                if (calendar.politicalRosterNation.equals("SERBIA") || calendar.politicalRosterNation.equals("MONTENEGRO")) {
                    calendar.politicalRosterNation = PoliticalData.Nation.YUGOSLAVIA.name();
                    migratedNationData = true;
                }
                for (CompoundTag profile : calendar.playerProfiles.values()) {
                    if (profile.getString("nation").equals("SERBIA") || profile.getString("nation").equals("MONTENEGRO")) {
                        profile.putString("nation", PoliticalData.Nation.YUGOSLAVIA.name());
                        migratedNationData = true;
                    }
                }
                for (CompoundTag leader : calendar.botLeaders) {
                    if (leader.getString("nation").equals("SERBIA") || leader.getString("nation").equals("MONTENEGRO")) {
                        leader.putString("nation", PoliticalData.Nation.YUGOSLAVIA.name());
                        migratedNationData = true;
                    }
                }
            }
        }
        if (calendar.autonomyRegion.isBlank() && !calendar.politicalRosterNation.isBlank()) {
            calendar.initializeAutonomyElection(parseNation(calendar.politicalRosterNation));
        }
        boolean migratedProfiles = calendar.migrateSavedProfiles();
        calendar.ensureSavedPortraits();
        if (migratedNationData || migratedProfiles || tag.getInt("calendarVersion") < 23) calendar.setDirty();
        return calendar;
    }


    private void ensureSavedPortraits() {
        for (CompoundTag profile : playerProfiles.values()) {
            PoliticalData.Nation nation = parseNation(profile.getString("nation"));
            PoliticalData.Gender gender = profile.getBoolean("female") ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            if (!PortraitData.isAllowed(nation, gender, profile.getInt("age"), profile.getString("portrait"))) {
                profile.putString("portrait", PortraitData.fallback(nation, profile.getBoolean("female"), profile.getInt("age")));
            }
        }
        for (CompoundTag leader : botLeaders) {
            PoliticalData.Nation nation = parseNation(leader.getString("nation"));
            PoliticalData.Gender gender = leader.getBoolean("female") ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            if (!PortraitData.isAllowed(nation, gender, leader.getInt("age"), leader.getString("portrait"))) {
                leader.putString("portrait", PortraitData.fallback(nation, leader.getBoolean("female"), leader.getInt("age")));
            }
        }
        for (CompoundTag party : politicalParties) {
            if (party.getBoolean("playerParty")) {
                playerProfiles.values().stream()
                        .filter(profile -> profile.getString("party").equals(party.getString("id")))
                        .findFirst().ifPresent(profile -> party.putString("leaderPortrait", profile.getString("portrait")));
            }
            PoliticalData.Nation nation = parseNation(politicalRosterNation);
            PoliticalData.Gender gender = party.getBoolean("leaderFemale") ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            if (!PortraitData.isAllowed(nation, gender, party.getInt("leaderAge"), party.getString("leaderPortrait"))) {
                party.putString("leaderPortrait", PortraitData.fallback(nation, party.getBoolean("leaderFemale"), party.getInt("leaderAge")));
            }
        }
        for (Candidate candidate : candidates) {
            PoliticalData.Nation nation = parseNation(politicalRosterNation);
            PoliticalData.Gender gender = candidate.female() ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            if (!PortraitData.isAllowed(nation, gender, candidate.age(), candidate.portrait())) {
                candidate.setPortrait(PortraitData.fallback(nation, candidate.female(), candidate.age()));
            }
        }
    }

    private static LocalDate readSavedDate(CompoundTag tag, String key, LocalDate fallback) {
        String value = tag.getString(key);
        if (value.isBlank()) return fallback;
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            LOGGER.warn("Invalid saved date '{}' for key {}; using {}", value, key, fallback);
            return fallback;
        }
    }

    private boolean migrateSavedProfiles() {
        boolean changed = false;
        // The per-country calendar key is authoritative. Older releases sometimes stored
        // mixed-case or whitespace-padded nation IDs and silently migrated them to Russia.
        PoliticalData.Nation authoritativeNation = parseNationId(calendarNationKey);
        PoliticalData.Nation rosterNation = authoritativeNation != null
                ? authoritativeNation : parseNationId(politicalRosterNation);
        // If this is an older country calendar without calendarNationKey, its roster
        // country still provides the authoritative context for repairing NPCs/profiles.
        PoliticalData.Nation countryContext = authoritativeNation != null
                ? authoritativeNation : rosterNation;
        if (rosterNation != null && !rosterNation.name().equals(politicalRosterNation)) {
            politicalRosterNation = rosterNation.name();
            changed = true;
        }
        // NPC leaders are also aged by the world calendar. Repair their dates and age
        // bounds before the first server tick so a damaged/legacy save cannot crash it.
        for (CompoundTag leader : botLeaders) {
            if (!leader.contains("age") || leader.getInt("age") < 18 || leader.getInt("age") > 100) {
                leader.putInt("age", 45);
                changed = true;
            }
            if (!leader.contains("retirementAge") || leader.getInt("retirementAge") < 60
                    || leader.getInt("retirementAge") > 90) {
                leader.putInt("retirementAge", 68);
                changed = true;
            }
            if (!leader.contains("nextBirthday") || !isValidDate(leader.getString("nextBirthday"))) {
                leader.putString("nextBirthday", date.plusYears(1).toString());
                changed = true;
            }
            PoliticalData.Nation storedLeaderNation = parseNationId(leader.getString("nation"));
            boolean belongsToDifferentCountryCalendar = countryContext != null
                    && storedLeaderNation != countryContext;
            PoliticalData.Nation leaderNation = belongsToDifferentCountryCalendar
                    ? countryContext
                    : (storedLeaderNation != null ? storedLeaderNation : countryContext);
            if (leaderNation == null) {
                // Only truly unassigned legacy calendars have no country context to repair from.
                LOGGER.warn("NPC leader '{}' has an unknown nation '{}' in an unassigned calendar; using the legacy default",
                        leader.getString("name"), leader.getString("nation"));
                leaderNation = PoliticalData.Nation.RUSSIA;
            }
            if (belongsToDifferentCountryCalendar || storedLeaderNation == null) {
                repairSavedNpcLeader(leader, leaderNation);
                changed = true;
            } else if (!leaderNation.name().equals(leader.getString("nation"))) {
                leader.putString("nation", leaderNation.name());
                changed = true;
            }
            if (!PoliticalData.ideologies(leaderNation).contains(leader.getString("ideology"))) {
                leader.putString("ideology", PoliticalData.ideologies(leaderNation).get(0));
                changed = true;
            }
        }
        for (CompoundTag profile : playerProfiles.values()) {
            if (!profile.getBoolean("complete")) continue;
            PoliticalData.Nation storedProfileNation = parseNationId(profile.getString("nation"));
            PoliticalData.Nation nation = countryContext != null
                    ? countryContext
                    : (storedProfileNation != null ? storedProfileNation : rosterNation);
            if (nation == null) {
                LOGGER.warn("Skipping profile with unknown nation '{}' in an unassigned legacy calendar",
                        profile.getString("nation"));
                profile.putBoolean("complete", false);
                changed = true;
                continue;
            }
            if (!nation.name().equals(profile.getString("nation"))) {
                profile.putString("nation", nation.name());
                changed = true;
            }
            if (!profile.contains("age") || profile.getInt("age") < 18 || profile.getInt("age") > 100) {
                profile.putInt("age", 35);
                changed = true;
            }
            if (!profile.contains("birthdayDay") || !profile.contains("birthdayMonth")
                    || !BirthdayCalendar.isValidDayMonth(profile.getInt("birthdayDay"), profile.getInt("birthdayMonth"))) {
                LocalDate legacyBirthday = isValidDate(profile.getString("nextBirthday"))
                        ? LocalDate.parse(profile.getString("nextBirthday")) : date.plusYears(1);
                profile.putInt("birthdayDay", legacyBirthday.getDayOfMonth());
                profile.putInt("birthdayMonth", legacyBirthday.getMonthValue());
                changed = true;
            }
            String computedNextBirthday = BirthdayCalendar.nextBirthday(date,
                    profile.getInt("birthdayDay"), profile.getInt("birthdayMonth")).toString();
            if (!computedNextBirthday.equals(profile.getString("nextBirthday"))) {
                profile.putString("nextBirthday", computedNextBirthday);
                changed = true;
            }
            if (!profile.contains("rating")) {
                profile.putInt("rating", 50);
                changed = true;
            }
            if (!profile.contains("signatureProgress")) { profile.putInt("signatureProgress", signatureThresholdForNation(nation) / 2); changed = true; }
            if (!profile.contains("targetPartyCount")) { profile.putInt("targetPartyCount", 8); changed = true; }
            if (!profile.contains("signaturesRequired")) { profile.putBoolean("signaturesRequired", true); changed = true; }
            if (!profile.contains("parliamentSeats")) {
                profile.putInt("parliamentSeats", NationElectionData.forNation(nation).parliamentSeats());
                changed = true;
            } else {
                int seats = Math.max(40, Math.min(650, profile.getInt("parliamentSeats")));
                if (seats != profile.getInt("parliamentSeats")) { profile.putInt("parliamentSeats", seats); changed = true; }
            }
            if (!profile.contains("debateOpponentTwoName")) { profile.putString("debateOpponentTwoName", ""); changed = true; }
            if (!profile.contains("debateOpponentTwoParty")) { profile.putString("debateOpponentTwoParty", ""); changed = true; }
            if (!profile.contains("debateOpponentTwoRating")) { profile.putInt("debateOpponentTwoRating", 0); changed = true; }
            if (!profile.contains("debateOpponentTwoSupport")) { profile.putInt("debateOpponentTwoSupport", 0); changed = true; }
            if (!profile.contains("debatePlayerTrend")) { profile.putString("debatePlayerTrend", "50"); changed = true; }
            if (!profile.contains("debateOpponentTrend")) { profile.putString("debateOpponentTrend", "50"); changed = true; }
            if (!profile.contains("debateOpponentTwoTrend")) { profile.putString("debateOpponentTwoTrend", "0"); changed = true; }
            if (!profile.contains("debateTopicClosedRound")) { profile.putInt("debateTopicClosedRound", -1); changed = true; }
            if (!profile.contains("debatePlayerInitiated")) { profile.putBoolean("debatePlayerInitiated", false); changed = true; }
            if (!profile.contains("debateLastBotReplyKey")) { profile.putString("debateLastBotReplyKey", ""); changed = true; }
            if (!profile.contains("debateNextInviteDate") || !isValidDate(profile.getString("debateNextInviteDate"))) {
                profile.putString("debateNextInviteDate", date.plusYears(2).toString());
                changed = true;
            }
            if (!profile.contains("debatePending")) { profile.putBoolean("debatePending", false); changed = true; }
            if (!profile.contains("debateActive")) { profile.putBoolean("debateActive", false); changed = true; }
            if (!profile.contains("debateTicks")) { profile.putInt("debateTicks", 0); changed = true; }
            if (!profile.contains("debateRound")) { profile.putInt("debateRound", 0); changed = true; }
            if (!profile.contains("debateScore")) { profile.putInt("debateScore", 0); changed = true; }
            if (!profile.contains("debateAnsweredMask")) { profile.putInt("debateAnsweredMask", 0); changed = true; }
            int rating = Math.max(0, Math.min(100, profile.getInt("rating")));
            if (rating != profile.getInt("rating")) {
                profile.putInt("rating", rating);
                changed = true;
            }
            if (!profile.contains("newsNotifications")) {
                profile.putBoolean("newsNotifications", true);
                changed = true;
            }
            String governmentSystem = profile.getString("governmentSystem");
            if (!governmentSystem.equals("presidential_parliamentary") && !governmentSystem.equals("parliamentary_presidential")) {
                profile.putString("governmentSystem", NationElectionData.forNation(nation).defaultGovernmentSystem());
                changed = true;
            }
            if (!PoliticalData.ideologies(nation).contains(profile.getString("ideology"))) {
                profile.putString("ideology", PoliticalData.ideologies(nation).get(0));
                changed = true;
            }
            if (!profile.contains("nextBirthday") || !isValidDate(profile.getString("nextBirthday"))) {
                profile.putString("nextBirthday", date.plusYears(1).toString());
                changed = true;
            }
            if (!profile.contains("retirementAge") || profile.getInt("retirementAge") < 60 || profile.getInt("retirementAge") > 90) {
                profile.putInt("retirementAge", 68);
                changed = true;
            }
        }
        return changed;
    }

    private static boolean isValidDate(String value) {
        if (value == null || value.isBlank()) return false;
        try {
            LocalDate.parse(value);
            return true;
        } catch (DateTimeParseException exception) {
            return false;
        }
    }

    /** Parse a saved country ID tolerantly: old profile values may be lowercase or padded. */
    private static PoliticalData.Nation parseNationId(String value) {
        try {
            String normalized = NationCalendarKey.normalizeNation(value);
            if ("UNASSIGNED".equals(normalized)) return null;
            return PoliticalData.Nation.valueOf(normalized);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static PoliticalData.Nation parseNation(String value) {
        PoliticalData.Nation parsed = parseNationId(value);
        if (parsed != null) return parsed;
        LOGGER.warn("Unknown saved nation '{}'; using Russia only as the legacy fallback", value);
        return PoliticalData.Nation.RUSSIA;
    }

    /** Repair NPCs that an older save already mislabeled as Russian inside another country's calendar. */
    private void repairSavedNpcLeader(CompoundTag leader, PoliticalData.Nation nation) {
        String oldName = leader.getString("name");
        String partyId = leader.getString("party");
        PoliticalData.Gender gender = leader.getBoolean("female")
                ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
        long seed = date.toEpochDay() ^ politicalGenerationId.hashCode()
                ^ partyId.hashCode() ^ nation.name().hashCode();
        String replacementName = PoliticalData.randomName(nation, gender, new Random(seed));
        leader.putString("nation", nation.name());
        leader.putString("name", replacementName);

        if (leader.hasUUID("id")) {
            UUID leaderId = leader.getUUID("id");
            for (Candidate candidate : candidates) {
                if (candidate.id().equals(leaderId)) candidate.setName(replacementName);
            }
        }

        for (CompoundTag party : politicalParties) {
            if (!party.getString("id").equals(partyId)) continue;
            party.putString("leader", replacementName);
            if (party.getString("founder").equals(oldName)) party.putString("founder", replacementName);
            String foundingMembers = party.getString("foundingMembers");
            if (!foundingMembers.isBlank()) {
                String[] members = foundingMembers.split("\\s*,\\s*");
                for (int i = 0; i < members.length; i++) {
                    if (members[i].equals(oldName)) members[i] = replacementName;
                }
                party.putString("foundingMembers", String.join(", ", members));
            }
            break;
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("calendarVersion", 23);
        tag.putString("calendarNationKey", calendarNationKey);
        tag.putString("date", date.toString());
        tag.putInt("speed", speed);
        tag.putInt("dayTicks", dayTicks);
        tag.putBoolean("electionActive", electionActive);
        tag.putBoolean("secondRoundPending", secondRoundPending);
        tag.putString("secondRoundDate", secondRoundDate.toString());
        tag.putBoolean("secondRound", secondRound);
        tag.putBoolean("hasElectionCompleted", hasElectionCompleted);
        tag.putBoolean("electionInvitationIssued", electionInvitationIssued);
        tag.putInt("electionTicks", electionTicks);
        tag.putInt("electionInviteTicks", electionInviteTicks);
        ListTag registered = new ListTag();
        registeredCandidates.forEach(id -> registered.add(net.minecraft.nbt.StringTag.valueOf(id.toString())));
        tag.put("registeredCandidates", registered);
        ListTag participants = new ListTag();
        electionParticipants.forEach(id -> participants.add(net.minecraft.nbt.StringTag.valueOf(id.toString())));
        tag.put("electionParticipants", participants);
        CompoundTag storedVotes = new CompoundTag();
        playerVotes.forEach((voter, candidate) -> storedVotes.putString(voter.toString(), candidate.toString()));
        tag.put("playerVotes", storedVotes);
        tag.putBoolean("playerHoldsOffice", playerHoldsOffice);
        tag.putString("officeHolderUuid", officeHolderUuid);
        tag.putString("officeRole", officeRole);
        tag.putBoolean("inaugurationPending", inaugurationPending);
        tag.putString("inaugurationDate", inaugurationDate.toString());
        tag.putString("presidentElectUuid", presidentElectUuid);
        tag.putString("presidentElectName", presidentElectName);
        tag.putString("presidentElectPartyId", presidentElectPartyId);
        tag.putString("presidentElectRole", presidentElectRole);
        tag.putString("electionStartDate", electionStartDate.toString());
        tag.putString("nextElection", nextElection.toString());
        ListTag list = new ListTag();
        candidates.forEach(candidate -> list.add(candidate.save()));
        tag.put("candidates", list);
        ListTag leaders = new ListTag();
        botLeaders.forEach(leader -> leaders.add(leader.copy()));
        tag.put("botLeaders", leaders);
        ListTag parties = new ListTag();
        politicalParties.forEach(party -> parties.add(party.copy()));
        tag.put("politicalParties", parties);
        tag.putString("politicalRosterNation", politicalRosterNation);
        tag.putString("politicalGenerationId", politicalGenerationId);
        tag.putBoolean("npcsEnabled", npcsEnabled);
        tag.putBoolean("npcSettingInitialized", npcSettingInitialized);
        tag.putBoolean("aiVotesEnabled", aiVotesEnabled);
        tag.putBoolean("aiVotesSettingInitialized", aiVotesSettingInitialized);
        tag.putString("nextPartyFormationCheckDate", nextPartyFormationCheckDate.toString());
        tag.putString("currentRulingPartyId", currentRulingPartyId);
        tag.putString("initialPresidentName", initialPresidentName);
        tag.putString("initialPresidentPartyId", initialPresidentPartyId);
        ListTag news = new ListTag();
        politicalNews.forEach(entry -> news.add(entry.copy()));
        tag.put("politicalNews", news);
        tag.putString("newsNotificationCountDate", newsNotificationCountDate);
        tag.putInt("newsNotificationCount", newsNotificationCount);
        tag.putString("nextInternationalNewsDate", nextInternationalNewsDate.toString());
        tag.putInt("parliamentSeatCount", parliamentSeatCount);
        tag.putInt("targetPartyCount", targetPartyCount);
        tag.putBoolean("signaturesRequired", signaturesRequired);
        tag.putBoolean("parliamentaryElectionPending", parliamentaryElectionPending);
        tag.putString("parliamentaryElectionDate", parliamentaryElectionDate.toString());
        tag.putString("nextParliamentaryElectionDate", nextParliamentaryElectionDate.toString());
        tag.putBoolean("parliamentaryCycleInitialized", parliamentaryCycleInitialized);
        tag.putBoolean("parliamentaryElectionActive", parliamentaryElectionActive);
        tag.putInt("parliamentaryElectionTicks", parliamentaryElectionTicks);
        ListTag parliament = new ListTag();
        parliamentaryResults.forEach(entry -> parliament.add(entry.copy()));
        tag.put("parliamentaryResults", parliament);
        ListTag presidentialHistory = new ListTag();
        presidentialCandidateHistory.forEach(entry -> presidentialHistory.add(entry.copy()));
        tag.put("presidentialCandidateHistory", presidentialHistory);
        tag.putString("latestPresidentialDate", latestPresidentialDate);
        tag.putString("latestPresidentialNextDate", latestPresidentialNextDate);
        tag.putString("latestPresidentialWinner", latestPresidentialWinner);
        tag.putString("latestPresidentialWinnerParty", latestPresidentialWinnerParty);
        tag.putString("latestPresidentialOpposition", latestPresidentialOpposition);
        tag.putString("latestPresidentialOppositionParty", latestPresidentialOppositionParty);
        tag.putString("latestPresidentialOffice", latestPresidentialOffice);
        tag.putInt("latestPresidentialWinnerSupport", latestPresidentialWinnerSupport);
        tag.putInt("latestPresidentialOppositionSupport", latestPresidentialOppositionSupport);
        tag.putString("latestExecutiveResultDate", latestExecutiveResultDate);
        tag.putString("latestExecutiveResultWinner", latestExecutiveResultWinner);
        tag.putString("latestExecutiveResultOffice", latestExecutiveResultOffice);
        tag.putInt("latestExecutiveResultSupport", latestExecutiveResultSupport);
        ListTag lastExecutiveParticipants = new ListTag();
        latestExecutiveElectionParticipants.forEach(id -> lastExecutiveParticipants.add(net.minecraft.nbt.StringTag.valueOf(id.toString())));
        tag.put("latestExecutiveElectionParticipants", lastExecutiveParticipants);
        tag.putString("latestParliamentaryDate", latestParliamentaryDate);
        tag.putString("latestParliamentaryNextDate", latestParliamentaryNextDate);
        tag.putBoolean("separatistReferendumRollDone", separatistReferendumRollDone);
        ListTag referendumNations = new ListTag();
        referendumNationsRolled.forEach(nation -> referendumNations.add(net.minecraft.nbt.StringTag.valueOf(nation)));
        tag.put("referendumNationsRolled", referendumNations);
        tag.putBoolean("separatistReferendumScheduled", separatistReferendumScheduled);
        tag.putBoolean("separatistReferendumActive", separatistReferendumActive);
        tag.putBoolean("separatistReferendumResolved", separatistReferendumResolved);
        tag.putString("separatistReferendumRegion", separatistReferendumRegion);
        tag.putString("separatistReferendumHostNation", separatistReferendumHostNation);
        tag.putString("separatistReferendumDate", separatistReferendumDate.toString());
        tag.putString("separatistReferendumCloseDate", separatistReferendumCloseDate.toString());
        tag.putInt("separatistReferendumBaseUnity", separatistReferendumBaseUnity);
        tag.putInt("separatistReferendumLocalUnity", separatistReferendumLocalUnity);
        tag.putInt("separatistReferendumOtherCitizensUnity", separatistReferendumOtherCitizensUnity);
        tag.putInt("separatistReferendumUnityBonus", separatistReferendumUnityBonus);
        tag.putInt("separatistReferendumIndependenceBonus", separatistReferendumIndependenceBonus);
        tag.putBoolean("separatistReferendumFromQueue", separatistReferendumFromQueue);
        ListTag regionalReferendums = new ListTag();
        scheduledRegionalReferendums.forEach(entry -> regionalReferendums.add(entry.copy()));
        tag.put("scheduledRegionalReferendums", regionalReferendums);
        ListTag referendumVoters = new ListTag();
        separatistReferendumVoters.forEach(id -> referendumVoters.add(net.minecraft.nbt.StringTag.valueOf(id.toString())));
        tag.put("separatistReferendumVoters", referendumVoters);
        ListTag independent = new ListTag();
        independentRegions.forEach(region -> independent.add(net.minecraft.nbt.StringTag.valueOf(region)));
        tag.put("independentRegions", independent);
        tag.putString("autonomyRegion", autonomyRegion);
        tag.putString("autonomyHostNation", autonomyHostNation);
        tag.putInt("autonomyIntervalYears", autonomyIntervalYears);
        tag.putString("autonomyNextElectionDate", autonomyNextElectionDate.toString());
        tag.putString("autonomyElectionEndDate", autonomyElectionEndDate.toString());
        tag.putBoolean("autonomyElectionActive", autonomyElectionActive);
        ListTag autonomyList = new ListTag();
        autonomyCandidates.forEach(candidate -> autonomyList.add(candidate.copy()));
        tag.put("autonomyCandidates", autonomyList);
        ListTag autonomyInfluencerList = new ListTag();
        autonomyInfluencers.forEach(id -> autonomyInfluencerList.add(net.minecraft.nbt.StringTag.valueOf(id.toString())));
        tag.put("autonomyInfluencers", autonomyInfluencerList);
        tag.putString("autonomyLastWinner", autonomyLastWinner);
        tag.putInt("autonomyLastWinnerSupport", autonomyLastWinnerSupport);
        tag.putBoolean("yugoslaviaSplit", yugoslaviaSplit);
        tag.putBoolean("macedoniaWarPending", macedoniaWarPending);
        tag.putBoolean("macedoniaWarHasStarted", macedoniaWarHasStarted);
        tag.putString("macedoniaWarDate", macedoniaWarDate.toString());
        tag.putString("macedoniaWarEndDate", macedoniaWarEndDate.toString());
        tag.putBoolean("macedoniaWarResolved", macedoniaWarResolved);
        tag.putBoolean("postWarOutcomeKnown", postWarOutcomeKnown);
        tag.putBoolean("postWarOccupied", postWarOccupied);
        tag.putBoolean("postWarPoliticianEligible", postWarPoliticianEligible);
        tag.putBoolean("postWarPoliticianFormed", postWarPoliticianFormed);
        tag.putString("postWarElectionDate", postWarElectionDate.toString());
        tag.putString("postWarFormationDate", postWarFormationDate.toString());
        CompoundTag profiles = new CompoundTag();
        playerProfiles.forEach((uuid, profile) -> profiles.put(uuid.toString(), profile.copy()));
        tag.put("playerProfiles", profiles);
        return tag;
    }

    private boolean isProfileForThisNation(CompoundTag profile) {
        return profile != null && profile.getBoolean("complete")
                && !calendarNationKey.isBlank() && !"UNASSIGNED".equals(calendarNationKey)
                && calendarNationKey.equals(politicalRosterNation)
                && calendarNationKey.equals(profile.getString("nation"));
    }

    private boolean isPlayerInThisNation(ServerPlayer player) {
        CompoundTag profile = player.getPersistentData().getCompound("elections_mod_profile");
        if (!profile.getBoolean("complete")) return false;
        return !calendarNationKey.isBlank() && !"UNASSIGNED".equals(calendarNationKey)
                && calendarNationKey.equals(politicalRosterNation)
                && calendarNationKey.equals(profile.getString("nation"));
    }

    private List<ServerPlayer> playersInThisNation(MinecraftServer server) {
        List<ServerPlayer> result = new ArrayList<>();
        if (server == null) return result;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (isPlayerInThisNation(player)) result.add(player);
        }
        return result;
    }

    private void broadcastToNation(MinecraftServer server, Component message, boolean overlay) {
        for (ServerPlayer player : playersInThisNation(server)) {
            player.sendSystemMessage(message, overlay);
        }
    }

    public String officeRoleForPlayer(ServerPlayer player) {
        CompoundTag profile = playerProfile(player.getUUID());
        String system = profile.getString("governmentSystem");
        return "parliamentary_presidential".equals(system) ? "prime_minister" : "president";
    }

    public String formattedDate() {
        return "%02d.%02d.%04d".formatted(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
    }

    public LocalDate currentDate() { return date; }

    public int speed() { return speed; }
    public boolean npcsEnabled() { return npcsEnabled; }
    public boolean aiVotesEnabled() { return aiVotesEnabled; }
    public boolean electionActive() { return electionActive; }
    public boolean secondRound() { return secondRound; }
    public int electionTicks() { return electionTicks; }
    public int electionInviteTicks() { return electionInviteTicks; }
    public String nextElectionDate() { return "%02d.%02d.%04d".formatted(nextElection.getDayOfMonth(), nextElection.getMonthValue(), nextElection.getYear()); }
    public long daysUntilElection() { return Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(date, nextElection)); }
    public boolean playerHoldsOffice() { return playerHoldsOffice; }
    public boolean playerHoldsOffice(UUID playerId) { return !officeHolderUuid.isEmpty() && officeHolderUuid.equals(playerId.toString()); }
    public String officeRole() { return officeRole; }
    public int parliamentSeatCount() { return parliamentSeatCount; }
    public boolean parliamentaryElectionActive() { return parliamentaryElectionActive; }
    public int parliamentaryElectionTicks() { return parliamentaryElectionTicks; }
    public String parliamentaryElectionDate() {
        return "%02d.%02d.%04d".formatted(parliamentaryElectionDate.getDayOfMonth(),
                parliamentaryElectionDate.getMonthValue(), parliamentaryElectionDate.getYear());
    }
    public List<CompoundTag> parliamentaryResults() {
        return parliamentaryResults.stream().map(CompoundTag::copy).toList();
    }
    public boolean yugoslaviaSplit() { return yugoslaviaSplit; }
    public boolean separatistReferendumActive() { return separatistReferendumActive; }
    public String separatistReferendumRegion() { return separatistReferendumRegion; }
    public boolean isRegionIndependent(String region) { return independentRegions.contains(region); }

    /** Server-side guard used by character creation; the client picker is not authoritative. */
    public boolean isSelectableNation(PoliticalData.Nation nation) {
        return PoliticalData.isSelectableNation(nation, yugoslaviaSplit, independentRegions);
    }

    /** Persist a final player-file snapshot on disconnect without regenerating political rosters. */
    public void persistPlayerProfile(UUID playerId, CompoundTag profile) {
        if (profile == null || !profile.getBoolean("complete")) return;
        CompoundTag snapshot = profile.copy();
        if (!snapshot.contains("newsNotifications")) snapshot.putBoolean("newsNotifications", true);
        if (!snapshot.contains("rating")) snapshot.putInt("rating", 50);
        snapshot.putInt("rating", Math.max(0, Math.min(100, snapshot.getInt("rating"))));
        playerProfiles.put(playerId, snapshot);
        setDirty();
    }

    public void sendAutonomyState(ServerPlayer player, boolean openScreen) {
        CompoundTag profile = playerProfile(player.getUUID());
        boolean completeProfile = profile != null && profile.getBoolean("complete");
        String nation = completeProfile ? profile.getString("nation") : "";
        List<String> switchable = completeProfile ? switchableRegionsForNation(nation) : List.of();
        boolean hostMatches = completeProfile && !autonomyRegion.isBlank() && autonomyHostNation.equals(nation);
        boolean influenced = autonomyInfluencers.contains(player.getUUID());
        List<ModNetwork.AutonomyCandidateState> states = new ArrayList<>();
        if (hostMatches) {
            for (CompoundTag candidate : autonomyCandidates) {
                states.add(new ModNetwork.AutonomyCandidateState(candidate.getString("name"),
                        candidate.getString("platformKey"), candidate.getInt("support"),
                        candidate.getBoolean("separatist"), candidate.getBoolean("female"),
                        candidate.getInt("age"), candidate.getString("portrait")));
            }
        }
        String shownRegion = hostMatches ? autonomyRegion : (switchable.isEmpty() ? "" : switchable.get(0));
        String nextDate = hostMatches ? formatDate(autonomyNextElectionDate) : "";
        long until = hostMatches && !autonomyElectionActive
                ? Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(date, autonomyNextElectionDate)) : 0;
        boolean shouldOpen = openScreen && (hostMatches || !switchable.isEmpty());
        ModNetwork.sendToPlayer(player, new ModNetwork.AutonomyStateS2CPacket(shownRegion, nextDate, until,
                hostMatches && autonomyElectionActive, hostMatches && autonomyElectionActive && !influenced,
                hostMatches && influenced, states, List.copyOf(independentRegions), switchable, shouldOpen));
    }

    private static String formatDate(LocalDate value) {
        return "%02d.%02d.%04d".formatted(value.getDayOfMonth(), value.getMonthValue(), value.getYear());
    }

    private List<String> switchableRegionsForNation(String nationName) {
        List<String> result = new ArrayList<>();
        for (String region : List.of("crimea", "gagauzia", "vojvodina")) {
            if (!independentRegions.contains(region)) continue;
            boolean belongs = switch (region) {
                case "crimea" -> nationName.equals(PoliticalData.Nation.UKRAINE.name());
                case "gagauzia" -> nationName.equals(PoliticalData.Nation.MOLDOVA.name());
                case "vojvodina" -> nationName.equals(PoliticalData.Nation.SERBIA.name())
                        || nationName.equals(PoliticalData.Nation.YUGOSLAVIA.name());
                default -> false;
            };
            if (belongs) result.add(region);
        }
        return List.copyOf(result);
    }

    public void submitAutonomyInfluence(ServerPlayer player, int candidateIndex) {
        CompoundTag profile = playerProfile(player.getUUID());
        if (!autonomyElectionActive || profile == null || !profile.getBoolean("complete")
                || !profile.getString("nation").equals(autonomyHostNation)
                || autonomyInfluencers.contains(player.getUUID())
                || candidateIndex < 0 || candidateIndex >= autonomyCandidates.size()
                || autonomyCandidates.size() != AutonomyElectionMath.CANDIDATE_COUNT) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.autonomy_influence_closed"));
            return;
        }
        List<Integer> support = autonomyCandidates.stream().map(candidate -> candidate.getInt("support")).toList();
        List<Integer> adjusted = AutonomyElectionMath.applyInfluence(support, candidateIndex);
        for (int i = 0; i < autonomyCandidates.size(); i++) autonomyCandidates.get(i).putInt("support", adjusted.get(i));
        autonomyInfluencers.add(player.getUUID());
        player.sendSystemMessage(Component.translatable("message.elections_mod.autonomy_influence_saved"));
        sendAutonomyState(player, false);
        setDirty();
    }

    public void switchToIndependentRegion(ServerPlayer player, String regionId) {
        CompoundTag profile = playerProfile(player.getUUID());
        if (profile == null || !profile.getBoolean("complete") || !independentRegions.contains(regionId)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.autonomy_switch_unavailable"));
            return;
        }
        PoliticalData.Nation oldNation = parseNation(profile.getString("nation"));
        AutonomyElectionData.Region config = AutonomyElectionData.forHostNation(oldNation)
                .filter(candidate -> candidate.id().equals(regionId)).orElse(null);
        if (config == null) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.autonomy_switch_unavailable"));
            return;
        }
        PoliticalData.Nation newNation = config.independentNation();
        profile.putString("nation", newNation.name());
        profile.putString("portrait", PortraitData.fallback(newNation, profile.getBoolean("female"), profile.getInt("age")));
        player.getPersistentData().put("elections_mod_profile", profile.copy());

        // Move the player into a separate SavedData calendar. The former country's
        // parties, candidates, results and election clock remain with that country.
        removePlayerProfileForCountryMove(player.getUUID());
        WorldCalendar destination = WorldCalendar.get(player.level(), newNation.name());
        destination.setPlayerProfile(player.getUUID(), profile, false);
        CompoundTag canonical = destination.playerProfile(player.getUUID());
        player.getPersistentData().put("elections_mod_profile", canonical.copy());
        player.refreshTabListName();
        destination.ensurePoliticalRoster(player);
        player.sendSystemMessage(Component.translatable("message.elections_mod.autonomy_switched",
                Component.translatable("nation.elections_mod." + newNation.name().toLowerCase(java.util.Locale.ROOT))));
        destination.refreshPoliticalDirectory(player.getServer());
        destination.setDirty();
        destination.sync(player.getServer());
        destination.sendAutonomyState(player, false);
        destination.notifyMissedExecutiveElection(player);
    }

    public void sendReferendumIfEligible(ServerPlayer player) {
        if (!separatistReferendumActive || !player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) return;
        CompoundTag profile = playerProfile(player.getUUID());
        if (profile != null && profile.getString("nation").equals(separatistReferendumHostNation)
                && !separatistReferendumVoters.contains(player.getUUID())) {
            ModNetwork.sendToPlayer(player, new ModNetwork.OpenReferendumS2CPacket(separatistReferendumRegion));
        }
    }

    /** choice: 0 = preserve unity, 1 = support independence, 2 = abstain. */
    public void submitReferendumVote(ServerPlayer player, int choice) {
        if (!separatistReferendumActive || separatistReferendumVoters.contains(player.getUUID())
                || choice < 0 || choice > 2) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.referendum_vote_closed"));
            return;
        }
        CompoundTag profile = playerProfile(player.getUUID());
        if (profile == null || !profile.getBoolean("complete")
                || !profile.getString("nation").equals(separatistReferendumHostNation)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.referendum_vote_closed"));
            return;
        }
        separatistReferendumVoters.add(player.getUUID());
        if (choice == 0) {
            separatistReferendumUnityBonus = Math.min(ReferendumMath.MAX_GOVERNMENT_BONUS,
                    separatistReferendumUnityBonus + ReferendumMath.BONUS_PER_PLAYER);
            player.sendSystemMessage(Component.translatable("message.elections_mod.referendum_unity_saved"));
        } else if (choice == 1) {
            separatistReferendumIndependenceBonus = Math.min(ReferendumMath.MAX_GOVERNMENT_BONUS,
                    separatistReferendumIndependenceBonus + ReferendumMath.BONUS_PER_PLAYER);
            player.sendSystemMessage(Component.translatable("message.elections_mod.referendum_independence_saved"));
        } else {
            player.sendSystemMessage(Component.translatable("message.elections_mod.referendum_abstained"));
        }
        setDirty();
    }

    public void setParliamentSeats(int seats, MinecraftServer server) {
        parliamentSeatCount = Math.max(40, Math.min(650, seats));
        setDirty();
        sync(server);
    }
    public List<Candidate> candidates() { return List.copyOf(candidates); }

    public CompoundTag playerProfile(UUID playerId) {
        CompoundTag profile = playerProfiles.get(playerId);
        CompoundTag copy = profile == null ? new CompoundTag() : profile.copy();
        if (!copy.contains("newsNotifications")) copy.putBoolean("newsNotifications", true);
        return copy;
    }
    public int rating(UUID playerId) {
        CompoundTag profile = playerProfile(playerId);
        return profile.contains("rating") ? profile.getInt("rating") : 50;
    }

    public void sendPendingDecisions(ServerPlayer player) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (profile == null || !profile.getBoolean("complete")) return;
        // The campaign platform remains a separate election-planning feature.
        // The former random publicity prompt has been retired; publicity now uses
        // the dedicated item and server-validated action menu.
        if (profile.getBoolean("campaignPending")) {
            ModNetwork.sendToPlayer(player, new ModNetwork.OpenDecisionS2CPacket(true, -1));
        }
        if (profile.getBoolean("electionChallengePending")) {
            ModNetwork.sendToPlayer(player, new ModNetwork.OpenElectionChallengeS2CPacket(
                    profile.getString("electionChallengeWinner"), profile.getInt("electionChallengeWinnerSupport"),
                    profile.getInt("electionChallengePlayerSupport")));
        }
        if (profile.getBoolean("debatePending")) sendDebateState(player, profile, 0, true);
        else if (profile.getBoolean("debateActive")) sendDebateState(player, profile, 1, true);
    }

    private void sendDebateState(ServerPlayer player, CompoundTag profile, int state, boolean openScreen) {
        ModNetwork.sendToPlayer(player, new ModNetwork.DebateStateS2CPacket(state,
                profile.getString("debateOpponentName"), profile.getString("debateOpponentParty"),
                "", "", Math.max(0, profile.getInt("debateTicks")),
                Math.max(0, Math.min(2, profile.getInt("debateRound"))),
                Math.max(0, Math.min(DebateMath.MAX_SCORE, profile.getInt("debateScore"))),
                Math.max(0, Math.min((1 << DebateMath.TOTAL_STEPS) - 1, profile.getInt("debateAnsweredMask"))),
                Math.max(0, Math.min(DebateMath.TOTAL_STEPS, profile.getInt("debateStep"))),
                Math.max(-1, Math.min(2, profile.getInt("debateTopicClosedRound"))),
                Math.max(0, Math.min(100, profile.getInt("debatePlayerSupport"))),
                Math.max(0, Math.min(100, profile.getInt("debateOpponentSupport"))), 0,
                profile.getString("debatePlayerTrend"), profile.getString("debateOpponentTrend"), "0",
                profile.getString("debateResult"),
                profile.contains("debateTopics") ? profile.getString("debateTopics") : "0,1,2",
                profile.getBoolean("debatePlayerInitiated"), profile.getString("debateLastBotReplyKey"), openScreen));
    }

    /** Handles invitation, refusal, answers, counter-questions, and debate resume. */
    public void handleDebateAction(ServerPlayer player, int action) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile)) return;
        if (action == 5) {
            if (profile.getBoolean("debatePending")) sendDebateState(player, profile, 0, true);
            else if (profile.getBoolean("debateActive")) sendDebateState(player, profile, 1, true);
            else if (profile.getString("debateResult").equals("won") || profile.getString("debateResult").equals("lost"))
                sendDebateState(player, profile, 2, true);
            else if (profile.getString("debateResult").equals("declined")) sendDebateState(player, profile, 3, true);
            else player.sendSystemMessage(Component.translatable("message.elections_mod.debate_none_to_resume"));
            return;
        } else if (action == 0) {
            if (!profile.getBoolean("debatePending") || profile.getBoolean("debateActive")) return;
            profile.putBoolean("debatePending", false);
            profile.putBoolean("debateActive", true);
            profile.putInt("debateTicks", DebateMath.DURATION_TICKS);
            profile.putInt("debateRound", 0);
            profile.putInt("debateStep", 0);
            profile.putInt("debateTopicClosedRound", -1);
            profile.putInt("debateScore", 0);
            profile.putInt("debateAnsweredMask", 0);
            profile.putString("debateResult", "");
            profile.putString("debateLastBotReplyKey", "");
            profile.putString("debateOpponentTwoName", "");
            profile.putString("debateOpponentTwoParty", "");
            profile.putInt("debateOpponentTwoSupport", 0);
            profile.putString("debateOpponentTwoTrend", "0");
            int playerRating = Math.max(0, Math.min(100, profile.getInt("rating")));
            int opponentRating = Math.max(0, Math.min(100, profile.getInt("debateOpponentRating")));
            int playerStart = DebateMath.clampPlayerSupport(50 + (playerRating - opponentRating) / 8);
            int opponentStart = 100 - playerStart;
            profile.putInt("debatePlayerSupport", playerStart);
            profile.putInt("debateOpponentSupport", opponentStart);
            profile.putString("debatePlayerTrend", Integer.toString(playerStart));
            profile.putString("debateOpponentTrend", Integer.toString(opponentStart));
            List<Integer> topicPool = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7));
            java.util.Collections.shuffle(topicPool, new Random(player.getUUID().getMostSignificantBits() ^ date.toEpochDay()));
            int[] preferredAnswers = {0, 1, 2, 0, 2, 1, 0, 2};
            int[] preferredQuestions = {2, 0, 1, 2, 0, 1, 2, 0};
            int[] preferredFollowupAnswers = {2, 0, 1, 1, 0, 2, 1, 0};
            int[] preferredFollowupQuestions = {1, 2, 0, 1, 2, 0, 1, 2};
            StringBuilder topicIds = new StringBuilder();
            for (int i = 0; i < DebateMath.ROUND_COUNT; i++) {
                int topic = topicPool.get(i);
                if (i > 0) topicIds.append(',');
                topicIds.append(topic);
                profile.putInt("debateBest" + i, preferredAnswers[topic]);
                profile.putInt("debateCounterBest" + i, preferredQuestions[topic]);
                profile.putInt("debateFollowupBest" + i, preferredFollowupAnswers[topic]);
                profile.putInt("debateFollowupCounterBest" + i, preferredFollowupQuestions[topic]);
            }
            profile.putString("debateTopics", topicIds.toString());
            profile.putInt("debateTargetScore", DebateMath.opponentTarget(opponentRating));
            player.sendSystemMessage(Component.translatable(profile.getBoolean("debatePlayerInitiated")
                    ? "message.elections_mod.debate_challenge_started" : "message.elections_mod.debate_started",
                    Component.literal(profile.getString("debateOpponentName"))).withStyle(ChatFormatting.GOLD));
            sendDebateState(player, profile, 1, true);
        } else if (action == 1) {
            if (!profile.getBoolean("debatePending")) return;
            profile.putBoolean("debatePending", false);
            profile.putString("debateResult", "declined");
            player.sendSystemMessage(Component.translatable("message.elections_mod.debate_declined").withStyle(ChatFormatting.GRAY));
            sendDebateState(player, profile, 3, false);
        } else if (action >= 2 && action <= 4) {
            if (!profile.getBoolean("debateActive") || profile.getInt("debateTicks") <= 0) return;
            int elapsed = DebateMath.DURATION_TICKS - profile.getInt("debateTicks");
            int expectedStep = Math.min(DebateMath.TOTAL_STEPS - 1, Math.max(0, elapsed / DebateMath.STEP_TICKS));
            int step = profile.getInt("debateStep");
            if (step >= DebateMath.TOTAL_STEPS || step != expectedStep) return;
            int bit = 1 << step;
            if ((profile.getInt("debateAnsweredMask") & bit) != 0) return;
            int round = step / DebateMath.STEPS_PER_ROUND;
            int localStep = step % DebateMath.STEPS_PER_ROUND;
            boolean counterQuestion = (localStep % 2) == 1;
            int topic = debateTopicAt(profile, round);
            boolean followupQuestion = localStep >= 2;
            String preferredKey = counterQuestion
                    ? (followupQuestion ? "debateFollowupCounterBest" : "debateCounterBest") + round
                    : (followupQuestion ? "debateFollowupBest" : "debateBest") + round;
            int preferred = profile.getInt(preferredKey);
            int choice = action - 2;
            int score = counterQuestion
                    ? DebateMath.counterQuestionScore(choice, preferred)
                    : DebateMath.answerScore(choice, preferred);
            profile.putInt("debateScore", Math.min(DebateMath.MAX_SCORE, profile.getInt("debateScore") + score));
            profile.putInt("debateAnsweredMask", profile.getInt("debateAnsweredMask") | bit);
            boolean closeTopic = false;
            if (counterQuestion) {
                int replyQuality = DebateMath.opponentReplyQuality(profile.getInt("debateOpponentRating"), score, round);
                profile.putString("debateLastBotReplyKey", "debate.elections_mod.reply.counter." + replyQuality);
                applyDebateAudienceShift(profile, DebateMath.botReplyAudienceShift(replyQuality));
                closeTopic = replyQuality == 0;
            } else {
                int responseQuality = DebateMath.opponentAnswerReaction(
                        profile.getInt("debateOpponentRating"), score, round);
                profile.putString("debateLastBotReplyKey", "debate.elections_mod.reply.answer." + responseQuality);
                applyDebateAudienceShift(profile, DebateMath.audienceShift(score, false));
                closeTopic = score == 0;
            }
            if (closeTopic) closeDebateRound(profile, round, step);
            player.sendSystemMessage(Component.translatable(counterQuestion
                    ? "debate.elections_mod.counter_saved" : "debate.elections_mod.answer_saved"));
            sendDebateState(player, profile, 1, false);
        }
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        playerProfiles.put(player.getUUID(), profile.copy());
        setDirty();
    }

    private int debateTopicAt(CompoundTag profile, int round) {
        String[] values = profile.getString("debateTopics").split(",");
        if (round < 0 || round >= values.length) return Math.max(0, Math.min(7, round));
        try { return Math.max(0, Math.min(7, Integer.parseInt(values[round]))); }
        catch (NumberFormatException ignored) { return Math.max(0, Math.min(7, round)); }
    }

    private void closeDebateRound(CompoundTag profile, int round, int currentStep) {
        profile.putInt("debateTopicClosedRound", round);
        int mask = profile.getInt("debateAnsweredMask");
        int roundEnd = (round + 1) * DebateMath.STEPS_PER_ROUND;
        for (int i = currentStep + 1; i < roundEnd; i++) mask |= 1 << i;
        profile.putInt("debateAnsweredMask", mask);
    }

    private void applyDebateAudienceShift(CompoundTag profile, int shift) {
        int player = DebateMath.clampPlayerSupport(profile.getInt("debatePlayerSupport"));
        int opponent = DebateMath.clampOpponentSupport(profile.getInt("debateOpponentSupport"));
        int transfer;
        if (shift >= 0) transfer = Math.min(shift, Math.min(opponent - 10, 90 - player));
        else transfer = -Math.min(-shift, Math.min(player - 10, 90 - opponent));
        player += transfer;
        opponent -= transfer;
        profile.putInt("debatePlayerSupport", player);
        profile.putInt("debateOpponentSupport", opponent);
        profile.putInt("debateOpponentTwoSupport", 0);
        appendDebateTrend(profile, "debatePlayerTrend", player);
        appendDebateTrend(profile, "debateOpponentTrend", opponent);
    }

    private void appendDebateTrend(CompoundTag profile, String key, int value) {
        String previous = profile.getString(key);
        String next = previous.isBlank() ? Integer.toString(value) : previous + "," + value;
        String[] values = next.split(",");
        if (values.length > DebateMath.TOTAL_STEPS + 1) {
            next = String.join(",", java.util.Arrays.copyOfRange(values, values.length - DebateMath.TOTAL_STEPS - 1, values.length));
        }
        profile.putString(key, next);
    }

    /** The debate clock runs in real server ticks, irrespective of the calendar speed setting. */
    private void tickDebates(MinecraftServer server) {
        for (Map.Entry<UUID, CompoundTag> entry : playerProfiles.entrySet()) {
            CompoundTag profile = entry.getValue();
            if (!profile.getBoolean("debateActive")) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) continue;
            int ticks = Math.max(0, profile.getInt("debateTicks") - 1);
            profile.putInt("debateTicks", ticks);
            int elapsed = DebateMath.DURATION_TICKS - ticks;
            int expectedStep = Math.min(DebateMath.TOTAL_STEPS, elapsed / DebateMath.STEP_TICKS);
            int step = Math.max(0, Math.min(DebateMath.TOTAL_STEPS, profile.getInt("debateStep")));
            boolean changed = false;
            while (step < expectedStep && step < DebateMath.TOTAL_STEPS) {
                int bit = 1 << step;
                if ((profile.getInt("debateAnsweredMask") & bit) == 0) {
                    int round = step / DebateMath.STEPS_PER_ROUND;
                    boolean counterQuestion = (step % DebateMath.STEPS_PER_ROUND) % 2 == 1;
                    applyDebateAudienceShift(profile, DebateMath.missedTurnAudienceShift(counterQuestion));
                    profile.putString("debateLastBotReplyKey", counterQuestion
                            ? "debate.elections_mod.reply.missed_question" : "debate.elections_mod.reply.missed_answer");
                    closeDebateRound(profile, round, step);
                }
                step++;
                changed = true;
            }
            profile.putInt("debateStep", step);
            profile.putInt("debateRound", Math.min(2, step / DebateMath.STEPS_PER_ROUND));
            if (ticks <= 0) {
                finishDebate(player, profile);
            } else if (changed || ticks % 20 == 0) {
                player.getPersistentData().put("elections_mod_profile", profile.copy());
                playerProfiles.put(entry.getKey(), profile.copy());
                sendDebateState(player, profile, 1, false);
                setDirty();
            }
        }
    }

    private void finishDebate(ServerPlayer player, CompoundTag profile) {
        int score = Math.max(0, Math.min(DebateMath.MAX_SCORE, profile.getInt("debateScore")));
        boolean won = DebateMath.playerWins(score, profile.getInt("debateTargetScore"));
        int newRating = Math.max(0, Math.min(100, profile.getInt("rating") + (won ? 5 : -5)));
        profile.putInt("rating", newRating);
        profile.putBoolean("debateActive", false);
        profile.putBoolean("debatePending", false);
        profile.putInt("debateTicks", 0);
        profile.putString("debateResult", won ? "won" : "lost");
        applyDebateOpponentRatingChange(player.getServer(), profile, won);
        playerProfiles.put(player.getUUID(), profile.copy());
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        syncPlayerParty(player.getUUID(), profile);
        addPoliticalNews(won ? "news.politics.debate_win" : "news.politics.debate_loss",
                profile.getString("name"), profile.getString("debateOpponentName"));
        player.sendSystemMessage(Component.translatable(won
                ? "message.elections_mod.debate_won" : "message.elections_mod.debate_lost", won ? 5 : -5)
                .withStyle(won ? ChatFormatting.GREEN : ChatFormatting.RED));
        sendDebateState(player, profile, 2, true);
        refreshPoliticalDirectory(player.getServer());
        setDirty();
    }

    private void applyDebateOpponentRatingChange(MinecraftServer server, CompoundTag debateProfile, boolean playerWon) {
        int change = playerWon ? -5 : 5;
        applyDebateOpponentRatingChange(server, debateProfile.getString("debateOpponentParty"), change);
    }

    private void applyDebateOpponentRatingChange(MinecraftServer server, String opponentPartyId, int change) {
        if (opponentPartyId == null || opponentPartyId.isBlank()) return;
        CompoundTag opponentParty = findParty(opponentPartyId);
        if (opponentParty == null) return;
        int updated = Math.max(0, Math.min(100, opponentParty.getInt("rating") + change));
        opponentParty.putInt("rating", updated);
        if (opponentParty.getBoolean("playerParty")) {
            try {
                UUID owner = UUID.fromString(opponentParty.getString("ownerUuid"));
                CompoundTag rivalProfile = playerProfiles.get(owner);
                if (rivalProfile != null) {
                    rivalProfile.putInt("rating", updated);
                    playerProfiles.put(owner, rivalProfile.copy());
                    ServerPlayer rival = server.getPlayerList().getPlayer(owner);
                    if (rival != null) rival.getPersistentData().put("elections_mod_profile", rivalProfile.copy());
                    syncPlayerParty(owner, rivalProfile);
                }
            } catch (IllegalArgumentException ignored) {
                LOGGER.warn("Invalid debate opponent owner UUID for party {}", opponentPartyId);
            }
        }
    }

    public void submitDecision(ServerPlayer player, boolean campaign, int selection) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile) || !campaign) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_decision"));
            return;
        }
        if (!profile.getBoolean("campaignPending") || selection < 0 || (selection >>> 20) != 0
                || Integer.bitCount(selection) != 5 || !date.isBefore(nextElection)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_decision"));
            return;
        }
        profile.putInt("campaignChoices", selection);
        profile.putBoolean("campaignPending", false);
        profile.putString("campaignFor", nextElection.toString());
        player.sendSystemMessage(Component.translatable("message.elections_mod.campaign_saved"));
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        syncPlayerParty(player.getUUID(), profile);
        playerProfiles.put(player.getUUID(), profile.copy());
        setDirty();
        sync(player.getServer());
    }

    public void openNewsJournal(ServerPlayer player) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        boolean notifications = profile == null || !profile.contains("newsNotifications")
                || profile.getBoolean("newsNotifications");
        ModNetwork.sendToPlayer(player, new ModNetwork.OpenNewsS2CPacket(newsJournal(profile), notifications));
    }

    private CompoundTag newsJournal(CompoundTag profile) {
        CompoundTag result = new CompoundTag();
        ListTag entries = new ListTag();
        String viewerNation = profile == null ? "" : profile.getString("nation");
        for (CompoundTag source : politicalNews) {
            CompoundTag entry = source.copy();
            String originNation = entry.getString("originNation");
            if (originNation.isBlank()) originNation = politicalRosterNation;
            entry.putString("originNation", originNation);
            entry.putBoolean("foreignNews", !viewerNation.isBlank() && !originNation.isBlank()
                    && !viewerNation.equals(originNation));
            entries.add(entry);
        }
        result.put("entries", entries);
        result.putString("viewerNation", viewerNation);
        return result;
    }

    public void setNewsNotifications(ServerPlayer player, boolean enabled) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile)) return;
        profile.putBoolean("newsNotifications", enabled);
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        setDirty();
        ModNetwork.sendToPlayer(player, new ModNetwork.OpenNewsS2CPacket(newsJournal(profile), enabled));
    }

    public void openPublicityMenu(ServerPlayer player) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile)) return;
        ModNetwork.sendToPlayer(player, publicityMenuPacket(profile));
    }

    private ModNetwork.OpenPublicityS2CPacket publicityMenuPacket(CompoundTag profile) {
        boolean electionWindow = electionPublicityWindowOpen();
        return new ModNetwork.OpenPublicityS2CPacket(
                dailyPublicityAvailable(profile), electionPublicityAvailable(profile),
                true, electionWindow,
                daysUntilDailyPublicity(profile), daysUntilElectionPublicity(profile),
                Math.max(0, Math.min(100, profile.getInt("rating"))),
                promisesPublicityAvailable(profile), initiativesPublicityAvailable(profile),
                electionWindow, true,
                daysUntilPromises(profile), daysUntilInitiatives(profile));
    }

    public void setPublicityAction(ServerPlayer player, boolean campaign, int index) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile) || index < 0 || index >= PublicityData.size(campaign)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.publicity_unavailable"));
            return;
        }
        String category = PublicityData.category(campaign, index);
        boolean available = switch (category) {
            case "campaign" -> electionPublicityAvailable(profile);
            case "promises" -> promisesPublicityAvailable(profile);
            case "initiatives" -> initiativesPublicityAvailable(profile);
            default -> dailyPublicityAvailable(profile);
        };
        if (!available) {
            ModNetwork.sendToPlayer(player, publicityMenuPacket(profile));
            player.sendSystemMessage(Component.translatable("message.elections_mod.publicity_cooldown"));
            return;
        }

        PublicityData.Action action = PublicityData.get(campaign, index);
        int change = action.roll(new Random(player.getRandom().nextLong()));
        int newRating = Math.max(0, Math.min(100, rating(player.getUUID()) + change));
        profile.putInt("rating", newRating);
        String cooldownKey = switch (category) {
            case "campaign" -> "lastElectionPrDate";
            case "promises" -> "lastPromisePrDate";
            case "initiatives" -> "lastInitiativePrDate";
            default -> "lastDailyPrDate";
        };
        profile.putString(cooldownKey, date.toString());
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        syncPlayerParty(player.getUUID(), profile);
        playerProfiles.put(player.getUUID(), profile.copy());
        String publicityNewsKey = change > 0 ? "news.publicity." + category + ".positive"
                : change < 0 ? "news.publicity." + category + ".negative"
                : "news.publicity." + category + ".neutral";
        addPoliticalNewsFromNation(publicityNewsKey, profile.getString("name"),
                Integer.toString(Math.abs(change)), "", "", profile.getString("nation"));
        player.sendSystemMessage(Component.translatable("message.elections_mod.publicity_result", change, newRating));
        setDirty();
        sync(player.getServer());
        refreshPoliticalDirectory(player.getServer());
        ModNetwork.sendToPlayer(player, publicityMenuPacket(profile));
    }

    /** Promises and election PR open 60 days before the next executive or parliamentary ballot. */
    private long daysUntilNextElectionDate() {
        long days = Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(date, nextElection));
        if (parliamentaryCycleInitialized && nextParliamentaryElectionDate != null) {
            days = Math.min(days, Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(date, nextParliamentaryElectionDate)));
        }
        if (parliamentaryElectionPending && parliamentaryElectionDate != null) {
            days = Math.min(days, Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(date, parliamentaryElectionDate)));
        }
        return days;
    }

    private boolean electionPublicityWindowOpen() {
        boolean active = electionActive || secondRoundPending || parliamentaryElectionActive;
        return PublicityScheduleMath.electionWindowOpen(daysUntilNextElectionDate(), active);
    }

    private long daysUntilElectionWindowOpens() {
        boolean active = electionActive || secondRoundPending || parliamentaryElectionActive;
        return PublicityScheduleMath.daysUntilElectionWindow(daysUntilNextElectionDate(), active);
    }

    private boolean dailyPublicityAvailable(CompoundTag profile) {
        // Ordinary daily PR remains usable during the election period as well.
        // Its cooldown is independent from the election-only promises/campaign tabs.
        return PublicityScheduleMath.dailyPublicityAvailable(
                daysSince(profile.getString("lastDailyPrDate")));
    }

    private boolean electionPublicityAvailable(CompoundTag profile) {
        return electionPublicityWindowOpen() && PublicityScheduleMath.cooldownExpired(
                daysSince(profile.getString("lastElectionPrDate")), PublicityScheduleMath.CAMPAIGN_COOLDOWN_DAYS);
    }

    private boolean promisesPublicityAvailable(CompoundTag profile) {
        return electionPublicityWindowOpen() && PublicityScheduleMath.cooldownExpired(
                daysSince(profile.getString("lastPromisePrDate")), PublicityScheduleMath.PROMISE_COOLDOWN_DAYS);
    }

    private boolean initiativesPublicityAvailable(CompoundTag profile) {
        return PublicityScheduleMath.cooldownExpired(
                daysSince(profile.getString("lastInitiativePrDate")), PublicityScheduleMath.INITIATIVE_COOLDOWN_DAYS);
    }

    private long daysUntilDailyPublicity(CompoundTag profile) {
        return PublicityScheduleMath.daysUntilDailyPublicity(
                daysSince(profile.getString("lastDailyPrDate")));
    }

    private long daysUntilElectionPublicity(CompoundTag profile) {
        if (!electionPublicityWindowOpen()) return daysUntilElectionWindowOpens();
        return PublicityScheduleMath.cooldownRemaining(
                daysSince(profile.getString("lastElectionPrDate")), PublicityScheduleMath.CAMPAIGN_COOLDOWN_DAYS);
    }

    private long daysUntilPromises(CompoundTag profile) {
        if (!electionPublicityWindowOpen()) return daysUntilElectionWindowOpens();
        return PublicityScheduleMath.cooldownRemaining(
                daysSince(profile.getString("lastPromisePrDate")), PublicityScheduleMath.PROMISE_COOLDOWN_DAYS);
    }

    private long daysUntilInitiatives(CompoundTag profile) {
        return PublicityScheduleMath.cooldownRemaining(
                daysSince(profile.getString("lastInitiativePrDate")), PublicityScheduleMath.INITIATIVE_COOLDOWN_DAYS);
    }

    private long daysSince(String savedDate) {
        if (savedDate == null || savedDate.isBlank()) return Long.MAX_VALUE;
        try {
            return Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(savedDate), date));
        } catch (RuntimeException exception) {
            return Long.MAX_VALUE;
        }
    }

    public void resolveElectionChallenge(ServerPlayer player, boolean accept) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile) || !profile.getBoolean("electionChallengePending")) return;
        profile.putBoolean("electionChallengePending", false);
        if (!accept) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.challenge_declined"));
        } else if (player.getRandom().nextDouble() < 0.002) {
            String partyId = profile.getString("party");
            setCurrentRulingParty(partyId);
            officeHolderUuid = player.getUUID().toString();
            playerHoldsOffice = true;
            player.sendSystemMessage(Component.translatable("message.elections_mod.challenge_success"));
            broadcastToNation(player.getServer(), Component.translatable(
                    "message.elections_mod.challenge_result_reversed", Component.literal(profile.getString("name")))
                    .withStyle(ChatFormatting.GOLD), false);
            addPoliticalNews("news.politics.challenge_success", profile.getString("name"), "");
        } else {
            player.sendSystemMessage(Component.translatable("message.elections_mod.challenge_failed"));
            addPoliticalNews("news.politics.challenge_failed", profile.getString("name"), "");
        }
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        setDirty();
        sync(player.getServer());
        refreshPoliticalDirectory(player.getServer());
    }

    private void offerLandslideChallenge(Candidate winner, MinecraftServer server) {
        if (!secondRound || winner == null || winner.support() < 0.42) return;
        for (Candidate candidate : candidates) {
            if (!candidate.player() || candidate.playerUuid().isBlank()
                    || candidate.id().equals(winner.id()) || candidate.support() > 0.36) continue;
            try {
                UUID playerId = UUID.fromString(candidate.playerUuid());
                CompoundTag profile = playerProfiles.get(playerId);
                if (profile == null || profile.getBoolean("electionChallengePending")) continue;
                profile.putBoolean("electionChallengePending", true);
                profile.putString("electionChallengeWinner", winner.name());
                profile.putInt("electionChallengeWinnerSupport", (int)Math.round(winner.support() * 100));
                profile.putInt("electionChallengePlayerSupport", (int)Math.round(candidate.support() * 100));
                ServerPlayer online = server.getPlayerList().getPlayer(playerId);
                if (online != null) ModNetwork.sendToPlayer(online, new ModNetwork.OpenElectionChallengeS2CPacket(
                        winner.name(), (int)Math.round(winner.support() * 100),
                        (int)Math.round(candidate.support() * 100)));
                setDirty();
            } catch (IllegalArgumentException exception) {
                LOGGER.warn("Invalid player UUID while offering election challenge: {}", candidate.playerUuid());
            }
        }
    }

    public boolean hasPlayerProfile(UUID playerId) {
        return playerProfiles.containsKey(playerId);
    }

    public void setPlayerProfile(UUID playerId, CompoundTag profile) {
        setPlayerProfile(playerId, profile, false);
    }

    public void setPlayerProfile(UUID playerId, CompoundTag profile, boolean newLife) {
        if (!profile.contains("birthdayDay") || !profile.contains("birthdayMonth")
                || !BirthdayCalendar.isValidDayMonth(profile.getInt("birthdayDay"), profile.getInt("birthdayMonth"))) {
            LocalDate legacyBirthday = isValidDate(profile.getString("nextBirthday"))
                    ? LocalDate.parse(profile.getString("nextBirthday")) : date.plusYears(1);
            profile.putInt("birthdayDay", legacyBirthday.getDayOfMonth());
            profile.putInt("birthdayMonth", legacyBirthday.getMonthValue());
        }
        profile.putString("nextBirthday", BirthdayCalendar.nextBirthday(date,
                profile.getInt("birthdayDay"), profile.getInt("birthdayMonth")).toString());
        if (!profile.contains("retirementAge")) profile.putInt("retirementAge", 68 + new Random().nextInt(10));
        if (!profile.contains("rating")) profile.putInt("rating", 50);
        if (!profile.contains("parliamentSeats")) {
            profile.putInt("parliamentSeats", NationElectionData.forNation(parseNation(profile.getString("nation"))).parliamentSeats());
        }
        profile.putInt("parliamentSeats", Math.max(40, Math.min(650, profile.getInt("parliamentSeats"))));
        if (!profile.contains("debateNextInviteDate") || newLife) {
            profile.putString("debateNextInviteDate", date.plusYears(2).toString());
            profile.putBoolean("debatePending", false);
            profile.putBoolean("debateActive", false);
            profile.putInt("debateTicks", 0);
            profile.putInt("debateRound", 0);
            profile.putInt("debateScore", 0);
            profile.putInt("debateAnsweredMask", 0);
            profile.putInt("debateStep", 0);
            profile.putInt("debateTopicClosedRound", -1);
            profile.putString("debateOpponentName", "");
            profile.putString("debateOpponentParty", "");
            profile.putString("debateOpponentTwoName", "");
            profile.putString("debateOpponentTwoParty", "");
            profile.putBoolean("debatePlayerInitiated", false);
            profile.putString("debateLastBotReplyKey", "");
            profile.putString("debateResult", "");
        }
        if (!profile.contains("newsNotifications")) profile.putBoolean("newsNotifications", true);

        PoliticalData.Nation profileNation = parseNation(profile.getString("nation"));
        PoliticalData.Gender profileGender = profile.getBoolean("female") ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
        String portraitId = profile.getString("portrait");
        boolean playerSkin = portraitId.equals("player_skin") || portraitId.equals("player_skin:" + playerId);
        if (!playerSkin && !PortraitData.isAllowed(profileNation, profileGender, profile.getInt("age"), portraitId)) {
            profile.putString("portrait", PortraitData.fallback(profileNation, profile.getBoolean("female"), profile.getInt("age")));
        }

        if (newLife && playerProfiles.containsKey(playerId)) {
            resetPreviousLife(playerId);
            profile.remove("lastDailyPrDate");
            profile.remove("lastElectionPrDate");
        }

        boolean requestedNpcs = !profile.contains("npcsEnabled") || profile.getBoolean("npcsEnabled");
        boolean isNewCountryMember = !playerProfiles.containsKey(playerId);
        if (!npcSettingInitialized && politicalParties.isEmpty()) {
            npcsEnabled = requestedNpcs;
            npcSettingInitialized = true;
        } else if ((isNewCountryMember || newLife) && requestedNpcs != npcsEnabled) {
            applyNpcMode(requestedNpcs, net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer(),
                    new Random(playerId.getLeastSignificantBits() ^ date.toEpochDay()));
        }
        // NPC availability and simulated electorate are country-level settings shared by that country's players.
        profile.putBoolean("npcsEnabled", npcsEnabled);
        boolean requestedAiVotes = !profile.contains("aiVotesEnabled") || profile.getBoolean("aiVotesEnabled");
        if (!aiVotesSettingInitialized && politicalParties.isEmpty()) {
            aiVotesEnabled = requestedAiVotes;
            aiVotesSettingInitialized = true;
        } else if ((isNewCountryMember || newLife) && requestedAiVotes != aiVotesEnabled) {
            aiVotesEnabled = requestedAiVotes;
        }
        profile.putBoolean("aiVotesEnabled", aiVotesEnabled);
        playerProfiles.put(playerId, profile.copy());

        if (politicalParties.isEmpty() || !politicalRosterNation.equals(profile.getString("nation"))) {
            generatePoliticalRoster(playerId, profile, new Random());
        } else {
            registerPlayerParty(playerId, profile, new Random());
            syncPlayerParty(playerId, profile);
        }
        setDirty();
    }

    /** Remove a profile and its candidate registration when the player moves to a different country. */
    public void removePlayerProfileForCountryMove(UUID playerId) {
        CompoundTag oldProfile = playerProfiles.remove(playerId);
        registeredCandidates.remove(playerId);
        electionParticipants.remove(playerId);
        playerVotes.remove(playerId);
        latestExecutiveElectionParticipants.remove(playerId);
        candidates.removeIf(candidate -> candidate.playerUuid().equals(playerId.toString()));
        if (oldProfile != null) {
            String oldPartyId = oldProfile.getString("party");
            politicalParties.removeIf(party -> party.getBoolean("playerParty")
                    && party.getString("ownerUuid").equals(playerId.toString()));
            parliamentaryResults.removeIf(result -> result.getString("id").equals(oldPartyId));
            presidentialCandidateHistory.removeIf(entry ->
                    entry.getString("playerUuid").equals(playerId.toString())
                            || (entry.getBoolean("player") && entry.getString("candidateId").equals(playerId.toString())));
            if (oldPartyId.equals(currentRulingPartyId)) {
                currentRulingPartyId = politicalParties.stream()
                        .max(Comparator.comparingInt(party -> party.getInt("rating")))
                        .map(party -> party.getString("id")).orElse("");
            }
        }
        // When the last player leaves this country, reset its political life.
        // A later player who starts a new life there receives a fresh set of parties and leaders.
        if (playerProfiles.values().stream().noneMatch(profile -> profile.getBoolean("complete"))) {
            resetPreviousLife(playerId);
        } else {
            setDirty();
        }
    }

    private void resetPreviousLife(UUID playerId) {
        CompoundTag oldProfile = playerProfiles.remove(playerId);
        registeredCandidates.remove(playerId);
        electionParticipants.remove(playerId);
        playerVotes.remove(playerId);
        candidates.removeIf(candidate -> candidate.playerUuid().equals(playerId.toString()));
        latestExecutiveElectionParticipants.remove(playerId);
        if (oldProfile != null) {
            String oldPartyId = oldProfile.getString("party");
            politicalParties.removeIf(party -> party.getBoolean("playerParty")
                    && party.getString("ownerUuid").equals(playerId.toString()));
            parliamentaryResults.removeIf(result -> result.getString("id").equals(oldPartyId));
            presidentialCandidateHistory.removeIf(entry ->
                    entry.getString("playerUuid").equals(playerId.toString())
                            || (entry.getBoolean("player") && entry.getString("candidateId").equals(playerId.toString())));
            if (oldPartyId.equals(currentRulingPartyId)) {
                currentRulingPartyId = politicalParties.stream()
                        .max(Comparator.comparingInt(party -> party.getInt("rating")))
                        .map(party -> party.getString("id")).orElse("");
            }
        }

        // If other players remain in this country, keep their political timeline intact.
        // Only reset the country's political roster when this was its last active profile.
        boolean otherProfilesRemain = playerProfiles.values().stream().anyMatch(profile -> profile.getBoolean("complete"));
        if (otherProfilesRemain) {
            if (officeHolderUuid.equals(playerId.toString())) {
                playerHoldsOffice = false;
                officeHolderUuid = "";
            }
            setDirty();
            return;
        }

        electionActive = false;
        secondRoundPending = false;
        secondRoundDate = date;
        secondRound = false;
        hasElectionCompleted = false;
        electionInvitationIssued = false;
        electionInviteTicks = 0;
        electionTicks = 0;
        registeredCandidates.clear();
        electionParticipants.clear();
        playerVotes.clear();
        electionStartDate = date;
        candidates.clear();
        botLeaders.clear();
        politicalParties.clear();
        politicalRosterNation = "";
        politicalGenerationId = "";
        nextPartyFormationCheckDate = date.plusYears(10);
        currentRulingPartyId = "";
        politicalNews.clear();
        newsNotificationCountDate = date.toString();
        newsNotificationCount = 0;
        nextInternationalNewsDate = date.plusDays(45);
        latestExecutiveResultDate = "";
        latestExecutiveResultWinner = "";
        latestExecutiveResultOffice = "president";
        latestExecutiveResultSupport = 0;
        latestExecutiveElectionParticipants.clear();
        resetReferendumState();
        resetAutonomyElectionState();
        independentRegions.clear();
        macedoniaWarPending = false;
        macedoniaWarHasStarted = false;
        macedoniaWarDate = date;
        macedoniaWarEndDate = date;
        macedoniaWarResolved = false;
        postWarOutcomeKnown = false;
        postWarOccupied = false;
        postWarPoliticianEligible = false;
        postWarPoliticianFormed = false;
        postWarElectionDate = date;
        postWarFormationDate = date;
        playerHoldsOffice = false;
        officeHolderUuid = "";
        officeRole = "president";
        inaugurationPending = false;
        inaugurationDate = date;
        presidentElectUuid = "";
        presidentElectName = "";
        presidentElectPartyId = "";
        presidentElectRole = "president";
        nextElection = date.plusYears(leadershipTermYears());
        parliamentaryElectionPending = false;
        parliamentaryElectionActive = false;
        parliamentaryElectionTicks = 0;
        parliamentaryElectionDate = date;
        nextParliamentaryElectionDate = date.plusYears(4);
        parliamentaryCycleInitialized = false;
        parliamentaryResults.clear();
        presidentialCandidateHistory.clear();
        latestPresidentialDate = "";
        latestPresidentialNextDate = "";
        latestPresidentialWinner = "";
        latestPresidentialWinnerParty = "";
        latestPresidentialOpposition = "";
        latestPresidentialOppositionParty = "";
        latestPresidentialWinnerSupport = 0;
        latestPresidentialOppositionSupport = 0;
        latestParliamentaryDate = "";
        latestParliamentaryNextDate = "";
        parliamentaryResults.clear();
        presidentialCandidateHistory.clear();
        latestPresidentialDate = "";
        latestPresidentialNextDate = "";
        latestPresidentialWinner = "";
        latestPresidentialWinnerParty = "";
        latestPresidentialOpposition = "";
        latestPresidentialOppositionParty = "";
        latestPresidentialWinnerSupport = 0;
        latestPresidentialOppositionSupport = 0;
        latestParliamentaryDate = "";
        latestParliamentaryNextDate = "";
        npcSettingInitialized = false;
        npcsEnabled = true;
        aiVotesSettingInitialized = false;
        aiVotesEnabled = true;
        setDirty();
    }

    private NationElectionData.Profile currentElectionProfile() {
        PoliticalData.Nation nation = parseNationId(politicalRosterNation);
        if (nation == null) {
            LOGGER.warn("Missing or invalid political roster nation '{}'; using Russia as a legacy profile fallback",
                    politicalRosterNation);
            nation = PoliticalData.Nation.RUSSIA;
        }
        return NationElectionData.forNation(nation);
    }

    private int leadershipTermYears() { return currentElectionProfile().leadershipTermYears(); }
    private int parliamentTermYears() { return currentElectionProfile().parliamentTermYears(); }

    private void generatePoliticalRoster(UUID playerId, CompoundTag playerProfile, Random random) {
        politicalParties.clear();
        botLeaders.clear();
        politicalRosterNation = playerProfile.getString("nation");
        politicalGenerationId = UUID.randomUUID().toString();
        nextPartyFormationCheckDate = date.plusYears(10 + random.nextInt(4));
        PoliticalData.Nation nation = parseNationId(playerProfile.getString("nation"));
        if (nation == null) {
            LOGGER.error("Refusing to generate a political roster for invalid country ID '{}'",
                    playerProfile.getString("nation"));
            politicalRosterNation = "";
            return;
        }
        politicalRosterNation = nation.name();

        NationElectionData.Profile electionProfile = NationElectionData.forNation(nation);
        targetPartyCount = nation == PoliticalData.Nation.USA ? 2
                : Math.max(2, Math.min(20, playerProfile.contains("targetPartyCount")
                    ? playerProfile.getInt("targetPartyCount") : 8));
        signaturesRequired = !playerProfile.contains("signaturesRequired") || playerProfile.getBoolean("signaturesRequired");
        nextElection = date;
        electionInvitationIssued = true;
        electionInviteTicks = ELECTION_REGISTRATION_TICKS;
        parliamentSeatCount = Math.max(40, Math.min(650,
                playerProfile.contains("parliamentSeats") ? playerProfile.getInt("parliamentSeats") : electionProfile.parliamentSeats()));
        nextParliamentaryElectionDate = date.plusYears(electionProfile.parliamentTermYears());
        parliamentaryCycleInitialized = false;

        npcSettingInitialized = true;
        npcsEnabled = !playerProfile.contains("npcsEnabled") || playerProfile.getBoolean("npcsEnabled");
        playerProfile.putBoolean("npcsEnabled", npcsEnabled);
        aiVotesEnabled = !playerProfile.contains("aiVotesEnabled") || playerProfile.getBoolean("aiVotesEnabled");
        aiVotesSettingInitialized = true;
        playerProfile.putBoolean("aiVotesEnabled", aiVotesEnabled);
        registerPlayerParty(playerId, playerProfile, random);
        Set<String> rosterPortraits = new LinkedHashSet<>();
        for (CompoundTag existingParty : politicalParties) {
            addPartyPortraitsToSet(existingParty, rosterPortraits);
        }

        if (npcsEnabled && nation == PoliticalData.Nation.USA) {
            String humanIdeology = playerProfile.getString("ideology");
            String opposingIdeology = humanIdeology.startsWith("democrat")
                    ? "republican_conservative" : "democrat_moderate";
            createNpcPartyWithoutBroadcast(random, opposingIdeology, rosterPortraits);
        } else if (npcsEnabled) {
            List<String> ideologies = PoliticalData.electionIdeologies(nation);
            List<String> usedPartyIds = new ArrayList<>();
            List<String> rosterIdeologies = new ArrayList<>();
            rosterIdeologies.add(playerProfile.getString("ideology"));
            for (int i = 0; i < Math.max(1, targetPartyCount - 1); i++) {
                boolean dpa = nation == PoliticalData.Nation.MACEDONIA && i == 6;
                String ideology = dpa ? "albanian_nationalism"
                        : chooseBalancedIdeology(ideologies, rosterIdeologies, random);
                rosterIdeologies.add(ideology);
                String partyId = dpa ? "party.elections_mod.macedonian_dpa" : PoliticalData.randomParty(ideology, random);
                int retries = 0;
                while (usedPartyIds.contains(partyId) && retries++ < 30) partyId = PoliticalData.randomParty(ideology, random);
                usedPartyIds.add(partyId);
                PoliticalData.Gender gender = dpa ? PoliticalData.Gender.MALE
                        : PoliticalDemographics.randomPoliticianGender(random);
                String leaderName = dpa ? "Menduh Thaçi" : PoliticalData.randomName(nation, gender, random);
                int playerAge = Math.max(18, Math.min(100, playerProfile.getInt("age")));
                int youngerBotsNeeded = Math.max(0, targetPartyCount / 2 - (playerAge <= 48 ? 1 : 0));
                boolean underFortyNine = i < youngerBotsNeeded;
                int age = underFortyNine ? 33 + random.nextInt(16) : 49 + random.nextInt(16);
                String portrait = PortraitData.randomUnique(nation, gender, age, random, rosterPortraits);
                CompoundTag party = createPartyRecord(partyId, ideology, leaderName,
                        gender == PoliticalData.Gender.FEMALE, age, false, portrait, random, nation, rosterPortraits);
                party.putInt("parliamentColor", firstAvailablePartyColor());
                party.putInt("rating", i >= 5 ? 5 + random.nextInt(16) : 18 + random.nextInt(65));
                int relation = ideology.equals(playerProfile.getString("ideology"))
                        ? 25 + random.nextInt(56) : -55 + random.nextInt(91);
                party.putInt("relation", Math.max(-100, Math.min(100, relation)));
                boolean opposition = random.nextInt(100) < 58;
                party.putBoolean("opposition", opposition);
                party.putString("oppositionTarget", opposition ? currentRulingPartyId : "");
                party.putBoolean("parliamentColorLocked", true);
                politicalParties.add(party);

                CompoundTag botLeader = new CompoundTag();
                botLeader.putUUID("id", UUID.randomUUID());
                botLeader.putString("nation", nation.name());
                botLeader.putString("ideology", ideology);
                botLeader.putString("party", partyId);
                botLeader.putString("name", leaderName);
                botLeader.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
                botLeader.putInt("age", age);
                botLeader.putString("portrait", portrait);
                botLeader.putInt("retirementAge", 68 + random.nextInt(10));
                botLeader.putString("nextBirthday", date.plusYears(1).toString());
                botLeaders.add(botLeader);
            }
        }

        currentRulingPartyId = politicalParties.stream()
                .filter(party -> !party.getBoolean("playerParty"))
                .max(Comparator.comparingInt(party -> party.getInt("rating")))
                .map(party -> party.getString("id"))
                .orElseGet(() -> politicalParties.isEmpty() ? "" : politicalParties.get(0).getString("id"));
        CompoundTag initialIncumbent = findParty(currentRulingPartyId);
        initialPresidentName = initialIncumbent == null ? "" : initialIncumbent.getString("leader");
        initialPresidentPartyId = currentRulingPartyId;
        for (CompoundTag party : politicalParties) {
            if (party.getBoolean("opposition") && !party.getString("id").equals(currentRulingPartyId)) {
                party.putString("oppositionTarget", currentRulingPartyId);
            } else if (!party.getString("id").equals(currentRulingPartyId)) {
                party.putString("oppositionTarget", "");
            }
        }
        politicalNews.clear();
        newsNotificationCountDate = date.toString();
        newsNotificationCount = 0;
        nextInternationalNewsDate = date.plusDays(30 + random.nextInt(31));
        addPoliticalNews("news.politics.initial_president", initialPresidentName, initialPresidentPartyId);
        boolean electionsImmediately = !playerProfile.contains("electionsImmediately") || playerProfile.getBoolean("electionsImmediately");
        if (electionsImmediately) {
            nextElection = date;
            electionInvitationIssued = true;
            electionInviteTicks = ELECTION_REGISTRATION_TICKS;
            registeredCandidates.add(playerId);
            electionParticipants.add(playerId);
        } else {
            nextElection = date.plusYears(electionProfile.leadershipTermYears());
            // Do not let the start-up tick interpret an empty registration window as an expired election.
            // The normal cycle will open registration ten seconds before this future date.
            electionInvitationIssued = false;
            electionInviteTicks = 0;
            latestPresidentialDate = date.toString();
            latestPresidentialNextDate = nextElection.toString();
            latestPresidentialWinner = initialPresidentName;
            latestPresidentialWinnerParty = initialPresidentPartyId;
            CompoundTag initialWinnerParty = findParty(initialPresidentPartyId);
            latestPresidentialWinnerSupport = initialWinnerParty == null ? 0 : initialWinnerParty.getInt("rating");
            addPoliticalNews("news.politics.initial_election_result", initialPresidentName, initialPresidentPartyId);
        }
        addPoliticalNews("news.politics.government_announcement", currentRulingPartyId, "");
        addPoliticalNews("news.world.diplomacy", "", "");
        schedulePotentialReferendum(nation, random);
        initializeAutonomyElection(nation);
        setDirty();
    }

    private void applyNpcMode(boolean enabled, MinecraftServer server, Random random) {
        if (npcsEnabled == enabled) return;
        npcsEnabled = enabled;
        npcSettingInitialized = true;
        if (!enabled) {
            Set<String> removedPartyIds = new LinkedHashSet<>();
            for (CompoundTag party : politicalParties) {
                if (!party.getBoolean("playerParty")) removedPartyIds.add(party.getString("id"));
            }
            politicalParties.removeIf(party -> !party.getBoolean("playerParty"));
            botLeaders.clear();
            postWarPoliticianFormed = false;
            candidates.removeIf(candidate -> !candidate.player());
            parliamentaryResults.removeIf(result -> removedPartyIds.contains(result.getString("id")));
            if (removedPartyIds.contains(currentRulingPartyId)) {
                currentRulingPartyId = politicalParties.stream().findFirst()
                        .map(party -> party.getString("id")).orElse("");
            }
            for (CompoundTag party : politicalParties) {
                party.putBoolean("opposition", !party.getString("id").equals(currentRulingPartyId));
                party.putString("oppositionTarget", party.getBoolean("opposition") ? currentRulingPartyId : "");
            }
            addPoliticalNews("news.politics.npc_parties_disabled", "", "");
        } else if (politicalRosterNation != null && !politicalRosterNation.isBlank()) {
            // Re-enable by creating an NPC roster without touching player-owned parties.
            if (PoliticalData.Nation.USA.name().equals(politicalRosterNation)) {
                CompoundTag playerParty = politicalParties.stream().filter(p -> p.getBoolean("playerParty")).findFirst().orElse(null);
                String humanIdeology = playerParty == null ? "" : playerParty.getString("ideology");
                String opposingIdeology = humanIdeology.startsWith("democrat") ? "republican_conservative" : "democrat_moderate";
                createNpcPartyWithoutBroadcast(random, opposingIdeology);
            } else {
                for (int i = 0; i < Math.max(1, targetPartyCount - 1); i++) {
                    if (server != null) createNewPoliticalParty(server, random);
                    else createNpcPartyWithoutBroadcast(random);
                }
            }
            CompoundTag incumbent = politicalParties.stream().filter(party -> !party.getBoolean("playerParty"))
                    .max(Comparator.comparingInt(party -> party.getInt("rating"))).orElse(null);
            if (incumbent != null) setCurrentRulingParty(incumbent.getString("id"));
            addPoliticalNews("news.politics.npc_parties_enabled", "", "");
            processPostWarPolitician(server);
        }
        setDirty();
        if (server != null) {
            sync(server);
            refreshPoliticalDirectory(server);
        }
    }

    private String chooseBalancedIdeology(List<String> ideologies, List<String> chosen, Random random) {
        if (ideologies == null || ideologies.isEmpty()) return "centrism";
        Map<String, Integer> familyCounts = new HashMap<>();
        for (String ideology : chosen) familyCounts.merge(ideologyFamily(ideology), 1, Integer::sum);
        int familyLimit = Math.max(2, (targetPartyCount + 3) / 4);
        List<String> candidates = ideologies.stream()
                .filter(ideology -> !chosen.contains(ideology))
                .filter(ideology -> familyCounts.getOrDefault(ideologyFamily(ideology), 0) < familyLimit)
                .toList();
        if (candidates.isEmpty()) candidates = ideologies.stream().filter(ideology -> !chosen.contains(ideology)).toList();
        if (candidates.isEmpty()) candidates = ideologies;
        int leastRepresented = candidates.stream().mapToInt(ideology ->
                familyCounts.getOrDefault(ideologyFamily(ideology), 0)).min().orElse(0);
        List<String> balanced = candidates.stream().filter(ideology ->
                familyCounts.getOrDefault(ideologyFamily(ideology), 0) == leastRepresented).toList();
        return balanced.get(random.nextInt(balanced.size()));
    }

    private String ideologyFamily(String ideology) {
        String value = ideology == null ? "" : ideology.toLowerCase(java.util.Locale.ROOT);
        if (value.contains("commun") || value.contains("social") || value.contains("left")
                || value.contains("green") || value.contains("labour")) return "left";
        if (value.contains("conserv") || value.contains("right") || value.contains("national")
                || value.contains("christian") || value.contains("religious") || value.contains("monarch")) return "right";
        if (value.contains("liberal") || value.contains("democrat") || value.contains("progress")) return "liberal";
        if (value.contains("centr") || value.contains("moderate")) return "center";
        return "other";
    }

    private void createNpcPartyWithoutBroadcast(Random random) {
        createNpcPartyWithoutBroadcast(random, null);
    }

    private void createNpcPartyWithoutBroadcast(Random random, String fixedIdeology) {
        Set<String> usedPortraits = collectUsedPortraits();
        createNpcPartyWithoutBroadcast(random, fixedIdeology, usedPortraits);
    }

    private void createNpcPartyWithoutBroadcast(Random random, String fixedIdeology, Set<String> usedPortraits) {
        PoliticalData.Nation nation = parseNation(politicalRosterNation);
        List<String> ideologies = PoliticalData.electionIdeologies(nation);
        if (ideologies.isEmpty()) return;
        String ideology = fixedIdeology == null ? ideologies.get(random.nextInt(ideologies.size())) : fixedIdeology;
        if (!ideologies.contains(ideology)) return;
        PoliticalData.Gender gender = PoliticalDemographics.randomPoliticianGender(random);
        String founder = PoliticalData.randomName(nation, gender, random);
        int age;
        if (nation == PoliticalData.Nation.USA) {
            CompoundTag existingUsLeader = botLeaders.stream()
                    .filter(leader -> nation.name().equals(leader.getString("nation")))
                    .findFirst().orElse(null);
            boolean chooseYounger;
            if (existingUsLeader != null) {
                chooseYounger = existingUsLeader.getInt("age") > 48;
            } else {
                CompoundTag humanProfile = playerProfiles.values().stream()
                        .filter(saved -> saved.getBoolean("complete") && nation.name().equals(saved.getString("nation")))
                        .findFirst().orElse(new CompoundTag());
                chooseYounger = humanProfile.getInt("age") > 48;
            }
            age = chooseYounger ? 33 + random.nextInt(16) : 49 + random.nextInt(16);
        } else {
            age = 33 + random.nextInt(32);
        }
        String portrait = PortraitData.randomUnique(nation, gender, age, random, usedPortraits);
        String id = "dynamic_party:" + UUID.randomUUID();
        CompoundTag party = createPartyRecord(id, ideology, founder, gender == PoliticalData.Gender.FEMALE,
                age, false, portrait, random, nation, usedPortraits);
        party.putString("founder", founder);
        if (nation == PoliticalData.Nation.USA && ideology.startsWith("democrat")) {
            party.putString("customNameKey", "party.elections_mod.us_democratic");
        } else if (nation == PoliticalData.Nation.USA && ideology.startsWith("republican")) {
            party.putString("customNameKey", "party.elections_mod.us_republican");
        } else {
            party.putString("customNameKey", "party_formation.elections_mod.name." + random.nextInt(8));
        }
        party.putInt("rating", nation == PoliticalData.Nation.USA
                ? 38 + random.nextInt(25) : 12 + random.nextInt(24));
        party.putInt("parliamentColor", nation == PoliticalData.Nation.USA
                ? (ideology.startsWith("republican") ? 1 : 0) : firstAvailablePartyColor());
        party.putBoolean("opposition", true);
        party.putString("oppositionTarget", currentRulingPartyId);
        party.putBoolean("parliamentColorLocked", true);
        politicalParties.add(party);
        CompoundTag leader = new CompoundTag();
        leader.putUUID("id", UUID.randomUUID());
        leader.putString("nation", nation.name());
        leader.putString("ideology", ideology);
        leader.putString("party", id);
        leader.putString("name", founder);
        leader.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
        leader.putInt("age", age);
        leader.putString("portrait", portrait);
        leader.putInt("retirementAge", 68 + random.nextInt(10));
        leader.putString("nextBirthday", date.plusYears(1).toString());
        botLeaders.add(leader);
    }

    private CompoundTag createPartyRecord(String partyId, String ideology, String leaderName, boolean leaderFemale,
                                          int leaderAge, boolean playerParty, String leaderPortrait,
                                          Random random, PoliticalData.Nation nation) {
        return createPartyRecord(partyId, ideology, leaderName, leaderFemale, leaderAge, playerParty,
                leaderPortrait, random, nation, collectUsedPortraits());
    }

    private CompoundTag createPartyRecord(String partyId, String ideology, String leaderName, boolean leaderFemale,
                                          int leaderAge, boolean playerParty, String leaderPortrait,
                                          Random random, PoliticalData.Nation nation, Set<String> usedPortraits) {
        CompoundTag party = new CompoundTag();
        if (leaderPortrait != null && !leaderPortrait.isBlank()) usedPortraits.add(leaderPortrait);
        party.putString("id", partyId);
        party.putString("coalitionId", "");
        party.putString("ideology", ideology);
        party.putString("leader", leaderName);
        party.putBoolean("leaderFemale", leaderFemale);
        party.putInt("leaderAge", leaderAge);
        party.putString("leaderPortrait", leaderPortrait);
        party.putBoolean("playerParty", playerParty);
        party.putBoolean("parliamentColorLocked", true);
        PoliticalData.Gender deputyGender = PoliticalDemographics.randomPoliticianGender(random);
        party.putString("deputy", PoliticalData.randomName(nation, deputyGender, random));
        party.putBoolean("deputyFemale", deputyGender == PoliticalData.Gender.FEMALE);
        party.putInt("deputyAge", 32 + random.nextInt(26));
        party.putString("deputyPortrait", PortraitData.randomUnique(nation, deputyGender,
                party.getInt("deputyAge"), random, usedPortraits));
        ListTag successors = new ListTag();
        ListTag successorPortraits = new ListTag();
        for (int i = 0; i < 2; i++) {
            PoliticalData.Gender successorGender = PoliticalDemographics.randomPoliticianGender(random);
            int successorAge = 33 + random.nextInt(32);
            successors.add(net.minecraft.nbt.StringTag.valueOf(PoliticalData.randomName(nation, successorGender, random)));
            successorPortraits.add(net.minecraft.nbt.StringTag.valueOf(PortraitData.randomUnique(
                    nation, successorGender, successorAge, random, usedPortraits)));
        }
        party.put("successors", successors);
        party.put("successorPortraits", successorPortraits);
        return party;
    }

    private Set<String> collectUsedPortraits() {
        Set<String> portraits = new LinkedHashSet<>();
        for (CompoundTag party : politicalParties) addPartyPortraitsToSet(party, portraits);
        return portraits;
    }

    private void addPartyPortraitsToSet(CompoundTag party, Set<String> portraits) {
        for (String key : new String[]{"leaderPortrait", "deputyPortrait"}) {
            String value = party.getString(key);
            if (!value.isBlank()) portraits.add(value);
        }
        ListTag successors = party.getList("successorPortraits", 8);
        for (int i = 0; i < successors.size(); i++) {
            String value = successors.getString(i);
            if (!value.isBlank()) portraits.add(value);
        }
    }

    /** Returns an unused persistent palette slot for the next generated party. */
    private int firstAvailablePartyColor() {
        Set<Integer> used = new LinkedHashSet<>();
        for (CompoundTag party : politicalParties) {
            used.add(Math.floorMod(party.getInt("parliamentColor"), ParliamentColors.size()));
        }
        for (int color = 0; color < ParliamentColors.size(); color++) {
            if (!used.contains(color)) return color;
        }
        // The configured party limit is 20 and the palette has 24 entries.
        // This fallback only applies to legacy worlds that already exceed that limit.
        return Math.floorMod(politicalParties.size(), ParliamentColors.size());
    }

    private void registerPlayerParty(UUID playerId, CompoundTag profile, Random random) {
        String owner = playerId.toString();
        CompoundTag existing = politicalParties.stream()
                .filter(party -> party.getBoolean("playerParty") && party.getString("ownerUuid").equals(owner))
                .findFirst().orElse(null);
        if (existing != null) {
            profile.putString("party", existing.getString("id"));
            syncPlayerParty(playerId, profile);
            return;
        }

        String requestedId = profile.getString("party");
        if (requestedId.isBlank()) requestedId = PoliticalData.randomParty(profile.getString("ideology"), random);
        final String baseId = requestedId;
        boolean collision = politicalParties.stream().anyMatch(party -> party.getString("id").equals(baseId));
        String partyId = collision ? baseId + "::" + playerId.toString().substring(0, 8) : baseId;
        profile.putString("party", partyId);

        PoliticalData.Nation nation = parseNation(profile.getString("nation"));
        CompoundTag party = createPartyRecord(partyId, profile.getString("ideology"), profile.getString("name"),
                profile.getBoolean("female"), profile.getInt("age"), true, profile.getString("portrait"), random, nation);
        party.putString("ownerUuid", owner);
        party.putString("displayName", profile.getString("partyDisplayName"));
        if (nation == PoliticalData.Nation.USA && profile.getString("party").startsWith("partyset:")) {
            party.putString("customNameKey", profile.getString("ideology").startsWith("republican")
                    ? "party.elections_mod.us_republican" : "party.elections_mod.us_democratic");
        }
        Set<Integer> usedColors = new LinkedHashSet<>();
        for (CompoundTag existingParty : politicalParties) {
            usedColors.add(Math.floorMod(existingParty.getInt("parliamentColor"), ParliamentColors.size()));
        }
        int color = 0;
        while (color < ParliamentColors.size() && usedColors.contains(color)) color++;
        int requestedColor = profile.contains("parliamentColor") ? profile.getInt("parliamentColor") : color;
        if (nation == PoliticalData.Nation.USA) requestedColor = profile.getString("ideology").startsWith("republican") ? 1 : 0;
        if (requestedColor < 0 || requestedColor >= ParliamentColors.size() || usedColors.contains(requestedColor)) {
            requestedColor = color < ParliamentColors.size() ? color : Math.floorMod(politicalParties.size(), ParliamentColors.size());
        }
        party.putInt("parliamentColor", requestedColor);
        party.putInt("rating", Math.max(0, Math.min(100, profile.getInt("rating"))));
        party.putInt("relation", 0);
        party.putBoolean("opposition", false);
        party.putString("oppositionTarget", "");
        party.putBoolean("parliamentColorLocked", true);
        politicalParties.add(party);
        playerProfiles.put(playerId, profile.copy());
        setDirty();
    }

    private void syncPlayerParty(UUID playerId, CompoundTag profile) {
        String owner = playerId.toString();
        String partyId = profile.getString("party");
        for (CompoundTag party : politicalParties) {
            boolean owned = party.getBoolean("playerParty") && party.getString("ownerUuid").equals(owner);
            if (!owned && (!party.getString("id").equals(partyId) || !party.getBoolean("playerParty"))) continue;
            party.putString("ownerUuid", owner);
            party.putString("leader", profile.getString("name"));
            party.putBoolean("leaderFemale", profile.getBoolean("female"));
            party.putInt("leaderAge", profile.getInt("age"));
            party.putString("leaderPortrait", profile.getString("portrait"));
            party.putInt("rating", Math.max(0, Math.min(100, profile.getInt("rating"))));
            party.putString("ideology", profile.getString("ideology"));
            party.putString("displayName", profile.getString("partyDisplayName"));
            setDirty();
            return;
        }
        registerPlayerParty(playerId, profile, new Random(playerId.getLeastSignificantBits()));
    }

    public void ensurePoliticalRoster(ServerPlayer player) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (profile == null || !profile.getBoolean("complete")) return;
        if (politicalParties.isEmpty() || !politicalRosterNation.equals(profile.getString("nation"))) {
            generatePoliticalRoster(player.getUUID(), profile, new Random(player.getRandom().nextLong()));
        } else {
            registerPlayerParty(player.getUUID(), profile, new Random(player.getRandom().nextLong()));
            syncPlayerParty(player.getUUID(), profile);
            if (PoliticalData.Nation.USA.name().equals(profile.getString("nation"))) normalizeUsPartyRoster();
            if (npcsEnabled && PoliticalData.Nation.MACEDONIA.name().equals(profile.getString("nation"))) {
                ensureMacedonianDpa(new Random(player.getRandom().nextLong()));
            }
            if (!referendumNationsRolled.contains(profile.getString("nation"))) {
                try { schedulePotentialReferendum(PoliticalData.Nation.valueOf(profile.getString("nation")), new Random(player.getRandom().nextLong())); }
                catch (IllegalArgumentException ignored) { }
            }
        }
    }


    /** Remove duplicate legacy NPC parties in the U.S. roster, retaining at most one NPC per camp. */
    private void normalizeUsPartyRoster() {
        if (!PoliticalData.Nation.USA.name().equals(politicalRosterNation)) return;
        Set<UsElectionRules.Camp> playerCamps = new LinkedHashSet<>();
        for (CompoundTag party : politicalParties) {
            if (party.getBoolean("playerParty")) {
                playerCamps.add(UsElectionRules.camp(party.getString("ideology")));
            }
        }
        Set<UsElectionRules.Camp> retainedNpcCamps = new LinkedHashSet<>();
        Set<String> removedPartyIds = new LinkedHashSet<>();
        for (CompoundTag party : new ArrayList<>(politicalParties)) {
            if (party.getBoolean("playerParty")) continue;
            UsElectionRules.Camp camp = UsElectionRules.camp(party.getString("ideology"));
            if (camp == UsElectionRules.Camp.NONE || playerCamps.contains(camp) || !retainedNpcCamps.add(camp)) {
                removedPartyIds.add(party.getString("id"));
                politicalParties.remove(party);
            }
        }
        if (removedPartyIds.isEmpty()) return;
        botLeaders.removeIf(leader -> removedPartyIds.contains(leader.getString("party")));
        candidates.removeIf(candidate -> !candidate.player() && removedPartyIds.contains(candidate.party()));
        Set<UUID> liveCandidateIds = candidates.stream().map(Candidate::id)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        playerVotes.entrySet().removeIf(entry -> !liveCandidateIds.contains(entry.getValue()));
        parliamentaryResults.removeIf(result -> removedPartyIds.contains(result.getString("id")));
        if (removedPartyIds.contains(currentRulingPartyId)) {
            currentRulingPartyId = politicalParties.stream()
                    .max(Comparator.comparingInt(party -> party.getInt("rating")))
                    .map(party -> party.getString("id")).orElse("");
        }
        if (politicalParties.stream().noneMatch(party -> party.getString("id").equals(currentRulingPartyId))) {
            currentRulingPartyId = politicalParties.stream().findFirst().map(party -> party.getString("id")).orElse("");
        }
        setDirty();
    }

    private void ensureMacedonianDpa(Random random) {
        if (politicalParties.stream().anyMatch(party -> party.getString("id").equals("party.elections_mod.macedonian_dpa"))) return;
        PoliticalData.Nation nation = PoliticalData.Nation.MACEDONIA;
        int age = 45;
        String portrait = PortraitData.randomUnique(nation, PoliticalData.Gender.MALE, age, random, collectUsedPortraits());
        CompoundTag party = createPartyRecord("party.elections_mod.macedonian_dpa", "albanian_nationalism",
                "Menduh Thaçi", false, age, false, portrait, random, nation);
        party.putInt("rating", 18 + random.nextInt(65));
        party.putInt("relation", -10);
        party.putBoolean("opposition", true);
        party.putString("oppositionTarget", currentRulingPartyId);
        party.putInt("parliamentColor", firstAvailablePartyColor());
        party.putBoolean("parliamentColorLocked", true);
        politicalParties.add(party);
        CompoundTag leader = new CompoundTag();
        leader.putUUID("id", UUID.randomUUID());
        leader.putString("nation", nation.name());
        leader.putString("ideology", "albanian_nationalism");
        leader.putString("party", "party.elections_mod.macedonian_dpa");
        leader.putString("name", "Menduh Thaçi");
        leader.putBoolean("female", false);
        leader.putInt("age", age);
        leader.putString("portrait", portrait);
        leader.putInt("retirementAge", 72);
        leader.putString("nextBirthday", date.plusYears(1).toString());
        botLeaders.add(leader);
        setDirty();
    }

    public CompoundTag partyDirectory(UUID viewerId) {
        CompoundTag result = new CompoundTag();
        result.putString("nation", politicalRosterNation);
        result.putString("generation", politicalGenerationId);
        result.putString("currentRulingPartyId", currentRulingPartyId);
        result.putString("initialPresidentName", initialPresidentName);
        result.putString("initialPresidentPartyId", initialPresidentPartyId);
        CompoundTag viewerProfile = viewerId == null ? new CompoundTag() : playerProfile(viewerId);
        String viewerPartyId = viewerProfile.getString("party");
        CompoundTag playerParty = politicalParties.stream()
                .filter(party -> party.getBoolean("playerParty")
                        && (party.getString("ownerUuid").equals(viewerId == null ? "" : viewerId.toString())
                        || party.getString("id").equals(viewerPartyId)))
                .findFirst().orElse(null);
        result.putString("playerPartyId", playerParty == null ? "" : playerParty.getString("id"));
        result.putBoolean("playerOpposition", playerParty != null && playerParty.getBoolean("opposition"));
        result.putString("playerCoalition", playerParty == null ? "" : playerParty.getString("coalitionId"));

        // Use actual current/last parliamentary polling when available. Before the
        // first parliamentary election, show a projection based on the same rating,
        // incumbency and coalition factors used by the election simulation.
        Map<String, Double> supportByParty = new HashMap<>();
        boolean hasParliamentaryPolling = !parliamentaryResults.isEmpty();
        if (hasParliamentaryPolling) {
            for (CompoundTag entry : parliamentaryResults) {
                supportByParty.put(entry.getString("id"), entry.getDouble("support"));
            }
            // A party formed after the last election has no historical result yet.
            // Re-project the full field from ratings in that case instead of showing
            // the new party with a misleading hard zero until the next election.
            boolean containsNewParty = politicalParties.stream()
                    .anyMatch(party -> !supportByParty.containsKey(party.getString("id")));
            if (!containsNewParty) {
                // Keep exact last-election shares while the party roster is unchanged.
                hasParliamentaryPolling = true;
            } else {
                supportByParty.clear();
                hasParliamentaryPolling = false;
            }
        }
        double totalWeight = 0.0;
        Map<String, Double> weights = new HashMap<>();
        for (CompoundTag party : politicalParties) {
            int rating = Math.max(0, Math.min(100, party.getInt("rating")));
            double ratingWeight = 0.45 + rating / 100.0 * 1.55;
            double historicalShare = supportByParty.getOrDefault(party.getString("id"), 0.0);
            double historyWeight = hasParliamentaryPolling
                    ? 0.65 + historicalShare * 1.8 : 1.0;
            double weight = ratingWeight * historyWeight;
            if (party.getString("id").equals(currentRulingPartyId)) weight *= 1.08;
            if (!party.getString("coalitionId").isBlank()) weight *= 1.04;
            weights.put(party.getString("id"), weight);
            totalWeight += weight;
        }
        if (totalWeight > 0.0) {
            for (Map.Entry<String, Double> entry : weights.entrySet()) {
                supportByParty.put(entry.getKey(), entry.getValue() / totalWeight);
            }
        }

        ListTag list = new ListTag();
        for (CompoundTag party : politicalParties) {
            CompoundTag copy = party.copy();
            double support = supportByParty.getOrDefault(copy.getString("id"), 0.0);
            copy.putDouble("support", Math.max(0.0, Math.min(1.0, support)));
            list.add(copy);
        }
        result.put("parties", list);

        ListTag candidates = new ListTag();
        presidentialCandidateHistory.forEach(entry -> candidates.add(entry.copy()));
        if (electionActive) {
            String activeDate = "%02d.%02d.%04d".formatted(electionStartDate.getDayOfMonth(),
                    electionStartDate.getMonthValue(), electionStartDate.getYear());
            for (Candidate candidate : this.candidates) {
                CompoundTag active = null;
                for (int i = 0; i < candidates.size(); i++) {
                    CompoundTag saved = candidates.getCompound(i);
                    if (saved.getString("candidateId").equals(candidate.id().toString())
                            && saved.getString("date").equals(activeDate)) {
                        active = saved;
                        break;
                    }
                }
                if (active == null) {
                    active = new CompoundTag();
                    candidates.add(active);
                }
                active.putString("candidateId", candidate.id().toString());
                active.putString("date", activeDate);
                active.putString("nextDate", nextElectionDate());
                active.putString("office", officeRole);
                active.putString("round", secondRound ? "second" : "first");
                active.putString("name", candidate.name());
                active.putString("party", candidate.party());
                active.putString("ideology", candidate.ideology());
                active.putBoolean("female", candidate.female());
                active.putInt("age", candidate.age());
                active.putDouble("support", candidate.support());
                active.putString("portrait", candidate.portrait());
                active.putBoolean("player", candidate.player());
                active.putBoolean("winner", false);
            }
        }
        result.put("candidateHistory", candidates);
        result.putString("latestPresidentialDate", latestPresidentialDate);
        result.putString("latestPresidentialNextDate", latestPresidentialNextDate);
        result.putString("latestPresidentialWinner", latestPresidentialWinner);
        result.putString("latestPresidentialWinnerParty", latestPresidentialWinnerParty);
        result.putString("latestPresidentialOpposition", latestPresidentialOpposition);
        result.putString("latestPresidentialOppositionParty", latestPresidentialOppositionParty);
        result.putString("latestPresidentialOffice", latestPresidentialOffice);
        result.putInt("latestPresidentialWinnerSupport", latestPresidentialWinnerSupport);
        result.putInt("latestPresidentialOppositionSupport", latestPresidentialOppositionSupport);
        result.putString("latestParliamentaryDate", latestParliamentaryDate);
        result.putString("latestParliamentaryNextDate", latestParliamentaryNextDate);

        ListTag parliament = new ListTag();
        parliamentaryResults.forEach(entry -> parliament.add(entry.copy()));
        result.put("parliamentaryResults", parliament);
        result.putBoolean("parliamentaryElectionActive", parliamentaryElectionActive);
        result.putBoolean("presidentialElectionActive", electionActive);
        return result;
    }

    /** Compatibility overload for callers without a viewer context. */
    public CompoundTag partyDirectory() {
        UUID onlyPlayer = playerProfiles.entrySet().stream()
                .filter(entry -> entry.getValue().getBoolean("complete"))
                .map(Map.Entry::getKey).findFirst().orElse(null);
        return partyDirectory(onlyPlayer);
    }

    private void addPoliticalNews(String key, String arg1, String arg2) {
        addPoliticalNewsFromNation(key, arg1, arg2, "", "", politicalRosterNation);
    }

    private void addPoliticalNewsFromNation(String key, String arg1, String arg2,
                                            String arg3, String arg4, String originNation) {
        CompoundTag entry = new CompoundTag();
        entry.putString("date", formattedDate());
        entry.putString("key", key);
        entry.putString("arg1", arg1 == null ? "" : arg1);
        entry.putString("arg2", arg2 == null ? "" : arg2);
        entry.putString("arg3", arg3 == null ? "" : arg3);
        entry.putString("arg4", arg4 == null ? "" : arg4);
        entry.putString("originNation", originNation == null ? "" : originNation);
        entry.putBoolean("foreignNews", originNation != null && !originNation.isBlank()
                && !originNation.equals(politicalRosterNation));
        appendPoliticalNews(entry);
    }

    private void addPartyFormationNews(CompoundTag party) {
        CompoundTag entry = new CompoundTag();
        entry.putString("date", formattedDate());
        entry.putString("key", "news.politics.new_party_formed");
        entry.putString("partyId", party.getString("id"));
        entry.putString("founder", party.getString("founder"));
        entry.putString("members", party.getString("foundingMembers"));
        entry.putString("ideology", party.getString("ideology"));
        entry.putString("purposeKey", party.getString("purposeKey"));
        entry.putString("reasonKey", party.getString("reasonKey"));
        entry.putString("originNation", politicalRosterNation);
        appendPoliticalNews(entry);
    }

    private void appendPoliticalNews(CompoundTag entry) {
        if (!politicalNews.isEmpty()) {
            CompoundTag latest = politicalNews.get(politicalNews.size() - 1);
            String identity = entry.contains("partyId") ? entry.getString("partyId") : entry.getString("arg1");
            String latestIdentity = latest.contains("partyId") ? latest.getString("partyId") : latest.getString("arg1");
            if (latest.getString("key").equals(entry.getString("key")) && latestIdentity.equals(identity)) return;
        }
        politicalNews.add(entry);
        while (politicalNews.size() > 200) politicalNews.remove(0);
        if (entry.getBoolean("foreignNews")) {
            setDirty();
            return;
        }

        // At most three chat alerts are emitted for the whole in-game day.
        if (!date.toString().equals(newsNotificationCountDate)) {
            newsNotificationCountDate = date.toString();
            newsNotificationCount = 0;
        }
        if (newsNotificationCount < 3) {
            newsNotificationCount++;
            net.minecraft.server.MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                Component notification = Component.translatable(newsNotificationCount == 1
                        ? "message.elections_mod.news_notification_one" : "message.elections_mod.news_notification_many",
                        newsNotificationCount).withStyle(ChatFormatting.AQUA);
                for (ServerPlayer online : playersInThisNation(server)) {
                    CompoundTag profile = playerProfiles.get(online.getUUID());
                    if (profile != null && profile.getBoolean("complete")
                            && (!profile.contains("newsNotifications") || profile.getBoolean("newsNotifications"))) {
                        online.sendSystemMessage(notification);
                    }
                }
            }
        }
        setDirty();
    }

    /**
     * Called by a war-resolution event. An occupied country does not receive a post-war
     * military movement. Eligible European countries create one special NPC party 600 days
     * before their next executive election, or immediately when the date has already passed.
     */
    public void recordWarOutcome(boolean occupied, MinecraftServer server) {
        PoliticalData.Nation nation = parseNation(politicalRosterNation);
        postWarOutcomeKnown = true;
        postWarOccupied = occupied;
        postWarPoliticianEligible = !occupied && npcsEnabled && PostWarPoliticianData.isEligible(nation);
        postWarPoliticianFormed = false;
        postWarElectionDate = nextElection;
        postWarFormationDate = PostWarPoliticianData.formationDate(nextElection);
        setDirty();
        if (postWarPoliticianEligible && !date.isBefore(postWarFormationDate)) {
            createPostWarPolitician(server, new Random(date.toEpochDay() ^ politicalGenerationId.hashCode()));
        }
    }

    private void processPostWarPolitician(MinecraftServer server) {
        if (!postWarOutcomeKnown || postWarOccupied || !npcsEnabled) return;
        PoliticalData.Nation nation = parseNation(politicalRosterNation);
        if (!PostWarPoliticianData.isEligible(nation)) return;
        postWarPoliticianEligible = true;
        // If an executive election has already advanced to a new term, keep the
        // formation window anchored to the next upcoming election, not the old date.
        if (!nextElection.equals(postWarElectionDate)) {
            postWarElectionDate = nextElection;
            postWarFormationDate = PostWarPoliticianData.formationDate(nextElection);
            setDirty();
        }
        if (postWarPoliticianFormed || date.isBefore(postWarFormationDate)) return;
        createPostWarPolitician(server, new Random(date.toEpochDay() ^ politicalGenerationId.hashCode() ^ 0x50A57A7L));
    }

    private void createPostWarPolitician(MinecraftServer server, Random random) {
        if (postWarPoliticianFormed || !npcsEnabled || postWarOccupied) return;
        PoliticalData.Nation nation = parseNation(politicalRosterNation);
        if (!PostWarPoliticianData.isEligible(nation)) return;
        String ideology = PostWarPoliticianData.randomIdeology(random);
        String leaderName = PoliticalData.randomName(nation, PoliticalData.Gender.MALE, random);
        int age = PostWarPoliticianData.randomAge(random);
        String portrait = PostWarPoliticianData.randomPortrait(random);
        String partyId = "postwar_party:" + UUID.randomUUID();
        CompoundTag party = createPartyRecord(partyId, ideology, leaderName, false, age,
                false, portrait, random, nation);
        party.putBoolean("postWarMovement", true);
        party.putString("customNameKey", "party_formation.elections_mod.name." + random.nextInt(8));
        party.putString("founder", leaderName);
        party.putString("formationDate", formattedDate());
        party.putInt("rating", 24 + random.nextInt(42));
        party.putBoolean("opposition", true);
        party.putString("oppositionTarget", currentRulingPartyId);
        party.putInt("parliamentColor", nation == PoliticalData.Nation.USA
                ? (ideology.startsWith("republican") ? 1 : 0)
                : Math.floorMod(politicalParties.size(), ParliamentColors.size()));
        party.putBoolean("parliamentColorLocked", true);
        politicalParties.add(party);

        CompoundTag leader = new CompoundTag();
        leader.putUUID("id", UUID.randomUUID());
        leader.putString("nation", nation.name());
        leader.putString("ideology", ideology);
        leader.putString("party", partyId);
        leader.putString("name", leaderName);
        leader.putBoolean("female", false);
        leader.putInt("age", age);
        leader.putString("portrait", portrait);
        leader.putInt("retirementAge", 70 + random.nextInt(8));
        leader.putString("nextBirthday", date.plusYears(1).toString());
        leader.putBoolean("postWarMovement", true);
        botLeaders.add(leader);
        postWarPoliticianFormed = true;
        addPoliticalNews("news.politics.postwar_party_formed", partyId, leaderName);
        broadcastToNation(server, Component.translatable("message.elections_mod.postwar_party_formed",
                Component.literal(leaderName)).withStyle(ChatFormatting.GOLD), false);
        refreshPoliticalDirectory(server);
        setDirty();
    }

    /** A new political party may emerge after a random 10–13 year interval (30% chance). */
    private void processPartyFormation(MinecraftServer server) {
        // The U.S. simulation is intentionally a two-party system; do not spawn third-party NPCs.
        if (PoliticalData.Nation.USA.name().equals(politicalRosterNation)) return;
        if (!npcsEnabled || politicalParties.isEmpty() || politicalRosterNation.isBlank()
                || date.isBefore(nextPartyFormationCheckDate)) return;
        Random random = new Random(date.toEpochDay() ^ politicalGenerationId.hashCode() ^ 0x51A7B19DL);
        if (PartyFormationSchedule.shouldFormParty(random)) {
            createNewPoliticalParty(server, random);
        }
        nextPartyFormationCheckDate = PartyFormationSchedule.nextCheckDate(date, random);
        setDirty();
    }

    private void createNewPoliticalParty(MinecraftServer server, Random random) {
        PoliticalData.Nation nation = parseNation(politicalRosterNation);
        List<String> ideologies = PoliticalData.electionIdeologies(nation);
        if (ideologies.isEmpty()) return;
        String ideology = ideologies.get(random.nextInt(ideologies.size()));
        PoliticalData.Gender gender = PoliticalDemographics.randomPoliticianGender(random);
        String founder = PoliticalData.randomName(nation, gender, random);
        int age = 33 + random.nextInt(32);
        String portrait = PortraitData.randomUnique(nation, gender, age, random, collectUsedPortraits());
        String id = "dynamic_party:" + UUID.randomUUID();
        CompoundTag party = createPartyRecord(id, ideology, founder, gender == PoliticalData.Gender.FEMALE,
                age, false, portrait, random, nation);
        party.putString("customNameKey", "party_formation.elections_mod.name." + random.nextInt(8));
        party.putString("founder", founder);
        party.putString("formationDate", formattedDate());
        party.putBoolean("dynamicallyFormed", true);

        int memberCount = 3 + random.nextInt(3);
        LinkedHashSet<String> members = new LinkedHashSet<>();
        members.add(founder);
        while (members.size() < memberCount + 1) {
            PoliticalData.Gender memberGender = PoliticalDemographics.randomPoliticianGender(random);
            members.add(PoliticalData.randomName(nation, memberGender, random));
        }
        party.putString("foundingMembers", String.join(", ", members));

        int purpose = random.nextInt(6);
        int reason = random.nextInt(6);
        party.putString("purposeKey", "party_formation.elections_mod.purpose." + purpose);
        party.putString("reasonKey", "party_formation.elections_mod.reason." + reason);
        party.putInt("rating", 12 + random.nextInt(24));
        party.putInt("relation", Math.max(-100, Math.min(100, -15 + random.nextInt(61))));
        party.putBoolean("opposition", true);
        party.putString("oppositionTarget", currentRulingPartyId);
        party.putString("coalitionId", "");
        java.util.Set<Integer> usedColors = new java.util.HashSet<>();
        for (CompoundTag existing : politicalParties) usedColors.add(existing.getInt("parliamentColor"));
        int assignedColor = -1;
        for (int i = 0; i < ParliamentColors.size(); i++) {
            if (!usedColors.contains(i)) { assignedColor = i; break; }
        }
        party.putInt("parliamentColor", assignedColor >= 0 ? assignedColor
                : Math.floorMod(politicalParties.size(), ParliamentColors.size()));
        party.putBoolean("parliamentColorLocked", true);
        politicalParties.add(party);

        CompoundTag leader = new CompoundTag();
        leader.putUUID("id", UUID.randomUUID());
        leader.putString("nation", nation.name());
        leader.putString("ideology", ideology);
        leader.putString("party", id);
        leader.putString("name", founder);
        leader.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
        leader.putInt("age", age);
        leader.putString("portrait", portrait);
        leader.putInt("retirementAge", 68 + random.nextInt(10));
        leader.putString("nextBirthday", date.plusYears(1).toString());
        botLeaders.add(leader);

        addPartyFormationNews(party);
        Component displayName = Component.translatable(party.getString("customNameKey"));
        broadcastToNation(server, Component.translatable("message.elections_mod.party_formed", displayName)
                .withStyle(ChatFormatting.GOLD), false);
        refreshPoliticalDirectory(server);
    }

    private void setCurrentRulingParty(String partyId) {
        if (partyId == null || partyId.isBlank()) return;
        currentRulingPartyId = partyId;
        CompoundTag incumbent = findParty(partyId);
        if (incumbent != null) {
            initialPresidentName = incumbent.getString("leader");
            initialPresidentPartyId = partyId;
        }
        for (CompoundTag party : politicalParties) {
            if (party.getString("id").equals(partyId)) {
                removeFromCoalition(party);
                party.putBoolean("opposition", false);
                party.putString("oppositionTarget", "");
            } else if (party.getBoolean("opposition")) {
                party.putString("oppositionTarget", partyId);
            }
        }
        setDirty();
    }

    private void removeFromCoalition(CompoundTag party) {
        String coalitionId = party.getString("coalitionId");
        if (coalitionId.isBlank()) return;
        party.putString("coalitionId", "");
        long remaining = politicalParties.stream().filter(other -> other.getString("coalitionId").equals(coalitionId)).count();
        if (remaining < 2) {
            politicalParties.stream().filter(other -> other.getString("coalitionId").equals(coalitionId))
                    .forEach(other -> other.putString("coalitionId", ""));
        }
    }

    private CompoundTag findParty(String partyId) {
        if (partyId == null || partyId.isBlank()) return null;
        return politicalParties.stream().filter(party -> party.getString("id").equals(partyId)).findFirst().orElse(null);
    }

    private void refreshPoliticalDirectory(MinecraftServer server) {
        for (ServerPlayer player : playersInThisNation(server)) {
            ModNetwork.sendToPlayer(player,
                    new ModNetwork.UpdatePartyDirectoryS2CPacket(partyDirectory(player.getUUID())));
        }
    }

    /** Cycles the player's party through an unused, persistent chamber color. */
    public void cyclePlayerParliamentColor(ServerPlayer player) {
        ensurePoliticalRoster(player);
        CompoundTag profile = playerProfile(player.getUUID());
        if (!isProfileForThisNation(profile)) return;
        String partyId = profile.getString("party");
        CompoundTag playerParty = findParty(partyId);
        if (playerParty == null || !playerParty.getBoolean("playerParty")) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.parliament_color_unavailable"));
            return;
        }
        Set<Integer> used = new LinkedHashSet<>();
        for (CompoundTag party : politicalParties) {
            if (party != playerParty) used.add(Math.floorMod(party.getInt("parliamentColor"), ParliamentColors.size()));
        }
        int current = Math.floorMod(playerParty.getInt("parliamentColor"), ParliamentColors.size());
        int chosen = current;
        for (int step = 1; step <= ParliamentColors.size(); step++) {
            int candidate = (current + step) % ParliamentColors.size();
            if (!used.contains(candidate)) { chosen = candidate; break; }
        }
        playerParty.putInt("parliamentColor", chosen);
        playerParty.putBoolean("parliamentColorLocked", true);
        for (CompoundTag result : parliamentaryResults) {
            if (result.getString("id").equals(partyId)) result.putInt("parliamentColor", chosen);
        }
        setDirty();
        player.sendSystemMessage(Component.translatable("message.elections_mod.parliament_color_changed", chosen + 1));
        broadcastParliamentState(player.getServer());
        refreshPoliticalDirectory(player.getServer());
    }

    /** Handles player-led opposition and coalition actions; all validation is server-side. */
    public void performPoliticalAction(ServerPlayer player, int action, String targetPartyId) {
        ensurePoliticalRoster(player);
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile)) return;
        String ownPartyId = profile.getString("party");
        CompoundTag ownParty = findParty(ownPartyId);
        if (ownParty == null || !ownParty.getBoolean("playerParty")) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.political_action_failed"));
            return;
        }

        if (action == 0) {
            boolean joining = !ownParty.getBoolean("opposition");
            if (joining) {
                if (ownPartyId.equals(currentRulingPartyId)) {
                    player.sendSystemMessage(Component.translatable("message.elections_mod.cannot_oppose_own_government"));
                    return;
                }
                String targetId = targetPartyId == null || targetPartyId.isBlank() ? currentRulingPartyId : targetPartyId;
                CompoundTag target = findParty(targetId);
                if (target == null || target == ownParty) {
                    player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_opposition_target"));
                    return;
                }
                ownParty.putString("oppositionTarget", targetId);
            } else {
                ownParty.putString("oppositionTarget", "");
                removeFromCoalition(ownParty);
            }
            ownParty.putBoolean("opposition", joining);
            addPoliticalNews(joining ? "news.politics.opposition_joined" : "news.politics.opposition_left", ownPartyId,
                    joining ? ownParty.getString("oppositionTarget") : "");
            player.sendSystemMessage(Component.translatable(joining
                    ? "message.elections_mod.opposition_joined" : "message.elections_mod.opposition_left"));
        } else if (action == 1) {
            if (ownPartyId.equals(currentRulingPartyId)) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.cannot_oppose_own_government"));
                return;
            }
            CompoundTag target = findParty(targetPartyId);
            if (target == null || target == ownParty || targetPartyId.equals(currentRulingPartyId)) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_coalition_target"));
                return;
            }
            String ownCoalition = ownParty.getString("coalitionId");
            String targetCoalition = target.getString("coalitionId");
            if (!ownCoalition.isBlank() && ownCoalition.equals(targetCoalition)) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.already_in_coalition"));
                return;
            }
            int relation = Math.max(-100, Math.min(100, target.getInt("relation")));
            int acceptanceChance = Math.max(25, Math.min(90, 55 + relation / 3));
            if (player.getRandom().nextInt(100) >= acceptanceChance) {
                target.putInt("relation", Math.max(-100, relation - 5));
                addPoliticalNews("news.politics.coalition_rejected", targetPartyId, "");
                player.sendSystemMessage(Component.translatable("message.elections_mod.coalition_rejected"));
            } else {
                String newCoalitionId = UUID.randomUUID().toString();
                for (CompoundTag party : politicalParties) {
                    String existing = party.getString("coalitionId");
                    boolean belongs = party == ownParty || party == target
                            || (!ownCoalition.isBlank() && existing.equals(ownCoalition))
                            || (!targetCoalition.isBlank() && existing.equals(targetCoalition));
                    if (!belongs) continue;
                    party.putString("coalitionId", newCoalitionId);
                    if (!party.getString("id").equals(currentRulingPartyId)) {
                        party.putBoolean("opposition", true);
                        party.putString("oppositionTarget", currentRulingPartyId);
                    }
                }
                for (CompoundTag member : politicalParties) {
                    if (newCoalitionId.equals(member.getString("coalitionId"))) {
                        member.putInt("relation", Math.min(100, member.getInt("relation") + 10));
                    }
                }
                addPoliticalNews("news.politics.coalition_created", ownPartyId, targetPartyId);
                player.sendSystemMessage(Component.translatable("message.elections_mod.coalition_created"));
            }
        } else if (action == 2) {
            String coalitionId = ownParty.getString("coalitionId");
            if (coalitionId.isBlank()) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.not_in_coalition"));
                return;
            }
            removeFromCoalition(ownParty);
            addPoliticalNews("news.politics.coalition_left", ownPartyId, "");
            player.sendSystemMessage(Component.translatable("message.elections_mod.coalition_left"));
        } else if (action == 3) {
            if (!ownParty.getBoolean("opposition")) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.join_opposition_first"));
                return;
            }
            CompoundTag target = findParty(targetPartyId);
            if (target == null || target == ownParty) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_opposition_target"));
                return;
            }
            ownParty.putString("oppositionTarget", targetPartyId);
            addPoliticalNews("news.politics.opposition_target_changed", ownPartyId, targetPartyId);
            player.sendSystemMessage(Component.translatable("message.elections_mod.opposition_target_changed",
                    Component.literal(target.getString("leader"))));
        } else if (action == 4) {
            if (profile.getBoolean("debatePending") || profile.getBoolean("debateActive")) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.debate_already_pending"));
                return;
            }
            CompoundTag target = findParty(targetPartyId);
            if (target == null || target == ownParty) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_debate_target"));
                return;
            }
            String ownCoalition = ownParty.getString("coalitionId");
            String targetCoalition = target.getString("coalitionId");
            if (!ownCoalition.isBlank() && ownCoalition.equals(targetCoalition)) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.debate_coalition_blocked"));
                return;
            }
            profile.putBoolean("debatePending", true);
            profile.putBoolean("debateActive", false);
            profile.putBoolean("debatePlayerInitiated", true);
            profile.putString("debateLastBotReplyKey", "");
            profile.putInt("debateTopicClosedRound", -1);
            profile.putString("debateOpponentName", target.getString("leader"));
            profile.putString("debateOpponentParty", target.getString("id"));
            profile.putInt("debateOpponentRating", Math.max(0, Math.min(100, target.getInt("rating"))));
            profile.putString("debateOpponentTwoName", "");
            profile.putString("debateOpponentTwoParty", "");
            profile.putInt("debateOpponentTwoRating", 0);
            profile.putString("debateNextInviteDate", date.plusYears(2).toString());
            player.getPersistentData().put("elections_mod_profile", profile.copy());
            sendDebateState(player, profile, 0, true);
            addPoliticalNews("news.politics.debate_offered", ownPartyId, targetPartyId);
            player.sendSystemMessage(Component.translatable("message.elections_mod.debate_offer_sent",
                    Component.literal(target.getString("leader"))));
            if (target.getBoolean("playerParty")) {
                try {
                    UUID rivalId = UUID.fromString(target.getString("ownerUuid"));
                    ServerPlayer rival = player.getServer().getPlayerList().getPlayer(rivalId);
                    if (rival != null) rival.sendSystemMessage(Component.translatable(
                            "message.elections_mod.debate_player_challenged", Component.literal(profile.getString("name")))
                            .withStyle(ChatFormatting.GOLD));
                } catch (IllegalArgumentException ignored) {
                    LOGGER.warn("Invalid debate challenge owner UUID for party {}", targetPartyId);
                }
            }
        } else {
            player.sendSystemMessage(Component.translatable("message.elections_mod.political_action_failed"));
            return;
        }
        setDirty();
        refreshPoliticalDirectory(player.getServer());
    }

    /** Keep one active NPC leader record per party; prefer the leader currently shown by the party card. */
    private void deduplicateBotLeaders() {
        Map<String, CompoundTag> preferred = new LinkedHashMap<>();
        for (CompoundTag leader : botLeaders) {
            String partyId = leader.getString("party");
            if (partyId.isBlank()) continue;
            CompoundTag existing = preferred.get(partyId);
            if (existing == null) {
                preferred.put(partyId, leader);
                continue;
            }
            CompoundTag party = findParty(partyId);
            String canonicalLeader = party == null ? "" : party.getString("leader");
            boolean newIsCanonical = leader.getString("name").equals(canonicalLeader);
            boolean oldIsCanonical = existing.getString("name").equals(canonicalLeader);
            if (newIsCanonical && !oldIsCanonical) preferred.put(partyId, leader);
        }
        botLeaders.clear();
        botLeaders.addAll(preferred.values());
    }

    private void resetReferendumState() {
        separatistReferendumRollDone = false;
        referendumNationsRolled.clear();
        separatistReferendumScheduled = false;
        separatistReferendumActive = false;
        separatistReferendumResolved = false;
        separatistReferendumRegion = "";
        separatistReferendumHostNation = "";
        separatistReferendumDate = date;
        separatistReferendumCloseDate = date;
        separatistReferendumBaseUnity = 50;
        separatistReferendumLocalUnity = 50;
        separatistReferendumOtherCitizensUnity = 50;
        separatistReferendumUnityBonus = 0;
        separatistReferendumIndependenceBonus = 0;
        separatistReferendumFromQueue = false;
        scheduledRegionalReferendums.clear();
        separatistReferendumVoters.clear();
    }

    private void resetAutonomyElectionState() {
        autonomyRegion = "";
        autonomyHostNation = "";
        autonomyIntervalYears = 0;
        autonomyNextElectionDate = date.plusYears(4);
        autonomyElectionEndDate = date;
        autonomyElectionActive = false;
        autonomyCandidates.clear();
        autonomyInfluencers.clear();
        autonomyLastWinner = "";
        autonomyLastWinnerSupport = 0;
    }

    private void initializeAutonomyElection(PoliticalData.Nation nation) {
        resetAutonomyElectionState();
        AutonomyElectionData.Region config = AutonomyElectionData.forHostNation(nation).orElse(null);
        if (config == null) return;
        autonomyRegion = config.id();
        autonomyHostNation = nation.name();
        autonomyIntervalYears = config.intervalYears();
        autonomyNextElectionDate = date.plusYears(config.intervalYears());
        setDirty();
    }

    private void schedulePotentialReferendum(PoliticalData.Nation nation, Random random) {
        if (!referendumNationsRolled.add(nation.name())) return;
        separatistReferendumRollDone = true;

        // Preserve the legacy 10% scenarios from earlier releases, but store them in
        // the same queue so another multiplayer country cannot overwrite the pending event.
        String legacyRegion = switch (nation) {
            case RUSSIA -> "tatarstan";
            case SPAIN -> "catalonia";
            case BOSNIA_HERZEGOVINA -> "republika_srpska";
            case UNITED_KINGDOM -> "scotland";
            default -> "";
        };
        if (!legacyRegion.isBlank()) {
            LocalDate legacyDate = legacyRegion.equals("montenegro")
                    ? LocalDate.of(2006, 5, 21) : LocalDate.of(2005, 6, 1);
            if (date.isBefore(legacyDate) && random.nextInt(100) < 10) {
                addScheduledReferendum(nation, legacyRegion, legacyDate, random, true);
            }
        }

        // Each optional historical event gets an independent 1-in-100 roll. Montenegro 2006
        // is mandatory for Yugoslavia and bypasses the probability roll.
        for (ReferendumEventData.Event event : ReferendumEventData.forNation(nation)) {
            if (!date.isBefore(event.date())) continue;
            if (!event.mandatory() && !ReferendumEventData.roll(random::nextInt)) continue;
            addScheduledReferendum(event.hostNation(), event.regionId(), event.date(), random, !event.mandatory());
        }
        scheduledRegionalReferendums.sort(Comparator.comparing(entry -> LocalDate.parse(entry.getString("date"))));
        setDirty();
    }

    private void addScheduledReferendum(PoliticalData.Nation hostNation, String regionId,
                                       LocalDate eventDate, Random random, boolean legacy) {
        boolean alreadyQueued = scheduledRegionalReferendums.stream().anyMatch(entry ->
                entry.getString("hostNation").equals(hostNation.name())
                        && entry.getString("region").equals(regionId)
                        && entry.getString("date").equals(eventDate.toString()));
        boolean currentlyActive = separatistReferendumScheduled
                && separatistReferendumHostNation.equals(hostNation.name())
                && separatistReferendumRegion.equals(regionId)
                && separatistReferendumDate.equals(eventDate);
        if (alreadyQueued || currentlyActive || independentRegions.contains(regionId)) return;
        CompoundTag scheduled = new CompoundTag();
        scheduled.putString("region", regionId);
        scheduled.putString("hostNation", hostNation.name());
        scheduled.putString("date", eventDate.toString());
        scheduled.putString("closeDate", eventDate.plusDays(3).toString());
        int localUnity = 40 + random.nextInt(21);
        int otherCitizensUnity = 40 + random.nextInt(21);
        scheduled.putInt("localUnity", localUnity);
        scheduled.putInt("otherCitizensUnity", otherCitizensUnity);
        scheduled.putInt("baseUnity", ReferendumMath.mixElectorates(localUnity, otherCitizensUnity));
        scheduled.putBoolean("legacy", legacy);
        scheduled.putBoolean("resolved", false);
        scheduledRegionalReferendums.add(scheduled);
    }

    private boolean activateNextQueuedReferendum() {
        if (separatistReferendumActive || (separatistReferendumScheduled && !separatistReferendumResolved)) return false;
        CompoundTag next = scheduledRegionalReferendums.stream()
                .filter(entry -> !entry.getBoolean("resolved"))
                .min(Comparator.comparing(entry -> LocalDate.parse(entry.getString("date"))))
                .orElse(null);
        if (next == null) return false;
        separatistReferendumScheduled = true;
        separatistReferendumResolved = false;
        separatistReferendumActive = false;
        separatistReferendumFromQueue = true;
        separatistReferendumRegion = next.getString("region");
        separatistReferendumHostNation = next.getString("hostNation");
        separatistReferendumDate = readSavedDate(next, "date", date);
        separatistReferendumCloseDate = readSavedDate(next, "closeDate", separatistReferendumDate.plusDays(3));
        separatistReferendumBaseUnity = Math.max(0, Math.min(100, next.getInt("baseUnity")));
        separatistReferendumLocalUnity = next.contains("localUnity")
                ? Math.max(0, Math.min(100, next.getInt("localUnity"))) : separatistReferendumBaseUnity;
        separatistReferendumOtherCitizensUnity = next.contains("otherCitizensUnity")
                ? Math.max(0, Math.min(100, next.getInt("otherCitizensUnity"))) : separatistReferendumBaseUnity;
        separatistReferendumUnityBonus = 0;
        separatistReferendumIndependenceBonus = 0;
        separatistReferendumVoters.clear();
        setDirty();
        return true;
    }

    private void markQueuedReferendumResolved() {
        if (!separatistReferendumFromQueue) return;
        for (CompoundTag entry : scheduledRegionalReferendums) {
            if (entry.getString("region").equals(separatistReferendumRegion)
                    && entry.getString("hostNation").equals(separatistReferendumHostNation)
                    && entry.getString("date").equals(separatistReferendumDate.toString())) {
                entry.putBoolean("resolved", true);
                break;
            }
        }
    }

    private void processSeparatistReferendum(MinecraftServer server) {
        if (!separatistReferendumActive && (!separatistReferendumScheduled || separatistReferendumResolved)) {
            if (!activateNextQueuedReferendum()) return;
        }
        if (!separatistReferendumScheduled || separatistReferendumResolved) return;
        if (!separatistReferendumActive && !date.isBefore(separatistReferendumDate)) {
            separatistReferendumActive = true;
            addPoliticalNews("news.separatism.referendum_started", separatistReferendumRegion, "");
            broadcastToNation(server, Component.translatable(
                    "message.elections_mod.referendum_started",
                    Component.translatable("region.elections_mod." + separatistReferendumRegion))
                    .withStyle(ChatFormatting.GOLD), false);
            for (ServerPlayer player : playersInThisNation(server)) sendReferendumIfEligible(player);
            setDirty();
            refreshPoliticalDirectory(server);
        }
        if (separatistReferendumActive && !date.isBefore(separatistReferendumCloseDate)) {
            int unity = ReferendumMath.governmentShare(separatistReferendumBaseUnity,
                    separatistReferendumUnityBonus, separatistReferendumIndependenceBonus);
            boolean separatistsWon = unity < 50;
            separatistReferendumActive = false;
            separatistReferendumResolved = true;
            markQueuedReferendumResolved();
            if (separatistsWon) {
                independentRegions.add(separatistReferendumRegion);
                addPoliticalNews("news.separatism.independence", separatistReferendumRegion, "");
                broadcastToNation(server, Component.translatable(
                        "message.elections_mod.referendum_independence",
                        Component.translatable("region.elections_mod." + separatistReferendumRegion))
                        .withStyle(ChatFormatting.RED), false);
                if (separatistReferendumRegion.equals("montenegro")) splitYugoslavia(server);
            } else {
                addPoliticalNews("news.separatism.remained", separatistReferendumRegion, "");
                broadcastToNation(server, Component.translatable(
                        "message.elections_mod.referendum_remained",
                        Component.translatable("region.elections_mod." + separatistReferendumRegion))
                        .withStyle(ChatFormatting.GREEN), false);
            }
            setDirty();
            refreshPoliticalDirectory(server);
            sync(server);
            if (separatistReferendumFromQueue) {
                separatistReferendumScheduled = false;
                separatistReferendumResolved = false;
                separatistReferendumFromQueue = false;
                separatistReferendumRegion = "";
                separatistReferendumHostNation = "";
                separatistReferendumVoters.clear();
            }
        }
    }

    private void processAutonomyElection(MinecraftServer server) {
        if (autonomyRegion.isBlank() || autonomyIntervalYears <= 0 || independentRegions.contains(autonomyRegion)) return;
        if (!autonomyElectionActive && !date.isBefore(autonomyNextElectionDate)) {
            generateAutonomyCandidates(new Random(date.toEpochDay() ^ autonomyRegion.hashCode()));
            autonomyElectionActive = true;
            autonomyElectionEndDate = date.plusDays(14);
            autonomyInfluencers.clear();
            addPoliticalNews("news.autonomy.election_started", autonomyRegion, "");
            broadcastToNation(server, Component.translatable(
                    "message.elections_mod.autonomy_election_started",
                    Component.translatable("region.elections_mod." + autonomyRegion))
                    .withStyle(ChatFormatting.GOLD), false);
            for (ServerPlayer player : playersInThisNation(server)) {
                CompoundTag profile = playerProfile(player.getUUID());
                if (profile != null && autonomyHostNation.equals(profile.getString("nation"))) sendAutonomyState(player, true);
            }
            setDirty();
            refreshPoliticalDirectory(server);
        }
        if (autonomyElectionActive && !date.isBefore(autonomyElectionEndDate)) {
            List<Integer> support = autonomyCandidates.stream().map(candidate -> candidate.getInt("support")).toList();
            int winnerIndex = AutonomyElectionMath.winnerIndex(support);
            CompoundTag winner = autonomyCandidates.get(winnerIndex);
            autonomyLastWinner = winner.getString("name");
            autonomyLastWinnerSupport = winner.getInt("support");
            autonomyElectionActive = false;
            boolean independence = winner.getBoolean("separatist");
            if (independence) {
                independentRegions.add(autonomyRegion);
                addPoliticalNews("news.autonomy.independence", autonomyRegion, autonomyLastWinner);
                broadcastToNation(server, Component.translatable(
                        "message.elections_mod.autonomy_independence",
                        Component.translatable("region.elections_mod." + autonomyRegion),
                        Component.literal(autonomyLastWinner), autonomyLastWinnerSupport)
                        .withStyle(ChatFormatting.RED), false);
            } else {
                addPoliticalNews("news.autonomy.result", autonomyRegion, autonomyLastWinner);
                broadcastToNation(server, Component.translatable(
                        "message.elections_mod.autonomy_result",
                        Component.translatable("region.elections_mod." + autonomyRegion),
                        Component.literal(autonomyLastWinner), autonomyLastWinnerSupport)
                        .withStyle(ChatFormatting.GREEN), false);
                LocalDate next = autonomyNextElectionDate.plusYears(autonomyIntervalYears);
                while (!date.isBefore(next)) next = next.plusYears(autonomyIntervalYears);
                autonomyNextElectionDate = next;
                autonomyCandidates.clear();
                autonomyInfluencers.clear();
            }
            for (ServerPlayer player : playersInThisNation(server)) {
                CompoundTag profile = playerProfile(player.getUUID());
                if (profile != null && (autonomyHostNation.equals(profile.getString("nation"))
                        || switchableRegionsForNation(profile.getString("nation")).contains(autonomyRegion))) {
                    sendAutonomyState(player, independence);
                }
            }
            setDirty();
            refreshPoliticalDirectory(server);
            sync(server);
        }
    }

    private void generateAutonomyCandidates(Random random) {
        autonomyCandidates.clear();
        PoliticalData.Nation host = parseNation(autonomyHostNation);
        int[] weights = {20 + random.nextInt(16), 20 + random.nextInt(16),
                20 + random.nextInt(16), 16 + random.nextInt(17)};
        List<Integer> support = AutonomyElectionMath.normalize(List.of(weights[0], weights[1], weights[2], weights[3]));
        String[] platforms = {"autonomy_candidate.regionalist", "autonomy_candidate.social_reform",
                "autonomy_candidate.unity_conservative", "autonomy_candidate.independence"};
        Set<String> autonomyPortraits = collectUsedPortraits();
        for (int i = 0; i < AutonomyElectionMath.CANDIDATE_COUNT; i++) {
            PoliticalData.Gender gender = PoliticalDemographics.randomPoliticianGender(random);
            int age = 33 + random.nextInt(32);
            CompoundTag candidate = new CompoundTag();
            candidate.putString("name", PoliticalData.randomName(host, gender, random));
            candidate.putString("platformKey", platforms[i]);
            candidate.putInt("support", support.get(i));
            candidate.putBoolean("separatist", i == 3);
            candidate.putBoolean("selfNominated", i == 3);
            candidate.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
            candidate.putInt("age", age);
            candidate.putString("portrait", PortraitData.randomUnique(host, gender, age, random, autonomyPortraits));
            autonomyCandidates.add(candidate);
        }
    }

    private void splitYugoslavia(MinecraftServer server) {
        if (yugoslaviaSplit) return;
        yugoslaviaSplit = true;
        boolean rosterWasYugoslavia = politicalRosterNation.equals(PoliticalData.Nation.YUGOSLAVIA.name());
        if (rosterWasYugoslavia) politicalRosterNation = PoliticalData.Nation.SERBIA.name();
        for (Map.Entry<UUID, CompoundTag> entry : playerProfiles.entrySet()) {
            CompoundTag profile = entry.getValue();
            if (!profile.getString("nation").equals(PoliticalData.Nation.YUGOSLAVIA.name())) continue;
            profile.putString("nation", PoliticalData.Nation.SERBIA.name());
            ServerPlayer online = server.getPlayerList().getPlayer(entry.getKey());
            if (online != null) {
                online.getPersistentData().put("elections_mod_profile", profile.copy());
                online.refreshTabListName();
            }
        }
        for (CompoundTag leader : botLeaders) {
            if (leader.getString("nation").equals(PoliticalData.Nation.YUGOSLAVIA.name())) {
                leader.putString("nation", PoliticalData.Nation.SERBIA.name());
            }
        }
        // The Vojvodina autonomy belongs to Serbia after the Montenegro split as well.
        // Preserve an ongoing election and its four candidates, but retarget its host nation.
        if (autonomyRegion.equals("vojvodina") && autonomyHostNation.equals(PoliticalData.Nation.YUGOSLAVIA.name())) {
            autonomyHostNation = PoliticalData.Nation.SERBIA.name();
        }
        addPoliticalNews("news.separatism.yugoslavia_split", "", "");
        setDirty();
    }

    private void resolveMacedonianElection(Candidate winner) {
        if (!PoliticalData.Nation.MACEDONIA.name().equals(politicalRosterNation) || macedoniaWarHasStarted) return;
        if (winner != null && winner.party().equals("party.elections_mod.macedonian_dpa")) {
            macedoniaWarPending = false;
            return;
        }
        macedoniaWarPending = true;
        macedoniaWarDate = date.plusDays(2);
        setDirty();
    }

    /**
     * Produces periodic, country-tagged headlines for other nations represented by
     * player profiles in this multiplayer world. Their election/law stories are
     * shared with everyone, so each player's journal distinguishes domestic/foreign items.
     */
    /** Periodic world feed populated from large and geopolitically relevant countries. */
    private void generateInternationalNews(MinecraftServer server) {
        if (politicalRosterNation.isBlank() || date.isBefore(nextInternationalNewsDate)) return;
        String[] majorNations = {
                "USA", "CHINA", "INDIA", "RUSSIA", "RUSSIA", "GERMANY", "FRANCE", "UNITED_KINGDOM",
                "JAPAN", "BRAZIL", "ITALY", "POLAND", "UKRAINE", "TURKEY", "CANADA", "MEXICO", "SOUTH_KOREA"
        };
        String[] worldTopics = {
                "news.world.economy_positive", "news.world.prices", "news.world.infrastructure",
                "news.world.diplomacy", "news.world.industry", "news.world.energy", "news.world.cybersecurity",
                "news.world.trade", "news.world.budget", "news.world.public_procurement",
                "news.world.regional_development", "news.world.public_opinion", "news.world.education"
        };
        Random random = new Random(date.toEpochDay() * 0xD1B54A32D192ED03L + politicalGenerationId.hashCode());
        // Preserve Russia's extra weight but never select the local country as its own foreign source.
        List<String> foreignNations = java.util.Arrays.stream(majorNations)
                .filter(nation -> !nation.equals(politicalRosterNation)).toList();
        if (foreignNations.isEmpty()) return;
        String origin = foreignNations.get(random.nextInt(foreignNations.size()));
        String topic = worldTopics[random.nextInt(worldTopics.length)];
        addPoliticalNewsFromNation("news.international.world_event", "nation.elections_mod." + origin.toLowerCase(java.util.Locale.ROOT),
                topic, "", "", origin);
        // Some updates contain two headlines, but the feed remains occasional rather than spammy.
        if (random.nextInt(4) == 0) {
            List<String> otherForeignNations = foreignNations.stream().filter(nation -> !nation.equals(origin)).toList();
            if (!otherForeignNations.isEmpty()) {
                String secondOrigin = otherForeignNations.get(random.nextInt(otherForeignNations.size()));
                addPoliticalNewsFromNation("news.international.world_event",
                        "nation.elections_mod." + secondOrigin.toLowerCase(java.util.Locale.ROOT),
                        worldTopics[random.nextInt(worldTopics.length)], "", "", secondOrigin);
            }
        }
        nextInternationalNewsDate = date.plusDays(18 + random.nextInt(23));
        setDirty();
    }

    private void generateDailyNews(MinecraftServer server) {
        if (politicalParties.isEmpty()) return;
        Random random = new Random(date.toEpochDay() * 0x9E3779B97F4A7C15L + politicalGenerationId.hashCode());
        if (random.nextInt(5) != 0) return;
        if (random.nextInt(100) < 48) {
            String[] worldEvents = {
                    "news.world.economy_positive", "news.world.prices", "news.world.infrastructure",
                    "news.world.science", "news.world.education", "news.world.environment",
                    "news.world.diplomacy", "news.world.transport", "news.world.public_health",
                    "news.world.energy", "news.world.industry", "news.world.labour",
                    "news.world.culture", "news.world.housing", "news.world.agriculture",
                    "news.world.cybersecurity", "news.world.weather", "news.world.public_transport",
                    "news.world.trade", "news.world.budget", "news.world.public_procurement",
                    "news.world.regional_development", "news.world.public_opinion"
            };
            String key = worldEvents[random.nextInt(worldEvents.length)];
            CompoundTag government = findParty(currentRulingPartyId);
            if (government != null) {
                boolean negativeEvent = key.equals("news.world.prices") || key.equals("news.world.transport")
                        || key.equals("news.world.cybersecurity") || key.equals("news.world.weather");
                int change = negativeEvent ? -2 : 2;
                int updatedRating = Math.max(0, Math.min(100, government.getInt("rating") + change));
                government.putInt("rating", updatedRating);
                if (government.getBoolean("playerParty")) {
                    for (Map.Entry<UUID, CompoundTag> entry : playerProfiles.entrySet()) {
                        CompoundTag profile = entry.getValue();
                        if (!profile.getString("party").equals(currentRulingPartyId)) continue;
                        profile.putInt("rating", updatedRating);
                        ServerPlayer online = server.getPlayerList().getPlayer(entry.getKey());
                        if (online != null) online.getPersistentData().put("elections_mod_profile", profile.copy());
                    }
                }
            }
            addPoliticalNews(key, "", "");
        } else {
            List<CompoundTag> eligible = politicalParties.stream()
                    .filter(party -> !party.getBoolean("playerParty")
                            && !party.getString("id").equals(currentRulingPartyId)).toList();
            if (eligible.isEmpty()) return;
            CompoundTag party = eligible.get(random.nextInt(eligible.size()));
            String id = party.getString("id");
            switch (random.nextInt(11)) {
                case 0 -> addPoliticalNews("news.politics.party_statement", id, party.getString("leader"));
                case 1 -> {
                    int change = 1 + random.nextInt(4);
                    boolean rise = random.nextBoolean();
                    party.putInt("rating", Math.max(0, Math.min(100, party.getInt("rating") + (rise ? change : -change))));
                    addPoliticalNews(rise ? "news.politics.rating_rise" : "news.politics.rating_fall", id, Integer.toString(change));
                }
                case 2 -> {
                    party.putBoolean("opposition", true);
                    party.putString("oppositionTarget", currentRulingPartyId);
                    addPoliticalNews("news.politics.opposition_criticizes", id, "");
                }
                case 3 -> addPoliticalNews("news.politics.congress", id, "");
                case 4 -> addPoliticalNews("news.politics.press_conference", id, party.getString("leader"));
                case 5 -> addPoliticalNews("news.politics.membership_drive", id, "");
                case 6 -> addPoliticalNews("news.politics.policy_launch", id, "");
                case 7 -> addPoliticalNews("news.politics.parliamentary_hearing", id, "");
                case 8 -> addPoliticalNews("news.politics.no_confidence_debate", id, currentRulingPartyId);
                case 9 -> addPoliticalNews("news.politics.candidate_debate", id, party.getString("leader"));
                default -> addPoliticalNews("news.politics.government_announcement", currentRulingPartyId, "");
            }
        }
        setDirty();
        refreshPoliticalDirectory(server);
    }

    public void setSpeed(int speed, MinecraftServer server) {
        this.speed = Math.max(0, Math.min(CalendarRateMath.MAX_SPEED, speed));
        setDirty();
        // All country calendars share one world clock and one global speed.
        if (server != null) {
            for (WorldCalendar calendar : WorldCalendar.getAll(server.overworld())) {
                calendar.speed = this.speed;
                calendar.setDirty();
                calendar.sync(server);
            }
        }
    }

    public static int signatureThresholdForNation(PoliticalData.Nation nation) {
        return switch (nation) {
            case CYPRUS, LUXEMBOURG_FRENCH, LUXEMBOURG_GERMAN, BARBADOS, DOMINICA,
                    BELIZE, GUYANA, SURINAME, JAMAICA, HAITI, GAMBIA, NAMIBIA -> 30_000;
            case GEORGIA, ARMENIA, MOLDOVA, LATVIA, LITHUANIA, ESTONIA, SLOVENIA,
                    CROATIA, MONTENEGRO, IRELAND, NORWAY, FINLAND, DENMARK, ALBANIA,
                    PANAMA, URUGUAY, PARAGUAY, CHILE, PERU, BOLIVIA, GUATEMALA -> 50_000;
            default -> 100_000;
        };
    }

    public boolean beginElection(ServerPlayer player) {
        CompoundTag savedProfile = playerProfile(player.getUUID());
        if (savedProfile == null || !savedProfile.getBoolean("complete")
                || !calendarNationKey.equals(savedProfile.getString("nation"))
                || !calendarNationKey.equals(politicalRosterNation)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_setup"));
            return false;
        }
        if (electionActive) return false;
        if (secondRoundPending) return false;
        if (!date.isBefore(nextElection) && !electionInvitationIssued && electionInviteTicks <= 0) {
            electionInvitationIssued = true;
            electionInviteTicks = ELECTION_REGISTRATION_TICKS;
        }
        if (electionInviteTicks <= 0) return false;
        CompoundTag joiningProfile = player.getPersistentData().getCompound("elections_mod_profile");
        if (!joiningProfile.getBoolean("complete")
                || !joiningProfile.getString("nation").equals(politicalRosterNation)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_setup"));
            return false;
        }
        if (signaturesRequired) {
            int required = signatureThresholdForNation(parseNation(politicalRosterNation));
            int collected = Math.max(0, joiningProfile.getInt("signatureProgress"));
            if (collected < required) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.signatures_not_enough", collected, required));
                return false;
            }
        }
        if (registeredCandidates.size() >= 27 && !registeredCandidates.contains(player.getUUID())) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.candidate_limit"));
            return false;
        }
        if (PoliticalData.Nation.USA.name().equals(politicalRosterNation)) {
            UsElectionRules.Camp camp = UsElectionRules.camp(joiningProfile.getString("ideology"));
            if (camp == UsElectionRules.Camp.NONE) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.us_candidate_camp_required"));
                return false;
            }
            for (UUID registeredId : registeredCandidates) {
                CompoundTag registeredProfile = playerProfile(registeredId);
                if (UsElectionRules.camp(registeredProfile.getString("ideology")) == camp
                        && !registeredId.equals(player.getUUID())) {
                    player.sendSystemMessage(Component.translatable("message.elections_mod.us_candidate_camp_taken"));
                    return false;
                }
            }
        }
        boolean joined = registeredCandidates.add(player.getUUID());
        if (joined) electionParticipants.add(player.getUUID());
        player.sendSystemMessage(Component.translatable(joined
                ? "message.elections_mod.registered" : "message.elections_mod.already_registered"));
        setDirty();
        broadcastElectionState(player.getServer());
        return true;
    }

    private void startElection(ServerPlayer player) {
        playerVotes.clear();
        if (secondRoundPending) {
            secondRoundDate = date;
            candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
            while (candidates.size() > 2) candidates.remove(candidates.size() - 1);
            candidates.forEach(candidate -> {
                candidate.setVotes(0);
                candidate.setSupport(0);
            });
            // A voter may cast a fresh ballot in the runoff. Keep the participant
            // history, but only the two remaining candidates are barred from voting.
            secondRound = true;
            secondRoundPending = false;
        } else {
            breakCoalitions(player.getServer(), 0.09, "news.politics.coalition_broke_pre_election");
            electionParticipants.clear();
            electionParticipants.addAll(registeredCandidates);
            CompoundTag electionProfile = registeredCandidates.isEmpty()
                    ? playerProfiles.values().stream()
                        .filter(saved -> saved.getBoolean("complete")
                                && saved.getString("nation").equals(politicalRosterNation))
                        .findFirst().orElse(new CompoundTag())
                    : playerProfile(registeredCandidates.iterator().next());
            createCandidates(player);
            secondRound = false;
            electionStartDate = date;
            officeRole = "parliamentary_presidential".equals(electionProfile.getString("governmentSystem"))
                    ? "prime_minister" : "president";
        }
        List<ServerPlayer> retiredPlayers = new ArrayList<>();
        Random incidentRandom = new Random();
        // Roll once for the whole election, not once per candidate. This keeps the
        // total chance at 1.5% even when a country has a large ballot.
        if (!candidates.isEmpty() && ElectionIncidentMath.shouldTrigger(incidentRandom)) {
            Candidate candidate = candidates.remove(ElectionIncidentMath.chooseCandidateIndex(candidates.size(), incidentRandom));
            int cause = incidentRandom.nextInt(3);
            broadcastToNation(player.getServer(), Component.translatable(
                    "message.elections_mod.candidate_incident." + cause, Component.literal(candidate.name()))
                    .withStyle(ChatFormatting.YELLOW), false);
            if (candidate.player() && !candidate.playerUuid().isBlank()) {
                UUID id = UUID.fromString(candidate.playerUuid());
                String specialCause = switch (cause) {
                    case 0 -> "illness";
                    case 1 -> "injury";
                    default -> "political_assassination";
                };
                ServerPlayer retired = retirePlayer(player.getServer(), id, specialCause);
                if (retired != null) retiredPlayers.add(retired);
            } else {
                botLeaders.stream().filter(leader -> leader.hasUUID("id") && leader.getUUID("id").equals(candidate.id()))
                        .findFirst().ifPresent(leader -> replaceBotLeader(leader, incidentRandom));
            }
        }
        electionInviteTicks = 0;
        if (candidates.isEmpty()) {
            secondRound = false;
            secondRoundPending = false;
            electionInvitationIssued = false;
            hasElectionCompleted = true;
            electionParticipants.clear();
            nextElection = date.plusYears(leadershipTermYears());
            broadcastToNation(player.getServer(), 
                    Component.translatable("message.elections_mod.no_candidates").withStyle(ChatFormatting.YELLOW), false);
            setDirty();
            broadcastElectionState(player.getServer());
            for (ServerPlayer retired : retiredPlayers) {
                ModNetwork.sendToPlayer(retired, new ModNetwork.OpenSetupS2CPacket(false));
            }
            return;
        }
        electionTicks = ELECTION_DURATION_TICKS;
        electionActive = true;
        candidates.forEach(candidate -> { candidate.setVotes(0); candidate.setSupport(0.0); });
        updateSupport();
        setDirty();
        MinecraftServer server = player.getServer();
        for (ServerPlayer online : playersInThisNation(server)) {
            if (online.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
                ModNetwork.sendToPlayer(online, new OpenElectionS2CPacket());
            }
        }
        broadcastElectionState(server);
        for (ServerPlayer retired : retiredPlayers) {
            ModNetwork.sendToPlayer(retired, new ModNetwork.OpenSetupS2CPacket(false));
        }
    }

    public void castVote(ServerPlayer player, UUID candidateId) {
        CompoundTag voterProfile = playerProfile(player.getUUID());
        boolean isCurrentCandidate = candidates.stream().anyMatch(candidate -> candidate.player()
                && candidate.playerUuid().equals(player.getUUID().toString()));
        if (voterProfile == null || !voterProfile.getBoolean("complete")
                || !politicalRosterNation.equals(voterProfile.getString("nation"))
                || !ElectionBallotRules.canCastBallot(electionActive, playerVotes.containsKey(player.getUUID()), isCurrentCandidate)
                || candidates.stream().noneMatch(candidate -> candidate.id().equals(candidateId))) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_vote"));
            return;
        }
        playerVotes.put(player.getUUID(), candidateId);
        electionParticipants.add(player.getUUID());
        updateSupport();
        setDirty();
        broadcastElectionState(player.getServer());
        player.sendSystemMessage(Component.translatable("message.elections_mod.vote_recorded"));
    }

    public boolean hasVoted(UUID playerId) {
        // A voter may vote once in each round. Current candidates cannot vote;
        // prior-round participation is retained only for the historical result.
        return playerVotes.containsKey(playerId)
                || candidates.stream().anyMatch(candidate -> candidate.player()
                    && candidate.playerUuid().equals(playerId.toString()));
    }

    private void createCandidates(ServerPlayer player) {
        candidates.clear();
        CompoundTag profile = registeredCandidates.isEmpty()
                ? playerProfiles.values().stream()
                    .filter(saved -> saved.getBoolean("complete")
                            && saved.getString("nation").equals(politicalRosterNation))
                    .findFirst().orElse(new CompoundTag())
                : playerProfile(registeredCandidates.iterator().next());
        PoliticalData.Nation nation = parseNationId(politicalRosterNation);
        if (nation == null) nation = parseNation(profile.getString("nation"));
        final PoliticalData.Nation candidateNation = nation;
        Random random = new Random(date.toEpochDay() ^ player.getUUID().getLeastSignificantBits());
        if (candidateNation == PoliticalData.Nation.USA) {
            createUsCandidates(random);
            return;
        }
        for (UUID id : registeredCandidates) {
            CompoundTag candidateProfile = playerProfile(id);
            if (!candidateProfile.getBoolean("complete")
                    || !candidateProfile.getString("nation").equals(candidateNation.name())) continue;
            double campaignBoost = nextElection.toString().equals(candidateProfile.getString("campaignFor"))
                    && Integer.bitCount(candidateProfile.getInt("campaignChoices")) == 5 ? 0.25 : 0;
            Candidate candidate = new Candidate(candidateProfile.getString("name"), candidateProfile.getString("ideology"),
                    candidateProfile.getString("party"), candidateProfile.getBoolean("female"),
                    candidateProfile.contains("age") ? candidateProfile.getInt("age") : 35, 0,
                    candidateAppeal(rating(id), random) + campaignBoost,
                    true, id.toString(), candidateProfile.getString("portrait"));
            candidate.id = id;
            candidates.add(candidate);
        }
        registeredCandidates.clear();
        List<String> ideologies = PoliticalData.electionIdeologies(candidateNation);
        List<String> candidateIdeologies = new ArrayList<>();
        candidateIdeologies.add(profile.getString("ideology"));
        botLeaders.stream().filter(leader -> leader.getString("nation").equals(candidateNation.name()))
                .map(leader -> leader.getString("ideology")).forEach(candidateIdeologies::add);
        if (npcsEnabled) {
        while (botLeaders.stream().filter(leader -> leader.getString("nation").equals(candidateNation.name())).count()
                < Math.max(1, targetPartyCount - 1)) {
            PoliticalData.Gender gender = PoliticalDemographics.randomPoliticianGender(random);
            String ideology = chooseBalancedIdeology(ideologies, candidateIdeologies, random);
            candidateIdeologies.add(ideology);
            CompoundTag leader = new CompoundTag();
            leader.putUUID("id", UUID.randomUUID());
            leader.putString("nation", nation.name());
            leader.putString("ideology", ideology);
            leader.putString("party", PoliticalData.randomParty(ideology, random));
            leader.putString("name", PoliticalData.randomName(nation, gender, random));
            leader.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
            int playerAge = Math.max(18, Math.min(100, playerProfile(player.getUUID()).getInt("age")));
            int desiredYoungBots = Math.max(0, targetPartyCount / 2 - (playerAge <= 48 ? 1 : 0));
            long currentYoungBots = botLeaders.stream()
                    .filter(existing -> existing.getString("nation").equals(candidateNation.name()) && existing.getInt("age") <= 48)
                    .count();
            int generatedAge = currentYoungBots < desiredYoungBots
                    ? 33 + random.nextInt(16) : 49 + random.nextInt(16);
            leader.putInt("age", generatedAge);
            leader.putString("portrait", PortraitData.randomUnique(nation, gender, leader.getInt("age"), random, collectUsedPortraits()));
            leader.putInt("retirementAge", 68 + random.nextInt(10));
            leader.putString("nextBirthday", date.plusYears(1).toString());
            botLeaders.add(leader);
        }
        }
        if (npcsEnabled) for (CompoundTag leader : botLeaders) {
            if (!leader.getString("nation").equals(nation.name())) continue;
            Candidate candidate = new Candidate(leader.getString("name"), leader.getString("ideology"),
                    leader.getString("party"), leader.getBoolean("female"), leader.getInt("age"), 0,
                    candidateAppeal(partyRating(leader.getString("party")), random),
                    false, "", leader.getString("portrait"));
            candidate.id = leader.getUUID("id");
            candidates.add(candidate);
        }
        if (!signaturesRequired && targetPartyCount > 12 && candidates.size() > 8) {
            int cap = 4 + random.nextInt(5);
            List<Candidate> humans = candidates.stream().filter(Candidate::player).toList();
            List<Candidate> bots = candidates.stream().filter(candidate -> !candidate.player())
                    .sorted(Comparator.comparingDouble(Candidate::appeal)).toList();
            List<Candidate> limited = new ArrayList<>(humans);
            int botsToKeep = Math.max(0, cap - humans.size());
            if (botsToKeep > 0 && !bots.isEmpty()) {
                // Keep the most competitive contestants plus one genuine long-shot candidate.
                int strongCount = Math.max(0, botsToKeep - 1);
                for (int i = bots.size() - 1; i >= Math.max(0, bots.size() - strongCount); i--) limited.add(bots.get(i));
                if (botsToKeep > strongCount) limited.add(bots.get(0));
            }
            candidates.clear(); candidates.addAll(limited);
        }
    }

    private void createUsCandidates(Random random) {
        java.util.EnumMap<UsElectionRules.Camp, Candidate> ballot = new java.util.EnumMap<>(UsElectionRules.Camp.class);
        for (UUID id : registeredCandidates) {
            CompoundTag profile = playerProfile(id);
            if (!profile.getBoolean("complete") || !PoliticalData.Nation.USA.name().equals(profile.getString("nation"))) continue;
            UsElectionRules.Camp camp = UsElectionRules.camp(profile.getString("ideology"));
            if (camp == UsElectionRules.Camp.NONE || ballot.containsKey(camp)) continue;
            Candidate candidate = new Candidate(profile.getString("name"), profile.getString("ideology"),
                    profile.getString("party"), profile.getBoolean("female"), profile.getInt("age"), 0,
                    candidateAppeal(rating(id), random), true, id.toString(),
                    profile.getString("portrait"));
            candidate.id = id;
            ballot.put(camp, candidate);
        }
        registeredCandidates.clear();

        if (npcsEnabled) {
            for (UsElectionRules.Camp camp : List.of(UsElectionRules.Camp.DEMOCRAT, UsElectionRules.Camp.REPUBLICAN)) {
                if (ballot.containsKey(camp)) continue;
                String defaultIdeology = UsElectionRules.defaultIdeology(camp);
                CompoundTag leader = botLeaders.stream()
                        .filter(entry -> PoliticalData.Nation.USA.name().equals(entry.getString("nation")))
                        .filter(entry -> UsElectionRules.camp(entry.getString("ideology")) == camp)
                        .findFirst().orElse(null);
                if (leader == null) {
                    createNpcPartyWithoutBroadcast(random, defaultIdeology);
                    leader = botLeaders.stream()
                            .filter(entry -> PoliticalData.Nation.USA.name().equals(entry.getString("nation")))
                            .filter(entry -> UsElectionRules.camp(entry.getString("ideology")) == camp)
                            .findFirst().orElse(null);
                }
                if (leader != null) {
                    Candidate candidate = new Candidate(leader.getString("name"), leader.getString("ideology"),
                            leader.getString("party"), leader.getBoolean("female"), leader.getInt("age"), 0,
                            candidateAppeal(partyRating(leader.getString("party")), random),
                            false, "", leader.getString("portrait"));
                    candidate.id = leader.getUUID("id");
                    ballot.put(camp, candidate);
                }
            }
        }
        // The U.S. ballot is ordered and limited to one Democrat and one Republican.
        Candidate democrat = ballot.get(UsElectionRules.Camp.DEMOCRAT);
        Candidate republican = ballot.get(UsElectionRules.Camp.REPUBLICAN);
        if (democrat != null) candidates.add(democrat);
        if (republican != null) candidates.add(republican);
    }

    private double candidateAppeal(int politicalRating, Random random) {
        int rating = Math.max(0, Math.min(100, politicalRating));
        // Ratings matter, but personal appeal and campaign momentum can overturn
        // an incumbent's initial advantage; the current president is not guaranteed
        // to begin every immediate-start election in first place.
        return 0.85 + rating / 100.0 * 0.90 + random.nextDouble() * 0.90;
    }

    private int partyRating(String partyId) {
        return politicalParties.stream().filter(party -> party.getString("id").equals(partyId))
                .findFirst().map(party -> Math.max(0, Math.min(100, party.getInt("rating"))))
                .orElse(50);
    }

    private void replaceBotLeader(CompoundTag leader, Random random) {
        PoliticalData.Nation nation = parseNation(leader.getString("nation"));
        PoliticalData.Gender gender = PoliticalDemographics.randomPoliticianGender(random);
        leader.putUUID("id", UUID.randomUUID());
        leader.putString("name", PoliticalData.randomName(nation, gender, random));
        leader.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
        leader.putInt("age", 33 + random.nextInt(32));
        leader.putString("portrait", PortraitData.randomUnique(nation, gender, leader.getInt("age"), random, collectUsedPortraits()));
        leader.putInt("retirementAge", 68 + random.nextInt(10));
        leader.putString("nextBirthday", date.plusYears(1).toString());
        syncBotPartyRecord(leader);
    }

    private void syncBotPartyRecord(CompoundTag leader) {
        String partyId = leader.getString("party");
        for (CompoundTag party : politicalParties) {
            if (!party.getString("id").equals(partyId) || party.getBoolean("playerParty")) continue;
            party.putString("leader", leader.getString("name"));
            party.putBoolean("leaderFemale", leader.getBoolean("female"));
            party.putInt("leaderAge", leader.getInt("age"));
            party.putString("leaderPortrait", leader.getString("portrait"));
            setDirty();
            return;
        }
    }

    private void advanceDay(MinecraftServer server) {
        date = date.plusDays(1);
        if (date.getDayOfMonth() == 1) evolvePartyRatings(server);
        if (date.getMonthValue() == 1 && date.getDayOfMonth() == 1) captureYearlyPartySnapshots();
        setDirty();
        if (inaugurationPending && !date.isBefore(inaugurationDate)) {
            completeInauguration(server);
        }
        processSeparatistReferendum(server);
        processAutonomyElection(server);
        if (macedoniaWarPending && !macedoniaWarHasStarted && !date.isBefore(macedoniaWarDate)) {
            macedoniaWarPending = false;
            macedoniaWarHasStarted = true;
            macedoniaWarResolved = false;
            macedoniaWarEndDate = date.plusDays(180);
            addPoliticalNews("news.world.macedonia_war", "", "");
            broadcastToNation(server, Component.translatable("message.elections_mod.macedonia_war")
                    .withStyle(ChatFormatting.RED), false);
            refreshPoliticalDirectory(server);
        }
        if (macedoniaWarHasStarted && !macedoniaWarResolved && !date.isBefore(macedoniaWarEndDate)) {
            macedoniaWarResolved = true;
            recordWarOutcome(false, server);
            addPoliticalNews("news.world.macedonia_war_ended", "", "");
            broadcastToNation(server, Component.translatable("message.elections_mod.macedonia_war_ended")
                    .withStyle(ChatFormatting.GREEN), false);
        }
        processPostWarPolitician(server);
        generateDailyNews(server);
        generateInternationalNews(server);
        processPartyFormation(server);
        for (CompoundTag leader : botLeaders) {
            if (date.isBefore(LocalDate.parse(leader.getString("nextBirthday")))) continue;
            int age = leader.getInt("age") + 1;
            leader.putInt("age", age);
            leader.putString("nextBirthday", date.plusYears(1).toString());
            syncBotPartyRecord(leader);
            if (age >= leader.getInt("retirementAge")) {
                broadcastToNation(server, Component.translatable("message.elections_mod.bot_retired",
                        Component.literal(leader.getString("name"))).withStyle(ChatFormatting.YELLOW), false);
                replaceBotLeader(leader, new Random());
            }
        }
        for (Map.Entry<UUID, CompoundTag> entry : playerProfiles.entrySet()) {
            CompoundTag profile = entry.getValue();
            if (!profile.getBoolean("complete")) continue;
            if (signaturesRequired) {
                int signatureTarget = signatureThresholdForNation(parseNation(profile.getString("nation")));
                int signatureProgress = Math.max(0, profile.getInt("signatureProgress"));
                int dailySignatures = Math.max(500, Math.max(0, Math.min(100, profile.getInt("rating"))) * 100);
                profile.putInt("signatureProgress", Math.min(signatureTarget, signatureProgress + dailySignatures));
            }
            ServerPlayer online = server.getPlayerList().getPlayer(entry.getKey());
            if (profile.contains("nextBirthday") && !date.isBefore(LocalDate.parse(profile.getString("nextBirthday")))) {
                profile.putInt("age", profile.getInt("age") + 1);
                profile.putString("nextBirthday", BirthdayCalendar.nextBirthday(date,
                        profile.getInt("birthdayDay"), profile.getInt("birthdayMonth")).toString());
                if (profile.getInt("age") >= profile.getInt("retirementAge")) {
                    broadcastToNation(server, Component.translatable(
                            "message.elections_mod.retired", Component.literal(profile.getString("name")))
                            .withStyle(ChatFormatting.YELLOW), false);
                    ServerPlayer retired = retirePlayer(server, entry.getKey(), "old_age");
                    if (retired != null) ModNetwork.sendToPlayer(retired, new ModNetwork.OpenSetupS2CPacket(false));
                    continue;
                }
            }
            if (!date.isBefore(nextElection.minusDays(30)) && date.isBefore(nextElection)
                    && !nextElection.toString().equals(profile.getString("campaignFor"))) {
                profile.putString("campaignFor", nextElection.toString());
                profile.putInt("campaignChoices", 0);
                profile.putBoolean("campaignPending", true);
            }
            if (!date.isBefore(nextElection) && profile.getBoolean("campaignPending")) {
                profile.putBoolean("campaignPending", false);
            }
            if (!profile.getBoolean("debatePending") && !profile.getBoolean("debateActive")
                    && isValidDate(profile.getString("debateNextInviteDate"))
                    && !date.isBefore(LocalDate.parse(profile.getString("debateNextInviteDate")))) {
                CompoundTag ownParty = findParty(profile.getString("party"));
                String ownCoalition = ownParty == null ? "" : ownParty.getString("coalitionId");
                List<CompoundTag> opponents = politicalParties.stream()
                        .filter(party -> !party.getBoolean("playerParty")
                                && !party.getString("id").equals(profile.getString("party")))
                        .filter(party -> ownCoalition.isBlank() || !ownCoalition.equals(party.getString("coalitionId")))
                        .toList();
                if (!opponents.isEmpty()) {
                    CompoundTag opponent = opponents.get(new Random(date.toEpochDay() ^ entry.getKey().getLeastSignificantBits())
                            .nextInt(opponents.size()));
                    profile.putBoolean("debatePending", true);
                    profile.putBoolean("debatePlayerInitiated", false);
                    profile.putString("debateLastBotReplyKey", "");
                    profile.putInt("debateTopicClosedRound", -1);
                    profile.putString("debateOpponentName", opponent.getString("leader"));
                    profile.putString("debateOpponentParty", opponent.getString("id"));
                    profile.putInt("debateOpponentRating", Math.max(0, Math.min(100, opponent.getInt("rating"))));
                    profile.putString("debateOpponentTwoName", "");
                    profile.putString("debateOpponentTwoParty", "");
                    profile.putInt("debateOpponentTwoRating", 0);
                    profile.putString("debateNextInviteDate", date.plusYears(2).toString());
                    setDirty();
                } else {
                    profile.putString("debateNextInviteDate", date.plusMonths(1).toString());
                }
            }
            if (online != null) {
                online.getPersistentData().put("elections_mod_profile", profile.copy());
                sendPendingDecisions(online);
            }
        }
        if (parliamentaryCycleInitialized && !inaugurationPending && !parliamentaryElectionPending
                && !parliamentaryElectionActive && !date.isBefore(nextParliamentaryElectionDate)) {
            scheduleParliamentaryElection(server);
        }
        if (parliamentaryElectionPending && !date.isBefore(parliamentaryElectionDate)
                && !parliamentaryElectionActive) {
            startParliamentaryElection(server);
        }
        if (secondRoundPending && !date.isBefore(secondRoundDate)) {
            List<ServerPlayer> countryPlayers = playersInThisNation(server);
            if (!countryPlayers.isEmpty()) startElection(countryPlayers.get(0));
        }
    }

    /**
     * Political approval is not frozen at 100%. Every party experiences a monthly
     * public-mood shift; incumbents face extra governing fatigue, while popular reforms
     * can still improve their rating. Player-party ratings are mirrored to profiles.
     */
    private void evolvePartyRatings(MinecraftServer server) {
        if (politicalParties.isEmpty()) return;
        Random random = new Random(date.toEpochDay() ^ politicalGenerationId.hashCode() ^ 0x74A11L);
        boolean changed = false;
        for (CompoundTag party : politicalParties) {
            int oldRating = Math.max(0, Math.min(100, party.getInt("rating")));
            boolean ruling = party.getString("id").equals(currentRulingPartyId);
            int nextRating = PartyRatingMath.apply(oldRating, PartyRatingMath.monthlyChange(ruling, random));
            if (nextRating == oldRating) continue;
            party.putInt("rating", nextRating);
            changed = true;
            if (party.getBoolean("playerParty")) {
                try {
                    UUID owner = UUID.fromString(party.getString("ownerUuid"));
                    CompoundTag profile = playerProfiles.get(owner);
                    if (profile != null) {
                        profile.putInt("rating", nextRating);
                        ServerPlayer online = server == null ? null : server.getPlayerList().getPlayer(owner);
                        if (online != null) online.getPersistentData().put("elections_mod_profile", profile.copy());
                    }
                } catch (IllegalArgumentException ignored) { }
            }
        }
        if (changed) {
            setDirty();
            refreshPoliticalDirectory(server);
        }
    }

    /** Stores a comparable annual snapshot for the player's My Party overview. */
    private void captureYearlyPartySnapshots() {
        if (politicalParties.isEmpty()) return;
        Map<String, Double> weights = new HashMap<>();
        double total = 0.0;
        for (CompoundTag party : politicalParties) {
            double weight = 0.45 + Math.max(0, Math.min(100, party.getInt("rating"))) / 100.0 * 1.85;
            if (party.getString("id").equals(currentRulingPartyId)) weight *= 1.08;
            if (!party.getString("coalitionId").isBlank()) weight *= 1.04;
            weights.put(party.getString("id"), weight);
            total += weight;
        }
        if (total <= 0.0) return;
        for (CompoundTag party : politicalParties) {
            String id = party.getString("id");
            int supportPercent = (int)Math.round(weights.getOrDefault(id, 0.0) / total * 100.0);
            if (party.contains("annualSnapshotDate")) {
                party.putInt("previousYearRating", party.getInt("annualRatingSnapshot"));
                party.putInt("previousYearSupportPercent", party.getInt("annualSupportSnapshot"));
                party.putString("previousYearSnapshotDate", party.getString("annualSnapshotDate"));
            }
            party.putInt("annualRatingSnapshot", Math.max(0, Math.min(100, party.getInt("rating"))));
            party.putInt("annualSupportSnapshot", supportPercent);
            party.putString("annualSnapshotDate", date.toString());
        }
        setDirty();
    }

    private ServerPlayer retirePlayer(MinecraftServer server, UUID playerId, String specialDeathCause) {
        CompoundTag profile = playerProfiles.get(playerId);
        if (profile == null) return null;
        profile.putBoolean("complete", false);
        profile.putBoolean("retired", true);
        profile.putBoolean("lifeEndedBySpecialDeath", true);
        profile.putString("specialDeathCause", specialDeathCause == null ? "special" : specialDeathCause);
        profile.putBoolean("campaignPending", false);
        registeredCandidates.remove(playerId);
        if (playerHoldsOffice(playerId)) {
            officeHolderUuid = "";
            playerHoldsOffice = false;
        }
        ServerPlayer online = server.getPlayerList().getPlayer(playerId);
        if (online != null) online.getPersistentData().put("elections_mod_profile", profile.copy());
        setDirty();
        return online;
    }

    public void tick(ServerLevel level) {
        if (!level.dimension().equals(Level.OVERWORLD)) return;
        MinecraftServer server = level.getServer();
        // Country calendars advance only while at least one player of that country is online.
        // A player from another country must never trigger this nation's election cycle.
        List<ServerPlayer> countryPlayers = playersInThisNation(server);
        if (countryPlayers.isEmpty()) return;
        int serverTick = server.getTickCount();
        if (serverTick == lastProcessedServerTick) return;
        lastProcessedServerTick = serverTick;
        tickDebates(server);
        if (speed > 0 && !electionActive && !parliamentaryElectionActive) {
            // The 10-second registration window continues to advance the calendar so
            // signature collection remains possible before the ballot opens.
            CalendarRateMath.Advance calendarAdvance = CalendarRateMath.advance(dayTicks, speed);
            dayTicks = calendarAdvance.remainingTicks();
            for (int day = 0; day < calendarAdvance.days(); day++) {
                advanceDay(level.getServer());
                if (electionActive) break;
            }
        }
        if (speed > 0 && electionInviteTicks > 0 && !countryPlayers.isEmpty()) {
            electionInviteTicks--;
            setDirty();
        }
        if (electionInviteTicks == 0 && electionInvitationIssued && !electionActive && !secondRoundPending
                && !countryPlayers.isEmpty()) {
            // Registration is optional. If nobody entered the ballot, NPC candidates
            // still contest the election and everyone in the country can watch it.
            startElection(countryPlayers.get(0));
        }
        if (speed > 0 && !electionActive && !secondRoundPending && !electionInvitationIssued
                && !date.isBefore(nextElection) && !countryPlayers.isEmpty()) {
            electionInvitationIssued = true;
            electionInviteTicks = ELECTION_REGISTRATION_TICKS;
            setDirty();
            broadcastElectionState(level.getServer());
        }
        if (electionActive && speed > 0) {
            electionTicks--;
            if (electionTicks % 20 == 0) {
                evolvePolling();
                // Every ballot, including the U.S. two-camp ballot and the runoff, uses
                // the full timed campaign. Support thresholds must never finish it early.
                broadcastElectionState(level.getServer());
            }
            if (electionActive && electionTicks <= 0) finishElection(level.getServer());
        }
        if (parliamentaryElectionActive && speed > 0) {
            parliamentaryElectionTicks--;
            if (parliamentaryElectionTicks % 20 == 0) {
                updateParliamentSupport(new Random(date.toEpochDay() + parliamentaryElectionTicks));
                broadcastParliamentState(level.getServer());
            }
            if (parliamentaryElectionActive && parliamentaryElectionTicks <= 0) {
                finishParliamentaryElection(level.getServer());
            }
        }

        if (++syncTicks >= 20) {
            syncTicks = 0;
            sync(level.getServer());
        }
    }

    private void evolvePolling() {
        Random random = new Random(date.toEpochDay() * 31 + electionTicks + candidates.size());
        double volatility = PoliticalData.Nation.USA.name().equals(politicalRosterNation) ? 0.024 : 0.008;
        candidates.forEach(candidate -> candidate.setAppeal(Math.max(0.35,
                Math.min(3.25, candidate.appeal() + random.nextDouble() * volatility - volatility / 2.0))));
        updateSupport();
    }

    private void updateSupport() {
        double progress = Math.min(1.0, Math.max(0.0,
                (ELECTION_DURATION_TICKS - electionTicks) / (double) ELECTION_DURATION_TICKS));
        double[] appealWeights = candidates.stream().mapToDouble(candidate -> Math.max(0.0, candidate.appeal())).toArray();
        List<Integer> humanChoices = new ArrayList<>();
        for (UUID choice : playerVotes.values()) {
            for (int i = 0; i < candidates.size(); i++) {
                if (candidates.get(i).id().equals(choice)) {
                    humanChoices.add(i);
                    break;
                }
            }
        }
        double[] shares = AiVoteMath.supportShares(appealWeights, aiVotesEnabled, humanChoices, progress);
        for (int i = 0; i < candidates.size(); i++) {
            candidates.get(i).setSupport(shares[i]);
        }
        for (Candidate candidate : candidates) {
            candidate.setVotes(candidate.support() * 10_000.0);
        }
        candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
        setDirty();
    }

    private void shareMultiplayerElectionResults(MinecraftServer server, Candidate winner) {
        if (server == null || politicalRosterNation.isBlank()) return;
        String electionDate = "%02d.%02d.%04d".formatted(electionStartDate.getDayOfMonth(),
                electionStartDate.getMonthValue(), electionStartDate.getYear());
        List<CompoundTag> playerResults = presidentialCandidateHistory.stream()
                .filter(entry -> entry.getBoolean("player") && electionDate.equals(entry.getString("date")))
                .toList();
        if (playerResults.isEmpty()) return;

        for (WorldCalendar other : WorldCalendar.getAll(server.overworld())) {
            if (other == this || other.politicalRosterNation.isBlank()
                    || other.politicalRosterNation.equals(politicalRosterNation)
                    || other.playerProfiles.values().stream().noneMatch(profile -> profile.getBoolean("complete"))) continue;
            for (CompoundTag result : playerResults) {
                UUID candidateId;
                try {
                    candidateId = UUID.fromString(result.getString("candidateId"));
                } catch (IllegalArgumentException invalidId) {
                    continue;
                }
                Candidate participant = new Candidate(result.getString("name"), result.getString("ideology"),
                        result.getString("party"), result.getBoolean("female"), result.getInt("age"),
                        result.getDouble("support"), 1.0, true, candidateId.toString(), result.getString("portrait"));
                participant.id = candidateId;
                boolean won = winner != null && winner.id().equals(candidateId);
                other.receiveForeignPlayerElectionResult(politicalRosterNation, participant,
                        partyNewsLabel(participant.party()), won,
                        (int)Math.round(participant.support() * 100.0), result.getString("office").isBlank()
                                ? officeRole : result.getString("office"));
            }
            other.setDirty();
            other.refreshPoliticalDirectory(server);
        }
    }

    private String partyNewsLabel(String partyId) {
        CompoundTag party = findParty(partyId);
        if (party != null) {
            String displayName = party.getString("displayName");
            if (!displayName.isBlank()) return displayName;
            String customNameKey = party.getString("customNameKey");
            if (!customNameKey.isBlank()) return customNameKey;
        }
        return partyId == null ? "" : partyId;
    }

    private void receiveForeignPlayerElectionResult(String originNation, Candidate participant, String partyLabel,
                                                    boolean won, int support, String office) {
        CompoundTag entry = new CompoundTag();
        entry.putString("date", formattedDate());
        entry.putString("key", won ? "news.multiplayer.player_election_won"
                : "news.multiplayer.player_election_lost");
        entry.putString("arg1", participant.name());
        entry.putString("arg2", partyLabel);
        entry.putString("arg3", "office.elections_mod." + office);
        entry.putString("arg4", Integer.toString(Math.max(0, Math.min(100, support))));
        entry.putString("originNation", originNation);
        entry.putBoolean("foreignNews", true);
        appendPoliticalNews(entry);
        // Cross-border news is journal-only: do not send party or congress alerts in chat.
        setDirty();
    }

    private void finishElection(MinecraftServer server) {
        electionActive = false;
        boolean wasSecondRound = secondRound;
        if (!aiVotesEnabled && playerVotes.isEmpty()) {
            electionActive = false;
            secondRoundPending = false;
            secondRound = false;
            electionTicks = 0;
            electionInviteTicks = 0;
            electionInvitationIssued = false;
            hasElectionCompleted = false;
            candidates.clear();
            registeredCandidates.clear();
            electionParticipants.clear();
            playerVotes.clear();
            nextElection = date.plusDays(30);
            broadcastToNation(server, Component.translatable("message.elections_mod.no_human_votes")
                    .withStyle(ChatFormatting.YELLOW), false);
            setDirty();
            broadcastElectionState(server);
            refreshPoliticalDirectory(server);
            return;
        }
        candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
        Candidate winner = candidates.isEmpty() ? null : candidates.get(0);
        if (winner != null && winner.player()) {
            try {
                CompoundTag winnerProfile = playerProfile(UUID.fromString(winner.playerUuid()));
                String winnerSystem = winnerProfile.getString("governmentSystem");
                if (!winnerSystem.isBlank()) {
                    officeRole = "parliamentary_presidential".equals(winnerSystem) ? "prime_minister" : "president";
                }
            } catch (IllegalArgumentException ignored) {
                // Keep the calendar's current office label if legacy player UUID data is malformed.
            }
        }
        if (wasSecondRound) offerLandslideChallenge(winner, server);
        double requiredWinningSupport = wasSecondRound ? 0.58 : 0.45;
        boolean finalResult = wasSecondRound || (winner != null && winner.support() >= requiredWinningSupport);
        if (finalResult) {
            savePresidentialResult(server, winner, candidates.size() > 1 ? candidates.get(1) : null);
            rememberMissedElectionResult(server, winner);
            shareMultiplayerElectionResults(server, winner);
        } else rememberPresidentialCandidates();
        if (winner != null && winner.support() >= requiredWinningSupport) {
            broadcastToNation(server, Component.translatable("message.elections_mod.winner",
                    Component.literal(winner.name()), Component.literal(Math.round(winner.support() * 100) + "%"),
                    Component.translatable("office.elections_mod." + officeRole)).withStyle(ChatFormatting.GOLD), false);
            celebratePlayerWinner(server, winner);
            scheduleInauguration(winner, server);
            hasElectionCompleted = true;
            electionInvitationIssued = false;
            electionInviteTicks = 0;
            candidates.clear();
            electionParticipants.clear();
            secondRound = false;
        } else if (!secondRound) {
            secondRoundPending = true;
            secondRoundDate = ExecutiveElectionTimeline.secondRoundDate(date);
            broadcastToNation(server, Component.translatable(
                    "message.elections_mod.second_round_scheduled", Component.literal(formatDate(secondRoundDate)))
                    .withStyle(ChatFormatting.YELLOW), false);
        } else {
            if (winner != null) broadcastToNation(server, Component.translatable("message.elections_mod.winner",
                    Component.literal(winner.name()), Component.literal(Math.round(winner.support() * 100) + "%"),
                    Component.translatable("office.elections_mod." + officeRole)).withStyle(ChatFormatting.GOLD), false);
            celebratePlayerWinner(server, winner);
            if (winner != null) scheduleInauguration(winner, server);
            hasElectionCompleted = true;
            electionInvitationIssued = false;
            electionInviteTicks = 0;
            candidates.clear();
            electionParticipants.clear();
            secondRound = false;
        }
        if (hasElectionCompleted && !secondRoundPending) {
            breakCoalitions(server, 0.25, "news.politics.coalition_broke_post_election");
            resolveMacedonianElection(winner);
        }
        setDirty();
        broadcastElectionState(server);
        refreshPoliticalDirectory(server);
    }

    private void rememberMissedElectionResult(MinecraftServer server, Candidate winner) {
        latestExecutiveResultDate = date.toString();
        latestExecutiveResultWinner = winner == null ? "—" : winner.name();
        latestExecutiveResultOffice = officeRole;
        latestExecutiveResultSupport = winner == null ? 0 : (int)Math.round(winner.support() * 100.0);
        latestExecutiveElectionParticipants.clear();
        latestExecutiveElectionParticipants.addAll(electionParticipants);
        // Mark the result as delivered only for players who belong to this country's calendar.
        for (ServerPlayer online : playersInThisNation(server)) {
            CompoundTag profile = playerProfiles.get(online.getUUID());
            if (profile != null && profile.getBoolean("complete")) {
                profile.putString("lastNotifiedExecutiveResult", latestExecutiveResultDate);
            }
        }
        setDirty();
    }

    /** Sends the most recent result once to an eligible player who was not an election participant. */
    public void notifyMissedExecutiveElection(ServerPlayer player) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (!isProfileForThisNation(profile) || latestExecutiveResultDate.isBlank()
                || latestExecutiveElectionParticipants.contains(player.getUUID())
                || latestExecutiveResultDate.equals(profile.getString("lastNotifiedExecutiveResult"))) return;
        player.sendSystemMessage(Component.translatable("message.elections_mod.missed_election_winner",
                Component.literal(latestExecutiveResultWinner), latestExecutiveResultSupport,
                Component.translatable("office.elections_mod." + latestExecutiveResultOffice))
                .withStyle(ChatFormatting.GOLD));
        profile.putString("lastNotifiedExecutiveResult", latestExecutiveResultDate);
        playerProfiles.put(player.getUUID(), profile.copy());
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        setDirty();
    }

    private void rememberPresidentialCandidates() {
        String electionDate = "%02d.%02d.%04d".formatted(electionStartDate.getDayOfMonth(),
                electionStartDate.getMonthValue(), electionStartDate.getYear());
        for (Candidate candidate : candidates) {
            String candidateId = candidate.id().toString();
            CompoundTag entry = presidentialCandidateHistory.stream()
                    .filter(saved -> saved.getString("candidateId").equals(candidateId)
                            && saved.getString("date").equals(electionDate))
                    .findFirst().orElse(null);
            if (entry == null) {
                entry = new CompoundTag();
                entry.putString("candidateId", candidateId);
                entry.putString("date", electionDate);
                entry.putString("name", candidate.name());
                entry.putString("party", candidate.party());
                entry.putString("ideology", candidate.ideology());
                entry.putBoolean("female", candidate.female());
                entry.putInt("age", candidate.age());
                entry.putString("portrait", candidate.portrait());
                entry.putBoolean("player", candidate.player());
                entry.putString("playerUuid", candidate.player() ? candidate.playerUuid() : "");
                entry.putBoolean("winner", false);
                presidentialCandidateHistory.add(entry);
            }
            entry.putDouble("support", candidate.support());
            entry.putString("round", "first");
            entry.putString("office", officeRole);
        }
        while (presidentialCandidateHistory.size() > 160) presidentialCandidateHistory.remove(0);
        setDirty();
    }

    private void savePresidentialResult(MinecraftServer server, Candidate winner, Candidate opposition) {
        latestPresidentialDate = "%02d.%02d.%04d".formatted(electionStartDate.getDayOfMonth(),
                electionStartDate.getMonthValue(), electionStartDate.getYear());
        LocalDate nextDate = ExecutiveElectionTimeline.nextExecutiveElectionDate(
                ExecutiveElectionTimeline.inaugurationDate(date), leadershipTermYears());
        latestPresidentialNextDate = "%02d.%02d.%04d".formatted(nextDate.getDayOfMonth(), nextDate.getMonthValue(), nextDate.getYear());
        deduplicateBotLeaders();
        latestPresidentialWinner = winner == null ? "—" : winner.name();
        latestPresidentialWinnerParty = winner == null ? "" : winner.party();
        latestPresidentialOpposition = opposition == null ? "—" : opposition.name();
        latestPresidentialOppositionParty = opposition == null ? "" : opposition.party();
        latestPresidentialOffice = officeRole;
        latestPresidentialWinnerSupport = winner == null ? 0 : (int)Math.round(winner.support() * 100);
        latestPresidentialOppositionSupport = opposition == null ? 0 : (int)Math.round(opposition.support() * 100);

        rememberPresidentialCandidates();
        for (Candidate candidate : candidates) {
            String candidateId = candidate.id().toString();
            CompoundTag entry = presidentialCandidateHistory.stream()
                    .filter(saved -> saved.getString("candidateId").equals(candidateId)
                            && saved.getString("date").equals(latestPresidentialDate))
                    .findFirst().orElse(null);
            if (entry == null) {
                entry = new CompoundTag();
                entry.putString("candidateId", candidateId);
                entry.putString("date", latestPresidentialDate);
                entry.putString("name", candidate.name());
                entry.putString("party", candidate.party());
                entry.putString("ideology", candidate.ideology());
                entry.putBoolean("female", candidate.female());
                entry.putInt("age", candidate.age());
                entry.putString("portrait", candidate.portrait());
                entry.putBoolean("player", candidate.player());
                entry.putString("playerUuid", candidate.player() ? candidate.playerUuid() : "");
                presidentialCandidateHistory.add(entry);
            }
            entry.putString("nextDate", latestPresidentialNextDate);
            entry.putString("office", officeRole);
            entry.putDouble("support", candidate.support());
            entry.putString("round", secondRound ? "second" : "first");
            entry.putBoolean("winner", winner != null && candidate.id().equals(winner.id()));
            CompoundTag partyRecord = findParty(candidate.party());
            if (partyRecord != null) {
                ListTag history = partyRecord.getList("electionHistory", 10);
                String historyDate = latestPresidentialDate;
                boolean alreadySaved = false;
                for (int historyIndex = 0; historyIndex < history.size(); historyIndex++) {
                    CompoundTag saved = history.getCompound(historyIndex);
                    if (saved.getString("type").equals("executive") && saved.getString("date").equals(historyDate)
                            && saved.getString("office").equals(officeRole)) {
                        alreadySaved = true;
                        break;
                    }
                }
                if (!alreadySaved) {
                    CompoundTag snapshot = new CompoundTag();
                    snapshot.putString("type", "executive");
                    snapshot.putString("date", historyDate);
                    snapshot.putString("office", officeRole);
                    snapshot.putDouble("support", candidate.support());
                    snapshot.putInt("rating", partyRecord.getInt("rating"));
                    snapshot.putInt("seats", -1);
                    history.add(snapshot);
                    while (history.size() > 8) history.remove(0);
                    partyRecord.put("electionHistory", history);
                }
            }
        }
        // Keep a manageable, persistent history across multiple election cycles.
        while (presidentialCandidateHistory.size() > 160) presidentialCandidateHistory.remove(0);

        String winnerName = winner == null ? "—" : winner.name();
        String oppositionName = opposition == null ? "—" : opposition.name();
        broadcastToNation(server, Component.translatable(
                "message.elections_mod.presidential_results",
                Component.translatable("office.elections_mod." + officeRole),
                Component.literal(winnerName), Component.literal(resolvePartyName(latestPresidentialWinnerParty)),
                latestPresidentialWinnerSupport + "%", Component.literal(oppositionName),
                Component.literal(resolvePartyName(latestPresidentialOppositionParty)),
                latestPresidentialOppositionSupport + "%", Component.literal(latestPresidentialNextDate))
                .withStyle(ChatFormatting.GOLD), false);
        setDirty();
    }

    private void scheduleInauguration(Candidate winner, MinecraftServer server) {
        if (winner == null) return;
        inaugurationPending = true;
        inaugurationDate = ExecutiveElectionTimeline.inaugurationDate(date);
        presidentElectUuid = winner.player() ? winner.playerUuid() : "";
        presidentElectName = winner.name();
        presidentElectPartyId = winner.party();
        presidentElectRole = officeRole;
        // The next executive election is measured from the start of the new term,
        // not from the election day or the later parliamentary election.
        nextElection = ExecutiveElectionTimeline.nextExecutiveElectionDate(inaugurationDate, leadershipTermYears());
        addPoliticalNews("news.politics.inauguration_scheduled", winner.name(), formatDate(inaugurationDate));
        broadcastToNation(server, Component.translatable(
                "message.elections_mod.inauguration_scheduled", Component.literal(winner.name()),
                Component.translatable("office.elections_mod." + presidentElectRole),
                Component.literal(formatDate(inaugurationDate))).withStyle(ChatFormatting.AQUA), false);
        setDirty();
    }

    private void completeInauguration(MinecraftServer server) {
        if (!inaugurationPending) return;
        inaugurationPending = false;
        officeRole = presidentElectRole;
        officeHolderUuid = presidentElectUuid;
        playerHoldsOffice = !officeHolderUuid.isBlank();
        setCurrentRulingParty(presidentElectPartyId);
        addPoliticalNews("news.politics.inauguration", presidentElectName, "office.elections_mod." + officeRole);
        broadcastToNation(server, Component.translatable(
                "message.elections_mod.inauguration_today", Component.literal(presidentElectName),
                Component.translatable("office.elections_mod." + officeRole)).withStyle(ChatFormatting.GOLD), false);
        // Parliament is elected five months after the executive takes office.
        scheduleParliamentaryElection(server, ExecutiveElectionTimeline.parliamentaryElectionDate(date));
        setDirty();
        broadcastElectionState(server);
        refreshPoliticalDirectory(server);
    }

    private void scheduleParliamentaryElection(MinecraftServer server) {
        scheduleParliamentaryElection(server, date.plusMonths(1));
    }

    private void scheduleParliamentaryElection(MinecraftServer server, LocalDate targetDate) {
        parliamentaryElectionPending = true;
        parliamentaryElectionActive = false;
        parliamentaryElectionTicks = 0;
        parliamentaryElectionDate = targetDate;
        nextParliamentaryElectionDate = targetDate;
        addPoliticalNews("news.politics.parliament_scheduled", parliamentaryElectionDate().toString(), "");
        broadcastToNation(server, Component.translatable(
                "message.elections_mod.parliament_scheduled", Component.literal(parliamentaryElectionDate()))
                .withStyle(ChatFormatting.AQUA), false);
    }

    private void startParliamentaryElection(MinecraftServer server) {
        breakCoalitions(server, 0.09, "news.politics.coalition_broke_pre_election");
        if (politicalParties.isEmpty()) {
            parliamentaryElectionPending = false;
            return;
        }
        parliamentaryElectionPending = false;
        parliamentaryElectionActive = true;
        parliamentaryElectionTicks = ELECTION_DURATION_TICKS;
        parliamentaryResults.clear();
        Random random = new Random(date.toEpochDay() ^ politicalGenerationId.hashCode());
        for (CompoundTag party : politicalParties) {
            CompoundTag result = new CompoundTag();
            result.putString("id", party.getString("id"));
            result.putString("leader", party.getString("leader"));
            result.putBoolean("leaderFemale", party.getBoolean("leaderFemale"));
            result.putInt("leaderAge", party.getInt("leaderAge"));
            result.putString("ideology", party.getString("ideology"));
            result.putString("portrait", party.getString("leaderPortrait"));
            result.putBoolean("playerParty", party.getBoolean("playerParty"));
            result.putInt("parliamentColor", Math.floorMod(party.getInt("parliamentColor"), ParliamentColors.size()));
            result.putInt("rating", Math.max(0, Math.min(100, party.getInt("rating"))));
            double weight = 0.45 + result.getInt("rating") / 100.0 * 1.85;
            weight *= 0.92 + random.nextDouble() * 0.16;
            if (party.getString("id").equals(currentRulingPartyId)) weight *= 1.08;
            if (!party.getString("coalitionId").isBlank()) weight *= 1.04;
            result.putDouble("weight", weight);
            result.putDouble("baseWeight", weight);
            result.putDouble("support", 0.0);
            result.putInt("seats", 0);
            parliamentaryResults.add(result);
        }
        // Polling begins at zero. The first update will only reveal the first small
        // portion of the electorate, then fill gradually over the full election timer.
        broadcastToNation(server, Component.translatable(
                "message.elections_mod.parliament_started", parliamentSeatCount)
                .withStyle(ChatFormatting.GOLD), false);
        addPoliticalNews("news.politics.parliament_started", Integer.toString(parliamentSeatCount), "");
        for (ServerPlayer player : playersInThisNation(server)) {
            ModNetwork.sendToPlayer(player, new ModNetwork.OpenParliamentS2CPacket());
        }
        broadcastParliamentState(server);
        setDirty();
    }

    private void updateParliamentSupport(Random random) {
        if (parliamentaryResults.isEmpty()) return;
        double progress = Math.max(0.0, Math.min(1.0,
                (ELECTION_DURATION_TICKS - parliamentaryElectionTicks) / (double) ELECTION_DURATION_TICKS));
        double total = 0.0;
        double[] baseWeights = new double[parliamentaryResults.size()];
        for (int i = 0; i < parliamentaryResults.size(); i++) {
            CompoundTag result = parliamentaryResults.get(i);
            double baseline = Math.max(0.01, result.contains("baseWeight")
                    ? result.getDouble("baseWeight") : result.getDouble("weight"));
            // Small bounded polling noise around the stable party rating; no cumulative random walk.
            double adjusted = baseline * (0.99 + random.nextDouble() * 0.02);
            baseWeights[i] = adjusted;
            total += adjusted;
        }
        if (total <= 0.0) return;
        double[] finalShares = new double[parliamentaryResults.size()];
        for (int i = 0; i < parliamentaryResults.size(); i++) {
            finalShares[i] = baseWeights[i] / total;
            parliamentaryResults.get(i).putDouble("support", finalShares[i] * progress);
        }
        NationElectionData.Allocation allocation = currentElectionProfile().allocation();
        int[] projectedSeats = ParliamentMath.apportionSeats(finalShares, parliamentSeatCount, allocation);
        for (int i = 0; i < projectedSeats.length; i++) {
            int visibleSeats = progress >= 0.999 ? projectedSeats[i] : (int)Math.floor(projectedSeats[i] * progress);
            parliamentaryResults.get(i).putInt("seats", visibleSeats);
        }
        parliamentaryResults.sort(Comparator.comparingDouble((CompoundTag entry) -> entry.getDouble("support")).reversed());
        setDirty();
    }

    private void finishParliamentaryElection(MinecraftServer server) {
        parliamentaryElectionActive = false;
        parliamentaryElectionPending = false;
        parliamentaryElectionTicks = 0;
        LocalDate nextParliament = date.plusYears(parliamentTermYears());
        if (!parliamentaryResults.isEmpty()) {
            CompoundTag winner = parliamentaryResults.get(0);
            CompoundTag opposition = parliamentaryResults.size() > 1 ? parliamentaryResults.get(1) : null;
            latestParliamentaryDate = formattedDate();
            latestParliamentaryNextDate = "%02d.%02d.%04d".formatted(nextParliament.getDayOfMonth(),
                    nextParliament.getMonthValue(), nextParliament.getYear());
            broadcastToNation(server, Component.translatable(
                    "message.elections_mod.parliament_results_summary",
                    Component.literal(winner.getString("leader")),
                    Math.round(winner.getDouble("support") * 100), winner.getInt("seats"),
                    Component.literal(opposition == null ? "—" : opposition.getString("leader")),
                    opposition == null ? 0 : Math.round(opposition.getDouble("support") * 100),
                    opposition == null ? 0 : opposition.getInt("seats"),
                    Component.literal(latestParliamentaryNextDate)).withStyle(ChatFormatting.GOLD), false);
            addPoliticalNews("news.politics.parliament_result", winner.getString("leader"),
                    Integer.toString(winner.getInt("seats")));
            for (CompoundTag result : parliamentaryResults) {
                for (CompoundTag party : politicalParties) {
                    if (party.getString("id").equals(result.getString("id"))) {
                        if (party.contains("lastElectionSupport")) {
                            party.putDouble("previousElectionSupport", party.getDouble("lastElectionSupport"));
                            party.putString("previousElectionDate", party.getString("lastElectionDate"));
                        }
                        party.putInt("parliamentSeats", result.getInt("seats"));
                        party.putDouble("lastElectionSupport", result.getDouble("support"));
                        party.putString("lastElectionDate", formattedDate());
                        ListTag partyHistory = party.getList("electionHistory", 10);
                        CompoundTag snapshot = new CompoundTag();
                        snapshot.putString("date", formattedDate());
                        snapshot.putDouble("support", result.getDouble("support"));
                        snapshot.putInt("seats", result.getInt("seats"));
                        snapshot.putInt("rating", result.getInt("rating"));
                        partyHistory.add(snapshot);
                        while (partyHistory.size() > 8) partyHistory.remove(0);
                        party.put("electionHistory", partyHistory);
                    }
                }
                broadcastToNation(server, Component.translatable(
                        "message.elections_mod.parliament_party_result",
                        Component.literal(resolvePartyName(result.getString("id"))),
                        Math.round(result.getDouble("support") * 100), result.getInt("seats")), false);
            }
        }
        deduplicateBotLeaders();
        parliamentaryCycleInitialized = true;
        nextParliamentaryElectionDate = nextParliament;
        breakCoalitions(server, 0.25, "news.politics.coalition_broke_post_election");
        setDirty();
        broadcastParliamentState(server);
        refreshPoliticalDirectory(server);
    }

    private void breakCoalitions(MinecraftServer server, double chance, String newsKey) {
        Set<String> checked = new LinkedHashSet<>();
        Random random = new Random(date.toEpochDay() ^ politicalGenerationId.hashCode() ^ (long)(chance * 10_000));
        for (CompoundTag party : politicalParties) {
            String coalitionId = party.getString("coalitionId");
            if (coalitionId.isBlank() || !checked.add(coalitionId) || random.nextDouble() >= chance) continue;
            List<CompoundTag> formerMembers = politicalParties.stream()
                    .filter(member -> coalitionId.equals(member.getString("coalitionId"))).toList();
            if (formerMembers.size() < 2) continue;
            for (CompoundTag member : formerMembers) {
                member.putString("coalitionId", "");
                member.putInt("relation", Math.max(-100, member.getInt("relation") - 6));
            }
            addPoliticalNews(newsKey, formerMembers.get(0).getString("id"), formerMembers.get(1).getString("id"));
            broadcastToNation(server, Component.translatable(newsKey,
                    Component.literal(resolvePartyName(formerMembers.get(0).getString("id"))),
                    Component.literal(resolvePartyName(formerMembers.get(1).getString("id"))))
                    .withStyle(ChatFormatting.YELLOW), false);
        }
    }

    private String resolvePartyName(String id) {
        if (id == null || id.isBlank()) return "—";
        CompoundTag savedParty = findParty(id);
        if (savedParty != null && !savedParty.getString("customNameKey").isBlank()) {
            return Component.translatable(savedParty.getString("customNameKey")).getString();
        }
        if (id.startsWith("party.elections_mod.")) return Component.translatable(id).getString();
        if (!id.startsWith("partyset:")) return id;
        String[] parts = id.split(":");
        if (parts.length == 3) {
            try {
                int suffix = Integer.parseInt(parts[2]);
                String prefix = Component.translatable("party.elections_mod.prefix." + parts[1]).getString();
                if (Set.of(3, 4, 8, 10, 13, 14, 15, 24, 25, 26, 27, 28, 36, 38, 39, 45, 47, 49).contains(suffix)) {
                    prefix = masculineRussianPartyPrefix(parts[1], prefix);
                }
                return prefix + " " + Component.translatable("party.elections_mod.suffix." + suffix).getString();
            } catch (NumberFormatException ignored) { }
        }
        return id;
    }

    private String masculineRussianPartyPrefix(String ideology, String translatedPrefix) {
        if (translatedPrefix == null || translatedPrefix.isBlank()
                || translatedPrefix.chars().noneMatch(ch -> ch >= 0x0400 && ch <= 0x04FF)) return translatedPrefix;
        return switch (ideology) {
            case "left_populism" -> "Народно-трудовой";
            case "populism" -> "Народный";
            case "right_populism" -> "Народно-консервативный";
            case "green" -> "Зелёный";
            case "centrism" -> "Центристский";
            case "christian_democracy" -> "Христианско-демократический";
            case "communism" -> "Коммунистический";
            case "conservatism" -> "Консервативный";
            case "democracy" -> "Демократический";
            case "democrat_moderate" -> "Умеренно-демократический";
            case "democrat_progressive" -> "Прогрессивно-демократический";
            case "liberalism" -> "Либеральный";
            case "national_liberal", "national_liberalism" -> "Национал-либеральный";
            case "nationalism" -> "Националистический";
            case "social_democracy" -> "Социал-демократический";
            case "social_liberal" -> "Социал-либеральный";
            case "socialism" -> "Социалистический";
            case "republican_conservative" -> "Консервативно-республиканский";
            case "republican_libertarian" -> "Либертарианско-республиканский";
            default -> translatedPrefix;
        };
    }

    private void broadcastParliamentState(MinecraftServer server) {
        ModNetwork.ParliamentSyncS2CPacket packet = createParliamentSyncPacket();
        for (ServerPlayer player : playersInThisNation(server)) {
            ModNetwork.sendToPlayer(player, packet);
        }
    }

    public void sendParliamentState(ServerPlayer player) {
        if (parliamentaryElectionActive) ModNetwork.sendToPlayer(player, new ModNetwork.OpenParliamentS2CPacket());
        ModNetwork.sendToPlayer(player, createParliamentSyncPacket());
    }

    /** Build a live watch list from connected players in other country calendars. */
    public void sendElectionWatchList(ServerPlayer viewer) {
        List<ModNetwork.ElectionWatchEntry> entries = new ArrayList<>();
        String viewerNation = playerProfile(viewer.getUUID()).getString("nation");
        for (ServerPlayer target : viewer.getServer().getPlayerList().getPlayers()) {
            CompoundTag targetProfile = target.getPersistentData().getCompound("elections_mod_profile");
            if (!targetProfile.getBoolean("complete")) continue;
            String targetNation = targetProfile.getString("nation");
            if (targetNation.isBlank() || targetNation.equals(viewerNation)) continue;
            WorldCalendar targetCalendar = WorldCalendar.get(viewer.level(), targetNation);
            String status = targetCalendar.electionActive ? "active"
                    : targetCalendar.hasElectionCompleted && !targetCalendar.secondRoundPending
                    ? "finished" : "not_held";
            entries.add(new ModNetwork.ElectionWatchEntry(target.getUUID(), targetProfile.getString("name"),
                    targetNation, status, targetCalendar.nextElectionDate()));
        }
        ModNetwork.sendToPlayer(viewer, new ModNetwork.ElectionWatchListS2CPacket(entries));
    }

    public void watchElectionOfNation(ServerPlayer viewer, String targetNation) {
        CompoundTag viewerProfile = playerProfile(viewer.getUUID());
        if (viewerProfile == null || !viewerProfile.getBoolean("complete") || targetNation == null
                || targetNation.isBlank() || targetNation.equals(viewerProfile.getString("nation"))) return;
        try {
            PoliticalData.Nation.valueOf(targetNation);
        } catch (IllegalArgumentException invalidNation) {
            viewer.sendSystemMessage(Component.translatable("message.elections_mod.watch_election_unavailable",
                    Component.translatable("watch.elections_mod.not_held")));
            return;
        }
        WorldCalendar target = WorldCalendar.get(viewer.level(), targetNation);
        if (!target.electionActive) {
            String status = target.hasElectionCompleted && !target.secondRoundPending ? "finished" : "not_held";
            viewer.sendSystemMessage(Component.translatable("message.elections_mod.watch_election_unavailable",
                    Component.translatable("watch.elections_mod." + status)));
            return;
        }
        target.electionSpectators.add(viewer.getUUID());
        target.sendSpectatorElectionState(viewer, true);
    }

    public static void stopWatching(ServerPlayer player) {
        for (WorldCalendar calendar : WorldCalendar.getAll(player.level())) {
            calendar.electionSpectators.remove(player.getUUID());
        }
    }

    private void sendSpectatorElectionState(ServerPlayer viewer, boolean openScreen) {
        ModNetwork.sendToPlayer(viewer, new ModNetwork.UpdatePartyDirectoryS2CPacket(partyDirectory(null)));
        List<ModNetwork.CandidateState> states = candidates.stream().map(candidate ->
                new ModNetwork.CandidateState(candidate.id(), candidate.name(), candidate.ideology(), candidate.party(),
                        candidate.female(), candidate.age(), candidate.support(), candidate.player(), candidate.portrait())).toList();
        ModNetwork.sendToPlayer(viewer, new ModNetwork.SpectatorElectionS2CPacket(
                politicalRosterNation, formattedDate(), electionActive, secondRound, electionTicks, officeRole, openScreen, states));
    }

    /** Sends the current election calendar and history to the election selector. */
    public void sendElectionMenu(ServerPlayer player) {
        CompoundTag profile = playerProfile(player.getUUID());
        if (profile == null || !profile.getBoolean("complete")
                || !calendarNationKey.equals(profile.getString("nation"))
                || !calendarNationKey.equals(politicalRosterNation)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_setup"));
            return;
        }
        ModNetwork.sendToPlayer(player, new ModNetwork.OpenElectionMenuS2CPacket(
                nextElectionDate(), daysUntilElection(), electionActive, electionInviteTicks > 0,
                parliamentaryElectionDate(), parliamentaryElectionPending, parliamentaryElectionActive,
                !parliamentaryElectionPending && !parliamentaryElectionActive && !parliamentaryResults.isEmpty()));
    }

    /** Handles actions selected in the election selector; all eligibility checks remain server-side. */
    public void handleElectionMenuAction(ServerPlayer player, int action) {
        CompoundTag profile = playerProfile(player.getUUID());
        if (profile == null || !profile.getBoolean("complete")
                || !calendarNationKey.equals(profile.getString("nation"))
                || !calendarNationKey.equals(politicalRosterNation)) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_setup"));
            return;
        }
        if (action == 0) {
            if (electionActive) {
                ModNetwork.sendToPlayer(player, new ModNetwork.OpenElectionS2CPacket());
                return;
            }
            if (!beginElection(player) && !secondRoundPending) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.not_election_time"));
            }
            return;
        }
        if (action == 1) {
            if (parliamentaryElectionActive) {
                ModNetwork.sendToPlayer(player, new ModNetwork.OpenParliamentS2CPacket());
                ModNetwork.sendToPlayer(player, createParliamentSyncPacket());
            } else if (parliamentaryElectionPending) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.parliament_scheduled_open",
                        Component.literal(parliamentaryElectionDate())));
            } else if (!parliamentaryResults.isEmpty()) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.parliament_finished_wait",
                        Component.literal(formatDate(nextParliamentaryElectionDate))));
            } else {
                player.sendSystemMessage(Component.translatable("message.elections_mod.parliament_not_scheduled"));
            }
            return;
        }
        if (action == 2) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.municipal_coming"));
            return;
        }
        if (action == 3) {
            sendElectionWatchList(player);
        }
    }

    private ModNetwork.ParliamentSyncS2CPacket createParliamentSyncPacket() {
        List<ModNetwork.ParliamentPartyState> states = new ArrayList<>();
        for (CompoundTag result : parliamentaryResults) {
            states.add(new ModNetwork.ParliamentPartyState(result.getString("id"), result.getString("leader"),
                    result.getString("ideology"), result.getBoolean("leaderFemale"), result.getInt("leaderAge"),
                    result.getInt("rating"), (float)result.getDouble("support"), result.getInt("seats"),
                    result.getBoolean("playerParty"), result.getString("portrait"),
                    Math.floorMod(result.getInt("parliamentColor"), ParliamentColors.size())));
        }
        return new ModNetwork.ParliamentSyncS2CPacket(parliamentaryElectionActive, parliamentaryElectionTicks,
                parliamentSeatCount, parliamentaryElectionDate(), states);
    }

    private void celebratePlayerWinner(MinecraftServer server, Candidate winner) {
        if (winner == null || !winner.player() || winner.playerUuid().isBlank()) return;
        try {
            ServerPlayer player = server.getPlayerList().getPlayer(UUID.fromString(winner.playerUuid()));
            if (player == null) return;
            ServerLevel level = player.serverLevel();
            for (Vector3f color : List.of(
                    new Vector3f(1.0F, 0.18F, 0.18F),
                    new Vector3f(1.0F, 0.78F, 0.12F),
                    new Vector3f(0.18F, 0.72F, 1.0F),
                    new Vector3f(0.28F, 0.9F, 0.38F))) {
                level.sendParticles(new DustParticleOptions(color, 1.2F), player.getX(), player.getY() + 1.4,
                        player.getZ(), 18, 0.9, 1.0, 0.9, 0.12);
            }
        } catch (IllegalArgumentException ignored) {
            LOGGER.warn("Invalid player UUID saved for election candidate {}", winner.name());
        }
    }

    private void broadcastElectionState(MinecraftServer server) {
        sync(server);
    }

    private void sync(MinecraftServer server) {
        if (server == null) return;
        if (!electionSpectators.isEmpty()) {
            for (UUID spectatorId : new ArrayList<>(electionSpectators)) {
                ServerPlayer spectator = server.getPlayerList().getPlayer(spectatorId);
                if (spectator == null) {
                    electionSpectators.remove(spectatorId);
                } else {
                    sendSpectatorElectionState(spectator, false);
                    if (!electionActive) electionSpectators.remove(spectatorId);
                }
            }
        }
        for (ServerPlayer player : playersInThisNation(server)) {
            CompoundTag profile = player.getPersistentData().getCompound("elections_mod_profile");
            ModNetwork.sendToPlayer(player, new WorldSyncS2CPacket(formattedDate(), speed,
                    electionActive, secondRound, electionTicks, candidates, nextElectionDate(),
                    daysUntilElection(), electionInviteTicks, playerHoldsOffice(player.getUUID()),
                    hasVoted(player.getUUID()), officeRoleForPlayer(player), profile.getString("name"),
                    profile.getInt("age"), profile.getBoolean("female"),
                    rating(player.getUUID()), parliamentSeatCount, profile.getString("portrait"),
                    profile.getString("ideology"), profile.getString("party"), yugoslaviaSplit, npcsEnabled, aiVotesEnabled));
            ModNetwork.sendToPlayer(player, createParliamentSyncPacket());
        }
    }

    public static final class Candidate {
        private UUID id = UUID.randomUUID();
        private String name;
        private final String ideology;
        private final String party;
        private final boolean female;
        private final int age;
        private double support;
        private double votes;
        private double appeal;
        private final boolean player;
        private final String playerUuid;
        private String portrait;

        public Candidate(String name, String ideology, String party, boolean female, int age, double support,
                         double appeal, boolean player, String playerUuid, String portrait) {
            this.name = name;
            this.ideology = ideology;
            this.party = party;
            this.female = female;
            this.age = age;
            this.support = support;
            this.appeal = appeal;
            this.player = player;
            this.playerUuid = playerUuid;
            this.portrait = portrait == null ? "" : portrait;
        }
        public String name() { return name; }
        private void setName(String name) { this.name = name == null ? "" : name; }
        public UUID id() { return id; }
        public String ideology() { return ideology; }
        public String party() { return party; }
        public boolean female() { return female; }
        public int age() { return age; }
        public double support() { return support; }
        public double votes() { return votes; }
        public double appeal() { return appeal; }
        public boolean player() { return player; }
        public String playerUuid() { return playerUuid; }
        public String portrait() { return portrait; }
        private void setPortrait(String portrait) { this.portrait = portrait == null ? "" : portrait; }
        private void setSupport(double support) { this.support = support; }
        private void setVotes(double votes) { this.votes = votes; }
        private void setAppeal(double appeal) { this.appeal = appeal; }
        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("id", id);
            tag.putString("name", name);
            tag.putString("ideology", ideology);
            tag.putString("party", party);
            tag.putBoolean("female", female);
            tag.putInt("age", age);
            tag.putDouble("support", support);
            tag.putDouble("votes", votes);
            tag.putDouble("appeal", appeal);
            tag.putBoolean("player", player);
            tag.putString("playerUuid", playerUuid);
            tag.putString("portrait", portrait);
            return tag;
        }
        private static Candidate load(CompoundTag tag) {
            String party = tag.contains("party") && !tag.getString("party").isBlank()
                    ? tag.getString("party") : "party.elections_mod.independent";
            Candidate candidate = new Candidate(tag.getString("name"), tag.getString("ideology"), party,
                    tag.getBoolean("female"), tag.contains("age") ? tag.getInt("age") : 35,
                    tag.getDouble("support"), tag.contains("appeal") ? tag.getDouble("appeal") : 1.0,
                    tag.getBoolean("player"), tag.getString("playerUuid"), tag.getString("portrait"));
            if (tag.hasUUID("id")) candidate.id = tag.getUUID("id");
            candidate.setVotes(tag.getDouble("votes"));
            return candidate;
        }
    }
}
