package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Two-minute live debate, with four timed rounds and server-validated responses. */
public final class DebateScreen extends Screen {
    private final List<Button> answerButtons = new ArrayList<>();
    private Button acceptButton;
    private Button declineButton;
    private Button closeButton;

    public DebateScreen() {
        super(Component.translatable("screen.elections_mod.debate"));
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(520, Math.max(200, width - 16));
        int panelHeight = Math.min(260, Math.max(180, height - 16));
        int panelLeft = (width - panelWidth) / 2;
        int panelTop = (height - panelHeight) / 2;
        int buttonWidth = Math.max(170, panelWidth - 24);
        int buttonLeft = (width - buttonWidth) / 2;
        int bottomButtonY = panelTop + panelHeight - 31;
        acceptButton = addRenderableWidget(Button.builder(Component.translatable("debate.elections_mod.accept"), b ->
                ModNetwork.sendToServer(new ModNetwork.DebateActionC2SPacket(0)))
                .bounds(buttonLeft, bottomButtonY, buttonWidth / 2 - 4, 20).build());
        declineButton = addRenderableWidget(Button.builder(Component.translatable("debate.elections_mod.decline"), b ->
                ModNetwork.sendToServer(new ModNetwork.DebateActionC2SPacket(1)))
                .bounds(buttonLeft + buttonWidth / 2 + 4, bottomButtonY, buttonWidth / 2 - 4, 20).build());

        int answerY = panelTop + panelHeight - 67;
        for (int i = 0; i < 3; i++) {
            final int answer = i;
            Button button = addRenderableWidget(Button.builder(answerLabel(i), b ->
                    ModNetwork.sendToServer(new ModNetwork.DebateActionC2SPacket(2 + answer)))
                    .bounds(buttonLeft, answerY + i * 21, buttonWidth, 18).build());
            answerButtons.add(button);
        }
        closeButton = addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(width / 2 - 50, bottomButtonY, 100, 20).build());
        refreshControls();
    }

    private Component answerLabel(int index) {
        int topic = ClientEvents.debateTopics[Math.max(0, Math.min(3, ClientEvents.debateRound))];
        return Component.translatable("debate.elections_mod.answer." + topic + "." + index);
    }

    private void refreshControls() {
        boolean invitation = ClientEvents.debateState == 0;
        boolean active = ClientEvents.debateState == 1;
        boolean finished = ClientEvents.debateState == 2 || ClientEvents.debateState == 3;
        if (acceptButton != null) acceptButton.visible = invitation;
        if (declineButton != null) declineButton.visible = invitation;
        boolean answered = (ClientEvents.debateAnsweredMask & (1 << ClientEvents.debateRound)) != 0;
        for (int i = 0; i < answerButtons.size(); i++) {
            Button button = answerButtons.get(i);
            button.visible = active;
            button.active = active && !answered;
            button.setMessage(answerLabel(i));
        }
        if (closeButton != null) closeButton.visible = finished;
    }

    @Override
    public void tick() {
        refreshControls();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        refreshControls();
        int panelWidth = Math.min(520, Math.max(200, width - 16));
        int left = (width - panelWidth) / 2;
        int panelHeight = Math.min(260, Math.max(180, height - 16));
        int top = (height - panelHeight) / 2;
        graphics.fill(0, 0, width, height, 0xC8000000);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF0182634);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFFC18B5A);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFEAF2F5);
        graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.opponent", ClientEvents.debateOpponent),
                width / 2, top + 31, 0xFFFFD18A);

        if (ClientEvents.debateState == 0) {
            graphics.drawWordWrap(font, Component.translatable("debate.elections_mod.invitation",
                    ClientEvents.debateOpponent, ClientEvents.partyDisplayName(ClientEvents.debateParty)), left + 18, top + 58, panelWidth - 36, 0xFFE3E9ED);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.duration"),
                    width / 2, top + 106, 0xFF9FB5C0);
        } else if (ClientEvents.debateState == 1) {
            int seconds = Math.max(0, ClientEvents.debateTicks / 20);
            String time = "%02d:%02d".formatted(seconds / 60, seconds % 60);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.timer", time),
                    width / 2, top + 48, 0xFFFFD18A);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.round",
                    ClientEvents.debateRound + 1, 4), width / 2, top + 64, 0xFF9FB5C0);
            int topic = ClientEvents.debateTopics[Math.max(0, Math.min(3, ClientEvents.debateRound))];
            graphics.drawWordWrap(font, Component.translatable("debate.elections_mod.question." + topic),
                    left + 16, top + 82, panelWidth - 32, 0xFFEAF2F5);
            graphics.drawString(font, Component.translatable("debate.elections_mod.score", ClientEvents.debateScore),
                    left + 12, top + 12, 0xFF8FD3B0, false);
        } else if (ClientEvents.debateState == 2) {
            boolean won = "won".equals(ClientEvents.debateResult);
            graphics.drawCenteredString(font, Component.translatable(won
                    ? "debate.elections_mod.won" : "debate.elections_mod.lost"),
                    width / 2, top + 70, won ? 0xFF8FD3B0 : 0xFFE59B9B);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.points", won ? 5 : -5),
                    width / 2, top + 94, 0xFFFFD18A);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.final_score", ClientEvents.debateScore),
                    width / 2, top + 116, 0xFFEAF2F5);
        } else if (ClientEvents.debateState == 3) {
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.declined"),
                    width / 2, top + 82, 0xFF9FB5C0);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() { return true; }

    @Override
    public void onClose() {
        // Closing is only hiding the debate window. It does not decline an invitation
        // or cancel an active debate; the server timer and current round keep running.
        if (ClientEvents.returnToPartiesAfterDebate) {
            ClientEvents.returnToPartiesAfterDebate = false;
            minecraft.setScreen(new PartiesScreen(6));
            return;
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
