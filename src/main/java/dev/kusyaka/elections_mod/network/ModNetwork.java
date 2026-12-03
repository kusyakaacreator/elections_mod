package dev.kusyaka.elections_mod.network;

import dev.kusyaka.elections_mod.ElectionsMod;
import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.world.WorldCalendar;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModNetwork {
    private static final String PROTOCOL = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new net.minecraft.resources.ResourceLocation(ElectionsMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int packetId;

    private ModNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(SetupC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetupC2SPacket::encode).decoder(SetupC2SPacket::new).consumerMainThread(SetupC2SPacket::handle).add();
        CHANNEL.messageBuilder(SetSpeedC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetSpeedC2SPacket::encode).decoder(SetSpeedC2SPacket::new).consumerMainThread(SetSpeedC2SPacket::handle).add();
        CHANNEL.messageBuilder(OpenSetupS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenSetupS2CPacket::encode).decoder(OpenSetupS2CPacket::new).consumerMainThread(OpenSetupS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenElectionS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m, b) -> {}).decoder(b -> new OpenElectionS2CPacket()).consumerMainThread(OpenElectionS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenTimePanelS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m, b) -> {}).decoder(b -> new OpenTimePanelS2CPacket()).consumerMainThread(OpenTimePanelS2CPacket::handle).add();
        CHANNEL.messageBuilder(WorldSyncS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(WorldSyncS2CPacket::encode).decoder(WorldSyncS2CPacket::new).consumerMainThread(WorldSyncS2CPacket::handle).add();
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToAll(MinecraftServer server, Object message) {
        server.getPlayerList().getPlayers().forEach(player -> sendToPlayer(player, message));
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }

    public record SetupC2SPacket(String nation, String gender, String given, String family, String ideology, String party) {
        public SetupC2SPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(8), buffer.readUtf(8), buffer.readUtf(64), buffer.readUtf(64), buffer.readUtf(64), buffer.readUtf(64));
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(nation, 8); buffer.writeUtf(gender, 8); buffer.writeUtf(given, 64);
            buffer.writeUtf(family, 64); buffer.writeUtf(ideology, 64); buffer.writeUtf(party, 64);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player == null) return;
            if ((!nation.equals("USA") && !nation.equals("RUSSIA"))
                    || (!gender.equals("MALE") && !gender.equals("FEMALE"))) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.elections_mod.invalid_setup"));
                return;
            }
            boolean usa = nation.equals("USA");
            PoliticalData.Nation parsedNation = usa ? PoliticalData.Nation.USA : PoliticalData.Nation.RUSSIA;
            PoliticalData.Gender parsedGender = gender.equals("FEMALE") ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            if (!PoliticalData.ideologies(parsedNation).contains(ideology) || given.isBlank() || family.isBlank() || party.isBlank()) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.elections_mod.invalid_setup"));
                return;
            }
            String safeGiven = given.substring(0, Math.min(given.length(), 32));
            String safeFamily = family.substring(0, Math.min(family.length(), 32));
            String safeParty = party.substring(0, Math.min(party.length(), 32));
            CompoundTag profile = new CompoundTag();
            profile.putString("nation", parsedNation.name());
            profile.putBoolean("female", parsedGender == PoliticalData.Gender.FEMALE);
            profile.putString("name", safeGiven + " " + safeFamily);
            profile.putString("ideology", ideology);
            profile.putString("party", safeParty);
            profile.putBoolean("complete", true);
            player.getPersistentData().put("elections_mod_profile", profile);
            WorldCalendar.get(player.level()).setPlayerProfile(player.getUUID(), profile);
        }
    }

    public record SetSpeedC2SPacket(int speed) {
        public SetSpeedC2SPacket(FriendlyByteBuf buffer) { this(buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(speed); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null && speed >= 1 && speed <= 3) WorldCalendar.get(player.level()).setSpeed(speed);
        }
    }

    public static void setSpeed(int speed) {
        CHANNEL.sendToServer(new SetSpeedC2SPacket(speed));
    }

    public record OpenSetupS2CPacket(boolean showStart) {
        public OpenSetupS2CPacket() { this(true); }
        public OpenSetupS2CPacket(FriendlyByteBuf buffer) { this(buffer.readBoolean()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeBoolean(showStart); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen(showStart ? "setup" : "creator");
        }
    }
    public record OpenElectionS2CPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen("election");
        }
    }
    public record OpenTimePanelS2CPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen("time");
        }
    }

    public record WorldSyncS2CPacket(String date, int speed, boolean active, boolean secondRound, int ticks,
                                     String nextElectionDate, long daysUntilElection, boolean playerHoldsOffice,
                                     List<CandidateState> candidates) {
        public WorldSyncS2CPacket(String date, int speed, boolean active, boolean secondRound, int ticks,
                                  Iterable<WorldCalendar.Candidate> candidates, String nextElectionDate,
                                  long daysUntilElection, boolean playerHoldsOffice) {
            this(date, speed, active, secondRound, ticks, nextElectionDate, daysUntilElection,
                    playerHoldsOffice, convertCandidates(candidates));
        }
        public WorldSyncS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(16), buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean(), buffer.readVarInt(),
                    buffer.readUtf(16), buffer.readVarLong(), buffer.readBoolean(), readCandidates(buffer));
        }
        private static List<CandidateState> readCandidates(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 0 || count > 32) throw new IllegalArgumentException("Invalid candidate count: " + count);
            List<CandidateState> result = new ArrayList<>();
            for (int i = 0; i < count; i++) result.add(new CandidateState(buffer.readUtf(64), buffer.readUtf(64),
                    buffer.readUtf(64), buffer.readBoolean(), buffer.readFloat(), buffer.readBoolean()));
            return result;
        }
        private static List<CandidateState> convertCandidates(Iterable<WorldCalendar.Candidate> candidates) {
            List<CandidateState> result = new ArrayList<>();
            candidates.forEach(candidate -> result.add(new CandidateState(candidate.name(), candidate.ideology(), candidate.party(),
                    candidate.female(), candidate.support(), candidate.player())));
            return result;
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(date, 16); buffer.writeVarInt(speed); buffer.writeBoolean(active);
            buffer.writeBoolean(secondRound); buffer.writeVarInt(ticks); buffer.writeUtf(nextElectionDate, 16);
            buffer.writeVarLong(daysUntilElection); buffer.writeBoolean(playerHoldsOffice); buffer.writeVarInt(candidates.size());
            candidates.forEach(c -> {
                buffer.writeUtf(c.name(), 64); buffer.writeUtf(c.ideology(), 64); buffer.writeUtf(c.party(), 64);
                buffer.writeBoolean(c.female()); buffer.writeFloat((float)c.support()); buffer.writeBoolean(c.player());
            });
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updateWorld(this);
        }
    }

    public record CandidateState(String name, String ideology, String party, boolean female, double support, boolean player) {}
}
