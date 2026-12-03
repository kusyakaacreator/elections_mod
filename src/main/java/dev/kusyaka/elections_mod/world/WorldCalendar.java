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
    private String officeRole = "president";
    private LocalDate electionStartDate = date;
    private final List<Candidate> candidates = new ArrayList<>();
    private final Map<UUID, CompoundTag> playerProfiles = new HashMap<>();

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
        calendar.electionTicks = tag.getInt("electionTicks");
        calendar.playerHoldsOffice = tag.getBoolean("playerHoldsOffice");
        calendar.officeHolderUuid = tag.getString("officeHolderUuid");
        if (tag.contains("officeRole")) calendar.officeRole = tag.getString("officeRole");
        if (tag.contains("electionStartDate")) calendar.electionStartDate = LocalDate.parse(tag.getString("electionStartDate"));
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
        tag.putInt("calendarVersion", 3);
        tag.putString("date", date.toString());
        tag.putInt("speed", speed);
        tag.putInt("dayTicks", dayTicks);
        tag.putBoolean("electionActive", electionActive);
        tag.putBoolean("secondRoundPending", secondRoundPending);
        tag.putBoolean("secondRound", secondRound);
        tag.putInt("electionTicks", electionTicks);
        tag.putBoolean("playerHoldsOffice", playerHoldsOffice);
        tag.putString("officeHolderUuid", officeHolderUuid);
        tag.putString("officeRole", officeRole);
        tag.putString("electionStartDate", electionStartDate.toString());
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
    public String officeRole() { return officeRole; }
    public List<Candidate> candidates() { return List.copyOf(candidates); }

    public CompoundTag playerProfile(UUID playerId) {
        CompoundTag profile = playerProfiles.get(playerId);
        return profile == null ? new CompoundTag() : profile.copy();
    }

    public boolean hasPlayerProfile(UUID playerId) {
        return playerProfiles.containsKey(playerId);
    }

    public void setPlayerProfile(UUID playerId, CompoundTag profile) {
        setPlayerProfile(playerId, profile, false);
    }

    public void setPlayerProfile(UUID playerId, CompoundTag profile, boolean newLife) {
        CompoundTag previous = playerProfiles.put(playerId, profile.copy());
        if (previous != null && previous.getBoolean("complete") && newLife) {
            resetPreviousLife(playerId);
        }
        setDirty();
    }

    private void resetPreviousLife(UUID playerId) {
        electionActive = false;
        secondRoundPending = false;
        secondRound = false;
        electionTicks = 0;
        electionStartDate = date;
        candidates.clear();
        if (playerHoldsOffice(playerId)) {
            playerHoldsOffice = false;
            officeHolderUuid = "";
        }
        nextElection = date;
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
            candidates.forEach(candidate -> {
                candidate.setVotes(0);
                candidate.setSupport(0);
            });
            secondRound = true;
            secondRoundPending = false;
        } else {
            createCandidates(player);
            secondRound = false;
            electionStartDate = date;
            officeRole = "parliamentary_presidential".equals(player.getPersistentData()
                    .getCompound("elections_mod_profile").getString("governmentSystem")) ? "prime_minister" : "president";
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
        Random random = new Random(date.toEpochDay() ^ player.getUUID().getLeastSignificantBits());
        candidates.add(new Candidate(playerName, playerIdeology, playerParty, profile.getBoolean("female"),
                profile.contains("age") ? profile.getInt("age") : 35, 0, 0.35 + random.nextDouble() * 2.2,
                true, player.getUUID().toString()));
        List<String> ideologies = PoliticalData.ideologies(nation);
        for (int i = 0; i < 5; i++) {
            PoliticalData.Gender gender = random.nextBoolean() ? PoliticalData.Gender.MALE : PoliticalData.Gender.FEMALE;
            String ideology = ideologies.get(random.nextInt(ideologies.size()));
            candidates.add(new Candidate(PoliticalData.randomName(nation, gender, random), ideology,
                    PoliticalData.randomParty(ideology, random), gender == PoliticalData.Gender.FEMALE,
                    35 + random.nextInt(31), 0, 0.35 + random.nextDouble() * 2.2, false, ""));
        }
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
        dayTicks += speed == 1 ? 20 : speed == 2 ? 60 : 120;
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
        Random random = new Random(date.toEpochDay() * 31 + electionTicks + candidates.size());
        candidates.forEach(candidate -> candidate.setAppeal(Math.max(0.35,
                Math.min(2.55, candidate.appeal() + random.nextDouble() * 0.2 - 0.1))));
        double totalAppeal = candidates.stream().mapToDouble(Candidate::appeal).sum();
        double totalVotes = candidates.stream().mapToDouble(Candidate::votes).sum() + 100.0;
        for (Candidate candidate : candidates) {
            candidate.setVotes(candidate.votes() + 100.0 * candidate.appeal() / totalAppeal);
            candidate.setSupport(candidate.votes() / totalVotes);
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
            nextElection = electionStartDate.plusYears(4);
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
            nextElection = electionStartDate.plusYears(4);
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
                        daysUntilElection(), playerHoldsOffice(player.getUUID()), officeRole,
                        player.getPersistentData().getCompound("elections_mod_profile").getString("name"),
                        player.getPersistentData().getCompound("elections_mod_profile").getInt("age"),
                        player.getPersistentData().getCompound("elections_mod_profile").getBoolean("female"))));
    }

    public static final class Candidate {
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
            candidate.setVotes(tag.getDouble("votes"));
            return candidate;
        }
    }
}
