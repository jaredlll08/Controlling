package com.blamejared.controlling.platform;

import com.blamejared.controlling.mixin.AccessKeyBindsScreen;
import com.blamejared.controlling.mixin.AccessKeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public interface IPlatformHelper {
    
    default boolean hasConflictingModifier(KeyMapping keybinding, KeyMapping other) {
        
        return false;
    }
    
    default void setKey(Options options, KeyMapping keybinding, InputConstants.Key key) {
        
        keybinding.setKey(key);
    }
    
    default void setToDefault(Options options, KeyMapping keybinding) {
        
        keybinding.setKey(keybinding.getDefaultKey());
    }
    
    default boolean isKeyCodeModifier(InputConstants.Key key) {
        
        return false;
    }
    
    default Component getKeyName(KeyMapping mapping) {
        
        return Component.translatable(mapping.getName());
    }
    
    default void handleKeyPress(KeyBindsScreen screen, Options options, KeyEvent event) {
        
        if(screen.selectedKey != null) {
            if(event.isEscape()) {
                Services.PLATFORM.setKey(options, screen.selectedKey, InputConstants.UNKNOWN);
            } else {
                Services.PLATFORM.setKey(options, screen.selectedKey, InputConstants.getKey(event));
            }
            if(!Services.PLATFORM.isKeyCodeModifier(((AccessKeyMapping) screen.selectedKey).controlling$getKey())) {
                screen.selectedKey = null;
            }
            screen.lastKeySelection = Util.getMillis();
            ((AccessKeyBindsScreen) screen).controlling$getKeyBindsList().resetMappingAndUpdateButtons();
        }
    }
    
    default boolean handleKeyReleased(KeyBindsScreen screen, Options options, KeyEvent event) {
        
        return false;
    }
    
}
