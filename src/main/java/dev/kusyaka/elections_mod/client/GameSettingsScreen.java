package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.data.ParliamentColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Third setup stage: game rules and AI options, separated from character identity. */
public final class GameSettingsScreen extends Screen {
    public record CharacterData(String nation, String gender, String given, String family, int age,
                                int birthdayDay, int birthdayMonth, String ideology, String party,
                                String governmentSystem, String portrait, int parliamentSeats) {}

    private final Screen parent;
    private final CharacterData character;
    private final boolean newLife;
    private boolean npcsEnabled;
    private boolean aiVotesEnabled;
    private boolean signaturesRequired = true;
    private final int partyColor;
    private EditBox partyCountInput;
    private Button npcButton;
    private Button aiButton;
    private Button signaturesButton;
    private Button electionTimingButton;
    private boolean electionsImmediately = true;
    private String error = "";

    public GameSettingsScreen(Screen parent, CharacterData character, boolean returnToStart,
                              boolean npcsEnabled, boolean aiVotesEnabled, int ignoredColor) {
        super(Component.translatable("screen.elections_mod.game_settings"));
        this.parent = parent;
        this.character = character;
        this.newLife = !returnToStart;
        this.npcsEnabled = npcsEnabled;
        this.aiVotesEnabled = aiVotesEnabled;
        this.partyColor = Math.floorMod(ignoredColor, ParliamentColors.size());
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(540, Math.max(220, width - 20));
        int panelHeight = Math.min(290, Math.max(230, height - 12));
        int panelLeft = (width - panelWidth) / 2;
        int panelTop = (height - panelHeight) / 2;
        int rowWidth = panelWidth - 40;
        int left = panelLeft + 20;
        int y = panelTop + 52;
        partyCountInput = new EditBox(font, left, y, rowWidth, 22, Component.translatable("settings.elections_mod.party_count"));
        partyCountInput.setMaxLength(2);
        partyCountInput.setValue(character.nation().equals("USA") ? "2" : "7");
        partyCountInput.setEditable(!character.nation().equals("USA"));
        addRenderableWidget(partyCountInput);
        y += 29;
        npcButton = addRenderableWidget(Button.builder(npcLabel(), b -> { npcsEnabled = !npcsEnabled; b.setMessage(npcLabel()); })
                .bounds(left, y, rowWidth, 22).build());
        y += 26;
        aiButton = addRenderableWidget(Button.builder(aiLabel(), b -> { aiVotesEnabled = !aiVotesEnabled; b.setMessage(aiLabel()); })
                .bounds(left, y, rowWidth, 22).build());
        y += 26;
        signaturesButton = addRenderableWidget(Button.builder(signaturesLabel(), b -> {
            signaturesRequired = !signaturesRequired; b.setMessage(signaturesLabel());
        }).bounds(left, y, rowWidth, 22).build());
        y += 26;
        electionTimingButton = addRenderableWidget(Button.builder(electionTimingLabel(), b -> {
            electionsImmediately = !electionsImmediately; b.setMessage(electionTimingLabel());
        }).bounds(left, y, rowWidth, 22).build());
        electionTimingButton.setTooltip(Tooltip.create(Component.translatable("settings.elections_mod.election_timing_info")));
        int buttonsY = panelTop + panelHeight - 34;
        addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> minecraft.setScreen(parent))
                .bounds(left, buttonsY, rowWidth / 2 - 4, 26).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.confirm"), b -> submit())
                .bounds(left + rowWidth / 2 + 4, buttonsY, rowWidth / 2 - 4, 26).build());
    }

    private Component npcLabel() { return Component.translatable("settings.elections_mod.npcs", Component.translatable(npcsEnabled ? "npc.elections_mod.keep" : "npc.elections_mod.disable")); }
    private Component aiLabel() { return Component.translatable("settings.elections_mod.ai_votes", Component.translatable(aiVotesEnabled ? "ai_votes.elections_mod.keep" : "ai_votes.elections_mod.disable")); }
    private Component signaturesLabel() { return Component.translatable("settings.elections_mod.signatures", Component.translatable(signaturesRequired ? "settings.elections_mod.enabled" : "settings.elections_mod.disabled")); }
    private Component electionTimingLabel() { return Component.translatable("settings.elections_mod.election_timing", Component.translatable(electionsImmediately ? "settings.elections_mod.election_immediate" : "settings.elections_mod.election_later")); }

    private void submit() {
        int partyCount;
        try {
            partyCount = Integer.parseInt(partyCountInput.getValue());
            if (partyCount < 2 || partyCount > 20) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            error = Component.translatable("settings.elections_mod.party_count_error").getString();
            return;
        }
        if (character.nation().equals("USA")) partyCount = 2;
        // Party colour is carried by the profile field selected in the previous screen.
        int color = "USA".equals(character.nation())
                ? (character.ideology().startsWith("republican") ? 1 : 0) : partyColor;
        ModNetwork.sendToServer(new ModNetwork.SetupC2SPacket(character.nation(), character.gender(),
                character.given(), character.family(), character.age(), character.birthdayDay(), character.birthdayMonth(),
                character.ideology(), character.party(), character.governmentSystem(), character.portrait(),
                npcsEnabled, aiVotesEnabled, character.parliamentSeats(), partyCount, signaturesRequired, color, electionsImmediately, newLife, false));
        minecraft.setScreen(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD90E1722);
        int panelWidth = Math.min(540, Math.max(220, width - 20));
        int panelHeight = Math.min(290, Math.max(230, height - 12));
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF0182634);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFF67C6D9);
        graphics.drawCenteredString(font, title, width / 2, top + 16, 0xFFEAF2F5);
        graphics.drawCenteredString(font, Component.translatable("settings.elections_mod.step_three"), width / 2, top + 36, 0xFF9FB5C0);
        graphics.drawString(font, Component.translatable("settings.elections_mod.party_count"), left + 20, top + 45, 0xFFB8CDD5, false);
        if (panelHeight >= 250) {
            int infoY = top + panelHeight - 53;
            graphics.drawString(font, font.plainSubstrByWidth(Component.translatable("settings.elections_mod.signatures_info").getString(),
                    panelWidth - 40), left + 20, infoY, 0xFF91A9B8, false);
        }
        if (!error.isBlank()) graphics.drawCenteredString(font, Component.literal(error), width / 2, top + panelHeight - 16, 0xFFFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) { minecraft.setScreen(parent); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    @Override public boolean isPauseScreen() { return true; }
}
