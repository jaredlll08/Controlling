package com.blamejared.controlling.events;

import com.blamejared.controlling.ControllingCommon;
import com.blamejared.controlling.client.ConflictResolutionScreen;
import com.blamejared.controlling.client.NewKeyBindsScreen;
import com.blamejared.controlling.mixin.AccessOptionsSubScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

public class ClientEventHandler {
    
    @SubscribeEvent
    public void openScreen(ScreenEvent.Opening event) {
        
        try {
            if(event.getScreen() instanceof KeyBindsScreen gui
                    && !(event.getScreen() instanceof NewKeyBindsScreen)
                    && !(event.getScreen() instanceof ConflictResolutionScreen)) {
                event.setNewScreen(new NewKeyBindsScreen(((AccessOptionsSubScreen) gui).controlling$getLastScreen(), Minecraft.getInstance().options));
            }
        } catch(Exception e) {
            ControllingCommon.LOG.error("Error while opening Controlling screen!", e);
        }
    }
    
}
