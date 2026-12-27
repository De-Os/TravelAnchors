package com.deos.travel_anchors.render;

import com.deos.travel_anchors.TeleportHandler;
import com.deos.travel_anchors.TravelAnchorList;
import com.deos.travel_anchors.TravelAnchors;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class TravelAnchorRenderer {
    private static final ContextKey<List<Marker>> MARKERS = new ContextKey<>(TravelAnchors.location("markers"));
    public static final RenderPipeline OUTLINE_PIPELINE = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withLocation(TravelAnchors.location("pipeline/anchor_outline"))
            .withDepthStencilState(Optional.empty()).build();
    private static final RenderType OUTLINE = RenderType.create("travelanchors_outline",
            RenderSetup.builder(OUTLINE_PIPELINE).createRenderSetup());

    private TravelAnchorRenderer() {}

    public static void extract(ExtractLevelRenderStateEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var level = event.getLevel();
        if (player == null || !TeleportHandler.canPlayerTeleportAnyHand(player)) {
            return;
        }
        var origin = player.blockPosition().below();
        var selected = TeleportHandler.getAnchorToTeleport(level, player, origin);
        double range = TeleportHandler.getMaxDistance(player);
        double rangeSq = range * range;
        var position = player.getPosition(event.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        var markers = new ArrayList<Marker>();
        for (var anchor : TravelAnchorList.get(level).snapshot()) {
            var pos = anchor.pos();
            double distanceSq = pos.distToCenterSqr(position);
            if (pos.equals(origin) || distanceSq > rangeSq || !TeleportHandler.canTeleportTo(level, pos)) {
                continue;
            }
            boolean active = selected != null && pos.equals(selected.getLeft());
            boolean near = distanceSq <= 50 * 50;
            boolean loaded = level.hasChunkAt(pos);
            BlockModelRenderState model = null;
            if (!near || !loaded) {
                model = new BlockModelRenderState();
                minecraft.getBlockModelResolver().update(model, anchor.state(), BlockDisplayContext.create());
            }
            int light = loaded ? LevelRenderer.getLightCoords(level, pos) : LightCoordsUtil.FULL_BRIGHT;
            int color = active ? 0xFFFFAA00 : 0xFFFFFFFF;
            var label = near ? Component.literal(anchor.name()) : null;
            var visualOrder = label == null ? null : label.getVisualOrderText();
            float labelX = label == null ? 0 : -minecraft.font.width(label) / 2f;
            int background = (int) (minecraft.options.getBackgroundOpacity(0.5f) * 255) << 24;
            float labelScale = (float) (Math.max(0.1, Math.sqrt(0.0035 * Math.sqrt(distanceSq)))
                    * Math.sin(Math.toRadians(minecraft.options.fov().get() / 4d)) * (active ? 1.3 : 1));
            float scale = near ? 1 : (float) Math.pow(Math.log(Math.sqrt(distanceSq)) / 2.3, 3);
            float width = distanceSq > 85 * 85 ? 1 : distanceSq > 38 * 38 ? 2 : 3;
            markers.add(new Marker(pos, distanceSq, model, light, scale, width, color, visualOrder, labelX,
                    labelScale, 1.05f + labelScale * minecraft.font.lineHeight, background));
        }
        markers.sort(Comparator.comparingDouble(Marker::distanceSq).reversed());
        event.getRenderState().setRenderData(MARKERS, List.copyOf(markers));
    }

    public static void submit(SubmitCustomGeometryEvent event) {
        var markers = event.getLevelRenderState().getRenderData(MARKERS);
        if (markers == null) {
            return;
        }
        var camera = event.getLevelRenderState().cameraRenderState;
        var poses = event.getPoseStack();
        var nodes = event.getSubmitNodeCollector();
        for (Marker marker : markers) {
            var pos = marker.pos();
            poses.pushPose();
            poses.translate(pos.getX() - camera.pos.x, pos.getY() - camera.pos.y, pos.getZ() - camera.pos.z);
            poses.translate(0.5, 0.5, 0.5);
            poses.scale(marker.scale(), marker.scale(), marker.scale());
            poses.translate(-0.5, -0.5, -0.5);
            if (marker.model() != null) {
                marker.model().submitMultiLayer(poses, nodes, marker.light(), OverlayTexture.NO_OVERLAY, 0);
            }
            nodes.order(1).submitCustomGeometry(poses, OUTLINE, (pose, vertices) -> drawOutline(pose, vertices, marker));
            if (marker.label() != null) {
                poses.translate(0.5, marker.labelHeight(), 0.5);
                poses.mulPose(camera.orientation);
                poses.scale(marker.labelScale(), -marker.labelScale(), marker.labelScale());
                nodes.order(2).submitText(poses, marker.labelX(), 0, marker.label(), false, Font.DisplayMode.SEE_THROUGH,
                        LightCoordsUtil.FULL_BRIGHT, marker.color(), marker.background(), 0);
            }
            poses.popPose();
        }
    }

    private static void drawOutline(PoseStack.Pose pose, VertexConsumer vertices, Marker marker) {
        Shapes.block().forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            float nx = (float) (x2 - x1);
            float ny = (float) (y2 - y1);
            float nz = (float) (z2 - z1);
            vertices.addVertex(pose, (float) x1, (float) y1, (float) z1).setColor(marker.color())
                    .setNormal(pose, nx, ny, nz).setLineWidth(marker.width());
            vertices.addVertex(pose, (float) x2, (float) y2, (float) z2).setColor(marker.color())
                    .setNormal(pose, nx, ny, nz).setLineWidth(marker.width());
        });
    }

    private record Marker(BlockPos pos, double distanceSq, @Nullable BlockModelRenderState model, int light, float scale,
                          float width, int color, @Nullable FormattedCharSequence label, float labelX,
                          float labelScale, float labelHeight, int background) {}
}
