package com.kyfstore.mcversionrenamer.mixin;

import com.kyfstore.mcversionrenamer.gui.MCVersionRenamerScreen;
import com.kyfstore.mcversionrenamer.util.MCVersionRenamerPublicData;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
@Environment(EnvType.CLIENT)
public abstract class PauseScreenMixin extends Screen {

    @Shadow @Final private static Component RETURN_TO_GAME;
    @Shadow @Final private boolean showPauseMenu;

    protected PauseScreenMixin() {
        super(Component.literal("MCVersionRenamer"));
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addCustomButton(CallbackInfo ci) {
        if (!this.showPauseMenu) {
            return;
        }

        Button backButton = null;
        for (GuiEventListener child : this.children()) {
            if (child instanceof Button btn && RETURN_TO_GAME.equals(btn.getMessage())) {
                backButton = btn;
                break;
            }
        }

        if (backButton != null) {
            int x = backButton.getX() + backButton.getWidth() + 5;
            int y = backButton.getY();

            Button button = Button.builder(Component.literal("MCVR"), btn -> {
                Minecraft client = Minecraft.getInstance();
                client.gui.setScreen(new MCVersionRenamerScreen(client.gui.screen()));
            }).bounds(x, y, 50, 20).build();

            button.setVisible(MCVersionRenamerPublicData.customButtonIsVisible);
            this.addRenderableWidget(button);
        }
    }
}
