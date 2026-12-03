package dev.kusyaka.elections_mod.client;

import dev.kusyaka.elections_mod.data.PoliticalData;
import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

public class CharacterCreatorScreen extends Screen {
    private static final ResourceLocation STEVE_PORTRAIT =
            new ResourceLocation("elections_mod", "textures/gui/portrait_steve.png");
    private static final ResourceLocation ALEX_PORTRAIT =
            new ResourceLocation("elections_mod", "textures/gui/portrait_alex.png");

    private PoliticalData.Nation nation = PoliticalData.Nation.RUSSIA;
    private PoliticalData.Gender gender = PoliticalData.Gender.MALE;
    private int nameIndex;
    private int surnameIndex;
    private int ideologyIndex;
    private int age = 35;
    private String governmentSystem = "presidential_parliamentary";
    private final boolean returnToStart;
    private EditBox partyName;
    private Button nationButton;
    private Button genderButton;
    private Button nameButton;
    private Button surnameButton;
    private Button ideologyButton;
    private String generatedPartyToken = "";
    private String generatedPartyText = "";

    public CharacterCreatorScreen() {
        this(true);
    }

    public CharacterCreatorScreen(boolean returnToStart) {
        super(Component.translatable("screen.elections_mod.creator"));
        this.returnToStart = returnToStart;
    }

    @Override
    protected void init() {
        int left = Math.max(28, width / 2 - 330);
        int right = width / 2 + 5;
        int columnWidth = Math.min(300, width - right - 145);
        nationButton = addRenderableWidget(Button.builder(nationLabel(), b -> {
            nation = nation == PoliticalData.Nation.RUSSIA ? PoliticalData.Nation.USA : PoliticalData.Nation.RUSSIA;
            nameIndex = surnameIndex = ideologyIndex = 0;
            setGeneratedParty();
            refreshButtons();
        }).bounds(left, 99, 300, 25).build());
        genderButton = addRenderableWidget(Button.builder(genderLabel(), b -> {
            gender = gender == PoliticalData.Gender.MALE ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            nameIndex = surnameIndex = 0;
            refreshButtons();
        }).bounds(left, 130, 300, 25).build());
        addRenderableWidget(Button.builder(Component.literal("−"), b -> {
            age = Math.max(18, age - 1);
        }).bounds(left, 164, 34, 24).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            age = Math.min(100, age + 1);
        }).bounds(left + 266, 164, 34, 24).build());
        nameButton = addRenderableWidget(Button.builder(nameLabel(), b -> {
            nameIndex = (nameIndex + 1) % PoliticalData.names(nation, gender).size();
            refreshButtons();
        }).bounds(left, 200, 242, 25).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            nameIndex = new Random().nextInt(PoliticalData.names(nation, gender).size()); refreshButtons();
        }).bounds(left + 248, 200, 52, 25).build());
        surnameButton = addRenderableWidget(Button.builder(surnameLabel(), b -> {
            surnameIndex = (surnameIndex + 1) % PoliticalData.surnames(nation, gender).size();
            refreshButtons();
        }).bounds(left, 231, 242, 25).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            surnameIndex = new Random().nextInt(PoliticalData.surnames(nation, gender).size()); refreshButtons();
        }).bounds(left + 248, 231, 52, 25).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.randomize_all"), b -> {
            Random random = new Random();
            nameIndex = random.nextInt(PoliticalData.names(nation, gender).size());
            surnameIndex = random.nextInt(PoliticalData.surnames(nation, gender).size());
            ideologyIndex = random.nextInt(PoliticalData.ideologies(nation).size());
            setGeneratedParty(); refreshButtons();
        }).bounds(left, 264, 300, 24).build());

        ideologyButton = addRenderableWidget(Button.builder(ideologyLabel(), b -> {
            ideologyIndex = (ideologyIndex + 1) % PoliticalData.ideologies(nation).size();
            setGeneratedParty(); refreshButtons();
        }).bounds(right, 99, columnWidth, 25).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.random_party"), b -> setGeneratedParty())
                .bounds(right, 130, columnWidth, 25).build());
        partyName = new EditBox(font, right, 164, columnWidth, 25, Component.translatable("label.elections_mod.party"));
        partyName.setMaxLength(64);
        partyName.setResponder(value -> {
            if (!value.equals(generatedPartyText)) generatedPartyToken = "";
        });
        setGeneratedParty();
        addRenderableWidget(partyName);
        addRenderableWidget(Button.builder(governmentSystemLabel(), b -> {
            governmentSystem = governmentSystem.equals("presidential_parliamentary")
                    ? "parliamentary_presidential" : "presidential_parliamentary";
            b.setMessage(governmentSystemLabel());
        }).bounds(right, 200, columnWidth, 25).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.confirm"), b -> submit())
                .bounds(width / 2 - 125, height - 47, 250, 28).build());
        refreshButtons();
    }

    private void refreshButtons() {
        if (nationButton != null) nationButton.setMessage(nationLabel());
        if (genderButton != null) genderButton.setMessage(genderLabel());
        if (nameButton != null) nameButton.setMessage(nameLabel());
        if (surnameButton != null) surnameButton.setMessage(surnameLabel());
        if (ideologyButton != null) ideologyButton.setMessage(ideologyLabel());
    }

    private Component nationLabel() {
        return Component.translatable("label.elections_mod.nation", Component.translatable("nation.elections_mod." + nation.name().toLowerCase()));
    }
    private Component genderLabel() {
        return Component.translatable("label.elections_mod.gender", Component.translatable("gender.elections_mod." + gender.name().toLowerCase()));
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
                age, PoliticalData.ideologies(nation).get(ideologyIndex), party, governmentSystem, !returnToStart));
        minecraft.setScreen(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        StartMenuScreen.renderDashboard(graphics);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.creator"), width / 2, 61, 0xFFE8F4F7);
        int panelLeft = 24;
        int panelRight = width - 24;
        int panelTop = 52;
        int panelBottom = height - 31;
        graphics.fill(panelLeft, panelTop, panelRight, panelBottom, 0xAA182633);
        graphics.fill(panelLeft, panelTop, panelRight, panelTop + 3, 0xFF2E5263);
        graphics.drawString(font, Component.translatable("label.elections_mod.identity"), Math.max(28, width / 2 - 330), 78, 0xFF7ECADB, false);
        graphics.drawString(font, Component.translatable("label.elections_mod.campaign"), width / 2 + 5, 78, 0xFF7ECADB, false);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, Component.translatable("label.elections_mod.age_value", age),
                Math.max(28, width / 2 - 330) + 150, 170, 0xFFE9F0F3);
        int portraitX = width - 105;
        int portraitY = 98;
        graphics.fill(portraitX - 4, portraitY - 5, portraitX + 80, portraitY + 150, 0xFF101A24);
        graphics.fill(portraitX - 4, portraitY - 5, portraitX + 80, portraitY - 3, 0xFF67C6D9);
        drawPortrait(graphics, portraitX + 7, portraitY, gender);
        int flagX = Math.max(28, width / 2 - 330) + 12;
        int flagY = 105;
        if (nation == PoliticalData.Nation.RUSSIA) {
            graphics.fill(flagX, flagY, flagX + 16, flagY + 4, 0xFFFFFFFF);
            graphics.fill(flagX, flagY + 4, flagX + 16, flagY + 8, 0xFF2458A6);
            graphics.fill(flagX, flagY + 8, flagX + 16, flagY + 12, 0xFFD52B1E);
        } else {
            graphics.fill(flagX, flagY, flagX + 16, flagY + 12, 0xFFB22234);
            for (int stripe = 0; stripe < 3; stripe++) {
                graphics.fill(flagX, flagY + stripe * 4, flagX + 16, flagY + stripe * 4 + 2, 0xFFFFFFFF);
            }
            graphics.fill(flagX, flagY, flagX + 7, flagY + 7, 0xFF3C3B6E);
        }
    }

    private void drawPortrait(GuiGraphics g, int x, int y, PoliticalData.Gender selectedGender) {
        ResourceLocation portrait = selectedGender == PoliticalData.Gender.MALE ? STEVE_PORTRAIT : ALEX_PORTRAIT;
        g.blit(portrait, x, y, 66, 136, 0, 0, 256, 512, 256, 512);
    }

    @Override
    public boolean isPauseScreen() { return true; }

    @Override
    public void onClose() {
        minecraft.setScreen(returnToStart ? new StartMenuScreen() : null);
    }
}
