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
        int panelWidth = Math.min(520, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 + 45;
        int buttonWidth = Math.min(460, panelWidth - 24);
        int buttonLeft = (width - buttonWidth) / 2;
        acceptButton = addRenderableWidget(Button.builder(Component.translatable("debate.elections_mod.accept"), b ->
                ModNetwork.sendToServer(new ModNetwork.DebateActionC2SPacket(0)))
                .bounds(buttonLeft, top, buttonWidth / 2 - 4, 24).build());
        declineButton = addRenderableWidget(Button.builder(Component.translatable("debate.elections_mod.decline"), b ->
                ModNetwork.sendToServer(new ModNetwork.DebateActionC2SPacket(1)))
                .bounds(buttonLeft + buttonWidth / 2 + 4, top, buttonWidth / 2 - 4, 24).build());

        int answerY = height / 2 + 35;
        for (int i = 0; i < 3; i++) {
            final int answer = i;
            Button button = addRenderableWidget(Button.builder(answerLabel(i), b ->
                    ModNetwork.sendToServer(new ModNetwork.DebateActionC2SPacket(2 + answer)))
                    .bounds(buttonLeft, answerY + i * 30, buttonWidth, 24).build());
            answerButtons.add(button);
        }
        closeButton = addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(width / 2 - 50, height / 2 + 132, 100, 22).build());
        refreshControls();
    }

    private Component answerLabel(int index) {
        return Component.translatable("debate.elections_mod.answer." + ClientEvents.debateRound + "." + index);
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
        int panelWidth = Math.min(520, width - 24);
        int left = (width - panelWidth) / 2;
        int top = height / 2 - 105;
        int panelHeight = Math.min(230, height - 30);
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
                    width / 2, top + 51, 0xFFFFD18A);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.round",
                    ClientEvents.debateRound + 1, 4), width / 2, top + 68, 0xFF9FB5C0);
            graphics.drawWordWrap(font, Component.translatable("debate.elections_mod.question." + ClientEvents.debateRound),
                    left + 16, top + 88, panelWidth - 32, 0xFFEAF2F5);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.score", ClientEvents.debateScore),
                    width / 2, top + 132, 0xFF8FD3B0);
            if ((ClientEvents.debateAnsweredMask & (1 << ClientEvents.debateRound)) != 0) {
                graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.answer_saved"),
                        width / 2, top + 148, 0xFF9FB5C0);
            }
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
    public boolean shouldCloseOnEsc() {
        return ClientEvents.debateState == 2 || ClientEvents.debateState == 3;
    }

    @Override
    public void onClose() {
        if (ClientEvents.debateState == 0) {
            ModNetwork.sendToServer(new ModNetwork.DebateActionC2SPacket(1));
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
