package com.deos.travel_anchors.block.custom;

import com.deos.travel_anchors.TravelAnchorList;
import com.deos.travel_anchors.TravelAnchors;
import com.deos.travel_anchors.gui.LangHolder;
import com.deos.travel_anchors.gui.TravelAnchorMenu;
import com.deos.travel_anchors.gui.TravelAnchorMenuFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.moddingx.libx.base.tile.MenuBlockBE;
import org.moddingx.libx.menu.type.AdvancedMenuType;

import javax.annotation.Nonnull;

public class TravelAnchorBlock extends MenuBlockBE<TravelAnchorTile, TravelAnchorMenu> {

    private static final VoxelShape SHAPE = Shapes.box(0.01, 0.01, 0.01, 0.99, 0.99, 0.99);

    public TravelAnchorBlock(Properties properties) {
        super(
                TravelAnchors.getInstance(),
                TravelAnchorTile.class,
                AdvancedMenuType.create(new TravelAnchorMenuFactory(), BlockPos.STREAM_CODEC),
                properties
        );
    }

    @Nonnull
    @Override
    public VoxelShape getShape(@Nonnull BlockState state, BlockGetter level, @Nonnull BlockPos pos, @Nonnull CollisionContext context) {
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile instanceof TravelAnchorTile) {
            BlockState mimic = ((TravelAnchorTile) tile).getMimic();
            if (mimic != null) {
                return mimic.getShape(level, pos, context);
            }
        }
        return Shapes.block();
    }

    @Nonnull
    @Override
    protected VoxelShape getOcclusionShape(@Nonnull BlockState state) {
        // 26.1 caches light occlusion on the block state, not on individual block entities.
        return SHAPE;
    }

    @Override
    public @NotNull InteractionResult useWithoutItem(
            @NotNull BlockState state,
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull Player player,
            @NotNull BlockHitResult hit
    ) {
        BlockEntity be = level.getBlockEntity(pos);

        if (be instanceof TravelAnchorTile anchor && anchor.isLocked() && player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                anchor.setLocked(false);
                player.sendOverlayMessage(LangHolder.MESSAGES_ANCHOR_UNLOCKED.getComponent());
            }
            return InteractionResult.SUCCESS;
        }

        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected @NotNull InteractionResult useItemOn(
            @NotNull ItemStack stack,
            @NotNull BlockState state,
            Level level,
            @NotNull BlockPos pos,
            @NotNull Player player,
            @NotNull InteractionHand hand,
            @NotNull BlockHitResult hitResult
    ) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TravelAnchorTile anchor) {
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
                if (!level.isClientSide()) {

                    if (!isValidStateForMimic(blockItem.getBlock(), level, pos)) {
                        player.sendOverlayMessage(LangHolder.MESSAGES_CANT_USE_AS_MIMIC.getComponent());
                        return InteractionResult.SUCCESS;
                    }

                    BlockState mimicState = blockItem.getBlock().getStateForPlacement(
                            new BlockPlaceContext(
                                    player,
                                    hand,
                                    stack,
                                    hitResult
                            )
                    );

                    if (mimicState == null || mimicState.getBlock() == this) {
                        anchor.setMimic(null);
                    } else {
                        anchor.setMimic(mimicState);
                    }
                    level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 1F);
                }
                return InteractionResult.SUCCESS;
            }

            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        } else {
            return InteractionResult.SUCCESS;
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        TravelAnchorList.get(level).setAnchor(level, pos, null, null);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    private boolean isValidStateForMimic(Block block, Level level, BlockPos pos) {
        if (block == this) {
            return true;
        }

        BlockState state = block.defaultBlockState();

        if (state.getRenderShape() != RenderShape.MODEL) {
            return false;
        }

        if (state.getCollisionShape(level, pos).isEmpty()) {
            return false;
        }

        return Block.isShapeFullBlock(state.getShape(level, pos));
    }
}
