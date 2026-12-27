package com.deos.travel_anchors.gui;

import com.deos.travel_anchors.TravelAnchors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class TravelAnchorScreen extends AbstractContainerScreen<TravelAnchorMenu> {
    private static final Identifier GUI_TEXTURE = TravelAnchors.location("textures/gui/travel_anchor.png");
    private static final int RED = 0xFFFF5555;
    private static final int GRAY = 0xFF404040;
    private EditBox nameField;

    public TravelAnchorScreen(TravelAnchorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        var anchor = this.menu.getBlockEntity();
        boolean editable = anchor != null && !anchor.isLocked();
        this.nameField = new EditBox(this.font, this.leftPos + 16, this.topPos + 20, 100, 16, Component.empty());
        this.nameField.setMaxLength(128);
        this.nameField.setEditable(editable);
        if (anchor != null) {
            this.nameField.setValue(anchor.getName());
        }
        this.addRenderableWidget(this.nameField);

        var save = Button.builder(LangHolder.GUI_BUTTON_SAVE_LABEL.getComponent(), button -> {
            this.sendName();
            TravelAnchors.getNetwork().sendLock(this.menu.getLevel(), this.menu.getPos());
            super.onClose();
        }).bounds(this.leftPos + 121, this.topPos + 18, 44, 20).build();
        save.active = editable && !this.nameField.getValue().trim().isEmpty();
        this.nameField.setResponder(name -> save.active = editable && !name.trim().isEmpty());
        this.addRenderableWidget(save);
    }

    @Override
    protected void setInitialFocus() {
        this.setInitialFocus(this.nameField);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, this.leftPos, this.topPos,
                0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, this.title, (this.imageWidth - this.font.width(this.title)) / 2, 6, GRAY, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 126,
                this.nameField.getValue().trim().isEmpty() ? RED : GRAY, false);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!event.isEscape() && this.nameField.isFocused() && this.nameField.canConsumeInput()
                && (this.minecraft.options.keyInventory.matches(event) || this.minecraft.options.keyDrop.matches(event))) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        this.sendName();
        super.onClose();
    }

    private void sendName() {
        var anchor = this.menu.getBlockEntity();
        if (anchor != null && !anchor.isLocked()) {
            String name = this.nameField.getValue().trim();
            if (!name.equals(anchor.getName())) {
                TravelAnchors.getNetwork().sendNameChange(this.menu.getLevel(), this.menu.getPos(), name);
            }
        }
    }
}
