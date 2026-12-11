package dev.kusyaka.elections_mod.network;

import dev.kusyaka.elections_mod.ElectionsMod;
import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.data.ParliamentColors;
import dev.kusyaka.elections_mod.data.PortraitData;
import dev.kusyaka.elections_mod.world.BirthdayCalendar;
import dev.kusyaka.elections_mod.world.WorldCalendar;
import dev.kusyaka.elections_mod.world.DebateMath;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public final class ModNetwork {
    private static final String PROTOCOL = "24";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new net.minecraft.resources.ResourceLocation(ElectionsMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int packetId;

    private ModNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(RequestJoinableCountriesC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m,b)->{}).decoder(b->new RequestJoinableCountriesC2SPacket()).consumerMainThread(RequestJoinableCountriesC2SPacket::handle).add();
        CHANNEL.messageBuilder(JoinableCountriesS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(JoinableCountriesS2CPacket::encode).decoder(JoinableCountriesS2CPacket::new).consumerMainThread(JoinableCountriesS2CPacket::handle).add();
        CHANNEL.messageBuilder(SetupC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetupC2SPacket::encode).decoder(SetupC2SPacket::new).consumerMainThread(SetupC2SPacket::handle).add();
        CHANNEL.messageBuilder(SetSpeedC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetSpeedC2SPacket::encode).decoder(SetSpeedC2SPacket::new).consumerMainThread(SetSpeedC2SPacket::handle).add();
        CHANNEL.messageBuilder(SetParliamentSeatsC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetParliamentSeatsC2SPacket::encode).decoder(SetParliamentSeatsC2SPacket::new)
                .consumerMainThread(SetParliamentSeatsC2SPacket::handle).add();
        CHANNEL.messageBuilder(SetParliamentColorC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m, b) -> {}).decoder(b -> new SetParliamentColorC2SPacket())
                .consumerMainThread(SetParliamentColorC2SPacket::handle).add();
        CHANNEL.messageBuilder(ElectionChallengeC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ElectionChallengeC2SPacket::encode).decoder(ElectionChallengeC2SPacket::new)
                .consumerMainThread(ElectionChallengeC2SPacket::handle).add();
        CHANNEL.messageBuilder(DebateActionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(DebateActionC2SPacket::encode).decoder(DebateActionC2SPacket::new)
                .consumerMainThread(DebateActionC2SPacket::handle).add();
        CHANNEL.messageBuilder(DebateStateS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(DebateStateS2CPacket::encode).decoder(DebateStateS2CPacket::new)
                .consumerMainThread(DebateStateS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenSetupS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenSetupS2CPacket::encode).decoder(OpenSetupS2CPacket::new).consumerMainThread(OpenSetupS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenElectionS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m, b) -> {}).decoder(b -> new OpenElectionS2CPacket()).consumerMainThread(OpenElectionS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenParliamentS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m, b) -> {}).decoder(b -> new OpenParliamentS2CPacket())
                .consumerMainThread(OpenParliamentS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenElectionMenuS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenElectionMenuS2CPacket::encode).decoder(OpenElectionMenuS2CPacket::new)
                .consumerMainThread(OpenElectionMenuS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenElectionChallengeS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenElectionChallengeS2CPacket::encode).decoder(OpenElectionChallengeS2CPacket::new)
                .consumerMainThread(OpenElectionChallengeS2CPacket::handle).add();
        CHANNEL.messageBuilder(ParliamentSyncS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ParliamentSyncS2CPacket::encode).decoder(ParliamentSyncS2CPacket::new)
                .consumerMainThread(ParliamentSyncS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenTimePanelS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m, b) -> {}).decoder(b -> new OpenTimePanelS2CPacket()).consumerMainThread(OpenTimePanelS2CPacket::handle).add();
        CHANNEL.messageBuilder(WorldSyncS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(WorldSyncS2CPacket::encode).decoder(WorldSyncS2CPacket::new).consumerMainThread(WorldSyncS2CPacket::handle).add();
        CHANNEL.messageBuilder(VoteC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(VoteC2SPacket::encode).decoder(VoteC2SPacket::new).consumerMainThread(VoteC2SPacket::handle).add();
        CHANNEL.messageBuilder(ElectionMenuActionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ElectionMenuActionC2SPacket::encode).decoder(ElectionMenuActionC2SPacket::new)
                .consumerMainThread(ElectionMenuActionC2SPacket::handle).add();
        CHANNEL.messageBuilder(WatchElectionsC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m, b) -> {}).decoder(b -> new WatchElectionsC2SPacket())
                .consumerMainThread(WatchElectionsC2SPacket::handle).add();
        CHANNEL.messageBuilder(WatchElectionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(WatchElectionC2SPacket::encode).decoder(WatchElectionC2SPacket::new)
                .consumerMainThread(WatchElectionC2SPacket::handle).add();
        CHANNEL.messageBuilder(StopWatchingElectionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m, b) -> {}).decoder(b -> new StopWatchingElectionC2SPacket())
                .consumerMainThread(StopWatchingElectionC2SPacket::handle).add();
        CHANNEL.messageBuilder(ElectionWatchListS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ElectionWatchListS2CPacket::encode).decoder(ElectionWatchListS2CPacket::new)
                .consumerMainThread(ElectionWatchListS2CPacket::handle).add();
        CHANNEL.messageBuilder(SpectatorElectionS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SpectatorElectionS2CPacket::encode).decoder(SpectatorElectionS2CPacket::new)
                .consumerMainThread(SpectatorElectionS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenRatingS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m, b) -> {}).decoder(b -> new OpenRatingS2CPacket()).consumerMainThread(OpenRatingS2CPacket::handle).add();
        CHANNEL.messageBuilder(OpenNewsS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenNewsS2CPacket::encode).decoder(OpenNewsS2CPacket::new)
                .consumerMainThread(OpenNewsS2CPacket::handle).add();
        CHANNEL.messageBuilder(SetNewsNotificationsC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetNewsNotificationsC2SPacket::encode).decoder(SetNewsNotificationsC2SPacket::new)
                .consumerMainThread(SetNewsNotificationsC2SPacket::handle).add();
        CHANNEL.messageBuilder(OpenPublicityS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenPublicityS2CPacket::encode).decoder(OpenPublicityS2CPacket::new)
                .consumerMainThread(OpenPublicityS2CPacket::handle).add();
        CHANNEL.messageBuilder(PublicityActionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PublicityActionC2SPacket::encode).decoder(PublicityActionC2SPacket::new)
                .consumerMainThread(PublicityActionC2SPacket::handle).add();
        CHANNEL.messageBuilder(OpenPartiesS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenPartiesS2CPacket::encode).decoder(OpenPartiesS2CPacket::new)
                .consumerMainThread(OpenPartiesS2CPacket::handle).add();
        CHANNEL.messageBuilder(PoliticalActionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PoliticalActionC2SPacket::encode).decoder(PoliticalActionC2SPacket::new)
                .consumerMainThread(PoliticalActionC2SPacket::handle).add();
        CHANNEL.messageBuilder(UpdatePartyDirectoryS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(UpdatePartyDirectoryS2CPacket::encode).decoder(UpdatePartyDirectoryS2CPacket::new)
                .consumerMainThread(UpdatePartyDirectoryS2CPacket::handle).add();
        CHANNEL.messageBuilder(DecisionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(DecisionC2SPacket::encode).decoder(DecisionC2SPacket::new).consumerMainThread(DecisionC2SPacket::handle).add();
        CHANNEL.messageBuilder(OpenDecisionS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenDecisionS2CPacket::encode).decoder(OpenDecisionS2CPacket::new).consumerMainThread(OpenDecisionS2CPacket::handle).add();
        CHANNEL.messageBuilder(ReferendumVoteC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ReferendumVoteC2SPacket::encode).decoder(ReferendumVoteC2SPacket::new)
                .consumerMainThread(ReferendumVoteC2SPacket::handle).add();
        CHANNEL.messageBuilder(OpenReferendumS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenReferendumS2CPacket::encode).decoder(OpenReferendumS2CPacket::new)
                .consumerMainThread(OpenReferendumS2CPacket::handle).add();
        CHANNEL.messageBuilder(AutonomyInfluenceC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AutonomyInfluenceC2SPacket::encode).decoder(AutonomyInfluenceC2SPacket::new)
                .consumerMainThread(AutonomyInfluenceC2SPacket::handle).add();
        CHANNEL.messageBuilder(SwitchToIndependentRegionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SwitchToIndependentRegionC2SPacket::encode).decoder(SwitchToIndependentRegionC2SPacket::new)
                .consumerMainThread(SwitchToIndependentRegionC2SPacket::handle).add();
        CHANNEL.messageBuilder(AutonomyStateS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AutonomyStateS2CPacket::encode).decoder(AutonomyStateS2CPacket::new)
                .consumerMainThread(AutonomyStateS2CPacket::handle).add();
        CHANNEL.messageBuilder(AutonomyViewRequestC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m, b) -> {}).decoder(b -> new AutonomyViewRequestC2SPacket())
                .consumerMainThread(AutonomyViewRequestC2SPacket::handle).add();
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

    public static void requestJoinableCountries(){sendToServer(new RequestJoinableCountriesC2SPacket());}
    public record RequestJoinableCountriesC2SPacket(){
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx){ServerPlayer p=ctx.get().getSender();if(p!=null)sendToPlayer(p,new JoinableCountriesS2CPacket(WorldCalendar.joinableCountries(p.level())));}
    }
    public record JoinableCountriesS2CPacket(List<WorldCalendar.JoinableCountry> countries){
        public JoinableCountriesS2CPacket{countries=countries==null?List.of():List.copyOf(countries);}
        public JoinableCountriesS2CPacket(FriendlyByteBuf b){this(read(b));}
        private static List<WorldCalendar.JoinableCountry> read(FriendlyByteBuf b){int n=Math.max(0,Math.min(b.readVarInt(),PoliticalData.Nation.values().length));List<WorldCalendar.JoinableCountry> out=new ArrayList<>(n);for(int i=0;i<n;i++)out.add(new WorldCalendar.JoinableCountry(b.readUtf(40),b.readUtf(32)));return out;}
        public void encode(FriendlyByteBuf b){b.writeVarInt(countries.size());for(var c:countries){b.writeUtf(c.nation(),40);b.writeUtf(c.governmentSystem(),32);}}
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx){dev.kusyaka.elections_mod.client.ClientEvents.requestJoinableCountries(countries);}
    }

    public record SetupC2SPacket(String nation, String gender, String given, String family, int age,
                                 int birthdayDay, int birthdayMonth, String ideology, String party,
                                 String governmentSystem, String portrait, boolean npcsEnabled, boolean aiVotesEnabled,
                                 int parliamentSeats, int partyCount, boolean signaturesRequired,
                                 int partyColor, boolean electionsImmediately, boolean newLife, boolean joinExisting) {
        public SetupC2SPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(40), buffer.readUtf(8), buffer.readUtf(64), buffer.readUtf(64), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(64), buffer.readUtf(64),
                    buffer.readUtf(32), buffer.readUtf(48), buffer.readBoolean(), buffer.readBoolean(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean(), buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean());
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(nation, 40); buffer.writeUtf(gender, 8); buffer.writeUtf(given, 64);
            buffer.writeUtf(family, 64); buffer.writeVarInt(age); buffer.writeVarInt(birthdayDay);
            buffer.writeVarInt(birthdayMonth); buffer.writeUtf(ideology, 64);
            buffer.writeUtf(party, 64); buffer.writeUtf(governmentSystem, 32); buffer.writeUtf(portrait, 48);
            buffer.writeBoolean(npcsEnabled); buffer.writeBoolean(aiVotesEnabled);
            buffer.writeVarInt(Math.max(40, Math.min(650, parliamentSeats)));
            buffer.writeVarInt(Math.max(2, Math.min(20, partyCount)));
            buffer.writeBoolean(signaturesRequired); buffer.writeVarInt(Math.max(0, Math.min(ParliamentColors.size() - 1, partyColor)));
            buffer.writeBoolean(electionsImmediately); buffer.writeBoolean(newLife); buffer.writeBoolean(joinExisting);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player == null) return;
            PoliticalData.Nation parsedNation;
            try {
                parsedNation = PoliticalData.Nation.valueOf(nation);
            } catch (IllegalArgumentException exception) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.elections_mod.invalid_setup"));
                return;
            }
            CompoundTag currentProfile=player.getPersistentData().getCompound("elections_mod_profile");
            WorldCalendar previousCalendar=WorldCalendar.getForPlayer(player);
            WorldCalendar calendar=WorldCalendar.get(player.level(),parsedNation.name());
            boolean exists=calendar.isJoinableCountry();
            if((joinExisting&&(newLife||currentProfile.getBoolean("complete")||!exists))||(!joinExisting&&!newLife&&exists)){
                player.sendSystemMessage(Component.translatable(joinExisting?"message.elections_mod.join_country_unavailable":"message.elections_mod.country_already_exists_join_instead"));return;
            }
            if (!calendar.isSelectableNation(parsedNation)) {
                // Do not trust the client nation picker: locked autonomies must remain unplayable
                // until their independence is recorded in the authoritative world save.
                player.sendSystemMessage(Component.translatable("message.elections_mod.invalid_setup"));
                return;
            }
            if ((!gender.equals("MALE") && !gender.equals("FEMALE"))) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.elections_mod.invalid_setup"));
                return;
            }
            PoliticalData.Gender parsedGender = gender.equals("FEMALE") ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            boolean validPartyToken = true;
            if (party.startsWith("partyset:")) {
                String[] parts = party.split(":");
                validPartyToken = parts.length == 3 && parts[1].equals(ideology)
                        && parts[2].matches("[0-9]{1,2}") && Integer.parseInt(parts[2]) >= 0 && Integer.parseInt(parts[2]) < 50
                        && PoliticalData.ideologies(parsedNation).contains(parts[1]);
            }
            if (!PoliticalData.ideologies(parsedNation).contains(ideology) || given.isBlank() || family.isBlank()
                    || party.isBlank() || !validPartyToken || age < 18 || age > 100
                    || !BirthdayCalendar.isValidDayMonth(birthdayDay, birthdayMonth)
                    || (!"player_skin".equals(portrait) && !PortraitData.isAllowed(parsedNation, parsedGender, age, portrait))
                    || (!governmentSystem.equals("presidential_parliamentary")
                    && !governmentSystem.equals("parliamentary_presidential"))) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.elections_mod.invalid_setup"));
                return;
            }
            String safeGiven = given.substring(0, Math.min(given.length(), 32));
            String safeFamily = family.substring(0, Math.min(family.length(), 32));
            String safeParty = party.startsWith("partyset:")
                    ? party : party.substring(0, Math.min(party.length(), 32));
            CompoundTag profile = new CompoundTag();
            profile.putString("nation", parsedNation.name());
            profile.putBoolean("female", parsedGender == PoliticalData.Gender.FEMALE);
            profile.putString("name", safeGiven + " " + safeFamily);
            profile.putInt("age", age);
            profile.putInt("birthdayDay", birthdayDay);
            profile.putInt("birthdayMonth", birthdayMonth);
            profile.putString("nextBirthday", BirthdayCalendar.nextBirthday(calendar.currentDate(),
                    birthdayDay, birthdayMonth).toString());
            profile.putString("portrait", "player_skin".equals(portrait) ? "player_skin:" + player.getUUID() : portrait);
            profile.putInt("rating", 50);
            profile.putString("ideology", ideology);
            profile.putString("party", safeParty);
            profile.putString("governmentSystem", governmentSystem);
            profile.putBoolean("npcsEnabled", npcsEnabled);
            profile.putBoolean("aiVotesEnabled", aiVotesEnabled);
            profile.putInt("parliamentSeats", Math.max(40, Math.min(650, parliamentSeats)));
            profile.putInt("targetPartyCount", parsedNation == PoliticalData.Nation.USA ? 2 : Math.max(2, Math.min(20, partyCount)));
            profile.putBoolean("signaturesRequired", signaturesRequired);
            profile.putBoolean("electionsImmediately", electionsImmediately);
            profile.putInt("parliamentColor", parsedNation == PoliticalData.Nation.USA
                    ? (ideology.startsWith("republican") ? 1 : 0) : Math.max(0, Math.min(ParliamentColors.size() - 1, partyColor)));
            int signatureTarget = WorldCalendar.signatureThresholdForNation(parsedNation);
            profile.putInt("signatureProgress", signatureTarget / 2);
            if(joinExisting){
                profile.putBoolean("npcsEnabled",calendar.npcsEnabled());profile.putBoolean("aiVotesEnabled",calendar.aiVotesEnabled());
                profile.putInt("parliamentSeats",calendar.parliamentSeatCount());profile.putInt("targetPartyCount",calendar.targetPartyCount());
                profile.putBoolean("signaturesRequired",calendar.signaturesRequired());profile.putBoolean("electionsImmediately",false);
                profile.putString("governmentSystem",calendar.countryGovernmentSystem());profile.putInt("parliamentColor",-1);
            }
            profile.putBoolean("complete", true);
            if (previousCalendar != calendar) {
                previousCalendar.removePlayerProfileForCountryMove(player.getUUID());
            }
            player.getPersistentData().put("elections_mod_profile", profile.copy());
            calendar.setPlayerProfile(player.getUUID(), profile, newLife);
            CompoundTag canonicalProfile = calendar.playerProfile(player.getUUID());
            player.getPersistentData().put("elections_mod_profile", canonicalProfile.copy());
            player.refreshTabListName();
            calendar.sendAutonomyState(player, false);
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.elections_mod.new_character",
                    Component.literal(safeGiven + " " + safeFamily), age,
                    Component.translatable("ideology.elections_mod." + ideology)));
        }
    }

    public record SetSpeedC2SPacket(int speed) {
        public SetSpeedC2SPacket(FriendlyByteBuf buffer) { this(buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(speed); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null && speed >= 0 && speed <= 6) WorldCalendar.getForPlayer(player).setSpeed(speed, player.getServer());
        }
    }

    public static void setSpeed(int speed) {
        CHANNEL.sendToServer(new SetSpeedC2SPacket(speed));
    }

    public record SetParliamentSeatsC2SPacket(int seats) {
        public SetParliamentSeatsC2SPacket(FriendlyByteBuf buffer) { this(buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(seats); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null && seats >= 40 && seats <= 650) {
                WorldCalendar.getForPlayer(player).setParliamentSeats(seats, player.getServer());
                player.sendSystemMessage(Component.translatable("message.elections_mod.parliament_seats_saved", seats));
            }
        }
    }

    public static void setParliamentSeats(int seats) {
        CHANNEL.sendToServer(new SetParliamentSeatsC2SPacket(seats));
    }

    public record SetParliamentColorC2SPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).cyclePlayerParliamentColor(player);
        }
    }

    public static void cycleParliamentColor() {
        CHANNEL.sendToServer(new SetParliamentColorC2SPacket());
    }

    public record ElectionChallengeC2SPacket(boolean accept) {
        public ElectionChallengeC2SPacket(FriendlyByteBuf buffer) { this(buffer.readBoolean()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeBoolean(accept); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).resolveElectionChallenge(player, accept);
        }
    }


    /** action: 0 accept, 1 decline, 2-4 answer, 5 reopen/resume the saved debate. */
    public record DebateActionC2SPacket(int action) {
        public DebateActionC2SPacket(FriendlyByteBuf buffer) { this(buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(action); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null && action >= 0 && action <= 5) {
                WorldCalendar.getForPlayer(player).handleDebateAction(player, action);
            }
        }
    }

    public static void sendDebateAction(int action) {
        CHANNEL.sendToServer(new DebateActionC2SPacket(Math.max(0, Math.min(5, action))));
    }

    public record DebateStateS2CPacket(int state, String opponent, String party,
                                       String opponentTwo, String partyTwo, int ticks,
                                       int round, int score, int answeredMask, int step, int topicClosedRound,
                                       int playerSupport, int opponentSupport, int opponentTwoSupport,
                                       String playerTrend, String opponentTrend, String opponentTwoTrend,
                                       String result, String topics, boolean playerInitiated,
                                       String lastBotReply, boolean openScreen) {
        public DebateStateS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readVarInt(), buffer.readUtf(64), buffer.readUtf(64), buffer.readUtf(64), buffer.readUtf(64),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(128),
                    buffer.readUtf(128), buffer.readUtf(128), buffer.readUtf(128), buffer.readUtf(32),
                    buffer.readBoolean(), buffer.readUtf(128), buffer.readBoolean());
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(state);
            buffer.writeUtf(opponent == null ? "" : opponent, 64);
            buffer.writeUtf(party == null ? "" : party, 64);
            buffer.writeUtf(opponentTwo == null ? "" : opponentTwo, 64);
            buffer.writeUtf(partyTwo == null ? "" : partyTwo, 64);
            buffer.writeVarInt(Math.max(0, ticks));
            buffer.writeVarInt(Math.max(0, Math.min(2, round)));
            buffer.writeVarInt(Math.max(0, Math.min(DebateMath.MAX_SCORE, score)));
            buffer.writeVarInt(Math.max(0, Math.min((1 << DebateMath.TOTAL_STEPS) - 1, answeredMask)));
            buffer.writeVarInt(Math.max(0, Math.min(DebateMath.TOTAL_STEPS, step)));
            buffer.writeVarInt(Math.max(-1, Math.min(2, topicClosedRound)));
            buffer.writeVarInt(Math.max(0, Math.min(100, playerSupport)));
            buffer.writeVarInt(Math.max(0, Math.min(100, opponentSupport)));
            buffer.writeVarInt(Math.max(0, Math.min(100, opponentTwoSupport)));
            buffer.writeUtf(playerTrend == null ? "" : playerTrend, 128);
            buffer.writeUtf(opponentTrend == null ? "" : opponentTrend, 128);
            buffer.writeUtf(opponentTwoTrend == null ? "" : opponentTwoTrend, 128);
            buffer.writeUtf(result == null ? "" : result, 128);
            buffer.writeUtf(topics == null ? "0,1,2" : topics, 32);
            buffer.writeBoolean(playerInitiated);
            buffer.writeUtf(lastBotReply == null ? "" : lastBotReply, 128);
            buffer.writeBoolean(openScreen);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updateDebate(this);
        }
    }

    public record ElectionMenuActionC2SPacket(int action) {
        public ElectionMenuActionC2SPacket(FriendlyByteBuf buffer) { this(buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(action); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null && action >= 0 && action <= 3) {
                WorldCalendar.getForPlayer(player).handleElectionMenuAction(player, action);
            }
        }
    }

    public record WatchElectionsC2SPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).sendElectionWatchList(player);
        }
    }

    public record WatchElectionC2SPacket(String targetNation) {
        public WatchElectionC2SPacket(FriendlyByteBuf buffer) { this(buffer.readUtf(48)); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeUtf(targetNation == null ? "" : targetNation, 48); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).watchElectionOfNation(player, targetNation);
        }
    }

    public record StopWatchingElectionC2SPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.stopWatching(player);
        }
    }

    public record VoteC2SPacket(UUID candidateId) {
        public VoteC2SPacket(FriendlyByteBuf buffer) { this(buffer.readUUID()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeUUID(candidateId); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).castVote(player, candidateId);
        }
    }

    public record DecisionC2SPacket(boolean campaign, int selection) {
        public DecisionC2SPacket(FriendlyByteBuf buffer) { this(buffer.readBoolean(), buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeBoolean(campaign); buffer.writeVarInt(selection); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).submitDecision(player, campaign, selection);
        }
    }

    public record OpenDecisionS2CPacket(boolean campaign, int publicityChoice) {
        public OpenDecisionS2CPacket(FriendlyByteBuf buffer) { this(buffer.readBoolean(), buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBoolean(campaign);
            buffer.writeVarInt(publicityChoice);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestDecision(campaign, publicityChoice);
        }
    }

    /** choice: 0 = unity, 1 = independence, 2 = abstain. */
    public record ReferendumVoteC2SPacket(int choice) {
        public ReferendumVoteC2SPacket(FriendlyByteBuf buffer) { this(buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(choice); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).submitReferendumVote(player, choice);
        }
    }

    public record OpenReferendumS2CPacket(String region) {
        public OpenReferendumS2CPacket(FriendlyByteBuf buffer) { this(buffer.readUtf(32)); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeUtf(region, 32); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestReferendum(region);
        }
    }

    public record AutonomyViewRequestC2SPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).sendAutonomyState(player, true);
        }
    }

    public record AutonomyInfluenceC2SPacket(int candidateIndex) {
        public AutonomyInfluenceC2SPacket(FriendlyByteBuf buffer) { this(buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeVarInt(candidateIndex); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).submitAutonomyInfluence(player, candidateIndex);
        }
    }

    public record SwitchToIndependentRegionC2SPacket(String region) {
        public SwitchToIndependentRegionC2SPacket(FriendlyByteBuf buffer) { this(buffer.readUtf(32)); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeUtf(region, 32); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).switchToIndependentRegion(player, region);
        }
    }

    public record AutonomyCandidateState(String name, String platformKey, int support, boolean separatist,
                                         boolean female, int age, String portrait) {
        public AutonomyCandidateState(FriendlyByteBuf buffer) {
            this(buffer.readUtf(65), buffer.readUtf(64), buffer.readVarInt(), buffer.readBoolean(),
                    buffer.readBoolean(), buffer.readVarInt(), buffer.readUtf(48));
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(name, 65);
            buffer.writeUtf(platformKey, 64);
            buffer.writeVarInt(Math.max(0, Math.min(100, support)));
            buffer.writeBoolean(separatist);
            buffer.writeBoolean(female);
            buffer.writeVarInt(Math.max(18, Math.min(100, age)));
            buffer.writeUtf(portrait, 48);
        }
    }

    public record AutonomyStateS2CPacket(String region, String nextDate, long daysUntilNext,
                                         boolean electionActive, boolean canInfluence, boolean alreadyInfluenced,
                                         List<AutonomyCandidateState> candidates, List<String> independentRegions,
                                         List<String> switchableRegions, boolean openScreen) {
        public AutonomyStateS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(32), buffer.readUtf(16), buffer.readVarLong(), buffer.readBoolean(),
                    buffer.readBoolean(), buffer.readBoolean(), readAutonomyCandidates(buffer),
                    readRegionList(buffer), readRegionList(buffer), buffer.readBoolean());
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(region == null ? "" : region, 32);
            buffer.writeUtf(nextDate == null ? "" : nextDate, 16);
            buffer.writeVarLong(Math.max(0, daysUntilNext));
            buffer.writeBoolean(electionActive);
            buffer.writeBoolean(canInfluence);
            buffer.writeBoolean(alreadyInfluenced);
            buffer.writeVarInt(Math.min(4, candidates == null ? 0 : candidates.size()));
            if (candidates != null) candidates.stream().limit(4).forEach(candidate -> candidate.encode(buffer));
            writeRegionList(buffer, independentRegions);
            writeRegionList(buffer, switchableRegions);
            buffer.writeBoolean(openScreen);
        }
        private static void writeRegionList(FriendlyByteBuf buffer, List<String> regions) {
            buffer.writeVarInt(Math.min(3, regions == null ? 0 : regions.size()));
            if (regions != null) regions.stream().limit(3).forEach(region -> buffer.writeUtf(region, 32));
        }
        private static List<AutonomyCandidateState> readAutonomyCandidates(FriendlyByteBuf buffer) {
            int size = Math.max(0, Math.min(4, buffer.readVarInt()));
            List<AutonomyCandidateState> values = new ArrayList<>(size);
            for (int i = 0; i < size; i++) values.add(new AutonomyCandidateState(buffer));
            return List.copyOf(values);
        }
        private static List<String> readRegionList(FriendlyByteBuf buffer) {
            int size = Math.max(0, Math.min(3, buffer.readVarInt()));
            List<String> values = new ArrayList<>(size);
            for (int i = 0; i < size; i++) values.add(buffer.readUtf(32));
            return List.copyOf(values);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updateAutonomyState(this);
        }
    }

    public record OpenSetupS2CPacket(boolean showStart) {
        public OpenSetupS2CPacket() { this(true); }
        public OpenSetupS2CPacket(FriendlyByteBuf buffer) { this(buffer.readBoolean()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeBoolean(showStart); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen(showStart ? "setup" : "newlife_setup");
        }
    }
    public record OpenElectionS2CPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen("election");
        }
    }
    public record OpenParliamentS2CPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen("parliament");
        }
    }

    public record OpenElectionMenuS2CPacket(String presidentialDate, long daysUntilPresidential,
                                           boolean presidentialActive, boolean presidentialRegistrationOpen,
                                           String parliamentDate, boolean parliamentPending,
                                           boolean parliamentActive, boolean parliamentCompleted) {
        public OpenElectionMenuS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(16), buffer.readVarLong(), buffer.readBoolean(), buffer.readBoolean(),
                    buffer.readUtf(16), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean());
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(presidentialDate, 16);
            buffer.writeVarLong(daysUntilPresidential);
            buffer.writeBoolean(presidentialActive);
            buffer.writeBoolean(presidentialRegistrationOpen);
            buffer.writeUtf(parliamentDate, 16);
            buffer.writeBoolean(parliamentPending);
            buffer.writeBoolean(parliamentActive);
            buffer.writeBoolean(parliamentCompleted);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestElectionMenu(presidentialDate,
                    daysUntilPresidential, presidentialActive, presidentialRegistrationOpen,
                    parliamentDate, parliamentPending, parliamentActive, parliamentCompleted);
        }
    }

    public record ElectionWatchEntry(UUID playerId, String playerName, String nation,
                                     String status, String nextElectionDate) {}

    public record ElectionWatchListS2CPacket(List<ElectionWatchEntry> entries) {
        public ElectionWatchListS2CPacket(FriendlyByteBuf buffer) {
            this(readEntries(buffer));
        }
        private static List<ElectionWatchEntry> readEntries(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 0 || count > 64) throw new IllegalArgumentException("Invalid election watch list size: " + count);
            List<ElectionWatchEntry> result = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                result.add(new ElectionWatchEntry(buffer.readUUID(), buffer.readUtf(65), buffer.readUtf(48),
                        buffer.readUtf(16), buffer.readUtf(16)));
            }
            return result;
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(entries.size());
            for (ElectionWatchEntry entry : entries) {
                buffer.writeUUID(entry.playerId());
                buffer.writeUtf(entry.playerName(), 65);
                buffer.writeUtf(entry.nation(), 48);
                buffer.writeUtf(entry.status(), 16);
                buffer.writeUtf(entry.nextElectionDate(), 16);
            }
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestElectionWatchList(entries);
        }
    }

    public record SpectatorElectionS2CPacket(String nation, String date, boolean active,
                                              boolean secondRound, int ticks, String officeRole,
                                              boolean openScreen, List<CandidateState> candidates) {
        public SpectatorElectionS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(48), buffer.readUtf(16), buffer.readBoolean(), buffer.readBoolean(),
                    buffer.readVarInt(), buffer.readUtf(32), buffer.readBoolean(), readCandidates(buffer));
        }
        private static List<CandidateState> readCandidates(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 0 || count > 32) throw new IllegalArgumentException("Invalid spectator candidate count: " + count);
            List<CandidateState> result = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                result.add(new CandidateState(buffer.readUUID(), buffer.readUtf(65), buffer.readUtf(64),
                        buffer.readUtf(64), buffer.readBoolean(), buffer.readVarInt(), buffer.readFloat(),
                        buffer.readBoolean(), buffer.readUtf(48)));
            }
            return result;
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(nation, 48);
            buffer.writeUtf(date, 16);
            buffer.writeBoolean(active);
            buffer.writeBoolean(secondRound);
            buffer.writeVarInt(ticks);
            buffer.writeUtf(officeRole, 32);
            buffer.writeBoolean(openScreen);
            buffer.writeVarInt(candidates.size());
            for (CandidateState candidate : candidates) {
                buffer.writeUUID(candidate.id());
                buffer.writeUtf(candidate.name(), 65);
                buffer.writeUtf(candidate.ideology(), 64);
                buffer.writeUtf(candidate.party(), 64);
                buffer.writeBoolean(candidate.female());
                buffer.writeVarInt(candidate.age());
                buffer.writeFloat((float) candidate.support());
                buffer.writeBoolean(candidate.player());
                buffer.writeUtf(candidate.portrait(), 48);
            }
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updateSpectatorElection(this);
        }
    }

    public record OpenElectionChallengeS2CPacket(String opponent, int opponentSupport, int playerSupport) {
        public OpenElectionChallengeS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(65), buffer.readVarInt(), buffer.readVarInt());
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(opponent == null ? "" : opponent, 65);
            buffer.writeVarInt(opponentSupport); buffer.writeVarInt(playerSupport);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.setElectionChallenge(opponent, opponentSupport, playerSupport);
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen("challenge");
        }
    }

    public record ParliamentPartyState(String partyId, String leader, String ideology, boolean female,
                                       int age, int rating, float support, int seats, boolean playerParty,
                                       String portrait, int colorIndex) {}

    public record ParliamentSyncS2CPacket(boolean active, int ticks, int seats, String date,
                                           List<ParliamentPartyState> parties) {
        public ParliamentSyncS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(16), readParliamentParties(buffer));
        }
        private static List<ParliamentPartyState> readParliamentParties(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 0 || count > 16) throw new IllegalArgumentException("Invalid parliament party count: " + count);
            List<ParliamentPartyState> result = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                result.add(new ParliamentPartyState(buffer.readUtf(128), buffer.readUtf(65), buffer.readUtf(64),
                        buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt(), buffer.readFloat(),
                        buffer.readVarInt(), buffer.readBoolean(), buffer.readUtf(48), buffer.readVarInt()));
            }
            return result;
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBoolean(active); buffer.writeVarInt(ticks); buffer.writeVarInt(seats); buffer.writeUtf(date, 16);
            buffer.writeVarInt(parties.size());
            for (ParliamentPartyState party : parties) {
                buffer.writeUtf(party.partyId(), 128); buffer.writeUtf(party.leader(), 65);
                buffer.writeUtf(party.ideology(), 64); buffer.writeBoolean(party.female());
                buffer.writeVarInt(party.age()); buffer.writeVarInt(party.rating());
                buffer.writeFloat(party.support()); buffer.writeVarInt(party.seats()); buffer.writeBoolean(party.playerParty());
                buffer.writeUtf(party.portrait(), 48); buffer.writeVarInt(party.colorIndex());
            }
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updateParliament(this);
        }
    }

    public record OpenTimePanelS2CPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen("time");
        }
    }
    public record OpenRatingS2CPacket() {
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.requestScreen("rating");
        }
    }
    public record OpenNewsS2CPacket(CompoundTag directory, boolean notificationsEnabled) {
        public OpenNewsS2CPacket(FriendlyByteBuf buffer) {
            this(readNewsDirectory(buffer), buffer.readBoolean());
        }
        private static CompoundTag readNewsDirectory(FriendlyByteBuf buffer) {
            CompoundTag value = buffer.readNbt();
            return value == null ? new CompoundTag() : value;
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeNbt(directory);
            buffer.writeBoolean(notificationsEnabled);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updateNews(directory, notificationsEnabled);
        }
    }

    public record SetNewsNotificationsC2SPacket(boolean enabled) {
        public SetNewsNotificationsC2SPacket(FriendlyByteBuf buffer) { this(buffer.readBoolean()); }
        public void encode(FriendlyByteBuf buffer) { buffer.writeBoolean(enabled); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).setNewsNotifications(player, enabled);
        }
    }

    public record OpenPublicityS2CPacket(boolean dailyAvailable, boolean campaignAvailable,
                                         boolean dailyWindowOpen, boolean campaignWindowOpen,
                                         long daysUntilDaily, long daysUntilCampaign, int rating,
                                         boolean promisesAvailable, boolean initiativesAvailable,
                                         boolean promisesWindowOpen, boolean initiativesWindowOpen,
                                         long daysUntilPromises, long daysUntilInitiatives) {
        public OpenPublicityS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(),
                    buffer.readVarLong(), buffer.readVarLong(), buffer.readVarInt(),
                    buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(),
                    buffer.readVarLong(), buffer.readVarLong());
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBoolean(dailyAvailable);
            buffer.writeBoolean(campaignAvailable);
            buffer.writeBoolean(dailyWindowOpen);
            buffer.writeBoolean(campaignWindowOpen);
            buffer.writeVarLong(daysUntilDaily);
            buffer.writeVarLong(daysUntilCampaign);
            buffer.writeVarInt(rating);
            buffer.writeBoolean(promisesAvailable);
            buffer.writeBoolean(initiativesAvailable);
            buffer.writeBoolean(promisesWindowOpen);
            buffer.writeBoolean(initiativesWindowOpen);
            buffer.writeVarLong(daysUntilPromises);
            buffer.writeVarLong(daysUntilInitiatives);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updatePublicityMenu(this);
        }
    }

    public record PublicityActionC2SPacket(boolean campaign, int actionIndex) {
        public PublicityActionC2SPacket(FriendlyByteBuf buffer) { this(buffer.readBoolean(), buffer.readVarInt()); }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBoolean(campaign);
            buffer.writeVarInt(actionIndex);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null) WorldCalendar.getForPlayer(player).setPublicityAction(player, campaign, actionIndex);
        }
    }
    /** action: 0 toggle opposition, 1 propose coalition, 2 leave coalition, 3 change opposition target. */
    public record PoliticalActionC2SPacket(int action, String targetPartyId) {
        public PoliticalActionC2SPacket(FriendlyByteBuf buffer) {
            this(buffer.readVarInt(), buffer.readUtf(128));
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(action);
            buffer.writeUtf(targetPartyId == null ? "" : targetPartyId, 128);
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            ServerPlayer player = contextSupplier.get().getSender();
            if (player != null && action >= 0 && action <= 4) {
                WorldCalendar.getForPlayer(player).performPoliticalAction(player, action, targetPartyId);
            }
        }
    }

    public static void sendPoliticalAction(int action, String targetPartyId) {
        CHANNEL.sendToServer(new PoliticalActionC2SPacket(action, targetPartyId == null ? "" : targetPartyId));
    }

    public record UpdatePartyDirectoryS2CPacket(CompoundTag directory) {
        public UpdatePartyDirectoryS2CPacket(FriendlyByteBuf buffer) {
            this(readDirectory(buffer));
        }
        private static CompoundTag readDirectory(FriendlyByteBuf buffer) {
            CompoundTag value = buffer.readNbt();
            return value == null ? new CompoundTag() : value;
        }
        public void encode(FriendlyByteBuf buffer) { buffer.writeNbt(directory); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.refreshPartyDirectory(directory);
        }
    }

    public record OpenPartiesS2CPacket(CompoundTag directory) {
        public OpenPartiesS2CPacket(FriendlyByteBuf buffer) {
            this(readDirectory(buffer));
        }
        private static CompoundTag readDirectory(FriendlyByteBuf buffer) {
            CompoundTag value = buffer.readNbt();
            return value == null ? new CompoundTag() : value;
        }
        public void encode(FriendlyByteBuf buffer) { buffer.writeNbt(directory); }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updatePartyDirectory(directory);
        }
    }

    public record WorldSyncS2CPacket(String date, int speed, boolean active, boolean secondRound, int ticks,
                                     String nextElectionDate, long daysUntilElection, int electionInviteTicks,
                                     boolean playerHoldsOffice, boolean hasVoted,
                                     String officeRole, String playerName, int playerAge, boolean playerFemale, int rating,
                                     int parliamentSeats, String playerPortrait, String playerIdeology, String playerParty,
                                     boolean yugoslaviaSplit, boolean npcsEnabled, boolean aiVotesEnabled, List<CandidateState> candidates) {
        public WorldSyncS2CPacket(String date, int speed, boolean active, boolean secondRound, int ticks,
                                  Iterable<WorldCalendar.Candidate> candidates, String nextElectionDate,
                                  long daysUntilElection, int electionInviteTicks, boolean playerHoldsOffice, boolean hasVoted, String officeRole,
                                  String playerName, int playerAge, boolean playerFemale, int rating, int parliamentSeats,
                                  String playerPortrait, String playerIdeology, String playerParty, boolean yugoslaviaSplit, boolean npcsEnabled, boolean aiVotesEnabled) {
            this(date, speed, active, secondRound, ticks, nextElectionDate, daysUntilElection, electionInviteTicks,
                    playerHoldsOffice, hasVoted, officeRole, playerName, playerAge, playerFemale, rating,
                    parliamentSeats, playerPortrait == null ? "" : playerPortrait,
                    playerIdeology == null ? "" : playerIdeology, playerParty == null ? "" : playerParty,
                    yugoslaviaSplit, npcsEnabled, aiVotesEnabled, convertCandidates(candidates));
        }
        public WorldSyncS2CPacket(FriendlyByteBuf buffer) {
            this(buffer.readUtf(16), buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean(), buffer.readVarInt(),
                    buffer.readUtf(16), buffer.readVarLong(), buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean(), buffer.readUtf(32),
                    buffer.readUtf(65), buffer.readVarInt(), buffer.readBoolean(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readUtf(48), buffer.readUtf(64), buffer.readUtf(128), buffer.readBoolean(),
                    buffer.readBoolean(), buffer.readBoolean(), readCandidates(buffer));
        }
        private static List<CandidateState> readCandidates(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 0 || count > 32) throw new IllegalArgumentException("Invalid candidate count: " + count);
            List<CandidateState> result = new ArrayList<>();
            for (int i = 0; i < count; i++) result.add(new CandidateState(buffer.readUUID(), buffer.readUtf(65), buffer.readUtf(64),
                    buffer.readUtf(64), buffer.readBoolean(), buffer.readVarInt(), buffer.readFloat(), buffer.readBoolean(), buffer.readUtf(48)));
            return result;
        }
        private static List<CandidateState> convertCandidates(Iterable<WorldCalendar.Candidate> candidates) {
            List<CandidateState> result = new ArrayList<>();
            candidates.forEach(candidate -> result.add(new CandidateState(candidate.id(), candidate.name(), candidate.ideology(), candidate.party(),
                    candidate.female(), candidate.age(), candidate.support(), candidate.player(), candidate.portrait())));
            return result;
        }
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(date, 16); buffer.writeVarInt(speed); buffer.writeBoolean(active);
            buffer.writeBoolean(secondRound); buffer.writeVarInt(ticks); buffer.writeUtf(nextElectionDate, 16);
            buffer.writeVarLong(daysUntilElection); buffer.writeVarInt(electionInviteTicks);
            buffer.writeBoolean(playerHoldsOffice); buffer.writeBoolean(hasVoted); buffer.writeUtf(officeRole, 32);
            buffer.writeUtf(playerName, 65); buffer.writeVarInt(playerAge); buffer.writeBoolean(playerFemale);
            buffer.writeVarInt(rating); buffer.writeVarInt(parliamentSeats); buffer.writeUtf(playerPortrait, 48);
            buffer.writeUtf(playerIdeology, 64); buffer.writeUtf(playerParty, 128);
            buffer.writeBoolean(yugoslaviaSplit);
            buffer.writeBoolean(npcsEnabled);
            buffer.writeBoolean(aiVotesEnabled);
            buffer.writeVarInt(candidates.size());
            candidates.forEach(c -> {
                buffer.writeUUID(c.id()); buffer.writeUtf(c.name(), 65); buffer.writeUtf(c.ideology(), 64); buffer.writeUtf(c.party(), 64);
                buffer.writeBoolean(c.female()); buffer.writeVarInt(c.age()); buffer.writeFloat((float)c.support()); buffer.writeBoolean(c.player());
                buffer.writeUtf(c.portrait(), 48);
            });
        }
        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            dev.kusyaka.elections_mod.client.ClientEvents.updateWorld(this);
        }
    }

    public record CandidateState(UUID id, String name, String ideology, String party, boolean female, int age,
                                 double support, boolean player, String portrait) {}
}
