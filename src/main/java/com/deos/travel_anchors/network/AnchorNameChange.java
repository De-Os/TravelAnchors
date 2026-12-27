package com.deos.travel_anchors.network;

import com.deos.travel_anchors.TravelAnchors;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record AnchorNameChange(
        String name,
        BlockPos pos
) implements CustomPacketPayload {

    public static final Type<AnchorNameChange> TYPE = new Type<>(TravelAnchors.location("anchor_name_change"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AnchorNameChange> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(128), AnchorNameChange::name,
            BlockPos.STREAM_CODEC, AnchorNameChange::pos,
            AnchorNameChange::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        var anchor = Networking.getEditableAnchor(ctx.player(), this.pos);
        if (anchor != null) {
            anchor.setName(this.name.trim());
        }
    }
}
