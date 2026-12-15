package com.blamejared.controlling.client;

import com.blamejared.controlling.ControllingConstants;
import com.blamejared.controlling.api.entries.IInputEntry;
import com.blamejared.controlling.mixin.AccessInputConstantsKey;
import com.blamejared.controlling.mixin.AccessKeyMapping;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class FreeKeysList extends CustomList {
    
    private final KeyBindsScreen keyBindsScreen;
    private final Minecraft mc;
    private int maxListLabelWidth;
    
    private final List<KeyMapping> keyBindings;
    
    public FreeKeysList(KeyBindsScreen keyBindsScreen, Minecraft mcIn) {
        
        super(keyBindsScreen, mcIn);
        this.height -= 52;
        this.setY(NewKeyBindsScreen.HEADER_HEIGHT);
        this.keyBindsScreen = keyBindsScreen;
        this.mc = mcIn;
        this.clearEntries();
        this.allEntries = new ArrayList<>();
        this.keyBindings = Arrays.stream(mc.options.keyMappings).collect(Collectors.toList());
        
        recalculate();
    }
    
    @Override
    public int getBottom() {
        
        return this.keyBindsScreen.height - NewKeyBindsScreen.FOOTER_HEIGHT;
    }
    
    @Override
    public int getRight() {
        
        return this.keyBindsScreen.width + 45;
    }
    
    public void recalculate() {
        
        this.clearEntries();
        allEntries.clear();
        
        addEntry(new HeaderEntry(ControllingConstants.COMPONENT_OPTIONS_AVAILABLE_KEYS, this.mc.font));
        AccessInputConstantsKey.controlling$getNAME_MAP()
                .values()
                .stream()
                .filter(input -> !input.getName().startsWith("key.keyboard.world"))
                .filter(Predicate.not(InputConstants.UNKNOWN::equals))
                .sorted(Comparator.comparing(o -> o.getDisplayName().getString()))
                .forEach(input -> {
                    if(keyBindings.stream()
                            .noneMatch(keyBinding -> ((AccessKeyMapping) keyBinding).controlling$getKey()
                                    .equals(input))) {
                        int i = mc.font.width(input.getDisplayName().getString());
                        if(i > this.maxListLabelWidth) {
                            this.maxListLabelWidth = i;
                        }
                        addEntry(new InputEntry(input));
                    }
                });
    }
    
    public class InputEntry extends Entry implements IInputEntry {
        
        private final InputConstants.Key input;
        private final FocusableTextWidget inputText;
        
        public InputEntry(InputConstants.Key input) {
            
            this.input = input;
            this.inputText = FocusableTextWidget.builder(Component.literal(this.input + " - " + input.getValue()), FreeKeysList.this.mc.font)
                    .alwaysShowBorder(false)
                    .backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS)
                    .build();
        }
        
        public InputConstants.Key getInput() {
            
            return input;
        }
        
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            
            int length = mc.font.width(input.getDisplayName().getString());
            
            inputText.setPosition(this.getContentX(), this.getContentYMiddle() - 9 / 2);
            inputText.extractRenderState(graphics);
            graphics.tooltip(FreeKeysList.this.mc.font, List.of(ClientTooltipComponent.create(input.getDisplayName()
                    .getVisualOrderText())), this.getContentX() + this.getContentWidth() - (length) - 10, this.getContentYMiddle() - 9 / 2 + mc.font.lineHeight, DefaultTooltipPositioner.INSTANCE, null, 0);
        }
        
        @Override
        public List<? extends NarratableEntry> narratables() {
            
            return ImmutableList.of(inputText);
        }
        
        @Override
        public List<? extends GuiEventListener> children() {
            
            return ImmutableList.of(inputText);
        }
        
        @Override
        public void refreshEntry() {
        
        }
        
    }
    
    public class HeaderEntry extends Entry {
        
        private final FocusableTextWidget text;
        
        public HeaderEntry(Component component, Font font) {
            
            this.text = FocusableTextWidget.builder(component, font)
                    .alwaysShowBorder(false)
                    .backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS)
                    .build();
        }
        
        public List<? extends NarratableEntry> narratables() {
            
            return List.of(this.text);
        }
        
        @Override
        public List<? extends GuiEventListener> children() {
            
            return List.of(this.text);
        }
        
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            
            this.text.setPosition(FreeKeysList.this.width / 2 - this.text.getWidth() / 2, this.getContentBottom() - 9 - 1);
            this.text.extractRenderState(graphics);
        }
        
        
        @Override
        public void refreshEntry() {
        
        }
        
    }
    
}