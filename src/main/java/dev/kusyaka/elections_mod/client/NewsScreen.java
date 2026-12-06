package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Scrollable, dedicated journal for world and political news. */
public class NewsScreen extends Screen {
    private int scrollOffset;
    private int panelLeft;
    private int panelTop;
    private int panelRight;
    private int panelBottom;
    private int contentTop;
    private int contentBottom;

    public NewsScreen() { super(Component.translatable("screen.elections_mod.news")); }

    @Override
    protected void init() {
        panelLeft = 18;
        panelRight = width - 18;
        panelTop = 28;
        panelBottom = height - 28;
        contentTop = panelTop + 42;
        contentBottom = panelBottom - 12;
        addRenderableWidget(Button.builder(notificationLabel(), button -> {
            boolean enabled = !ClientEvents.newsNotificationsEnabled;
            ClientEvents.newsNotificationsEnabled = enabled;
            button.setMessage(notificationLabel());
            ModNetwork.sendToServer(new ModNetwork.SetNewsNotificationsC2SPacket(enabled));
        }).bounds(panelLeft + 10, panelTop + 9, Math.min(190, Math.max(130, (panelRight-panelLeft)/3)), 22).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(panelRight - 92, panelTop + 9, 82, 22).build());
    }

    private Component notificationLabel() {
        return Component.translatable(ClientEvents.newsNotificationsEnabled
                ? "button.elections_mod.news_notifications_on" : "button.elections_mod.news_notifications_off");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD90A111B);
        graphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xF0182634);
        graphics.fill(panelLeft, panelTop, panelRight, panelTop + 3, 0xFF67C6D9);
        graphics.drawString(font, Component.translatable("screen.elections_mod.news"), panelLeft + 12,
                panelTop - 16, 0xFFEAF2F5, false);
        graphics.drawString(font, Component.translatable("news.elections_mod.count",
                ClientEvents.newsDirectory.getList("entries", 10).size()), panelRight - 120,
                panelTop - 16, 0xFF9FB5C0, false);

        ListTag entries = ClientEvents.newsDirectory.getList("entries", 10);
        int y = contentTop;
        int rendered = 0;
        for (int i = entries.size() - 1 - scrollOffset; i >= 0; i--) {
            CompoundTag entry = entries.getCompound(i);
            Component message = makeNewsMessage(entry);
            int availableWidth = Math.max(100, panelRight - panelLeft - 34);
            List<FormattedCharSequence> lines = font.split(message, availableWidth);
            int rowHeight = Math.max(42, 20 + lines.size() * 10);
            if (y + rowHeight > contentBottom) break;
            graphics.fill(panelLeft + 10, y, panelRight - 10, y + rowHeight - 3, 0xCC213241);
            graphics.fill(panelLeft + 10, y, panelLeft + 12, y + rowHeight - 3, 0xFF42677A);
            graphics.drawString(font, entry.getString("date"), panelLeft + 20, y + 5, 0xFF7ED2E2, false);
            String originNation = entry.getString("originNation");
            if (!originNation.isBlank()) {
                String nationKey = "nation.elections_mod." + originNation.toLowerCase(java.util.Locale.ROOT);
                Component sourceLabel = Component.translatable(entry.getBoolean("foreignNews")
                        ? "news.elections_mod.foreign_source" : "news.elections_mod.domestic_source",
                        Component.translatable(nationKey));
                graphics.drawString(font, sourceLabel, Math.max(panelLeft + 180, panelRight - 220), y + 5, 0xFF9FB5C0, false);
            }
            int textY = y + 17;
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, panelLeft + 20, textY, 0xFFEAF2F5, false);
                textY += 10;
            }
            y += rowHeight;
            rendered++;
        }
        if (rendered == 0) {
            graphics.drawCenteredString(font, Component.translatable("news.elections_mod.empty"),
                    width / 2, contentTop + 28, 0xFF9FB5C0);
        }
        if (entries.size() > 0 && scrollOffset > 0) {
            graphics.drawString(font, Component.translatable("news.elections_mod.scroll_hint"),
                    panelRight - 120, contentBottom - 10, 0xFF8EA6B4, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private Component makeNewsMessage(CompoundTag entry) {
        String key = entry.getString("key");
        if (key.equals("news.politics.new_party_formed")) {
            CompoundTag party = findParty(entry.getString("partyId"));
            Component name = partyName(party);
            Component ideology = Component.translatable("ideology.elections_mod." + entry.getString("ideology"));
            Component purpose = Component.translatable(entry.getString("purposeKey"));
            Component reason = Component.translatable(entry.getString("reasonKey"));
            return Component.translatable(key, name, entry.getString("founder"), entry.getString("members"),
                    ideology, purpose, reason);
        }
        String first = entry.getString("arg1");
        String second = entry.getString("arg2");
        String third = entry.getString("arg3");
        String fourth = entry.getString("arg4");
        if (first.isBlank()) return Component.translatable(key);
        if (second.isBlank()) return Component.translatable(key, resolveArgument(first));
        if (third.isBlank()) return Component.translatable(key, resolveArgument(first), resolveArgument(second));
        if (fourth.isBlank()) return Component.translatable(key, resolveArgument(first), resolveArgument(second), resolveArgument(third));
        return Component.translatable(key, resolveArgument(first), resolveArgument(second), resolveArgument(third), resolveArgument(fourth));
    }

    private CompoundTag findParty(String id) {
        ListTag parties = ClientEvents.partyDirectory.getList("parties", 10);
        for (int i = 0; i < parties.size(); i++) {
            CompoundTag party = parties.getCompound(i);
            if (party.getString("id").equals(id)) return party;
        }
        return null;
    }

    private Component partyName(CompoundTag party) {
        if (party == null) return Component.translatable("parties.unknown");
        return ClientEvents.partyDisplayName(party.getString("id"));
    }

    private Component resolveArgument(String value) {
        if (value.startsWith("party.elections_mod.") || value.startsWith("region.elections_mod.")
                || value.startsWith("office.elections_mod.") || value.startsWith("nation.elections_mod.")
                || value.startsWith("publicity.elections_mod.") || value.startsWith("news.world.")
                || value.startsWith("party_formation.elections_mod.name.")) {
            return Component.translatable(value);
        }
        if (value.startsWith("dynamic_party:")) return partyName(findParty(value));
        // Generated party IDs are identifiers, not user-facing names. Resolve them
        // through the same prefix/suffix localization used by the Parties screen.
        if (value.startsWith("partyset:")) {
            String[] parts = value.split(":");
            if (parts.length == 3) {
                try {
                    int suffix = Integer.parseInt(parts[2]);
                    return Component.literal(Component.translatable("party.elections_mod.prefix." + parts[1]).getString()
                            + " " + Component.translatable("party.elections_mod.suffix." + suffix).getString());
                } catch (NumberFormatException ignored) { }
            }
        }
        return Component.literal(value);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX < panelLeft || mouseX > panelRight || mouseY < contentTop || mouseY > contentBottom) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        int size = ClientEvents.newsDirectory.getList("entries", 10).size();
        scrollOffset = Math.max(0, Math.min(Math.max(0, size - 1), scrollOffset - (int)Math.signum(delta) * 2));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
