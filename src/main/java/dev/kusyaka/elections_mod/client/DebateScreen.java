package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** One-on-one debate: three one-minute rounds, opponent questions and player counter-questions. */
public final class DebateScreen extends Screen {
    private final List<Button> choiceButtons = new ArrayList<>();
    private Button acceptButton;
    private Button declineButton;
    private Button closeButton;

    public DebateScreen() { super(Component.translatable("screen.elections_mod.debate")); }

    private int panelWidth() { return Math.min(700, Math.max(280, width - 20)); }
    private int panelHeight() { return Math.min(420, Math.max(270, height - 20)); }
    private int panelLeft() { return (width - panelWidth()) / 2; }
    private int panelTop() { return (height - panelHeight()) / 2; }

    @Override protected void init() {
        choiceButtons.clear();
        int left = panelLeft(), top = panelTop(), panelW = panelWidth(), panelH = panelHeight();
        int buttonWidth = Math.max(180, panelW - 32);
        int buttonLeft = (width - buttonWidth) / 2;
        int footerY = top + panelH - 86;
        for (int i = 0; i < 3; i++) {
            final int choice = i;
            choiceButtons.add(addRenderableWidget(Button.builder(choiceLabel(i), b -> ModNetwork.sendDebateAction(2 + choice))
                    .bounds(buttonLeft, footerY + i * 24, buttonWidth, 21).build()));
        }
        acceptButton = addRenderableWidget(Button.builder(acceptLabel(), b -> ModNetwork.sendDebateAction(0))
                .bounds(buttonLeft, footerY + 52, buttonWidth / 2 - 4, 22).build());
        declineButton = addRenderableWidget(Button.builder(declineLabel(), b -> ModNetwork.sendDebateAction(1))
                .bounds(buttonLeft + buttonWidth / 2 + 4, footerY + 52, buttonWidth / 2 - 4, 22).build());
        closeButton = addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(width / 2 - 50, footerY + 52, 100, 22).build());
        refreshControls();
    }

    private int currentTopic() {
        return ClientEvents.debateTopics[Math.max(0, Math.min(2, ClientEvents.debateRound))];
    }

    private int localStep() { return ClientEvents.debateStep % 4; }
    private boolean playerAsking() { return (localStep() % 2) == 1; }

    private Component choiceLabel(int index) {
        boolean followup = localStep() >= 2;
        String kind = playerAsking() ? "counter" : "answer";
        String questionSet = followup ? ".followup." : ".";
        return Component.translatable("debate.elections_mod." + kind + questionSet + currentTopic() + "." + index);
    }

    private Component currentQuestion() {
        int questionNumber = localStep() < 2 ? 1 : 2;
        if (playerAsking()) return Component.translatable("debate.elections_mod.counter_question_named",
                ClientEvents.debateOpponent, questionNumber);
        return Component.translatable("debate.elections_mod.question." + currentTopic() + "." + questionNumber);
    }

    private Component acceptLabel() {
        return Component.translatable(ClientEvents.debatePlayerInitiated
                ? "debate.elections_mod.start_challenge" : "debate.elections_mod.accept");
    }

    private Component declineLabel() {
        return Component.translatable(ClientEvents.debatePlayerInitiated
                ? "debate.elections_mod.cancel_challenge" : "debate.elections_mod.decline");
    }

    private void refreshControls() {
        boolean invitation = ClientEvents.debateState == 0;
        boolean active = ClientEvents.debateState == 1;
        boolean finished = ClientEvents.debateState == 2 || ClientEvents.debateState == 3;
        if (acceptButton != null) { acceptButton.visible = invitation; acceptButton.setMessage(acceptLabel()); }
        if (declineButton != null) { declineButton.visible = invitation; declineButton.setMessage(declineLabel()); }
        boolean topicClosed = active && ClientEvents.debateTopicClosedRound == ClientEvents.debateRound;
        boolean answered = topicClosed || ClientEvents.debateStep >= 12
                || (ClientEvents.debateAnsweredMask & (1 << Math.min(11, ClientEvents.debateStep))) != 0;
        for (int i = 0; i < choiceButtons.size(); i++) {
            Button button = choiceButtons.get(i);
            button.visible = active && ClientEvents.debateStep < 12 && !topicClosed;
            button.active = active && !answered;
            button.setMessage(choiceLabel(i));
        }
        if (closeButton != null) closeButton.visible = finished;
    }

    @Override public void tick() { refreshControls(); }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        refreshControls();
        int left = panelLeft(), top = panelTop(), panelW = panelWidth(), panelH = panelHeight();
        graphics.fill(0, 0, width, height, 0xC8000000);
        graphics.fill(left, top, left + panelW, top + panelH, 0xF0182634);
        graphics.fill(left, top, left + panelW, top + 3, 0xFFC18B5A);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFEAF2F5);

        if (ClientEvents.debateState == 0) {
            Component invitation = ClientEvents.debatePlayerInitiated
                    ? Component.translatable("debate.elections_mod.player_challenge_invitation",
                        ClientEvents.debateOpponent, ClientEvents.partyDisplayName(ClientEvents.debateParty))
                    : Component.translatable("debate.elections_mod.invitation",
                        ClientEvents.debateOpponent, ClientEvents.partyDisplayName(ClientEvents.debateParty));
            graphics.drawCenteredString(font, invitation, width / 2, top + 70, 0xFFFFD18A);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.duration"),
                    width / 2, top + 124, 0xFF9FB5C0);
        } else if (ClientEvents.debateState == 1) {
            renderAudiencePanel(graphics, left, top, panelW);
            int seconds = Math.max(0, ClientEvents.debateTicks / 20);
            String time = "%02d:%02d".formatted(seconds / 60, seconds % 60);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.timer", time),
                    width / 2, top + 110, 0xFFFFD18A);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.round",
                    ClientEvents.debateRound + 1, 3), width / 2, top + 126, 0xFF9FB5C0);
            Component turn = playerAsking()
                    ? Component.translatable("debate.elections_mod.player_counter_turn", ClientEvents.debateOpponent)
                    : Component.translatable("debate.elections_mod.opponent_question_named", ClientEvents.debateOpponent,
                        localStep() == 0 ? 1 : 2);
            graphics.drawCenteredString(font, turn, width / 2, top + 149, 0xFF8FD3B0);
            if (ClientEvents.debateTopicClosedRound == ClientEvents.debateRound) {
                graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.topic_closed"),
                        width / 2, top + 177, 0xFFFFA56E);
            } else {
                graphics.drawWordWrap(font, currentQuestion(),
                        left + 18, top + 170, panelW - 36, 0xFFEAF2F5);
            }
            if (!ClientEvents.debateLastBotReplyKey.isBlank()) {
                Component reply = Component.translatable(ClientEvents.debateLastBotReplyKey);
                graphics.drawWordWrap(font, Component.translatable("debate.elections_mod.opponent_reply", reply),
                        left + 18, top + 211, panelW - 36, 0xFFFFD18A);
            }
            boolean answered = ClientEvents.debateStep < 12 && ((ClientEvents.debateAnsweredMask &
                    (1 << ClientEvents.debateStep)) != 0 || ClientEvents.debateTopicClosedRound == ClientEvents.debateRound);
            if (answered) graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.answer_waiting"),
                    width / 2, top + panelH - 101, 0xFF9FB5C0);
            graphics.drawString(font, Component.translatable("debate.elections_mod.score", ClientEvents.debateScore),
                    left + 14, top + 13, 0xFF8FD3B0, false);
        } else if (ClientEvents.debateState == 2) {
            boolean won = "won".equals(ClientEvents.debateResult);
            renderAudiencePanel(graphics, left, top, panelW);
            graphics.drawCenteredString(font, Component.translatable(won
                    ? "debate.elections_mod.won" : "debate.elections_mod.lost"),
                    width / 2, top + 151, won ? 0xFF8FD3B0 : 0xFFE59B9B);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.points", won ? 5 : -5),
                    width / 2, top + 175, 0xFFFFD18A);
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.final_score",
                    ClientEvents.debateScore, 24), width / 2, top + 198, 0xFFEAF1F3);
        } else if (ClientEvents.debateState == 3) {
            graphics.drawCenteredString(font, Component.translatable("debate.elections_mod.declined"),
                    width / 2, top + 110, 0xFF9FB5C0);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderAudiencePanel(GuiGraphics graphics, int left, int top, int panelW) {
        String playerInitials = initials(ClientEvents.playerName);
        String opponentInitials = initials(ClientEvents.debateOpponent);
        int baseY = top + 45;
        graphics.drawString(font, Component.literal(playerInitials + " " + ClientEvents.debatePlayerSupport + "%"),
                left + 14, baseY, 0xFF72D3B5, false);
        graphics.drawString(font, Component.literal(opponentInitials + " " + ClientEvents.debateOpponentSupport + "%"),
                left + 14, baseY + 14, 0xFFE59B9B, false);
        int chartW = Math.min(160, panelW / 3);
        int chartH = 58;
        int chartX = left + panelW - chartW - 14;
        int chartY = top + 43;
        graphics.fill(chartX - 2, chartY - 2, chartX + chartW + 2, chartY + chartH + 2, 0xFF0C1722);
        graphics.fill(chartX, chartY, chartX + chartW, chartY + chartH, 0xFF1B2A37);
        for (int y = 0; y < chartH; y += 12) graphics.fill(chartX, chartY + y, chartX + chartW, chartY + y + 1, 0xFF314454);
        drawTrend(graphics, parseTrend(ClientEvents.debatePlayerTrend), chartX, chartY, chartW, chartH, 0xFF72D3B5);
        drawTrend(graphics, parseTrend(ClientEvents.debateOpponentTrend), chartX, chartY, chartW, chartH, 0xFFE59B9B);
    }

    /** Displays a compact first-initial + surname label, e.g. "М.Николенко". */
    private static String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        String first = parts[0];
        String surname = parts.length > 1 ? parts[parts.length - 1] : first;
        return first.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + "." + surname;
    }

    private static List<Integer> parseTrend(String raw) {
        List<Integer> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) return result;
        for (String part : raw.split(",")) {
            try { result.add(Math.max(0, Math.min(100, Integer.parseInt(part)))); }
            catch (NumberFormatException ignored) { }
        }
        return result;
    }

    private static void drawTrend(GuiGraphics graphics, List<Integer> values, int x, int y, int w, int h, int color) {
        if (values.size() < 2) return;
        for (int i = 1; i < values.size(); i++) {
            int x1 = x + (i - 1) * (w - 1) / (values.size() - 1);
            int x2 = x + i * (w - 1) / (values.size() - 1);
            int y1 = y + h - 1 - values.get(i - 1) * (h - 1) / 100;
            int y2 = y + h - 1 - values.get(i) * (h - 1) / 100;
            drawLine(graphics, x1, y1, x2, y2, color);
        }
    }

    private static void drawLine(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        int dx = Math.abs(x2 - x1), sx = x1 < x2 ? 1 : -1;
        int dy = -Math.abs(y2 - y1), sy = y1 < y2 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            graphics.fill(x1, y1, x1 + 2, y1 + 2, color);
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x1 += sx; }
            if (e2 <= dx) { err += dx; y1 += sy; }
        }
    }

    @Override public boolean shouldCloseOnEsc() { return true; }
    @Override public void onClose() {
        if (ClientEvents.returnToPartiesAfterDebate) {
            ClientEvents.returnToPartiesAfterDebate = false;
            minecraft.setScreen(new PartiesScreen(6));
            return;
        }
        super.onClose();
    }
    @Override public boolean isPauseScreen() { return false; }
}
