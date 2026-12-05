package dev.single_testing.mixin;

import dev.single_testing.client.gui.WorldPluginsScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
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
    @Shadow public int width;
    @Shadow public int height;

    @Shadow
    protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T drawableElement);

    @Inject(method = "init", at = @At("TAIL"))
    private void single_testing$addButton(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        ButtonWidget button = ButtonWidget.builder(Text.literal("SingleTesting"), b ->
                client.setScreen(new WorldPluginsScreen((GameMenuScreen) (Object) this)))
            .dimensions(width / 2 - 100, height - 28, 200, 20)
            .build();
        button.active = WorldPluginsScreen.canManage(client);
        this.addDrawableChild(button);
    }
}
