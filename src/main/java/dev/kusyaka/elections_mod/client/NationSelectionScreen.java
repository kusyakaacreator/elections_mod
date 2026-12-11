package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.data.NationRegions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Region-based nation picker with mouse-wheel scrolling for long regional lists. */
public final class NationSelectionScreen extends Screen {
    // Keep the existing left-side region-tab column; each tab contains its own A–Я list.
    private static final List<String> REGIONS = java.util.stream.Stream.concat(
            java.util.stream.Stream.of("all"),
            java.util.Arrays.stream(NationRegions.Region.values()).map(NationRegions.Region::key)
    ).toList();

    private final CharacterCreatorScreen parent;
    private final PoliticalData.Nation selected;
    private final List<Button> regionButtons = new ArrayList<>();
    private String selectedRegion;
    private int gridLeft;
    private int gridTop;
    private int gridRight;
    private int gridBottom;
    private int columnWidth;
    private int columns;
    private int rowHeight;
    private int rowGap;
    private int visibleRows;
    private int scrollRows;
    private int maximumScrollRows;

    public NationSelectionScreen(CharacterCreatorScreen parent, PoliticalData.Nation selected) {
        super(Component.translatable("screen.elections_mod.nation_select"));
        this.parent = parent;
        this.selected = selected;
        this.selectedRegion = "all";
    }

    @Override
    protected void init() {
        regionButtons.clear();
        int sideLeft = 14;
        int sideWidth = Math.min(142, Math.max(108, width / 5));
        gridLeft = sideLeft + sideWidth + 14;
        gridRight = width - 16;
        gridTop = 58;
        gridBottom = height - 42;
        rowHeight = 24;
        rowGap = 4;
        visibleRows = Math.max(1, (gridBottom - gridTop + rowGap) / (rowHeight + rowGap));
        int gridWidth = Math.max(120, gridRight - gridLeft);
        columns = Math.max(1, Math.min(3, gridWidth / 190));
        int columnGap = 7;
        columnWidth = Math.max(96, (gridWidth - columnGap * (columns - 1)) / columns);

        List<String> visibleRegions = REGIONS.stream()
                .filter(region -> !region.equals("autonomies") || !nationsFor(region).isEmpty())
                .toList();
        int regionSlot = Math.max(18, Math.min(25,
                (gridBottom - gridTop) / Math.max(1, visibleRegions.size())));
        int regionHeight = Math.max(16, regionSlot - 3);
        int regionY = gridTop;
        for (String region : visibleRegions) {
            Button button = addRenderableWidget(Button.builder(regionLabel(region), b -> {
                selectedRegion = region;
                scrollRows = 0;
                rebuildWidgets();
            }).bounds(sideLeft, regionY, sideWidth, regionHeight).build());
            button.active = !region.equals(selectedRegion);
            regionButtons.add(button);
            regionY += regionSlot;
        }

        List<PoliticalData.Nation> nations = nationsFor(selectedRegion);
        int totalRows = (nations.size() + columns - 1) / columns;
        maximumScrollRows = Math.max(0, totalRows - visibleRows);
        scrollRows = Math.max(0, Math.min(maximumScrollRows, scrollRows));
        int firstIndex = scrollRows * columns;
        int lastIndex = Math.min(nations.size(), (scrollRows + visibleRows) * columns);
        int columnGapUsed = 7;
        for (int i = firstIndex; i < lastIndex; i++) {
            PoliticalData.Nation nation = nations.get(i);
            int local = i - firstIndex;
            int row = local / columns;
            int column = local % columns;
            int x = gridLeft + column * (columnWidth + columnGapUsed);
            int y = gridTop + row * (rowHeight + rowGap);
            Component label = Component.translatable("nation.elections_mod." + nation.name().toLowerCase(java.util.Locale.ROOT));
            addRenderableWidget(Button.builder(label, b -> {
                parent.selectNation(nation);
                minecraft.setScreen(parent);
            }).bounds(x, y, columnWidth, rowHeight).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.back"), b -> minecraft.setScreen(parent))
                .bounds(width / 2 - 65, height - 31, 130, 22).build());
    }

    private Component regionLabel(String region) {
        return Component.translatable("nation_region.elections_mod." + region);
    }

    private List<PoliticalData.Nation> nationsFor(String region) {
        List<PoliticalData.Nation> available = PoliticalData.selectableNations(
                ClientEvents.yugoslaviaSplit, java.util.Set.copyOf(ClientEvents.independentRegions));
        String language = minecraft == null ? "en_us" : minecraft.getLanguageManager().getSelected();
        Locale sortLocale = Locale.forLanguageTag(language.replace('_', '-'));
        Collator collator = Collator.getInstance(sortLocale);
        collator.setStrength(Collator.PRIMARY);
        List<PoliticalData.Nation> grouped;
        if (region.equals("all")) grouped = available;
        else {
            NationRegions.Region selectedGroup = java.util.Arrays.stream(NationRegions.Region.values())
                    .filter(candidate -> candidate.key().equals(region)).findFirst().orElse(NationRegions.Region.EUROPE);
            grouped = NationRegions.nationsInRegion(selectedGroup, ClientEvents.yugoslaviaSplit,
                    java.util.Set.copyOf(ClientEvents.independentRegions));
        }
        return grouped.stream()
                .sorted(Comparator.comparing(
                        nation -> Component.translatable("nation.elections_mod." + nation.name().toLowerCase(Locale.ROOT))
                                .getString(), collator))
                .toList();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xE90E1722);
        graphics.fill(0, 0, width, 42, 0xF0142230);
        graphics.fill(12, 50, Math.min(width - 12, gridLeft - 8), height - 38, 0xAA182633);
        graphics.fill(gridLeft - 6, 50, gridRight + 4, height - 38, 0xAA182633);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.nation_select"), width / 2, 10, 0xFFE8F4F7);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.nation_select_hint"), width / 2, 25, 0xFF8FB8C5);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, Component.translatable("nation_region.elections_mod.title"), 18, 44, 0xFF7ED2E2, false);
        graphics.drawString(font, Component.translatable("nation_region.elections_mod.count", nationsFor(selectedRegion).size()),
                gridLeft + 4, 44, 0xFF9FB5C0, false);
        if (maximumScrollRows > 0) {
            graphics.drawString(font, Component.translatable("nation_region.elections_mod.scroll", scrollRows + 1,
                    maximumScrollRows + 1), gridRight - 100, height - 24, 0xFF9FB5C0, false);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX < gridLeft || mouseX > gridRight || mouseY < gridTop || mouseY > gridBottom || maximumScrollRows <= 0) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        int next = Math.max(0, Math.min(maximumScrollRows, scrollRows - (int)Math.signum(delta)));
        if (next != scrollRows) {
            scrollRows = next;
            rebuildWidgets();
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() { return true; }

    @Override
    public void onClose() { minecraft.setScreen(parent); }
}
