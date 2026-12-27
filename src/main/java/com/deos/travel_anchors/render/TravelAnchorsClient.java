package com.deos.travel_anchors.render;

import com.deos.travel_anchors.TeleportHandler;
import com.deos.travel_anchors.TravelAnchors;
import com.deos.travel_anchors.block.ModBlocks;
import com.deos.travel_anchors.block.custom.TravelAnchorRender;
import com.deos.travel_anchors.config.ClientConfig;
import com.deos.travel_anchors.gui.LangHolder;
import com.deos.travel_anchors.gui.TravelAnchorMenuFactory;
import com.deos.travel_anchors.network.AnchorListUpdate;
import com.deos.travel_anchors.network.ClientEventMessage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = TravelAnchors.MODID, value = Dist.CLIENT)
public final class TravelAnchorsClient {
    private TravelAnchorsClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlocks.travelAnchor.getBlockEntityType(), context -> new TravelAnchorRender());
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        TravelAnchorMenuFactory.registerScreen(event);
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(TravelAnchorRenderer.OUTLINE_PIPELINE);
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(AnchorListUpdate.TYPE, AnchorListUpdate::handle);
    }

    @SubscribeEvent
    public static void extractMarkers(ExtractLevelRenderStateEvent event) {
        TravelAnchorRenderer.extract(event);
    }

    @SubscribeEvent
    public static void submitMarkers(SubmitCustomGeometryEvent event) {
        TravelAnchorRenderer.submit(event);
    }

    @SubscribeEvent
    public static void addBlockTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(ModBlocks.travelAnchor.asItem())) {
            event.getToolTip().add(LangHolder.BLOCKS_TRAVEL_ANCHOR_TOOLTIP.getComponent().withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(LangHolder.BLOCKS_TRAVEL_ANCHOR_TOOLTIP_SECONDARY.getComponent().withStyle(ChatFormatting.GRAY));
        }
    }

    @SubscribeEvent
    public static void onEmptyClick(PlayerInteractEvent.RightClickEmpty event) {
        var player = event.getEntity();
        if (event.getHand() == InteractionHand.MAIN_HAND && event.getItemStack().isEmpty()
                && player.getOffhandItem().isEmpty() && TeleportHandler.canBlockTeleport(player)) {
            TravelAnchors.getNetwork().sendClientEventToServer(player.level(), ClientEventMessage.actionTypeEmptyHandInteract);
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || event.getEntity() != player || player.isShiftKeyDown()) {
            return;
        }
        if (ClientConfig.disable_elevation) {
            if (TeleportHandler.canBlockTeleport(player)) {
                TravelAnchors.getNetwork().sendClientEventToServer(player.level(), ClientEventMessage.actionTypeJumpTeleport);
            }
        } else if (TeleportHandler.canElevate(player)) {
            TravelAnchors.getNetwork().sendClientEventToServer(player.level(), ClientEventMessage.actionTypeJump);
        }
    }

    @SubscribeEvent
    public static void onSneak(MovementInputUpdateEvent event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player != null && minecraft.options.keyShift.consumeClick() && !ClientConfig.disable_elevation
                && TeleportHandler.canElevate(player)) {
            TravelAnchors.getNetwork().sendClientEventToServer(player.level(), ClientEventMessage.actionTypeSneak);
        }
    }
}
