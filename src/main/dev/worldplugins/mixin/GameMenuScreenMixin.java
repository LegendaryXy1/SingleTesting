package dev.worldplugins.mixin;

import dev.worldplugins.client.gui.WorldPluginsScreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenMixin {

    @Shadow
    public int width;

    @Shadow
    public int height;

    @Inject(method = "init", at = @At("TAIL"))
    private void worldplugins$addButton(CallbackInfo ci) {

        MinecraftClient client = MinecraftClient.getInstance();

        ButtonWidget button = ButtonWidget.builder(
                Text.literal("WorldPlugins"),

                pressed -> client.setScreen(
                        new WorldPluginsScreen(
                                (GameMenuScreen) (Object) this
                        )
                )

        ).dimensions(
                this.width / 2 - 100,
                this.height - 28,
                200,
                20
        ).build();

        button.active =
                WorldPluginsScreen.canManageCurrentWorld(client);

        ((GameMenuScreen) (Object) this)
                .addDrawableChild(button);
    }
}
