package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Bottom-sheet selector for presidential/prime-ministerial, parliamentary and municipal elections. */
public class ElectionsMenuScreen extends Screen {
    private static final int PANEL_HEIGHT = 292;
    private static final int[] ACCENTS = {0xFF68BBD0, 0xFF70B77E, 0xFFD1AA61};
    private int age;

    public ElectionsMenuScreen() {
        super(Component.translatable("screen.elections_mod.elections_menu"));
    }

    @Override
    public void tick() {
        age++;
    }

    private int panelWidth() {
        return Math.min(width - 24, 900);
    }

    private int panelLeft() {
        return (width - panelWidth()) / 2;
    }

    private int panelHeight() { return Math.min(PANEL_HEIGHT, Math.max(220, height - 12)); }

    private int panelTop() {
        double progress = Math.min(1.0, age / 14.0);
        return height - (int) (panelHeight() * progress);
    }

    private int cardWidth() {
        return Math.max(90, (panelWidth() - 52) / 3);
    }

    private int cardX(int index) {
        return panelLeft() + 14 + index * (cardWidth() + 12);
    }

    private int cardY() {
        return panelTop() + 54;
    }

    private int cardHeight() {
        return panelHeight() < PANEL_HEIGHT ? 96 : 126;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x70000000);
        int x = panelLeft();
        int y = panelTop();
        int w = panelWidth();
        int panelH = panelHeight();
        g.fill(x, y, x + w, y + panelH, 0xF0182634);
        g.fill(x, y, x + w, y + 3, 0xFF67C6D9);
        g.fill(x, y + 3, x + w, y + 4, 0x803E8294);
        g.drawCenteredString(font, title, width / 2, y + 14, 0xFFF2F6F8);
        g.drawCenteredString(font, Component.translatable("menu.elections_mod.choose_type"), width / 2, y + 31, 0xFF9FB5C0);

        for (int i = 0; i < 3; i++) {
            int cx = cardX(i);
            int cy = cardY();
            int cw = cardWidth();
            int ch = cardHeight();
            boolean hovered = mouseX >= cx && mouseX <= cx + cw && mouseY >= cy && mouseY <= cy + ch;
            int background = hovered ? 0xFF263D4D : (i == 2 ? 0xCC202A32 : 0xE91D2C38);
            g.fill(cx, cy, cx + cw, cy + ch, background);
            g.fill(cx, cy, cx + cw, cy + 2, ACCENTS[i]);
            if (hovered) {
                g.fill(cx, cy + ch - 2, cx + cw, cy + ch, ACCENTS[i]);
                g.fill(cx, cy, cx + 2, cy + ch, ACCENTS[i]);
                g.fill(cx + cw - 2, cy, cx + cw, cy + ch, ACCENTS[i]);
            }
            drawElectionIcon(g, i, cx + cw / 2, cy + (ch < 126 ? 28 : 35), ACCENTS[i]);
            String heading = switch (i) {
                case 0 -> Component.translatable("menu.elections_mod.presidential").getString();
                case 1 -> Component.translatable("menu.elections_mod.parliamentary").getString();
                default -> Component.translatable("menu.elections_mod.municipal").getString();
            };
            g.drawCenteredString(font, font.plainSubstrByWidth(heading, cw - 10), cx + cw / 2,
                    cy + (ch < 126 ? 55 : 66), 0xFFF1F5F7);
            String info = optionInfo(i);
            drawCenteredWrapped(g, info, cx + cw / 2, cy + (ch < 126 ? 72 : 84), cw - 12,
                    ch < 126 ? 1 : 2, i == 2 ? 0xFFABB5BB : 0xFFB8C9D1);
        }

        int watchWidth = Math.min(360, w - 40);
        int watchX = width / 2 - watchWidth / 2;
        int watchY = y + panelH - 94;
        boolean watchHovered = mouseX >= watchX && mouseX <= watchX + watchWidth
                && mouseY >= watchY && mouseY <= watchY + 28;
        g.fill(watchX, watchY, watchX + watchWidth, watchY + 28,
                watchHovered ? 0xFF2E5666 : 0xFF233E4B);
        g.fill(watchX, watchY + 26, watchX + watchWidth, watchY + 28, 0xFF67C6D9);
        g.drawCenteredString(font, Component.translatable("menu.elections_mod.watch_other"),
                width / 2, watchY + 9, 0xFFF1F5F7);

        int autonomyWidth = Math.min(360, w - 40);
        int autonomyX = width / 2 - autonomyWidth / 2;
        int autonomyY = y + panelH - 62;
        boolean autonomyHovered = mouseX >= autonomyX && mouseX <= autonomyX + autonomyWidth
                && mouseY >= autonomyY && mouseY <= autonomyY + 22;
        g.fill(autonomyX, autonomyY, autonomyX + autonomyWidth, autonomyY + 22,
                autonomyHovered ? 0xFF315264 : 0xFF253E4B);
        g.drawCenteredString(font, Component.translatable("menu.elections_mod.autonomy"),
                width / 2, autonomyY + 7, 0xFFDCEAF0);

        int exitWidth = 200;
        int exitX = width / 2 - exitWidth / 2;
        int exitY = y + panelH - 34;
        boolean exitHovered = mouseX >= exitX && mouseX <= exitX + exitWidth
                && mouseY >= exitY && mouseY <= exitY + 30;
        g.fill(exitX, exitY, exitX + exitWidth, exitY + 30, exitHovered ? 0xFF344A59 : 0xFF263744);
        g.fill(exitX, exitY + 28, exitX + exitWidth, exitY + 30, 0xFF67C6D9);
        g.drawCenteredString(font, Component.translatable("menu.elections_mod.exit"), width / 2, exitY + 10, 0xFFF1F5F7);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private String optionInfo(int option) {
        return switch (option) {
            case 0 -> {
                if (ClientEvents.electionMenuPresidentialActive) {
                    yield Component.translatable("menu.elections_mod.presidential_active").getString();
                }
                if (ClientEvents.electionMenuPresidentialRegistrationOpen) {
                    yield Component.translatable("menu.elections_mod.presidential_available").getString();
                }
                if (ClientEvents.electionMenuDaysUntilPresidential <= 0) {
                    yield Component.translatable("menu.elections_mod.presidential_waiting").getString();
                }
                yield Component.translatable("menu.elections_mod.next_date",
                        ClientEvents.electionMenuPresidentialDate, ClientEvents.electionMenuDaysUntilPresidential).getString();
            }
            case 1 -> {
                if (ClientEvents.parliamentaryElectionActive) {
                    yield Component.translatable("menu.elections_mod.parliament_active").getString();
                }
                if (ClientEvents.parliamentaryElectionPending) {
                    yield Component.translatable("menu.elections_mod.parliament_pending", ClientEvents.parliamentaryElectionDate).getString();
                }
                if (ClientEvents.parliamentaryElectionCompleted) {
                    yield Component.translatable("menu.elections_mod.parliament_results").getString();
                }
                yield Component.translatable("menu.elections_mod.parliament_not_ready").getString();
            }
            default -> Component.translatable("menu.elections_mod.municipal_coming").getString();
        };
    }

    private void drawCenteredWrapped(GuiGraphics g, String value, int centerX, int y, int maxWidth, int maxLines, int color) {
        String remaining = value;
        int lineY = y;
        for (int line = 0; line < maxLines && !remaining.isEmpty(); line++) {
            String part = font.plainSubstrByWidth(remaining, maxWidth);
            if (part.isEmpty()) break;
            g.drawCenteredString(font, part, centerX, lineY, color);
            remaining = remaining.substring(part.length()).stripLeading();
            lineY += 11;
        }
    }

    private void drawElectionIcon(GuiGraphics g, int type, int centerX, int centerY, int color) {
        // Crisp, blocky silhouettes to fit the visual style of the mod's pixel-art UI.
        if (type == 0) {
            g.fill(centerX - 8, centerY - 15, centerX + 8, centerY + 1, color);
            g.fill(centerX - 15, centerY + 4, centerX + 15, centerY + 20, color);
            g.fill(centerX - 19, centerY + 11, centerX - 15, centerY + 20, color);
            g.fill(centerX + 15, centerY + 11, centerX + 19, centerY + 20, color);
            g.fill(centerX - 4, centerY - 11, centerX + 4, centerY - 3, 0xFF263744);
        } else if (type == 1) {
            int[] offsets = {-22, 0, 22};
            for (int offset : offsets) {
                int head = offset == 0 ? 7 : 5;
                g.fill(centerX + offset - head, centerY - 17, centerX + offset + head, centerY - 17 + head * 2, color);
                int bodyWidth = offset == 0 ? 13 : 11;
                g.fill(centerX + offset - bodyWidth, centerY + 1, centerX + offset + bodyWidth, centerY + 18, color);
            }
        } else {
            g.fill(centerX - 28, centerY + 2, centerX + 28, centerY + 21, color);
            g.fill(centerX - 21, centerY - 6, centerX + 21, centerY + 2, color);
            g.fill(centerX - 10, centerY - 15, centerX + 10, centerY - 6, color);
            g.fill(centerX - 3, centerY - 23, centerX + 3, centerY - 15, color);
            g.fill(centerX - 18, centerY + 7, centerX - 11, centerY + 21, 0xFF263744);
            g.fill(centerX - 3, centerY + 7, centerX + 4, centerY + 21, 0xFF263744);
            g.fill(centerX + 12, centerY + 7, centerX + 19, centerY + 21, 0xFF263744);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int y = panelTop();
        int panelH = panelHeight();
        for (int i = 0; i < 3; i++) {
            int x = cardX(i);
            if (mouseX >= x && mouseX <= x + cardWidth()
                    && mouseY >= cardY() && mouseY <= cardY() + cardHeight()) {
                ModNetwork.sendToServer(new ModNetwork.ElectionMenuActionC2SPacket(i));
                onClose();
                return true;
            }
        }
        int watchWidth = Math.min(360, panelWidth() - 40);
        int watchX = width / 2 - watchWidth / 2;
        int watchY = y + panelH - 94;
        if (mouseX >= watchX && mouseX <= watchX + watchWidth
                && mouseY >= watchY && mouseY <= watchY + 28) {
            ModNetwork.sendToServer(new ModNetwork.WatchElectionsC2SPacket());
            onClose();
            return true;
        }
        int autonomyWidth = Math.min(360, panelWidth() - 40);
        int autonomyX = width / 2 - autonomyWidth / 2;
        int autonomyY = y + panelH - 62;
        if (mouseX >= autonomyX && mouseX <= autonomyX + autonomyWidth
                && mouseY >= autonomyY && mouseY <= autonomyY + 22) {
            ModNetwork.sendToServer(new ModNetwork.AutonomyViewRequestC2SPacket());
            onClose();
            return true;
        }
        int exitX = width / 2 - 100;
        int exitY = y + panelH - 34;
        if (mouseX >= exitX && mouseX <= exitX + 200 && mouseY >= exitY && mouseY <= exitY + 30) {
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
