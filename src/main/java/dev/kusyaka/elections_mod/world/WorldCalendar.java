package dev.kusyaka.elections_mod.world;

import com.mojang.logging.LogUtils;
import dev.kusyaka.elections_mod.data.PoliticalData;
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
    private static final String DATA_NAME = "elections_mod_calendar";
    private static final int ELECTION_DURATION_TICKS = 20 * 60 * 3;
    private LocalDate date = LocalDate.of(2000, 1, 1);
    private int speed = 1;
    private int dayTicks;
    private int syncTicks;
    private boolean electionActive;
    private boolean secondRoundPending;
    private boolean secondRound;
    private boolean hasElectionCompleted;
    private boolean electionInvitationIssued;
    private int electionTicks;
    private int electionInviteTicks;
    private LocalDate nextElection = date.plusYears(4);
    private boolean playerHoldsOffice;
    private String officeHolderUuid = "";
    private String officeRole = "president";
    private LocalDate electionStartDate = date;
    private final List<Candidate> candidates = new ArrayList<>();
    private final Map<UUID, CompoundTag> playerProfiles = new HashMap<>();
    private final Set<UUID> registeredCandidates = new LinkedHashSet<>();
    private final Map<UUID, UUID> playerVotes = new LinkedHashMap<>();
    private final List<CompoundTag> botLeaders = new ArrayList<>();

    public static WorldCalendar get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) throw new IllegalStateException("Calendar is only available on the server");
        return serverLevel.getServer().overworld().getDataStorage().computeIfAbsent(WorldCalendar::load, WorldCalendar::new, DATA_NAME);
    }

    public static WorldCalendar load(CompoundTag tag) {
        WorldCalendar calendar = new WorldCalendar();
        calendar.date = LocalDate.parse(tag.getString("date"));
        calendar.electionStartDate = calendar.date;
        calendar.nextElection = calendar.date.plusYears(4);
        calendar.speed = Math.max(1, Math.min(3, tag.getInt("speed")));
        calendar.dayTicks = tag.getInt("dayTicks");
        if (tag.getInt("calendarVersion") < 2) {
            calendar.dayTicks = (int)((long)calendar.dayTicks * 1_200 / 24_000);
        }
        calendar.electionActive = tag.getBoolean("electionActive");
        calendar.secondRoundPending = tag.getBoolean("secondRoundPending");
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
        if (tag.contains("electionStartDate")) calendar.electionStartDate = LocalDate.parse(tag.getString("electionStartDate"));
        if (tag.contains("nextElection")) calendar.nextElection = LocalDate.parse(tag.getString("nextElection"));
        ListTag list = tag.getList("candidates", 10);
        for (int i = 0; i < list.size(); i++) calendar.candidates.add(Candidate.load(list.getCompound(i)));
        ListTag leaders = tag.getList("botLeaders", 10);
        for (int i = 0; i < leaders.size(); i++) calendar.botLeaders.add(leaders.getCompound(i).copy());
        CompoundTag profiles = tag.getCompound("playerProfiles");
        for (String id : profiles.getAllKeys()) {
            try {
                calendar.playerProfiles.put(UUID.fromString(id), profiles.getCompound(id).copy());
            } catch (IllegalArgumentException exception) {
                LOGGER.warn("Skipping invalid player profile UUID in election world data: {}", id);
            }
        }
        return calendar;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("calendarVersion", 4);
        tag.putString("date", date.toString());
        tag.putInt("speed", speed);
        tag.putInt("dayTicks", dayTicks);
        tag.putBoolean("electionActive", electionActive);
        tag.putBoolean("secondRoundPending", secondRoundPending);
        tag.putBoolean("secondRound", secondRound);
        tag.putBoolean("hasElectionCompleted", hasElectionCompleted);
        tag.putBoolean("electionInvitationIssued", electionInvitationIssued);
        tag.putInt("electionTicks", electionTicks);
        tag.putInt("electionInviteTicks", electionInviteTicks);
        ListTag registered = new ListTag();
        registeredCandidates.forEach(id -> registered.add(net.minecraft.nbt.StringTag.valueOf(id.toString())));
        tag.put("registeredCandidates", registered);
        CompoundTag storedVotes = new CompoundTag();
        playerVotes.forEach((voter, candidate) -> storedVotes.putString(voter.toString(), candidate.toString()));
        tag.put("playerVotes", storedVotes);
        tag.putBoolean("playerHoldsOffice", playerHoldsOffice);
        tag.putString("officeHolderUuid", officeHolderUuid);
        tag.putString("officeRole", officeRole);
        tag.putString("electionStartDate", electionStartDate.toString());
        tag.putString("nextElection", nextElection.toString());
        ListTag list = new ListTag();
        candidates.forEach(candidate -> list.add(candidate.save()));
        tag.put("candidates", list);
        ListTag leaders = new ListTag();
        botLeaders.forEach(leader -> leaders.add(leader.copy()));
        tag.put("botLeaders", leaders);
        CompoundTag profiles = new CompoundTag();
        playerProfiles.forEach((uuid, profile) -> profiles.put(uuid.toString(), profile.copy()));
        tag.put("playerProfiles", profiles);
        return tag;
    }

    public String formattedDate() {
        return "%02d.%02d.%04d".formatted(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
    }

    public int speed() { return speed; }
    public boolean electionActive() { return electionActive; }
    public boolean secondRound() { return secondRound; }
    public int electionTicks() { return electionTicks; }
    public int electionInviteTicks() { return electionInviteTicks; }
    public String nextElectionDate() { return "%02d.%02d.%04d".formatted(nextElection.getDayOfMonth(), nextElection.getMonthValue(), nextElection.getYear()); }
    public long daysUntilElection() { return Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(date, nextElection)); }
    public boolean playerHoldsOffice() { return playerHoldsOffice; }
    public boolean playerHoldsOffice(UUID playerId) { return !officeHolderUuid.isEmpty() && officeHolderUuid.equals(playerId.toString()); }
    public String officeRole() { return officeRole; }
    public List<Candidate> candidates() { return List.copyOf(candidates); }

    public CompoundTag playerProfile(UUID playerId) {
        CompoundTag profile = playerProfiles.get(playerId);
        return profile == null ? new CompoundTag() : profile.copy();
    }
    public int rating(UUID playerId) {
        CompoundTag profile = playerProfile(playerId);
        return profile.contains("rating") ? profile.getInt("rating") : 50;
    }

    public void sendPendingDecisions(ServerPlayer player) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (profile == null || !profile.getBoolean("complete")) return;
        if (profile.getBoolean("campaignPending")) {
            ModNetwork.sendToPlayer(player, new ModNetwork.OpenDecisionS2CPacket(true));
        }
        if (profile.getInt("prPendingCount") > 0) {
            ModNetwork.sendToPlayer(player, new ModNetwork.OpenDecisionS2CPacket(false));
        }
    }

    public void submitDecision(ServerPlayer player, boolean campaign, int selection) {
        CompoundTag profile = playerProfiles.get(player.getUUID());
        if (profile == null || !profile.getBoolean("complete")) return;
        if (campaign) {
            if (!profile.getBoolean("campaignPending") || selection < 0 || (selection >>> 20) != 0
                    || Integer.bitCount(selection) != 5 || !date.isBefore(nextElection)) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_decision"));
                return;
            }
            profile.putInt("campaignChoices", selection);
            profile.putBoolean("campaignPending", false);
            profile.putString("campaignFor", nextElection.toString());
            player.sendSystemMessage(Component.translatable("message.elections_mod.campaign_saved"));
        } else {
            if (profile.getInt("prPendingCount") <= 0 || selection < 0 || selection >= 10) {
                player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_decision"));
                return;
            }
            int change = player.getRandom().nextBoolean() ? 3 : -3;
            int newRating = Math.max(0, Math.min(100, rating(player.getUUID()) + change));
            profile.putInt("rating", newRating);
            profile.putInt("prPendingCount", profile.getInt("prPendingCount") - 1);
            player.sendSystemMessage(Component.translatable("message.elections_mod.rating_changed", change, newRating));
        }
        player.getPersistentData().put("elections_mod_profile", profile.copy());
        setDirty();
        sync(player.getServer());
        if (!campaign && profile.getInt("prPendingCount") > 0) {
            ModNetwork.sendToPlayer(player, new ModNetwork.OpenDecisionS2CPacket(false));
        }
    }

    public boolean hasPlayerProfile(UUID playerId) {
        return playerProfiles.containsKey(playerId);
    }

    public void setPlayerProfile(UUID playerId, CompoundTag profile) {
        setPlayerProfile(playerId, profile, false);
    }

    public void setPlayerProfile(UUID playerId, CompoundTag profile, boolean newLife) {
        if (!profile.contains("nextBirthday")) profile.putString("nextBirthday", date.plusYears(1).toString());
        if (!profile.contains("retirementAge")) profile.putInt("retirementAge", 68 + new Random().nextInt(10));
        if (!profile.contains("rating")) profile.putInt("rating", 50);
        CompoundTag previous = playerProfiles.put(playerId, profile.copy());
        if (previous != null && previous.getBoolean("complete") && newLife) {
            resetPreviousLife(playerId);
        }
        setDirty();
    }

    private void resetPreviousLife(UUID playerId) {
        if (playerProfiles.size() > 1) {
            registeredCandidates.remove(playerId);
            candidates.removeIf(candidate -> candidate.playerUuid().equals(playerId.toString()));
            if (playerHoldsOffice(playerId)) {
                playerHoldsOffice = false;
                officeHolderUuid = "";
            }
            return;
        }
        electionActive = false;
        secondRoundPending = false;
        secondRound = false;
        hasElectionCompleted = false;
        electionInvitationIssued = false;
        electionInviteTicks = 0;
        electionTicks = 0;
        registeredCandidates.clear();
        playerVotes.clear();
        electionStartDate = date;
        candidates.clear();
        if (playerHoldsOffice(playerId)) {
            playerHoldsOffice = false;
            officeHolderUuid = "";
        }
        nextElection = date.plusYears(4);
    }

    public void setSpeed(int speed) {
        this.speed = Math.max(1, Math.min(3, speed));
        setDirty();
    }

    public boolean beginElection(ServerPlayer player) {
        if (electionActive) return false;
        if (secondRoundPending) return false;
        if (!secondRoundPending && (hasElectionCompleted || !date.isBefore(nextElection)) && electionInviteTicks <= 0) {
            return false;
        }
        if (!player.getPersistentData().getCompound("elections_mod_profile").getBoolean("complete")) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_setup"));
            return false;
        }
        if (registeredCandidates.size() >= 27 && !registeredCandidates.contains(player.getUUID())) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.candidate_limit"));
            return false;
        }
        if (electionInviteTicks == 0) {
            electionInviteTicks = 200;
            electionInvitationIssued = true;
        }
        boolean joined = registeredCandidates.add(player.getUUID());
        player.sendSystemMessage(Component.translatable(joined
                ? "message.elections_mod.registered" : "message.elections_mod.already_registered"));
        setDirty();
        broadcastElectionState(player.getServer());
        return true;
    }

    private void startElection(ServerPlayer player) {
        playerVotes.clear();
        if (secondRoundPending) {
            candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
            while (candidates.size() > 2) candidates.remove(candidates.size() - 1);
            candidates.forEach(candidate -> {
                candidate.setVotes(0);
                candidate.setSupport(0);
            });
            secondRound = true;
            secondRoundPending = false;
        } else {
            CompoundTag electionProfile = registeredCandidates.isEmpty()
                    ? player.getPersistentData().getCompound("elections_mod_profile")
                    : playerProfile(registeredCandidates.iterator().next());
            createCandidates(player);
            secondRound = false;
            electionStartDate = date;
            officeRole = "parliamentary_presidential".equals(electionProfile.getString("governmentSystem"))
                    ? "prime_minister" : "president";
        }
        List<ServerPlayer> retiredPlayers = new ArrayList<>();
        Random incidentRandom = new Random();
        candidates.removeIf(candidate -> {
            if (incidentRandom.nextInt(200) != 0) return false;
            int cause = incidentRandom.nextInt(3);
            player.getServer().getPlayerList().broadcastSystemMessage(Component.translatable(
                    "message.elections_mod.candidate_incident." + cause, Component.literal(candidate.name()))
                    .withStyle(ChatFormatting.YELLOW), false);
            if (candidate.player() && !candidate.playerUuid().isBlank()) {
                UUID id = UUID.fromString(candidate.playerUuid());
                ServerPlayer retired = retirePlayer(player.getServer(), id);
                if (retired != null) retiredPlayers.add(retired);
            } else {
                botLeaders.stream().filter(leader -> leader.hasUUID("id") && leader.getUUID("id").equals(candidate.id()))
                        .findFirst().ifPresent(leader -> replaceBotLeader(leader, incidentRandom));
            }
            return true;
        });
        electionInviteTicks = 0;
        if (candidates.isEmpty()) {
            secondRound = false;
            secondRoundPending = false;
            electionInvitationIssued = false;
            hasElectionCompleted = true;
            nextElection = date.plusYears(4);
            player.getServer().getPlayerList().broadcastSystemMessage(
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
        setDirty();
        MinecraftServer server = player.getServer();
        for (ServerPlayer online : server.getPlayerList().getPlayers()) {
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
        if (!electionActive || playerVotes.containsKey(player.getUUID())
                || candidates.stream().noneMatch(candidate -> candidate.id().equals(candidateId))) {
            player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_vote"));
            return;
        }
        playerVotes.put(player.getUUID(), candidateId);
        updateSupport();
        setDirty();
        broadcastElectionState(player.getServer());
        player.sendSystemMessage(Component.translatable("message.elections_mod.vote_recorded"));
    }

    public boolean hasVoted(UUID playerId) {
        return playerVotes.containsKey(playerId);
    }

    private void createCandidates(ServerPlayer player) {
        candidates.clear();
        CompoundTag profile = registeredCandidates.isEmpty()
                ? player.getPersistentData().getCompound("elections_mod_profile")
                : playerProfile(registeredCandidates.iterator().next());
        PoliticalData.Nation nation = switch (profile.getString("nation")) {
            case "USA" -> PoliticalData.Nation.USA;
            case "FRANCE" -> PoliticalData.Nation.FRANCE;
            default -> PoliticalData.Nation.RUSSIA;
        };
        Random random = new Random(date.toEpochDay() ^ player.getUUID().getLeastSignificantBits());
        for (UUID id : registeredCandidates) {
            CompoundTag candidateProfile = playerProfile(id);
            if (!candidateProfile.getBoolean("complete")) continue;
            double campaignBoost = nextElection.toString().equals(candidateProfile.getString("campaignFor"))
                    && Integer.bitCount(candidateProfile.getInt("campaignChoices")) == 5 ? 0.25 : 0;
            Candidate candidate = new Candidate(candidateProfile.getString("name"), candidateProfile.getString("ideology"),
                    candidateProfile.getString("party"), candidateProfile.getBoolean("female"),
                    candidateProfile.contains("age") ? candidateProfile.getInt("age") : 35, 0,
                    0.35 + random.nextDouble() * 1.7 + rating(id) / 200.0 + campaignBoost, true, id.toString());
            candidate.id = id;
            candidates.add(candidate);
        }
        registeredCandidates.clear();
        List<String> ideologies = PoliticalData.ideologies(nation);
        while (botLeaders.stream().filter(leader -> leader.getString("nation").equals(nation.name())).count() < 5) {
            PoliticalData.Gender gender = random.nextBoolean() ? PoliticalData.Gender.MALE : PoliticalData.Gender.FEMALE;
            String ideology = ideologies.get(random.nextInt(ideologies.size()));
            CompoundTag leader = new CompoundTag();
            leader.putUUID("id", UUID.randomUUID());
            leader.putString("nation", nation.name());
            leader.putString("ideology", ideology);
            leader.putString("party", PoliticalData.randomParty(ideology, random));
            leader.putString("name", PoliticalData.randomName(nation, gender, random));
            leader.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
            leader.putInt("age", 35 + random.nextInt(31));
            leader.putInt("retirementAge", 68 + random.nextInt(10));
            leader.putString("nextBirthday", date.plusYears(1).toString());
            botLeaders.add(leader);
        }
        for (CompoundTag leader : botLeaders) {
            if (!leader.getString("nation").equals(nation.name())) continue;
            Candidate candidate = new Candidate(leader.getString("name"), leader.getString("ideology"),
                    leader.getString("party"), leader.getBoolean("female"), leader.getInt("age"), 0,
                    0.35 + random.nextDouble() * 2.2, false, "");
            candidate.id = leader.getUUID("id");
            candidates.add(candidate);
        }
    }

    private void replaceBotLeader(CompoundTag leader, Random random) {
        PoliticalData.Nation nation = PoliticalData.Nation.valueOf(leader.getString("nation"));
        PoliticalData.Gender gender = random.nextBoolean() ? PoliticalData.Gender.MALE : PoliticalData.Gender.FEMALE;
        leader.putUUID("id", UUID.randomUUID());
        leader.putString("name", PoliticalData.randomName(nation, gender, random));
        leader.putBoolean("female", gender == PoliticalData.Gender.FEMALE);
        leader.putInt("age", 35);
        leader.putInt("retirementAge", 68 + random.nextInt(10));
        leader.putString("nextBirthday", date.plusYears(1).toString());
    }

    private void advanceDay(MinecraftServer server) {
        date = date.plusDays(1);
        setDirty();
        for (CompoundTag leader : botLeaders) {
            if (date.isBefore(LocalDate.parse(leader.getString("nextBirthday")))) continue;
            int age = leader.getInt("age") + 1;
            leader.putInt("age", age);
            leader.putString("nextBirthday", date.plusYears(1).toString());
            if (age >= leader.getInt("retirementAge")) {
                server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.bot_retired",
                        Component.literal(leader.getString("name"))).withStyle(ChatFormatting.YELLOW), false);
                replaceBotLeader(leader, new Random());
            }
        }
        boolean prDate = date.getDayOfMonth() == 1 && (date.getMonthValue() == 1 || date.getMonthValue() == 7);
        for (Map.Entry<UUID, CompoundTag> entry : playerProfiles.entrySet()) {
            CompoundTag profile = entry.getValue();
            if (!profile.getBoolean("complete")) continue;
            ServerPlayer online = server.getPlayerList().getPlayer(entry.getKey());
            if (profile.contains("nextBirthday") && !date.isBefore(LocalDate.parse(profile.getString("nextBirthday")))) {
                profile.putInt("age", profile.getInt("age") + 1);
                profile.putString("nextBirthday", date.plusYears(1).toString());
                if (profile.getInt("age") >= profile.getInt("retirementAge")) {
                    server.getPlayerList().broadcastSystemMessage(Component.translatable(
                            "message.elections_mod.retired", Component.literal(profile.getString("name")))
                            .withStyle(ChatFormatting.YELLOW), false);
                    ServerPlayer retired = retirePlayer(server, entry.getKey());
                    if (retired != null) ModNetwork.sendToPlayer(retired, new ModNetwork.OpenSetupS2CPacket(false));
                    continue;
                }
            }
            if (prDate) {
                profile.putInt("prPendingCount", profile.getInt("prPendingCount") + 1);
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
            if (online != null) {
                online.getPersistentData().put("elections_mod_profile", profile.copy());
                sendPendingDecisions(online);
            }
        }
        if (secondRoundPending && !server.getPlayerList().getPlayers().isEmpty()) {
            startElection(server.getPlayerList().getPlayers().get(0));
        }
    }

    private ServerPlayer retirePlayer(MinecraftServer server, UUID playerId) {
        CompoundTag profile = playerProfiles.get(playerId);
        if (profile == null) return null;
        profile.putBoolean("complete", false);
        profile.putBoolean("retired", true);
        profile.putInt("prPendingCount", 0);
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
        if (level.getServer().getPlayerList().getPlayers().isEmpty()) return;
        if (!electionActive && electionInviteTicks == 0) {
            dayTicks += speed == 1 ? 20 : speed == 2 ? 60 : 120;
            while (dayTicks >= 1_200) {
                dayTicks -= 1_200;
                advanceDay(level.getServer());
                if (electionActive) break;
            }
        }
        if (electionInviteTicks > 0 && !level.getServer().getPlayerList().getPlayers().isEmpty()) {
            electionInviteTicks--;
            setDirty();
        }
        if (electionInviteTicks == 0 && electionInvitationIssued && !electionActive && !secondRoundPending
                && !level.getServer().getPlayerList().getPlayers().isEmpty()) {
            if (!registeredCandidates.isEmpty()) {
                ServerPlayer starter = level.getServer().getPlayerList().getPlayers().get(0);
                startElection(starter);
            } else {
                registeredCandidates.clear();
                nextElection = nextElection.plusYears(4);
                hasElectionCompleted = true;
                electionInvitationIssued = false;
                level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable(
                        "message.elections_mod.invitation_expired", Component.literal(nextElectionDate()))
                        .withStyle(ChatFormatting.YELLOW), false);
                setDirty();
                broadcastElectionState(level.getServer());
            }
        }
        if (!electionActive && !secondRoundPending && !electionInvitationIssued
                && !date.isBefore(nextElection) && !level.getServer().getPlayerList().getPlayers().isEmpty()) {
            electionInvitationIssued = true;
            electionInviteTicks = 10 * 20;
            setDirty();
            broadcastElectionState(level.getServer());
        }
        if (electionActive) {
            electionTicks--;
            if (electionTicks % 20 == 0) {
                evolvePolling();
                if (candidates.stream().anyMatch(candidate -> candidate.support() >= 0.45)) {
                    finishElection(level.getServer());
                }
                broadcastElectionState(level.getServer());
            }
            if (electionActive && electionTicks <= 0) finishElection(level.getServer());
        }

        if (++syncTicks >= 20) {
            syncTicks = 0;
            sync(level.getServer());
        }
    }

    private void evolvePolling() {
        Random random = new Random(date.toEpochDay() * 31 + electionTicks + candidates.size());
        candidates.forEach(candidate -> candidate.setAppeal(Math.max(0.35,
                Math.min(2.55, candidate.appeal() + random.nextDouble() * 0.06 - 0.03))));
        updateSupport();
    }

    private void updateSupport() {
        double totalAppeal = candidates.stream().mapToDouble(Candidate::appeal).sum();
        double progress = Math.min(1.0, Math.max(0.0,
                (ELECTION_DURATION_TICKS - electionTicks) / (double) ELECTION_DURATION_TICKS));
        for (Candidate candidate : candidates) {
            double support = progress * candidate.appeal() / totalAppeal;
            candidate.setSupport(support);
        }
        double[] shares = candidates.stream().mapToDouble(Candidate::support).toArray();
        for (UUID choice : playerVotes.values()) {
            for (int i = 0; i < candidates.size(); i++) {
                if (candidates.get(i).id().equals(choice)) {
                    VoteMath.applyVote(shares, i);
                    break;
                }
            }
        }
        for (int i = 0; i < candidates.size(); i++) {
            candidates.get(i).setSupport(shares[i]);
        }
        for (Candidate candidate : candidates) {
            candidate.setVotes(candidate.support() * 100_000.0);
        }
        candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
        setDirty();
    }

    private void finishElection(MinecraftServer server) {
        electionActive = false;
        candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
        Candidate winner = candidates.isEmpty() ? null : candidates.get(0);
        if (winner != null && winner.support() >= 0.45) {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.winner",
                    Component.literal(winner.name()), Component.literal(Math.round(winner.support() * 100) + "%"),
                    Component.translatable("office.elections_mod." + officeRole)).withStyle(ChatFormatting.GOLD), false);
            celebratePlayerWinner(server, winner);
            nextElection = date.plusYears(4);
            hasElectionCompleted = true;
            electionInvitationIssued = false;
            electionInviteTicks = 0;
            officeHolderUuid = winner.player() ? winner.playerUuid() : "";
            playerHoldsOffice = !officeHolderUuid.isEmpty();
            candidates.clear();
            secondRound = false;
        } else if (!secondRound) {
            secondRoundPending = true;
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.second_round").withStyle(ChatFormatting.YELLOW), false);
        } else {
            if (winner != null) server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.winner",
                    Component.literal(winner.name()), Component.literal(Math.round(winner.support() * 100) + "%"),
                    Component.translatable("office.elections_mod." + officeRole)).withStyle(ChatFormatting.GOLD), false);
            celebratePlayerWinner(server, winner);
            officeHolderUuid = winner != null && winner.player() ? winner.playerUuid() : "";
            playerHoldsOffice = !officeHolderUuid.isEmpty();
            nextElection = date.plusYears(4);
            hasElectionCompleted = true;
            electionInvitationIssued = false;
            electionInviteTicks = 0;
            candidates.clear();
            secondRound = false;
        }
        setDirty();
        broadcastElectionState(server);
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
        server.getPlayerList().getPlayers().forEach(player ->
                ModNetwork.sendToPlayer(player, new WorldSyncS2CPacket(formattedDate(), speed,
                        electionActive, secondRound, electionTicks, candidates, nextElectionDate(),
                        daysUntilElection(), electionInviteTicks, playerHoldsOffice(player.getUUID()),
                        hasVoted(player.getUUID()), officeRole,
                        player.getPersistentData().getCompound("elections_mod_profile").getString("name"),
                        player.getPersistentData().getCompound("elections_mod_profile").getInt("age"),
                        player.getPersistentData().getCompound("elections_mod_profile").getBoolean("female"),
                        rating(player.getUUID()))));
    }

    public static final class Candidate {
        private UUID id = UUID.randomUUID();
        private final String name;
        private final String ideology;
        private final String party;
        private final boolean female;
        private final int age;
        private double support;
        private double votes;
        private double appeal;
        private final boolean player;
        private final String playerUuid;

        public Candidate(String name, String ideology, String party, boolean female, int age, double support,
                         double appeal, boolean player, String playerUuid) {
            this.name = name;
            this.ideology = ideology;
            this.party = party;
            this.female = female;
            this.age = age;
            this.support = support;
            this.appeal = appeal;
            this.player = player;
            this.playerUuid = playerUuid;
        }
        public String name() { return name; }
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
            return tag;
        }
        private static Candidate load(CompoundTag tag) {
            String party = tag.contains("party") && !tag.getString("party").isBlank()
                    ? tag.getString("party") : "party.elections_mod.independent";
            Candidate candidate = new Candidate(tag.getString("name"), tag.getString("ideology"), party,
                    tag.getBoolean("female"), tag.contains("age") ? tag.getInt("age") : 35,
                    tag.getDouble("support"), tag.contains("appeal") ? tag.getDouble("appeal") : 1.0,
                    tag.getBoolean("player"), tag.getString("playerUuid"));
            if (tag.hasUUID("id")) candidate.id = tag.getUUID("id");
            candidate.setVotes(tag.getDouble("votes"));
            return candidate;
        }
    }
}
