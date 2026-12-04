package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.client.NationFlags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Ordered country picker opened from the character creator. */
public final class NationSelectionScreen extends Screen {
    private final CharacterCreatorScreen parent;
    private final PoliticalData.Nation selected;
    private final List<FlagSlot> flagSlots = new ArrayList<>();
    private record FlagSlot(PoliticalData.Nation nation, int x, int y) {}

    public NationSelectionScreen(CharacterCreatorScreen parent, PoliticalData.Nation selected) {
        super(Component.translatable("screen.elections_mod.nation_select"));
        this.parent = parent;
        this.selected = selected;
    }

    @Override
    protected void init() {
        flagSlots.clear();
        int top = 48;
        int bottom = height - 42;
        int rowHeight = Math.max(16, Math.min(22, (bottom - top) / 18));
        int rowGap = 2;
        int rows = Math.max(1, (bottom - top + rowGap) / (rowHeight + rowGap));
        List<PoliticalData.Nation> nationList = PoliticalData.selectableNations(ClientEvents.yugoslaviaSplit, java.util.Set.copyOf(ClientEvents.independentRegions));
        int count = nationList.size();
        int columns = (count + rows - 1) / rows;
        int gap = 8;
        int availableWidth = width - 32;
        int columnWidth = Math.min(300, (availableWidth - gap * (columns - 1)) / columns);
        int totalWidth = columns * columnWidth + (columns - 1) * gap;
        int startX = (width - totalWidth) / 2;

        PoliticalData.Nation[] nations = nationList.toArray(PoliticalData.Nation[]::new);
        for (int i = 0; i < nations.length; i++) {
            PoliticalData.Nation nation = nations[i];
            int column = i / rows;
            int row = i % rows;
            int x = startX + column * (columnWidth + gap);
            int y = top + row * (rowHeight + rowGap);
            Component label = Component.translatable("nation.elections_mod." + nation.name().toLowerCase(java.util.Locale.ROOT));
            Button button = Button.builder(label, b -> {
                parent.selectNation(nation);
                minecraft.setScreen(parent);
            }).bounds(x, y, columnWidth, rowHeight).build();
            addRenderableWidget(button);
            flagSlots.add(new FlagSlot(nation, x + 4, y + Math.max(1, (rowHeight - 12) / 2)));
        }
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.back"), b -> minecraft.setScreen(parent))
                .bounds(width / 2 - 65, height - 32, 130, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xE90E1722);
        graphics.fill(0, 0, width, 38, 0xF0142230);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.nation_select"), width / 2, 14, 0xFFE8F4F7);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.nation_select_hint"), width / 2, 27, 0xFF8FB8C5);
        super.render(graphics, mouseX, mouseY, partialTick);
        for (FlagSlot slot : flagSlots) {
            graphics.blit(NationFlags.location(slot.nation()), slot.x(), slot.y(), 0, 0, 18, 12, 96, 64);
        }
    }

    @Override
    public boolean isPauseScreen() { return true; }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
