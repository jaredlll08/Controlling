package com.blamejared.controlling.mixin;

import com.blamejared.controlling.client.NewKeyBindsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Gui.class)
public class OpenGuiMixin {
    
    @Shadow
    private Screen screen;
    
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true, name = "newScreen")
    private Screen upgradeControlScreen(@Nullable Screen newScreen) {
        // Swap the control options screen with our own instance whenever something tries to open one
        if(newScreen != null && KeyBindsScreen.class.equals(newScreen.getClass())) {
            return new NewKeyBindsScreen(this.screen, Minecraft.getInstance().options);
        }
        return newScreen;
    }
}
