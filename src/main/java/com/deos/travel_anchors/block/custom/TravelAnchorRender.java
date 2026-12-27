package com.deos.travel_anchors.block.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class TravelAnchorRender implements BlockEntityRenderer<TravelAnchorTile, TravelAnchorRender.State> {
    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TravelAnchorTile anchor, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(anchor, state, partialTick, cameraPosition, breakProgress);
        var mimic = anchor.getMimic();
        Minecraft.getInstance().getBlockModelResolver().update(state.model,
                mimic == null ? anchor.getBlockState() : mimic, BlockDisplayContext.create());
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector nodes, CameraRenderState camera) {
        // Use the vanilla block-entity rendering path for both models. The resolver selects the cutout or translucent sheet.
        state.model.submit(poses, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
    }

    public static class State extends BlockEntityRenderState {
        private final BlockModelRenderState model = new BlockModelRenderState();
    }
}
