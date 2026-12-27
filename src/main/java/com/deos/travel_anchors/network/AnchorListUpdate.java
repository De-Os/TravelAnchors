package com.deos.travel_anchors.network;

import com.deos.travel_anchors.TravelAnchorList;
import com.deos.travel_anchors.TravelAnchors;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AnchorListUpdate(ResourceKey<Level> dimension, TravelAnchorList anchors) implements CustomPacketPayload {
    public static final Type<AnchorListUpdate> TYPE = new Type<>(TravelAnchors.location("anchor_list_update"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AnchorListUpdate> STREAM_CODEC = StreamCodec.composite(
            ResourceKey.streamCodec(Registries.DIMENSION), AnchorListUpdate::dimension,
            ByteBufCodecs.fromCodecWithRegistries(TravelAnchorList.CODEC), AnchorListUpdate::anchors,
            AnchorListUpdate::new
    );

    @Override
    public Type<AnchorListUpdate> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        var level = context.player().level();
        if (level.dimension().equals(this.dimension)) {
            TravelAnchorList.replaceClient(level, this.anchors);
        }
    }
}
