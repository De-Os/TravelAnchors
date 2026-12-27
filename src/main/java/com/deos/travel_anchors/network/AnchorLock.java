package com.deos.travel_anchors.network;

import com.deos.travel_anchors.TravelAnchors;
import com.deos.travel_anchors.gui.LangHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record AnchorLock(
        BlockPos pos
) implements CustomPacketPayload {

    public static final Type<AnchorLock> TYPE = new Type<>(TravelAnchors.location("anchor_lock"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AnchorLock> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, AnchorLock::pos,
            AnchorLock::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        var anchor = Networking.getEditableAnchor(ctx.player(), this.pos);
        if (anchor != null && !anchor.getName().trim().isEmpty()) {
            anchor.setLocked(true);
            ctx.player().sendOverlayMessage(LangHolder.MESSAGES_ANCHOR_LOCKED.getComponent());
        }
    }
}