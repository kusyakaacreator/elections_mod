package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.data.PortraitData;
import dev.kusyaka.elections_mod.data.NationElectionData;
import dev.kusyaka.elections_mod.network.ModNetwork;
import dev.kusyaka.elections_mod.world.BirthdayCalendar;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Random;

public class CharacterCreatorScreen extends Screen {

    private PoliticalData.Nation nation = PoliticalData.Nation.RUSSIA;
    private PoliticalData.Gender gender = PoliticalData.Gender.MALE;
    private int nameIndex;
    private int surnameIndex;
    private int ideologyIndex;
    private int age = 35;
    private int birthdayDay = 1;
    private int birthdayMonth = 1;
    private String governmentSystem = NationElectionData.forNation(PoliticalData.Nation.RUSSIA).defaultGovernmentSystem();
    private final boolean returnToStart;
    private EditBox partyName;
    private Button nationButton;
    private Button genderButton;
    private Button nameButton;
    private Button surnameButton;
    private Button ideologyButton;
    private Button portraitButton;
    private Button governmentSystemButton;
    private Button birthdayDayButton;
    private Button birthdayMonthButton;
    private Button npcModeButton;
    private Button aiVotesModeButton;
    private boolean npcsEnabled = ClientEvents.npcsEnabled;
    private boolean aiVotesEnabled = ClientEvents.aiVotesEnabled;
    private String portraitId = "man30_40";
    private java.util.List<String> portraitChoices = java.util.List.of();
    private String generatedPartyToken = "";
    private String generatedPartyText = "";
    private int contentTop;
    private int rowHeight;
    private int rowStep;
    private int left;
    private int leftWidth;
    private int right;
    private int campaignWidth;
    private int campaignControlWidth;
    private int panelLeft;
    private int panelRight;
    private int panelTop;
    private int panelBottom;
    private int confirmY;
    private int confirmHeight;

    public CharacterCreatorScreen() {
        this(true);
    }

    public CharacterCreatorScreen(boolean returnToStart) {
        super(Component.translatable("screen.elections_mod.creator"));
        this.returnToStart = returnToStart;
    }

    @Override
    protected void init() {
        int windowWidth = Math.min(width - 32, Math.min(820, width * 88 / 100));
        int windowHeight = Math.min(height - 24, Math.max(216, height * 78 / 100));
        panelLeft = (width - windowWidth) / 2;
        panelRight = panelLeft + windowWidth;
        panelTop = (height - windowHeight) / 2;
        panelBottom = panelTop + windowHeight;
        int innerWidth = panelRight - panelLeft;
        int columnGap = 14;
        leftWidth = (innerWidth - columnGap) * 52 / 100;
        left = panelLeft;
        right = left + leftWidth + columnGap;
        campaignWidth = panelRight - right;

        contentTop = panelTop + 51;
        confirmHeight = Math.min(28, Math.max(18, windowHeight / 10));
        confirmY = panelBottom - confirmHeight - 8;
        rowHeight = Math.min(25, Math.max(13, (confirmY - contentTop - 33) / 8));
        rowStep = rowHeight + 5;
        campaignControlWidth = campaignWidth;
        refreshPortraitChoices();
        ensurePortrait();
        nationButton = addRenderableWidget(Button.builder(nationLabel(), b ->
                minecraft.setScreen(new NationSelectionScreen(this, nation)))
                .bounds(left, contentTop, leftWidth, rowHeight).build());
        genderButton = addRenderableWidget(Button.builder(genderLabel(), b -> {
            gender = gender == PoliticalData.Gender.MALE ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            nameIndex = surnameIndex = 0;
            refreshPortraitChoices();
            ensurePortrait();
            refreshButtons();
        }).bounds(left, contentTop + rowStep, leftWidth, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("−"), b -> {
            age = Math.max(18, age - 1);
            refreshPortraitChoices(); ensurePortrait(); refreshButtons();
        }).bounds(left, contentTop + rowStep * 2, 38, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            age = Math.min(100, age + 1);
            refreshPortraitChoices(); ensurePortrait(); refreshButtons();
        }).bounds(left + leftWidth - 38, contentTop + rowStep * 2, 38, rowHeight).build());
        nameButton = addRenderableWidget(Button.builder(nameLabel(), b -> {
            nameIndex = (nameIndex + 1) % PoliticalData.names(nation, gender).size();
            refreshButtons();
        }).bounds(left, contentTop + rowStep * 3, Math.max(50, leftWidth - 63), rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            nameIndex = new Random().nextInt(PoliticalData.names(nation, gender).size()); refreshButtons();
        }).bounds(left + leftWidth - 57, contentTop + rowStep * 3, 57, rowHeight).build());
        surnameButton = addRenderableWidget(Button.builder(surnameLabel(), b -> {
            surnameIndex = (surnameIndex + 1) % PoliticalData.surnames(nation, gender).size();
            refreshButtons();
        }).bounds(left, contentTop + rowStep * 4, Math.max(50, leftWidth - 63), rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            surnameIndex = new Random().nextInt(PoliticalData.surnames(nation, gender).size()); refreshButtons();
        }).bounds(left + leftWidth - 57, contentTop + rowStep * 4, 57, rowHeight).build());
        int birthdayGap = 6;
        int birthdayHalf = Math.max(44, (leftWidth - birthdayGap) / 2);
        birthdayDayButton = addRenderableWidget(Button.builder(birthdayDayLabel(), b -> {
            birthdayDay = birthdayDay >= BirthdayCalendar.daysInMonth(birthdayMonth) ? 1 : birthdayDay + 1;
            refreshButtons();
        }).bounds(left, contentTop + rowStep * 5, birthdayHalf, rowHeight).build());
        birthdayMonthButton = addRenderableWidget(Button.builder(birthdayMonthLabel(), b -> {
            birthdayMonth = birthdayMonth == 12 ? 1 : birthdayMonth + 1;
            birthdayDay = Math.min(birthdayDay, BirthdayCalendar.daysInMonth(birthdayMonth));
            refreshButtons();
        }).bounds(left + birthdayHalf + birthdayGap, contentTop + rowStep * 5,
                leftWidth - birthdayHalf - birthdayGap, rowHeight).build());

        ideologyButton = addRenderableWidget(Button.builder(ideologyLabel(), b -> {
            ideologyIndex = (ideologyIndex + 1) % PoliticalData.ideologies(nation).size();
            setGeneratedParty(); refreshButtons();
        }).bounds(right, contentTop, campaignControlWidth, rowHeight).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.random_party"), b -> setGeneratedParty())
                .bounds(right, contentTop + rowStep, campaignControlWidth, rowHeight).build());
        partyName = new EditBox(font, right, contentTop + rowStep * 2, campaignControlWidth, rowHeight,
                Component.translatable("label.elections_mod.party"));
        partyName.setMaxLength(64);
        partyName.setResponder(value -> {
            if (!value.equals(generatedPartyText)) generatedPartyToken = "";
        });
        setGeneratedParty();
        addRenderableWidget(partyName);
        governmentSystemButton = addRenderableWidget(Button.builder(governmentSystemLabel(), b -> {
            governmentSystem = governmentSystem.equals("presidential_parliamentary")
                    ? "parliamentary_presidential" : "presidential_parliamentary";
            b.setMessage(governmentSystemLabel());
        }).bounds(right, contentTop + rowStep * 3, campaignControlWidth, rowHeight).build());
        governmentSystemButton.visible = nation != PoliticalData.Nation.USA;
        if (nation == PoliticalData.Nation.USA) governmentSystem = "presidential_parliamentary";
        portraitButton = addRenderableWidget(Button.builder(portraitLabel(), b -> cyclePortrait())
                .bounds(right, contentTop + rowStep * 4, campaignControlWidth, rowHeight).build());
        int randomizeWidth = Math.max(80, campaignControlWidth - 86);
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.randomize_all"), b -> {
            Random random = new Random();
            nameIndex = random.nextInt(PoliticalData.names(nation, gender).size());
            surnameIndex = random.nextInt(PoliticalData.surnames(nation, gender).size());
            ideologyIndex = random.nextInt(PoliticalData.ideologies(nation).size());
            portraitId = PortraitData.random(nation, gender, age, random);
            birthdayDay = 1 + random.nextInt(BirthdayCalendar.daysInMonth(birthdayMonth));
            birthdayMonth = 1 + random.nextInt(12);
            birthdayDay = Math.min(birthdayDay, BirthdayCalendar.daysInMonth(birthdayMonth));
            setGeneratedParty(); refreshButtons();
        }).bounds(right, contentTop + rowStep * 5, randomizeWidth, rowHeight).build());
        npcModeButton = addRenderableWidget(Button.builder(npcModeLabel(), b -> {
            npcsEnabled = !npcsEnabled;
            b.setMessage(npcModeLabel());
        }).bounds(right, contentTop + rowStep * 6, campaignControlWidth, rowHeight).build());
        aiVotesModeButton = addRenderableWidget(Button.builder(aiVotesModeLabel(), b -> {
            aiVotesEnabled = !aiVotesEnabled;
            b.setMessage(aiVotesModeLabel());
        }).bounds(right, contentTop + rowStep * 7, campaignControlWidth, rowHeight).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.confirm"), b -> submit())
                .bounds(width / 2 - Math.min(150, innerWidth / 2), confirmY,
                        Math.min(300, innerWidth), confirmHeight).build());
        refreshButtons();
    }


    public void selectNation(PoliticalData.Nation selectedNation) {
        this.nation = selectedNation;
        refreshPortraitChoices();
        this.governmentSystem = NationElectionData.forNation(selectedNation).defaultGovernmentSystem();
        if (governmentSystemButton != null) {
            governmentSystemButton.visible = selectedNation != PoliticalData.Nation.USA;
        }
        if (governmentSystemButton != null) governmentSystemButton.setMessage(governmentSystemLabel());
        nameIndex = surnameIndex = ideologyIndex = 0;
        ensurePortrait();
        if (partyName != null) setGeneratedParty();
        refreshButtons();
    }

    private void refreshButtons() {
        if (nationButton != null) nationButton.setMessage(nationLabel());
        if (genderButton != null) genderButton.setMessage(genderLabel());
        if (nameButton != null) nameButton.setMessage(nameLabel());
        if (surnameButton != null) surnameButton.setMessage(surnameLabel());
        if (ideologyButton != null) ideologyButton.setMessage(ideologyLabel());
        if (portraitButton != null) portraitButton.setMessage(portraitLabel());
        if (birthdayDayButton != null) birthdayDayButton.setMessage(birthdayDayLabel());
        if (birthdayMonthButton != null) birthdayMonthButton.setMessage(birthdayMonthLabel());
    }

    private void refreshPortraitChoices() {
        portraitChoices = PortraitData.selectionOrder(nation, gender, age, new Random());
    }

    private void ensurePortrait() {
        if (portraitChoices.isEmpty()) refreshPortraitChoices();
        if (!portraitChoices.contains(portraitId)) {
            portraitId = portraitChoices.isEmpty() ? PortraitData.fallback(nation, gender == PoliticalData.Gender.FEMALE, age)
                    : portraitChoices.get(new Random().nextInt(portraitChoices.size()));
        }
    }

    private void cyclePortrait() {
        if (portraitChoices.isEmpty()) refreshPortraitChoices();
        int current = portraitChoices.indexOf(portraitId);
        portraitId = portraitChoices.get((current + 1) % portraitChoices.size());
        refreshButtons();
    }

    private Component portraitLabel() {
        if (portraitChoices.isEmpty()) refreshPortraitChoices();
        int variant = Math.max(0, portraitChoices.indexOf(portraitId)) + 1;
        return Component.translatable("label.elections_mod.portrait_variant", variant);
    }

    private Component birthdayDayLabel() {
        return Component.translatable("label.elections_mod.birth_day", birthdayDay);
    }

    private Component birthdayMonthLabel() {
        return Component.translatable("label.elections_mod.birth_month",
                Component.translatable("month.elections_mod." + birthdayMonth));
    }

    private Component nationLabel() {
        return Component.translatable("label.elections_mod.nation", Component.translatable("nation.elections_mod." + nation.name().toLowerCase(java.util.Locale.ROOT)));
    }
    private Component genderLabel() {
        return Component.translatable("label.elections_mod.gender", Component.translatable("gender.elections_mod." + gender.name().toLowerCase(java.util.Locale.ROOT)));
    }
    private Component nameLabel() {
        return Component.translatable("label.elections_mod.given_name", PoliticalData.names(nation, gender).get(nameIndex));
    }
    private Component surnameLabel() {
        return Component.translatable("label.elections_mod.surname", PoliticalData.surnames(nation, gender).get(surnameIndex));
    }
    private Component ideologyLabel() {
        return Component.translatable("label.elections_mod.ideology", Component.translatable("ideology.elections_mod."
                + PoliticalData.ideologies(nation).get(ideologyIndex)));
    }
    private Component governmentSystemLabel() {
        return Component.translatable("label.elections_mod.government_system",
                Component.translatable("government.elections_mod." + governmentSystem));
    }

    private Component npcModeLabel() {
        return Component.translatable("button.elections_mod.npc_mode",
                Component.translatable(npcsEnabled ? "npc.elections_mod.keep" : "npc.elections_mod.disable"));
    }

    private Component aiVotesModeLabel() {
        return Component.translatable("button.elections_mod.ai_votes_mode",
                Component.translatable(aiVotesEnabled ? "ai_votes.elections_mod.keep" : "ai_votes.elections_mod.disable"));
    }

    private String generatedParty(String token) {
        String[] parts = token.split(":");
        String ideology = parts[1];
        int suffix = Integer.parseInt(parts[2]);
        return Component.translatable("party.elections_mod.prefix." + ideology).getString() + " "
                + Component.translatable("party.elections_mod.suffix." + suffix).getString();
    }

    private void setGeneratedParty() {
        String token = PoliticalData.randomParty(PoliticalData.ideologies(nation).get(ideologyIndex), new Random());
        generatedPartyToken = token;
        generatedPartyText = generatedParty(token);
        partyName.setValue(generatedPartyText);
    }
    private void submit() {
        if (partyName.getValue().isBlank()) return;
        String party = partyName.getValue().equals(generatedPartyText) ? generatedPartyToken : partyName.getValue();
        ModNetwork.sendToServer(new ModNetwork.SetupC2SPacket(nation.name(), gender.name(),
                PoliticalData.names(nation, gender).get(nameIndex), PoliticalData.surnames(nation, gender).get(surnameIndex),
                age, birthdayDay, birthdayMonth, PoliticalData.ideologies(nation).get(ideologyIndex), party,
                governmentSystem, portraitId, npcsEnabled, aiVotesEnabled,
                Math.max(40, Math.min(650, ClientEvents.parliamentSeats)), !returnToStart));
        minecraft.setScreen(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD90E1722);
        graphics.fill(0, 0, width, 26, 0xF0142230);
        graphics.fill(0, height - 18, width, height, 0xF0142230);
        graphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xAA182633);
        graphics.fill(panelLeft, panelTop, panelRight, panelTop + 3, 0xFF67C6D9);
        graphics.fill(panelLeft, panelBottom - 2, panelRight, panelBottom, 0xFF2E5263);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.creator"), width / 2, panelTop + 9, 0xFFE8F4F7);
        graphics.drawString(font, Component.translatable("label.elections_mod.identity"), left, contentTop - 16, 0xFF7ECADB, false);
        graphics.drawString(font, Component.translatable("label.elections_mod.campaign"), right, contentTop - 16, 0xFF7ECADB, false);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, Component.translatable("label.elections_mod.age_value", age),
                left + leftWidth / 2, contentTop + rowStep * 2 + (rowHeight - 9) / 2, 0xFFE9F0F3);
        int portraitY = contentTop + rowStep * 5;
        int portraitWidth = Math.min(64, Math.max(42, panelRight - right - 12));
        int portraitHeight = portraitWidth;
        int portraitDrawX = right + campaignWidth - portraitWidth - 4;
        if (portraitY + portraitHeight > panelBottom - 5) portraitY = panelBottom - portraitHeight - 5;
        graphics.fill(portraitDrawX - 4, portraitY - 4, portraitDrawX + portraitWidth + 4, portraitY + portraitHeight + 4, 0xFF101A24);
        graphics.fill(portraitDrawX - 4, portraitY - 4, portraitDrawX + portraitWidth + 4, portraitY - 2, 0xFF67C6D9);
        drawPortrait(graphics, portraitDrawX, portraitY, portraitWidth, portraitHeight);
    }

    private void drawPortrait(GuiGraphics g, int x, int y, int portraitWidth, int portraitHeight) {
        g.blit(PortraitTextures.location(portraitId, gender == PoliticalData.Gender.FEMALE),
                x, y, portraitWidth, portraitHeight, 0, 0, 210, 210, 210, 210);
    }

    @Override
    public boolean isPauseScreen() { return true; }

    @Override
    public void onClose() {
        minecraft.setScreen(returnToStart ? new StartMenuScreen() : null);
    }
}
