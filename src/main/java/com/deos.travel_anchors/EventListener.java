package com.deos.travel_anchors;

import com.deos.travel_anchors.config.Config;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.moddingx.libx.event.InteractBlockEmptyHandEvent;

public class EventListener {
    @SubscribeEvent
    public static void playerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        TravelAnchors.getNetwork().updateTravelAnchorList(event.getEntity());
    }

    @SubscribeEvent
    public static void playerChangeDim(PlayerEvent.PlayerChangedDimensionEvent event) {
        TravelAnchors.getNetwork().updateTravelAnchorList(event.getEntity());
    }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        var player = event.getEntity();
        var level = event.getLevel();
        var hand = event.getHand();
        var stack = event.getItemStack();
        if (stack.isEmpty() || !TeleportHandler.canPlayerTeleport(player, hand)) {
            return;
        }
        boolean teleported;
        if (player.isShiftKeyDown() && TeleportHandler.canItemTeleport(player, hand)) {
            teleported = !player.getCooldowns().isOnCooldown(stack) && TeleportHandler.shortTeleport(level, player, hand);
            if (teleported) {
                player.getCooldowns().addCooldown(stack, Config.short_tp_delay_ticks);
            }
        } else {
            teleported = TeleportHandler.anchorTeleport(level, player, player.blockPosition().below(), hand);
        }
        if (teleported) {
            event.setCanceled(true);
            event.setCancellationResult(level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
    }

    @SubscribeEvent
    public static void emptyBlockClick(InteractBlockEmptyHandEvent event) {
        var player = event.getPlayer();
        if (event.getHand() == InteractionHand.MAIN_HAND && TeleportHandler.canBlockTeleport(player)
                && TeleportHandler.anchorTeleport(event.getLevel(), player, player.blockPosition().below(), event.getHand())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
