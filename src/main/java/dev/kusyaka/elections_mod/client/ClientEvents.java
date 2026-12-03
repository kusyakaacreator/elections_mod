package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork.CandidateState;
import dev.kusyaka.elections_mod.network.ModNetwork.WorldSyncS2CPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class ClientEvents {
    private static volatile String pendingScreen = "";
    public static volatile String date = "01.01.2000";
    public static volatile int speed = 1;
    public static volatile String nextElectionDate = "01.01.2004";
    public static volatile long daysUntilElection = 1461;
    public static volatile boolean playerHoldsOffice;
    public static volatile boolean electionActive;
    public static volatile boolean secondRound;
    public static volatile int electionTicks;
    public static volatile List<CandidateState> candidates = List.of();

    public static void requestScreen(String screen) {
        pendingScreen = screen;
    }

    public static void updateWorld(WorldSyncS2CPacket packet) {
        date = packet.date();
        speed = packet.speed();
        nextElectionDate = packet.nextElectionDate();
        daysUntilElection = packet.daysUntilElection();
        playerHoldsOffice = packet.playerHoldsOffice();
        electionActive = packet.active();
        secondRound = packet.secondRound();
        electionTicks = packet.ticks();
        candidates = packet.candidates();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || pendingScreen.isEmpty()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        String screen = pendingScreen;
        pendingScreen = "";
        switch (screen) {
            case "setup" -> minecraft.setScreen(new StartMenuScreen());
            case "creator" -> minecraft.setScreen(new CharacterCreatorScreen(false));
            case "election" -> minecraft.setScreen(new ElectionScreen());
            case "time" -> minecraft.setScreen(new TimeSpeedOverlay());
        }
    }

    @SubscribeEvent
    public void onHud(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) return;
        GuiGraphics graphics = event.getGuiGraphics();
        int right = event.getWindow().getGuiScaledWidth() - 10;
        int width = 205;
        graphics.fill(right - width, 8, right, 36, 0xD91B2635);
        graphics.fill(right - width, 8, right - width + 2, 36, 0xFF67C6D9);
        graphics.drawString(Minecraft.getInstance().font, date, right - width + 9, 10, 0xFFEAF2F5, false);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("hud.elections_mod.next_election", nextElectionDate, daysUntilElection),
                right - width + 9, 22, 0xFF9FB5C0, false);
        if (playerHoldsOffice) {
            graphics.drawString(Minecraft.getInstance().font, Component.translatable("hud.elections_mod.office"),
                    10, 10, 0xFFFFD66E, false);
        }
    }
}
