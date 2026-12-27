package com.deos.travel_anchors.block.custom;

import com.deos.travel_anchors.TravelAnchorList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.moddingx.libx.base.tile.BlockEntityBase;

public class TravelAnchorTile extends BlockEntityBase {
    private String name = "";
    private @Nullable BlockState mimic;
    private boolean locked;

    public TravelAnchorTile(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("name", this.name);
        output.putBoolean("is_locked", this.locked);
        if (this.mimic != null) {
            output.store("mimic", BlockState.CODEC, this.mimic);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.name = input.getStringOr("name", "");
        this.locked = input.getBooleanOr("is_locked", false);
        // The old block entity already used the named vanilla block state format.
        this.mimic = input.read("mimic", BlockState.CODEC)
                .filter(state -> !state.is(this.getBlockState().getBlock()))
                .orElse(null);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.updateIndex();
    }

    public @Nullable BlockState getMimic() {
        return this.mimic;
    }

    public void setMimic(@Nullable BlockState mimic) {
        this.mimic = mimic;
        this.updateIndex();
        this.setChanged();
        this.setDispatchable();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
        this.updateIndex();
        this.setChanged();
        this.setDispatchable();
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
        this.setChanged();
        this.setDispatchable();
    }

    private void updateIndex() {
        if (this.level != null && !this.level.isClientSide()) {
            TravelAnchorList.get(this.level).setAnchor(this.level, this.worldPosition, this.name, this.mimic);
        }
    }
}
