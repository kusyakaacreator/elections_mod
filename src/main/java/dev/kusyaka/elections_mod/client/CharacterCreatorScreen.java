package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.data.PortraitData;
import dev.kusyaka.elections_mod.data.NationElectionData;
import dev.kusyaka.elections_mod.data.ParliamentColors;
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
    private final boolean joiningExisting;
    private Button partyColorPreviousButton,partyColorNextButton;
    private EditBox partyName;
    private Button nationButton;
    private Button genderButton;
    private Button governmentSystemButton;
    private Button npcModeButton;
    private Button aiVotesModeButton;
    private Button nameValueButton;
    private Button surnameValueButton;
    private Button birthDayValueButton;
    private Button birthMonthValueButton;
    private Button ideologyValueButton;
    private Button portraitValueButton;
    private Button partyColorValueButton;
    private int partyColor = 0;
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

    public CharacterCreatorScreen(boolean returnToStart) {this(returnToStart,PoliticalData.Nation.RUSSIA,false,null);}
    public CharacterCreatorScreen(boolean returnToStart,PoliticalData.Nation fixedNation,boolean joiningExisting,String fixedGovernmentSystem){
        super(Component.translatable("screen.elections_mod.creator"));this.returnToStart=returnToStart;this.joiningExisting=joiningExisting;
        this.nation=fixedNation==null?PoliticalData.Nation.RUSSIA:fixedNation;
        this.governmentSystem=fixedGovernmentSystem==null||fixedGovernmentSystem.isBlank()?NationElectionData.forNation(this.nation).defaultGovernmentSystem():fixedGovernmentSystem;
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
        nationButton=addRenderableWidget(Button.builder(joiningExisting?joiningNationLabel():nationLabel(),b->{if(!joiningExisting)minecraft.setScreen(new NationSelectionScreen(this,nation));}).bounds(left,contentTop,leftWidth,rowHeight).build());
        nationButton.active=!joiningExisting;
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
        int nameY = contentTop + rowStep * 3;
        int nameArrow = 20, randomWidth = 24;
        int nameLabelWidth = Math.max(38, leftWidth - nameArrow * 2 - randomWidth);
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> shiftName(-1))
                .bounds(left, nameY, nameArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> shiftName(1))
                .bounds(left + nameArrow + nameLabelWidth, nameY, nameArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            nameIndex = new Random().nextInt(PoliticalData.names(nation, gender).size()); refreshButtons();
        }).bounds(left + leftWidth - randomWidth, nameY, randomWidth, rowHeight).build());
        nameValueButton = addRenderableWidget(Button.builder(nameLabel(), b -> { })
                .bounds(left + nameArrow, nameY, nameLabelWidth, rowHeight).build());

        int surnameY = contentTop + rowStep * 4;
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> shiftSurname(-1))
                .bounds(left, surnameY, nameArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> shiftSurname(1))
                .bounds(left + nameArrow + nameLabelWidth, surnameY, nameArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            surnameIndex = new Random().nextInt(PoliticalData.surnames(nation, gender).size()); refreshButtons();
        }).bounds(left + leftWidth - randomWidth, surnameY, randomWidth, rowHeight).build());
        surnameValueButton = addRenderableWidget(Button.builder(surnameLabel(), b -> { })
                .bounds(left + nameArrow, surnameY, nameLabelWidth, rowHeight).build());

        int birthdayGap = 6;
        int birthdayHalf = Math.max(48, (leftWidth - birthdayGap) / 2);
        int birthdayArrow = 16;
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> shiftDay(-1))
                .bounds(left, contentTop + rowStep * 5, birthdayArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> shiftDay(1))
                .bounds(left + birthdayHalf - birthdayArrow, contentTop + rowStep * 5, birthdayArrow, rowHeight).build());
        int monthX = left + birthdayHalf + birthdayGap;
        int monthW = leftWidth - birthdayHalf - birthdayGap;
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> shiftMonth(-1))
                .bounds(monthX, contentTop + rowStep * 5, birthdayArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> shiftMonth(1))
                .bounds(monthX + monthW - birthdayArrow, contentTop + rowStep * 5, birthdayArrow, rowHeight).build());
        birthDayValueButton = addRenderableWidget(Button.builder(birthdayDayLabel(), b -> { })
                .bounds(left + birthdayArrow, contentTop + rowStep * 5,
                        birthdayHalf - birthdayArrow * 2, rowHeight).build());
        birthMonthValueButton = addRenderableWidget(Button.builder(birthdayMonthLabel(), b -> { })
                .bounds(monthX + birthdayArrow, contentTop + rowStep * 5,
                        monthW - birthdayArrow * 2, rowHeight).build());

        int selectorArrow = 18;
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> shiftIdeology(-1))
                .bounds(right, contentTop, selectorArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> shiftIdeology(1))
                .bounds(right + campaignControlWidth - selectorArrow, contentTop, selectorArrow, rowHeight).build());
        ideologyValueButton = addRenderableWidget(Button.builder(ideologyLabel(), b -> { })
                .bounds(right + selectorArrow, contentTop, campaignControlWidth - selectorArrow * 2, rowHeight).build());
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
        governmentSystemButton.visible=!joiningExisting&&nation!=PoliticalData.Nation.USA;
        if(!joiningExisting&&nation==PoliticalData.Nation.USA)governmentSystem="presidential_parliamentary";
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> shiftPortrait(-1))
                .bounds(right, contentTop + rowStep * 4, selectorArrow, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> shiftPortrait(1))
                .bounds(right + campaignControlWidth - selectorArrow, contentTop + rowStep * 4, selectorArrow, rowHeight).build());
        int portraitPreviewWidth = Math.min(30, Math.max(12, rowHeight));
        int portraitValueWidth = Math.max(28, campaignControlWidth - selectorArrow * 2 - portraitPreviewWidth - 4);
        portraitValueButton = addRenderableWidget(Button.builder(portraitLabel(), b -> { })
                .bounds(right + selectorArrow, contentTop + rowStep * 4, portraitValueWidth, rowHeight).build());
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
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.use_player_skin"), b -> {
            portraitId = "player_skin";
            refreshButtons();
        }).bounds(right + randomizeWidth + 4, contentTop + rowStep * 5,
                Math.max(60, campaignControlWidth - randomizeWidth - 4), rowHeight).build());
        int colorArrow = 18;
        partyColorPreviousButton=addRenderableWidget(Button.builder(Component.literal("‹"),b->shiftPartyColor(-1)).bounds(right,contentTop+rowStep*6,colorArrow,rowHeight).build());
        partyColorNextButton=addRenderableWidget(Button.builder(Component.literal("›"),b->shiftPartyColor(1)).bounds(right+campaignControlWidth-colorArrow,contentTop+rowStep*6,colorArrow,rowHeight).build());
        partyColorValueButton=addRenderableWidget(Button.builder(partyColorLabel(),b->{}).bounds(right+colorArrow,contentTop+rowStep*6,campaignControlWidth-colorArrow*2,rowHeight).build());
        if(joiningExisting){partyColorPreviousButton.visible=false;partyColorNextButton.visible=false;partyColorValueButton.visible=false;}
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.confirm"), b -> submit())
                .bounds(width / 2 - Math.min(150, innerWidth / 2), confirmY,
                        Math.min(300, innerWidth), confirmHeight).build());
        refreshButtons();
    }


    public void selectNation(PoliticalData.Nation selectedNation) {
        if(joiningExisting)return;
        this.nation = selectedNation;
        refreshPortraitChoices();
        this.governmentSystem = NationElectionData.forNation(selectedNation).defaultGovernmentSystem();
        if (governmentSystemButton != null) {
            governmentSystemButton.visible = !joiningExisting && selectedNation != PoliticalData.Nation.USA;
        }
        if (governmentSystemButton != null) governmentSystemButton.setMessage(governmentSystemLabel());
        if (selectedNation == PoliticalData.Nation.USA) partyColor = ideologyColor();
        nameIndex = surnameIndex = ideologyIndex = 0;
        ensurePortrait();
        if (partyName != null) setGeneratedParty();
        refreshButtons();
    }

    private void refreshButtons() {
        if (nationButton != null) nationButton.setMessage(joiningExisting?joiningNationLabel():nationLabel());
        if (genderButton != null) genderButton.setMessage(genderLabel());
        if (nameValueButton != null) nameValueButton.setMessage(nameLabel());
        if (surnameValueButton != null) surnameValueButton.setMessage(surnameLabel());
        if (birthDayValueButton != null) birthDayValueButton.setMessage(birthdayDayLabel());
        if (birthMonthValueButton != null) birthMonthValueButton.setMessage(birthdayMonthLabel());
        if (ideologyValueButton != null) ideologyValueButton.setMessage(ideologyLabel());
        if (portraitValueButton != null) portraitValueButton.setMessage(portraitLabel());
        if (partyColorValueButton != null) partyColorValueButton.setMessage(partyColorLabel());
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

    private static int wrap(int value, int size) { return Math.floorMod(value, Math.max(1, size)); }

    private void shiftName(int delta) {
        nameIndex = wrap(nameIndex + delta, PoliticalData.names(nation, gender).size()); refreshButtons();
    }
    private void shiftSurname(int delta) {
        surnameIndex = wrap(surnameIndex + delta, PoliticalData.surnames(nation, gender).size()); refreshButtons();
    }
    private void shiftIdeology(int delta) {
        ideologyIndex = wrap(ideologyIndex + delta, PoliticalData.ideologies(nation).size());
        if (nation == PoliticalData.Nation.USA) partyColor = ideologyColor();
        setGeneratedParty(); refreshButtons();
    }

    private int ideologyColor() {
        String ideology = PoliticalData.ideologies(nation).get(ideologyIndex);
        return ideology.startsWith("republican") ? 1 : 0;
    }

    private boolean partyColorTaken(int index) {
        // Colours are reserved inside a country only. A previous country's party
        // directory must not block the same colour in the newly selected country.
        if (!ClientEvents.partyDirectory.getString("nation").equals(nation.name())) return false;
        net.minecraft.nbt.ListTag parties = ClientEvents.partyDirectory.getList("parties", 10);
        String ownId = ClientEvents.partyDirectory.getString("playerPartyId");
        for (int i = 0; i < parties.size(); i++) {
            net.minecraft.nbt.CompoundTag party = parties.getCompound(i);
            if (party.getString("id").equals(ownId)) continue;
            if (Math.floorMod(party.getInt("parliamentColor"), ParliamentColors.size()) == index) return true;
        }
        return false;
    }

    private void shiftPartyColor(int direction) {
        if (nation == PoliticalData.Nation.USA) { partyColor = ideologyColor(); refreshButtons(); return; }
        for (int offset = 1; offset <= ParliamentColors.size(); offset++) {
            int candidate = Math.floorMod(partyColor + direction * offset, ParliamentColors.size());
            if (!partyColorTaken(candidate)) { partyColor = candidate; break; }
        }
        refreshButtons();
    }

    private Component partyColorLabel() {
        return Component.translatable("label.elections_mod.party_color", partyColor + 1);
    }
    private void shiftDay(int delta) {
        int max = BirthdayCalendar.daysInMonth(birthdayMonth);
        birthdayDay = 1 + wrap(birthdayDay - 1 + delta, max); refreshButtons();
    }
    private void shiftMonth(int delta) {
        birthdayMonth = 1 + wrap(birthdayMonth - 1 + delta, 12);
        birthdayDay = Math.min(birthdayDay, BirthdayCalendar.daysInMonth(birthdayMonth)); refreshButtons();
    }
    private void shiftPortrait(int delta) {
        if (portraitChoices.isEmpty()) refreshPortraitChoices();
        int current = "player_skin".equals(portraitId) ? portraitChoices.size() : portraitChoices.indexOf(portraitId);
        portraitId = portraitChoices.get(wrap(current + delta, portraitChoices.size()));
        refreshButtons();
    }
    private void cyclePortrait() { shiftPortrait(1); }

    private Component portraitLabel() {
        if ("player_skin".equals(portraitId)) return Component.translatable("button.elections_mod.use_player_skin");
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
    private Component joiningNationLabel(){return Component.translatable("label.elections_mod.joining_country",Component.translatable("nation.elections_mod."+nation.name().toLowerCase(java.util.Locale.ROOT)));}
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
        GameSettingsScreen.CharacterData data = new GameSettingsScreen.CharacterData(nation.name(), gender.name(),
                PoliticalData.names(nation, gender).get(nameIndex), PoliticalData.surnames(nation, gender).get(surnameIndex),
                age, birthdayDay, birthdayMonth, PoliticalData.ideologies(nation).get(ideologyIndex), party,
                governmentSystem, portraitId, Math.max(40, Math.min(650, ClientEvents.parliamentSeats)));
        if(joiningExisting){
            int color=nation==PoliticalData.Nation.USA?(data.ideology().startsWith("republican")?1:0):-1;
            ModNetwork.sendToServer(new ModNetwork.SetupC2SPacket(data.nation(),data.gender(),data.given(),data.family(),data.age(),data.birthdayDay(),data.birthdayMonth(),data.ideology(),data.party(),data.governmentSystem(),data.portrait(),npcsEnabled,aiVotesEnabled,data.parliamentSeats(),7,true,color,false,false,true));
            minecraft.setScreen(null);return;
        }
        minecraft.setScreen(new GameSettingsScreen(this,data,returnToStart,npcsEnabled,aiVotesEnabled,partyColor));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xD90E1722);
        graphics.fill(0, 0, width, 26, 0xF0142230);
        graphics.fill(0, height - 18, width, height, 0xF0142230);
        graphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xAA182633);
        graphics.fill(panelLeft, panelTop, panelRight, panelTop + 3, 0xFF67C6D9);
        graphics.fill(panelLeft, panelBottom - 2, panelRight, panelBottom, 0xFF2E5263);
        graphics.drawCenteredString(font,joiningExisting?Component.translatable("screen.elections_mod.join_character"):Component.translatable("screen.elections_mod.creator"),width/2,panelTop+9,0xFFE8F4F7);
        graphics.drawString(font, Component.translatable("label.elections_mod.identity"), left, contentTop - 16, 0xFF7ECADB, false);
        graphics.drawString(font, Component.translatable("label.elections_mod.campaign"), right, contentTop - 16, 0xFF7ECADB, false);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, Component.translatable("label.elections_mod.age_value", age),
                left + leftWidth / 2, contentTop + rowStep * 2 + (rowHeight - 9) / 2, 0xFFE9F0F3);
        int portraitWidth = Math.min(30, Math.max(12, rowHeight));
        int portraitY = contentTop + rowStep * 4 + Math.max(0, (rowHeight - portraitWidth) / 2);
        int portraitDrawX = right + campaignControlWidth - 18 - portraitWidth - 2;
        graphics.fill(portraitDrawX - 2, portraitY - 2, portraitDrawX + portraitWidth + 2,
                portraitY + portraitWidth + 2, 0xFF101A24);
        drawPortrait(graphics, portraitDrawX, portraitY, portraitWidth, portraitWidth);
        if(!joiningExisting){
            int colorX=right+campaignControlWidth-36,colorY=contentTop+rowStep*6+Math.max(2,(rowHeight-13)/2);
            graphics.fill(colorX,colorY,colorX+13,colorY+13,0xFF0D151D);
            graphics.fill(colorX+2,colorY+2,colorX+11,colorY+11,ParliamentColors.color(partyColor));
        }
    }

    private void drawPortrait(GuiGraphics g, int x, int y, int portraitWidth, int portraitHeight) {
        PortraitTextures.blit(g, portraitId, gender == PoliticalData.Gender.FEMALE,
                x, y, portraitWidth, portraitHeight);
    }

    @Override
    public boolean isPauseScreen() { return true; }

    @Override
    public void onClose() {
        minecraft.setScreen(returnToStart ? new StartMenuScreen() : null);
    }
}
