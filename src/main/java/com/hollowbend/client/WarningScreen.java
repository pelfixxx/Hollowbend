package com.hollowbend.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Shown once on first launch. There is no way to decline: no close button, Escape is disabled.
 * Acceptance is stored as a file in the config folder; delete it to see the screen again.
 */
public class WarningScreen extends Screen {
    private static final Path FLAG =
            FabricLoader.getInstance().getConfigDir().resolve("hollowbend-warning-accepted");

    public WarningScreen() {
        super(Component.translatable("hollowbend.warning.title"));
    }

    public static boolean isAccepted() {
        return Files.exists(FLAG);
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.translatable("hollowbend.warning.button"),
                        button -> accept())
                .bounds(this.width / 2 - 100, this.height / 2 + 50, 200, 20)
                .build());
    }

    private void accept() {
        try {
            Files.createFile(FLAG);
        } catch (IOException ignored) {
            // If the file cannot be written, the warning simply appears again next launch.
        }
        Minecraft.getInstance().setScreen(new TitleScreen());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int y = this.height / 2 - 60;
        graphics.drawCenteredString(this.font, this.title, cx, y, 0xFFFFFF);
        y += 24;
        graphics.drawCenteredString(this.font, Component.translatable("hollowbend.warning.line1"), cx, y, 0xCCCCCC);
        y += 14;
        graphics.drawCenteredString(this.font, Component.translatable("hollowbend.warning.line2"), cx, y, 0xCCCCCC);
        y += 14;
        graphics.drawCenteredString(this.font, Component.translatable("hollowbend.warning.line3"), cx, y, 0xCCCCCC);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
