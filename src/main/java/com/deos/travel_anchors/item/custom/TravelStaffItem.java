package com.deos.travel_anchors.item.custom;

import com.deos.travel_anchors.gui.LangHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.NotNull;
import org.moddingx.libx.base.ItemBase;
import org.moddingx.libx.mod.ModX;

import java.util.function.Consumer;

public class TravelStaffItem extends ItemBase {

    public TravelStaffItem(ModX mod, Properties properties) {
        super(mod, properties);

    }

    @Override
    public void appendHoverText(
            @NotNull ItemStack stack,
            @NotNull TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltipComponents,
            @NotNull TooltipFlag tooltipFlag
    ) {
        tooltipComponents.accept(LangHolder.ITEMS_TRAVEL_STAFF_TOOLTIP.getComponent().withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(LangHolder.ITEMS_TRAVEL_STAFF_TOOLTIP_SECONDARY.getComponent().withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
    }

}
