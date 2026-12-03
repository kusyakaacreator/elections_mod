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
import org.slf4j.Logger;

public class WorldCalendar extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DATA_NAME = "elections_mod_calendar";
    private LocalDate date = LocalDate.of(2000, 1, 1);
    private int speed = 1;
    private int dayTicks;
    private int syncTicks;
    private boolean electionActive;
    private boolean secondRoundPending;
    private boolean secondRound;
    private int electionTicks;
    private LocalDate nextElection = date.plusYears(4);
    private boolean playerHoldsOffice;
    private String officeHolderUuid = "";
    private final List<Candidate> candidates = new ArrayList<>();
    private final Map<UUID, CompoundTag> playerProfiles = new HashMap<>();

    public static WorldCalendar get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) throw new IllegalStateException("Calendar is only available on the server");
        return serverLevel.getServer().overworld().getDataStorage().computeIfAbsent(WorldCalendar::load, WorldCalendar::new, DATA_NAME);
    }

    public static WorldCalendar load(CompoundTag tag) {
        WorldCalendar calendar = new WorldCalendar();
        calendar.date = LocalDate.parse(tag.getString("date"));
        calendar.speed = Math.max(1, Math.min(3, tag.getInt("speed")));
        calendar.dayTicks = tag.getInt("dayTicks");
        if (tag.getInt("calendarVersion") < 2) {
            calendar.dayTicks = (int)((long)calendar.dayTicks * 1_200 / 24_000);
        }
        calendar.electionActive = tag.getBoolean("electionActive");
        calendar.secondRoundPending = tag.getBoolean("secondRoundPending");
        calendar.secondRound = tag.getBoolean("secondRound");
        calendar.electionTicks = tag.getInt("electionTicks");
        calendar.playerHoldsOffice = tag.getBoolean("playerHoldsOffice");
        calendar.officeHolderUuid = tag.getString("officeHolderUuid");
        if (tag.contains("nextElection")) calendar.nextElection = LocalDate.parse(tag.getString("nextElection"));
        ListTag list = tag.getList("candidates", 10);
        for (int i = 0; i < list.size(); i++) calendar.candidates.add(Candidate.load(list.getCompound(i)));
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
        tag.putInt("calendarVersion", 2);
        tag.putString("date", date.toString());
        tag.putInt("speed", speed);
        tag.putInt("dayTicks", dayTicks);
        tag.putBoolean("electionActive", electionActive);
        tag.putBoolean("secondRoundPending", secondRoundPending);
        tag.putBoolean("secondRound", secondRound);
        tag.putInt("electionTicks", electionTicks);
        tag.putBoolean("playerHoldsOffice", playerHoldsOffice);
        tag.putString("officeHolderUuid", officeHolderUuid);
        tag.putString("nextElection", nextElection.toString());
        ListTag list = new ListTag();
        candidates.forEach(candidate -> list.add(candidate.save()));
        tag.put("candidates", list);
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
    public String nextElectionDate() { return "%02d.%02d.%04d".formatted(nextElection.getDayOfMonth(), nextElection.getMonthValue(), nextElection.getYear()); }
    public long daysUntilElection() { return Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(date, nextElection)); }
    public boolean playerHoldsOffice() { return playerHoldsOffice; }
    public boolean playerHoldsOffice(UUID playerId) { return !officeHolderUuid.isEmpty() && officeHolderUuid.equals(playerId.toString()); }
    public List<Candidate> candidates() { return List.copyOf(candidates); }

    public CompoundTag playerProfile(UUID playerId) {
        CompoundTag profile = playerProfiles.get(playerId);
        return profile == null ? new CompoundTag() : profile.copy();
    }

    public boolean hasPlayerProfile(UUID playerId) {
        return playerProfiles.containsKey(playerId);
    }

    public void setPlayerProfile(UUID playerId, CompoundTag profile) {
        playerProfiles.put(playerId, profile.copy());
        setDirty();
    }

    public void setSpeed(int speed) {
        this.speed = Math.max(1, Math.min(3, speed));
        setDirty();
    }

    public void beginElection(ServerPlayer player) {
        if (electionActive) return;
        if (secondRoundPending) {
            candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
            while (candidates.size() > 2) candidates.remove(candidates.size() - 1);
            secondRound = true;
            secondRoundPending = false;
        } else {
            createCandidates(player);
            secondRound = false;
        }
        electionTicks = 20 * 60 * 3;
        electionActive = true;
        setDirty();
        MinecraftServer server = player.getServer();
        ModNetwork.sendToAll(server, new OpenElectionS2CPacket());
        broadcastElectionState(server);
    }

    private void createCandidates(ServerPlayer player) {
        candidates.clear();
        CompoundTag profile = player.getPersistentData().getCompound("elections_mod_profile");
        PoliticalData.Nation nation = "USA".equals(profile.getString("nation")) ? PoliticalData.Nation.USA : PoliticalData.Nation.RUSSIA;
        String playerName = profile.contains("name") ? profile.getString("name") : player.getGameProfile().getName();
        String playerIdeology = profile.contains("ideology") ? profile.getString("ideology") : PoliticalData.ideologies(nation).get(0);
        String playerParty = profile.contains("party") ? profile.getString("party") : "party.elections_mod.independent";
        candidates.add(new Candidate(playerName, playerIdeology, playerParty, profile.getBoolean("female"),
                0.3 + Math.random() * 0.18, true, player.getUUID().toString()));
        Random random = new Random(date.toEpochDay() ^ player.getUUID().getLeastSignificantBits());
        List<String> ideologies = PoliticalData.ideologies(nation);
        for (int i = 0; i < 5; i++) {
            PoliticalData.Gender gender = random.nextBoolean() ? PoliticalData.Gender.MALE : PoliticalData.Gender.FEMALE;
            String ideology = ideologies.get(random.nextInt(ideologies.size()));
            candidates.add(new Candidate(PoliticalData.randomName(nation, gender, random), ideology,
                    PoliticalData.randomParty(ideology, random), gender == PoliticalData.Gender.FEMALE,
                    0.12 + random.nextDouble() * 0.18, false, ""));
        }
        normalizeSupport();
    }

    private void normalizeSupport() {
        double total = candidates.stream().mapToDouble(Candidate::support).sum();
        candidates.forEach(candidate -> candidate.setSupport(candidate.support() / total));
    }

    private void advanceDay(MinecraftServer server) {
        date = date.plusDays(1);
        setDirty();
        if (secondRoundPending && !server.getPlayerList().getPlayers().isEmpty()) {
            beginElection(server.getPlayerList().getPlayers().get(0));
        } else if (!electionActive && !date.isBefore(nextElection) && !server.getPlayerList().getPlayers().isEmpty()) {
            beginElection(server.getPlayerList().getPlayers().get(0));
        }
    }

    public void tick(ServerLevel level) {
        if (!level.dimension().equals(Level.OVERWORLD)) return;
        dayTicks += speed * 20;
        while (dayTicks >= 1_200) {
            dayTicks -= 1_200;
            advanceDay(level.getServer());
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
        Random random = new Random(date.toEpochDay() * 31 + electionTicks);
        for (Candidate candidate : candidates) {
            double change = (random.nextDouble() - 0.49) * 0.012;
            candidate.setSupport(Math.max(0.01, candidate.support() + change));
        }
        normalizeSupport();
        setDirty();
    }

    private void finishElection(MinecraftServer server) {
        electionActive = false;
        candidates.sort(Comparator.comparingDouble(Candidate::support).reversed());
        Candidate winner = candidates.isEmpty() ? null : candidates.get(0);
        if (winner != null && winner.support() >= 0.45) {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.winner",
                    Component.literal(winner.name()), Component.literal(Math.round(winner.support() * 100) + "%")).withStyle(ChatFormatting.GOLD), false);
            celebratePlayerWinner(server, winner);
            nextElection = date.plusYears(4);
            officeHolderUuid = winner.player() ? winner.playerUuid() : "";
            playerHoldsOffice = !officeHolderUuid.isEmpty();
            candidates.clear();
            secondRound = false;
        } else if (!secondRound) {
            secondRoundPending = true;
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.second_round").withStyle(ChatFormatting.YELLOW), false);
        } else {
            if (winner != null) server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.winner",
                    Component.literal(winner.name()), Component.literal(Math.round(winner.support() * 100) + "%")).withStyle(ChatFormatting.GOLD), false);
            celebratePlayerWinner(server, winner);
            officeHolderUuid = winner != null && winner.player() ? winner.playerUuid() : "";
            playerHoldsOffice = !officeHolderUuid.isEmpty();
            nextElection = date.plusYears(4);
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
                        daysUntilElection(), playerHoldsOffice(player.getUUID()))));
    }

    public static final class Candidate {
        private final String name;
        private final String ideology;
        private final String party;
        private final boolean female;
        private double support;
        private final boolean player;
        private final String playerUuid;

        public Candidate(String name, String ideology, String party, boolean female, double support, boolean player, String playerUuid) {
            this.name = name;
            this.ideology = ideology;
            this.party = party;
            this.female = female;
            this.support = support;
            this.player = player;
            this.playerUuid = playerUuid;
        }
        public String name() { return name; }
        public String ideology() { return ideology; }
        public String party() { return party; }
        public boolean female() { return female; }
        public double support() { return support; }
        public boolean player() { return player; }
        public String playerUuid() { return playerUuid; }
        private void setSupport(double support) { this.support = support; }
        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("name", name);
            tag.putString("ideology", ideology);
            tag.putString("party", party);
            tag.putBoolean("female", female);
            tag.putDouble("support", support);
            tag.putBoolean("player", player);
            tag.putString("playerUuid", playerUuid);
            return tag;
        }
        private static Candidate load(CompoundTag tag) {
            String party = tag.contains("party") && !tag.getString("party").isBlank()
                    ? tag.getString("party") : "party.elections_mod.independent";
            return new Candidate(tag.getString("name"), tag.getString("ideology"), party,
                    tag.getBoolean("female"), tag.getDouble("support"), tag.getBoolean("player"), tag.getString("playerUuid"));
        }
    }
}
