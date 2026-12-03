package dev.kusyaka.elections_mod.world;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class WorldCalendar extends SavedData {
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
    private final List<Candidate> candidates = new ArrayList<>();

    public static WorldCalendar get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) throw new IllegalStateException("Calendar is only available on the server");
        return serverLevel.getServer().overworld().getDataStorage().computeIfAbsent(WorldCalendar::load, WorldCalendar::new, DATA_NAME);
    }

    public static WorldCalendar load(CompoundTag tag) {
        WorldCalendar calendar = new WorldCalendar();
        calendar.date = LocalDate.parse(tag.getString("date"));
        calendar.speed = Math.max(1, Math.min(3, tag.getInt("speed")));
        calendar.dayTicks = tag.getInt("dayTicks");
        calendar.electionActive = tag.getBoolean("electionActive");
        calendar.secondRoundPending = tag.getBoolean("secondRoundPending");
        calendar.secondRound = tag.getBoolean("secondRound");
        calendar.electionTicks = tag.getInt("electionTicks");
        if (tag.contains("nextElection")) calendar.nextElection = LocalDate.parse(tag.getString("nextElection"));
        ListTag list = tag.getList("candidates", 10);
        for (int i = 0; i < list.size(); i++) calendar.candidates.add(Candidate.load(list.getCompound(i)));
        return calendar;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putString("date", date.toString());
        tag.putInt("speed", speed);
        tag.putInt("dayTicks", dayTicks);
        tag.putBoolean("electionActive", electionActive);
        tag.putBoolean("secondRoundPending", secondRoundPending);
        tag.putBoolean("secondRound", secondRound);
        tag.putInt("electionTicks", electionTicks);
        tag.putString("nextElection", nextElection.toString());
        ListTag list = new ListTag();
        candidates.forEach(candidate -> list.add(candidate.save()));
        tag.put("candidates", list);
        return tag;
    }

    public String formattedDate() {
        return "%02d.%02d.%04d".formatted(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
    }

    public int speed() { return speed; }
    public boolean electionActive() { return electionActive; }
    public boolean secondRound() { return secondRound; }
    public int electionTicks() { return electionTicks; }
    public List<Candidate> candidates() { return List.copyOf(candidates); }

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
        candidates.add(new Candidate(playerName, playerIdeology, profile.getBoolean("female"), 0.3 + Math.random() * 0.18, true));
        Random random = new Random(date.toEpochDay() ^ player.getUUID().getLeastSignificantBits());
        List<String> ideologies = PoliticalData.ideologies(nation);
        for (int i = 0; i < 5; i++) {
            PoliticalData.Gender gender = random.nextBoolean() ? PoliticalData.Gender.MALE : PoliticalData.Gender.FEMALE;
            String ideology = ideologies.get(random.nextInt(ideologies.size()));
            candidates.add(new Candidate(PoliticalData.randomName(nation, gender, random), ideology, gender == PoliticalData.Gender.FEMALE,
                    0.12 + random.nextDouble() * 0.18, false));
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
        dayTicks += speed;
        while (dayTicks >= 24_000) {
            dayTicks -= 24_000;
            advanceDay(level.getServer());
        }
        if (electionActive) {
            electionTicks--;
            if (electionTicks % 20 == 0) {
                evolvePolling();
                broadcastElectionState(level.getServer());
            }
            if (electionTicks <= 0) finishElection(level.getServer());
        }

        if (++syncTicks >= 20) {
            syncTicks = 0;
            ModNetwork.sendToAll(level.getServer(), new WorldSyncS2CPacket(formattedDate(), speed,
                    electionActive, secondRound, electionTicks, candidates));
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
            nextElection = date.plusYears(4);
            candidates.clear();
            secondRound = false;
        } else if (!secondRound) {
            secondRoundPending = true;
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.second_round").withStyle(ChatFormatting.YELLOW), false);
        } else {
            if (winner != null) server.getPlayerList().broadcastSystemMessage(Component.translatable("message.elections_mod.winner",
                    Component.literal(winner.name()), Component.literal(Math.round(winner.support() * 100) + "%")).withStyle(ChatFormatting.GOLD), false);
            nextElection = date.plusYears(4);
            candidates.clear();
            secondRound = false;
        }
        setDirty();
        broadcastElectionState(server);
    }

    private void broadcastElectionState(MinecraftServer server) {
        ModNetwork.sendToAll(server, new WorldSyncS2CPacket(formattedDate(), speed,
                electionActive, secondRound, electionTicks, candidates));
    }

    public static final class Candidate {
        private final String name;
        private final String ideology;
        private final boolean female;
        private double support;
        private final boolean player;

        public Candidate(String name, String ideology, boolean female, double support, boolean player) {
            this.name = name;
            this.ideology = ideology;
            this.female = female;
            this.support = support;
            this.player = player;
        }
        public String name() { return name; }
        public String ideology() { return ideology; }
        public boolean female() { return female; }
        public double support() { return support; }
        public boolean player() { return player; }
        private void setSupport(double support) { this.support = support; }
        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("name", name);
            tag.putString("ideology", ideology);
            tag.putBoolean("female", female);
            tag.putDouble("support", support);
            tag.putBoolean("player", player);
            return tag;
        }
        private static Candidate load(CompoundTag tag) {
            return new Candidate(tag.getString("name"), tag.getString("ideology"), tag.getBoolean("female"),
                    tag.getDouble("support"), tag.getBoolean("player"));
        }
    }
}
