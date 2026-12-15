package com.blamejared.controlling.api;

import com.blamejared.controlling.api.entries.IKeyEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;

import java.util.function.Predicate;

public enum DisplayMode {
    ALL(_ -> true), NONE(keyEntry -> keyEntry.getKey().isUnbound()), CONFLICTING(keyEntry -> KeyConflicts.hasConflict(keyEntry.getKey(), Minecraft.getInstance().options.keyMappings));
    
    
    private final Predicate<IKeyEntry> predicate;
    
    DisplayMode(Predicate<IKeyEntry> predicate) {
        
        this.predicate = predicate;
    }
    
    public Predicate<KeyBindsList.Entry> getPredicate() {
        
        return entry -> entry instanceof IKeyEntry keyEntry && predicate.test(keyEntry);
    }
}
