package com.hollowbend.mixin;

import com.hollowbend.client.WarningScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Leaves only "Singleplayer" and "Multiplayer" on the title screen and shows the warning
 * on first launch.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    private static final Set<String> HIDDEN_KEYS = Set.of(
            "menu.options",
            "menu.quit",
            "menu.online",
            "narrator.button.language",
            "narrator.button.accessibility");

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void hollowbend$trimMenu(CallbackInfo ci) {
        List<AbstractWidget> toRemove = new ArrayList<>();
        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget widget
                    && widget.getMessage().getContents() instanceof TranslatableContents contents
                    && HIDDEN_KEYS.contains(contents.getKey())) {
                toRemove.add(widget);
            }
        }
        for (AbstractWidget widget : toRemove) {
            this.removeWidget(widget);
        }
        if (!WarningScreen.isAccepted()) {
            Minecraft.getInstance().setScreen(new WarningScreen());
        }
    }
}
