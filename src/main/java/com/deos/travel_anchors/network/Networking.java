package com.deos.travel_anchors.network;

import com.deos.travel_anchors.TravelAnchorList;
import com.deos.travel_anchors.TravelAnchors;
import com.deos.travel_anchors.block.custom.TravelAnchorTile;
import com.deos.travel_anchors.gui.TravelAnchorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.Nullable;

public class Networking {
    public static void registerPackets(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(TravelAnchors.MODID).versioned("2");
        registrar.playToClient(AnchorListUpdate.TYPE, AnchorListUpdate.STREAM_CODEC);
        registrar.playToServer(AnchorLock.TYPE, AnchorLock.STREAM_CODEC, AnchorLock::handle);
        registrar.playToServer(AnchorNameChange.TYPE, AnchorNameChange.STREAM_CODEC, AnchorNameChange::handle);
        registrar.playToServer(ClientEventMessage.TYPE, ClientEventMessage.STREAM_CODEC, ClientEventMessage::handle);
    }

    public void sendNameChange(Level level, BlockPos pos, String name) {
        if (level.isClientSide()) {
            ClientPacketDistributor.sendToServer(new AnchorNameChange(name, pos));
        }
    }

    public void sendLock(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            ClientPacketDistributor.sendToServer(new AnchorLock(pos));
        }
    }

    public void updateTravelAnchorList(ServerLevel level, TravelAnchorList list) {
        PacketDistributor.sendToPlayersInDimension(level, new AnchorListUpdate(level.dimension(), list.copyForNetwork()));
    }

    public void updateTravelAnchorList(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            var level = serverPlayer.level();
            PacketDistributor.sendToPlayer(serverPlayer, new AnchorListUpdate(level.dimension(), TravelAnchorList.get(level).copyForNetwork()));
        }
    }

    public void sendClientEventToServer(Level level, String actionType) {
        if (level.isClientSide()) {
            ClientPacketDistributor.sendToServer(new ClientEventMessage(actionType));
        }
    }

    static @Nullable TravelAnchorTile getEditableAnchor(Player player, BlockPos pos) {
        if (player instanceof ServerPlayer serverPlayer
                && player.containerMenu instanceof TravelAnchorMenu menu
                && menu.getPos().equals(pos) && serverPlayer.level().hasChunkAt(pos)
                && menu.stillValid(player)
                && serverPlayer.level().getBlockEntity(pos) instanceof TravelAnchorTile anchor
                && anchor == menu.getBlockEntity() && !anchor.isLocked()) {
            return anchor;
        }
        return null;
    }
}
