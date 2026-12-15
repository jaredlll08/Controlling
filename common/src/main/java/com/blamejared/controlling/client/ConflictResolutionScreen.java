package com.blamejared.controlling.client;

import com.blamejared.controlling.ControllingConstants;
import com.blamejared.controlling.mixin.AccessKeyBindsScreen;
import com.blamejared.controlling.platform.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConflictResolutionScreen extends KeyBindsScreen {

    private static final Component SCREEN_TITLE = Component.translatable("options.conflictResolution");
    private ConflictResolutionList conflictList;

    public ConflictResolutionScreen(Screen lastScreen, Options options) {

        super(lastScreen, options);
        this.layout.setHeaderHeight(54);
        this.layout.setFooterHeight(44);
    }

    @Override
    protected void addTitle() {

        LinearLayout header = this.layout.addToHeader(LinearLayout.vertical().spacing(2),
                settings -> settings.paddingVertical(6));
        header.addChild(new StringWidget(getTitle(), this.font), settings -> settings.alignHorizontallyCenter());
        Component descriptionText = ControllingConstants.COMPONENT_OPTIONS_CONFLICT_RESOLUTION_DESCRIPTION.copy()
                .withStyle(ChatFormatting.GRAY);
        FocusableTextWidget description = FocusableTextWidget.builder(descriptionText, this.font, 0)
                .maxWidth(Math.max(100, Math.min(420, this.width - 16)))
                .alwaysShowBorder(false)
                .backgroundFill(FocusableTextWidget.BackgroundFill.NEVER)
                .build();
        description.active = false;
        header.addChild(description, settings -> settings.alignHorizontallyCenter());
    }

    @Override
    protected void addContents() {

        this.conflictList = new ConflictResolutionList(this, this.minecraft);
        ((AccessKeyBindsScreen) this).controlling$setKeyBindsList(this.conflictList);
        this.layout.addToContents(this.conflictList);
    }

    @Override
    protected void addFooter() {

        this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, _ -> this.onClose()).width(200).build());
    }

    @Override
    public void updateResetAllButton() {

    }

    @Override
    public Component getTitle() {

        return SCREEN_TITLE;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {

        if(this.selectedKey != null) {
            Services.PLATFORM.handleKeyPress(this, this.options, event);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {

        if(Services.PLATFORM.handleKeyReleased(this, this.options, event)) {
            return true;
        }
        return super.keyReleased(event);
    }
}
