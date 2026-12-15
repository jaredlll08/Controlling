package com.blamejared.controlling.client;

import com.blamejared.controlling.ControllingConstants;
import com.blamejared.controlling.api.KeyConflicts;
import com.blamejared.controlling.api.entries.IKeyEntry;
import com.blamejared.controlling.api.events.IKeyEntryListenersEvent;
import com.blamejared.controlling.api.events.IKeyEntryMouseClickedEvent;
import com.blamejared.controlling.api.events.IKeyEntryMouseReleasedEvent;
import com.blamejared.controlling.platform.Services;
import com.google.common.collect.ImmutableList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.function.UnaryOperator;

public class ConflictResolutionList extends KeyBindsList {

    private final ConflictResolutionScreen controlsScreen;
    private final Minecraft mc;

    public ConflictResolutionList(ConflictResolutionScreen controlsScreen, Minecraft mc) {

        super(controlsScreen, mc);
        this.controlsScreen = controlsScreen;
        this.mc = mc;
        rebuildEntries();
    }

    @Override
    public void resetMappingAndUpdateButtons() {

        KeyMapping.resetMapping();
        rebuildEntries();
        this.controlsScreen.updateResetAllButton();
    }

    private void rebuildEntries() {

        this.setFocused(null);
        this.clearEntries();
        List<KeyConflicts.Group> groups = KeyConflicts.groups(this.mc.options.keyMappings);
        if(groups.isEmpty()) {
            this.addEntry(new EmptyEntry(), 64);
            this.refreshScrollAmount();
            return;
        }
        for(KeyConflicts.Group group : groups) {
            GroupHeaderEntry header = new GroupHeaderEntry(group);
            this.addEntry(header, header.preferredHeight());
            for(KeyMapping mapping : group.mappings()) {
                this.addEntry(new KeyEntry(mapping, Component.translatable(mapping.getName())));
            }
        }
        this.refreshScrollAmount();
    }

    public class GroupHeaderEntry extends Entry {

        private final FocusableTextWidget label;

        public GroupHeaderEntry(KeyConflicts.Group group) {

            Component message = Component.translatable("options.conflictResolution.group", group.keyLabel(),
                            group.mappings().size())
                    .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
            this.label = FocusableTextWidget.builder(message, ConflictResolutionList.this.mc.font)
                    .maxWidth(Math.max(40, ConflictResolutionList.this.getRowWidth() - 8))
                    .alwaysShowBorder(false)
                    .backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS)
                    .build();
        }

        public int preferredHeight() {

            return Math.max(22, this.label.getHeight() + 4);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {

            int x = ConflictResolutionList.this.getRowLeft() + 4;
            int y = this.getContentY() + (this.getContentHeight() - this.label.getHeight()) / 2;
            this.label.setPosition(x, y);
            this.label.extractRenderState(graphics);
        }

        @Override
        public List<? extends GuiEventListener> children() {

            return List.of(this.label);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {

            return List.of(this.label);
        }

        @Override
        public void refreshEntry() {

        }
    }

    public class EmptyEntry extends Entry {

        private final FocusableTextWidget message;

        public EmptyEntry() {

            Component hint = ControllingConstants.COMPONENT_OPTIONS_CONFLICT_RESOLUTION_EMPTY_HINT.copy()
                    .withStyle(ChatFormatting.GRAY);
            Component text = ControllingConstants.COMPONENT_OPTIONS_CONFLICT_RESOLUTION_EMPTY.copy()
                    .withStyle(ChatFormatting.BOLD)
                    .append(CommonComponents.NEW_LINE)
                    .append(hint);
            this.message = FocusableTextWidget.builder(text, ConflictResolutionList.this.mc.font)
                    .maxWidth(Math.max(80, ConflictResolutionList.this.getRowWidth() - 16))
                    .alwaysShowBorder(false)
                    .backgroundFill(FocusableTextWidget.BackgroundFill.NEVER)
                    .build();
            this.message.active = false;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {

            int x = ConflictResolutionList.this.getRowLeft()
                    + (ConflictResolutionList.this.getRowWidth() - this.message.getWidth()) / 2;
            int y = ConflictResolutionList.this.getY()
                    + Math.max(8, (ConflictResolutionList.this.getHeight() - this.message.getHeight()) / 2);
            this.message.setPosition(x, y);
            this.message.extractRenderState(graphics);
        }

        @Override
        public List<? extends GuiEventListener> children() {

            return List.of(this.message);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {

            return List.of(this.message);
        }

        @Override
        public void refreshEntry() {

        }
    }

    public class KeyEntry extends Entry implements IKeyEntry {

        private final KeyMapping key;
        private final Component name;
        private final Component categoryName;
        private final Button btnChangeKeyBinding;
        private final Button btnResetKeyBinding;
        private boolean hasCollision;

        public KeyEntry(KeyMapping key, Component name) {

            this.key = key;
            this.name = name;
            this.categoryName = key.getCategory().label();
            this.btnChangeKeyBinding = Button.builder(name, _ -> {
                        ConflictResolutionList.this.controlsScreen.selectedKey = key;
                        ConflictResolutionList.this.refreshEntries();
                    })
                    .bounds(0, 0, 75, 20)
                    .createNarration(supp -> key.isUnbound()
                            ? Component.translatable("narrator.controls.unbound", name)
                            : Component.translatable("narrator.controls.bound", name, supp.get()))
                    .build();
            this.btnResetKeyBinding = Button.builder(ControllingConstants.COMPONENT_CONTROLS_RESET, _ -> {
                        Services.PLATFORM.setToDefault(ConflictResolutionList.this.mc.options, key);
                        ConflictResolutionList.this.resetMappingAndUpdateButtons();
                    })
                    .bounds(0, 0, 50, 20)
                    .createNarration(_ -> Component.translatable("narrator.controls.reset", name))
                    .build();
            refreshEntry();
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {

            Services.EVENT.fireKeyEntryRenderEvent(this, graphics, this.getContentX(), this.getContentY(), getRowLeft(),
                    getRowWidth(), hovered);

            int resetKeyX = ConflictResolutionList.this.scrollBarX() - this.btnResetKeyBinding.getWidth() - 10;
            int top = this.getContentY() - 2;
            this.btnResetKeyBinding.setPosition(resetKeyX, top);
            this.btnResetKeyBinding.extractRenderState(graphics);

            int changeKeyX = resetKeyX - 5 - this.btnChangeKeyBinding.getWidth();
            this.btnChangeKeyBinding.setPosition(changeKeyX, top);
            this.btnChangeKeyBinding.extractRenderState(graphics);

            Component label = Component.empty()
                    .append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY))
                    .append(this.categoryName.copy().withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(this.name.copy().withStyle(ChatFormatting.WHITE));
            int maxLabelWidth = Math.max(1, changeKeyX - 8 - this.getContentX());
            FormattedCharSequence renderedLabel = ConflictResolutionList.this.mc.font.width(label) > maxLabelWidth
                    ? ComponentRenderUtils.clipText(label, ConflictResolutionList.this.mc.font, maxLabelWidth)
                    : label.getVisualOrderText();
            graphics.text(ConflictResolutionList.this.mc.font, renderedLabel, this.getContentX(),
                    this.getContentYMiddle() - 9 / 2, CommonColors.WHITE);

            if(this.hasCollision) {
                int markerWidth = 3;
                int minX = changeKeyX - 6;
                graphics.fill(minX, this.getContentY() - 1, minX + markerWidth, this.getContentBottom(),
                        CommonColors.YELLOW);
            }
        }

        @Override
        public List<GuiEventListener> children() {

            return Services.EVENT.fireKeyEntryListenersEvent(this)
                    .map(IKeyEntryListenersEvent::listeners, UnaryOperator.identity());
        }

        @Override
        public List<? extends NarratableEntry> narratables() {

            return ImmutableList.of(this.btnChangeKeyBinding, this.btnResetKeyBinding);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {

            if(Services.EVENT.fireKeyEntryMouseClickedEvent(this, event, doubleClick)
                    .map(IKeyEntryMouseClickedEvent::handled, UnaryOperator.identity())) {
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }

        @Override
        public boolean mouseReleased(MouseButtonEvent event) {

            if(Services.EVENT.fireKeyEntryMouseReleasedEvent(this, event)
                    .map(IKeyEntryMouseReleasedEvent::handled, UnaryOperator.identity())) {
                return true;
            }
            return super.mouseReleased(event);
        }

        @Override
        public Component categoryName() {

            return this.categoryName;
        }

        @Override
        public KeyMapping getKey() {

            return this.key;
        }

        @Override
        public Component getName() {

            return this.name;
        }

        @Override
        public Button getBtnResetKeyBinding() {

            return this.btnResetKeyBinding;
        }

        @Override
        public Button getBtnChangeKeyBinding() {

            return this.btnChangeKeyBinding;
        }

        @Override
        public void refreshEntry() {

            this.btnResetKeyBinding.active = !this.key.isDefault();
            List<KeyMapping> conflicts = KeyConflicts.conflictsFor(this.key,
                    ConflictResolutionList.this.mc.options.keyMappings);
            this.hasCollision = !conflicts.isEmpty();
            MutableComponent tooltip = this.categoryName.copy();
            if(this.hasCollision) {
                MutableComponent duplicates = Component.empty();
                for(int i = 0; i < conflicts.size(); i++) {
                    if(i > 0) {
                        duplicates.append(", ");
                    }
                    duplicates.append(Services.PLATFORM.getKeyName(conflicts.get(i)));
                }
                tooltip.append(CommonComponents.NEW_LINE);
                tooltip.append(Component.translatable("controls.keybinds.duplicateKeybinds", duplicates));
            }
            this.btnChangeKeyBinding.setTooltip(Tooltip.create(tooltip));

            MutableComponent message = this.key.getTranslatedKeyMessage().copy();
            if(this.hasCollision) {
                message = Component.literal("[ ")
                        .append(message.copy().withStyle(ChatFormatting.WHITE))
                        .append(" ]")
                        .withStyle(ChatFormatting.YELLOW);
            }
            if(ConflictResolutionList.this.controlsScreen.selectedKey == this.key) {
                message = Component.literal("> ")
                        .append(message.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
                        .append(" <")
                        .withStyle(ChatFormatting.YELLOW);
            }
            this.btnChangeKeyBinding.setMessage(message);
        }
    }
}
