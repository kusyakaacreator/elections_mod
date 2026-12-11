package dev.kusyaka.elections_mod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import dev.kusyaka.elections_mod.network.ModNetwork;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class StartMenuScreen extends Screen {
    private long openedAt;
    private EditBox parliamentSeatsInput;
    private String seatsError = "";
    private boolean seatsConfirmed;
    private Button startButton;
    private final boolean newLifeMode;

    public StartMenuScreen() { this(false); }

    public StartMenuScreen(boolean newLifeMode) {
        super(Component.translatable("screen.elections_mod.start"));
        this.newLifeMode = newLifeMode;
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        seatsConfirmed = !newLifeMode;
        parliamentSeatsInput = new EditBox(font, width / 2 - 84, height / 2 + 16, 76, 20,
                Component.translatable("button.elections_mod.parliament_seats"));
        parliamentSeatsInput.setMaxLength(3);
        parliamentSeatsInput.setValue(Integer.toString(ClientEvents.parliamentSeats));
        parliamentSeatsInput.setResponder(value -> {
            if (newLifeMode) seatsConfirmed = false;
            if (startButton != null) startButton.active = seatsConfirmed;
            seatsError = "";
        });
        addRenderableWidget(parliamentSeatsInput);
        addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.save_settings"), button -> {
            try {
                int seats = Integer.parseInt(parliamentSeatsInput.getValue());
                if (seats < 40 || seats > 650) throw new NumberFormatException();
                ClientEvents.parliamentSeats = seats;
                if (!newLifeMode && minecraft.player != null) ModNetwork.setParliamentSeats(seats);
                seatsConfirmed = true;
                seatsError = "";
            } catch (NumberFormatException exception) {
                seatsConfirmed = false;
                seatsError = "40–650";
            }
            if (startButton != null) startButton.active = seatsConfirmed;
        }).bounds(width / 2 + 2, height / 2 + 16, 82, 20).build());
        Component startLabel=Component.translatable(newLifeMode?"button.elections_mod.start":"button.elections_mod.create_country");
        startButton=addRenderableWidget(Button.builder(startLabel,button->{
            if(!seatsConfirmed){seatsError=Component.translatable("screen.elections_mod.parliament_seats_required").getString();return;}
            minecraft.setScreen(new CharacterCreatorScreen(!newLifeMode));
        }).bounds(width/2-94,height/2+55,188,26).build());
        startButton.active=seatsConfirmed;
        if(!newLifeMode)addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.join_country"),b->ModNetwork.requestJoinableCountries()).bounds(width/2-94,height/2+87,188,26).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderDashboard(graphics);
        int pulse = (int)(Math.sin((System.currentTimeMillis() - openedAt) / 300.0) * 6);
        graphics.drawCenteredString(font, Component.literal("DIPLOMATECRAFT"), width / 2, height / 2 - 45, 0xFFE8F4F7);
        graphics.drawCenteredString(font, Component.translatable("screen.elections_mod.subtitle"), width / 2, height / 2 - 23, 0xFF70C5D8);
        graphics.drawCenteredString(font, Component.translatable("button.elections_mod.parliament_seats"), width / 2, height / 2 + 3, 0xFFB7C9D2);
        if (!seatsError.isBlank()) graphics.drawCenteredString(font, Component.literal(seatsError), width / 2, height / 2 + 39, 0xFFFF7777);
        else if (newLifeMode && !seatsConfirmed) graphics.drawCenteredString(font,
                Component.translatable("screen.elections_mod.parliament_seats_required"),
                width / 2, height / 2 + 39, 0xFFFFD477);
        graphics.fill(width / 2 - 72, height / 2 + 46, width / 2 + 72, height / 2 + 48, 0xFF4B90A2);
        graphics.fill(width / 2 - 162, height / 2 - 96, width / 2 - 156, height / 2 + 94, 0xFF33495D);
        graphics.fill(width / 2 + 156, height / 2 - 96, width / 2 + 162, height / 2 + 94, 0xFF33495D);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.fill(width / 2 - 82, height / 2 + 54 + pulse, width / 2 + 82, height / 2 + 56 + pulse, 0x6678D3E5);
    }

    static void renderDashboard(GuiGraphics graphics) {
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        graphics.fill(0, 0, w, h, 0xE90E1722);
        graphics.fill(0, 0, w, 44, 0xF0142230);
        graphics.fill(0, h - 26, w, h, 0xF0142230);
        graphics.fill(20, 54, w - 20, h - 38, 0xAA182633);
        graphics.fill(20, 54, w - 20, 56, 0xFF2E5263);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (newLifeMode && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (newLifeMode && minecraft.player != null) { minecraft.setScreen(null); return; }
        if (minecraft.player != null) return;
        super.onClose();
    }
}
