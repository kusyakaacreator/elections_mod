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
    private final boolean returnToStart;
    private EditBox partyName;
    private Button nationButton;
    private Button genderButton;
    private Button nameButton;
    private Button surnameButton;
    private Button ideologyButton;

    public CharacterCreatorScreen() {
        this(true);
    }

    public CharacterCreatorScreen(boolean returnToStart) {
        super(Component.translatable("screen.elections_mod.creator"));
        this.returnToStart = returnToStart;
    }

    @Override
    protected void init() {
        int left = width / 2 - 178;
        int right = width / 2 + 15;
        nationButton = addRenderableWidget(Button.builder(nationLabel(), b -> {
            nation = nation == PoliticalData.Nation.RUSSIA ? PoliticalData.Nation.USA : PoliticalData.Nation.RUSSIA;
            nameIndex = surnameIndex = ideologyIndex = 0;
            setGeneratedParty();
            refreshButtons();
        }).bounds(left, 84, 180, 22).build());
        genderButton = addRenderableWidget(Button.builder(genderLabel(), b -> {
            gender = gender == PoliticalData.Gender.MALE ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE;
            nameIndex = surnameIndex = 0;
            refreshButtons();
        }).bounds(left, 112, 180, 22).build());
        nameButton = addRenderableWidget(Button.builder(nameLabel(), b -> {
            nameIndex = (nameIndex + 1) % 25;
            refreshButtons();
        }).bounds(left, 151, 145, 22).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            nameIndex = new Random().nextInt(25); refreshButtons();
        }).bounds(left + 151, 151, 29, 22).build());
        surnameButton = addRenderableWidget(Button.builder(surnameLabel(), b -> {
            surnameIndex = (surnameIndex + 1) % 25;
            refreshButtons();
        }).bounds(left, 179, 145, 22).build());
        addRenderableWidget(Button.builder(Component.literal("↻"), b -> {
            surnameIndex = new Random().nextInt(25); refreshButtons();
        }).bounds(left + 151, 179, 29, 22).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.randomize_all"), b -> {
            Random random = new Random();
            nameIndex = random.nextInt(25); surnameIndex = random.nextInt(25);
            ideologyIndex = random.nextInt(PoliticalData.ideologies(nation).size());
            setGeneratedParty(); refreshButtons();
        }).bounds(left, 207, 180, 20).build());

        ideologyButton = addRenderableWidget(Button.builder(ideologyLabel(), b -> {
            ideologyIndex = (ideologyIndex + 1) % PoliticalData.ideologies(nation).size();
            setGeneratedParty(); refreshButtons();
        }).bounds(right, 84, 195, 22).build());
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.random_party"), b -> setGeneratedParty())
                .bounds(right, 112, 195, 22).build());
        partyName = new EditBox(font, right, 151, 195, 22, Component.translatable("label.elections_mod.party"));
        partyName.setMaxLength(32);
        partyName.setValue(Component.translatable(PoliticalData.randomParty(PoliticalData.ideologies(nation).get(ideologyIndex), new Random())).getString());
        addRenderableWidget(partyName);
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.confirm"), b -> submit())
                .bounds(width / 2 - 100, height - 48, 200, 28).build());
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
    private void setGeneratedParty() {
        String key = PoliticalData.randomParty(PoliticalData.ideologies(nation).get(ideologyIndex), new Random());
        partyName.setValue(Component.translatable(key).getString());
    }
    private void submit() {
        if (partyName.getValue().isBlank()) return;
        ModNetwork.sendToServer(new ModNetwork.SetupC2SPacket(nation.name(), gender.name(),
                PoliticalData.names(nation, gender).get(nameIndex), PoliticalData.surnames(nation, gender).get(surnameIndex),
                PoliticalData.ideologies(nation).get(ideologyIndex), partyName.getValue()));
        minecraft.setScreen(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        StartMenuScreen.renderDashboard(graphics);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.creator"), width / 2, 61, 0xFFE8F4F7);
        graphics.drawString(font, Component.translatable("label.elections_mod.identity"), width / 2 - 178, 70, 0xFF7ECADB, false);
        graphics.drawString(font, Component.translatable("label.elections_mod.campaign"), width / 2 + 15, 70, 0xFF7ECADB, false);
        drawPortrait(graphics, width / 2 + 232, 92, gender);
        graphics.drawString(font, Component.translatable("label.elections_mod.portrait"), width / 2 + 205, 176, 0xFFB7C9D2, false);
        super.render(graphics, mouseX, mouseY, partialTick);
        int flagX = width / 2 - 170;
        int flagY = 90;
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
        g.blit(portrait, x - 5, y - 4, 66, 136, 0, 0, 256, 512, 256, 512);
    }

    @Override
    public boolean isPauseScreen() { return true; }

    @Override
    public void onClose() {
        minecraft.setScreen(returnToStart ? new StartMenuScreen() : null);
    }
}
