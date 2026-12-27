package com.deos.travel_anchors.block;

import com.deos.travel_anchors.block.custom.TravelAnchorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.moddingx.libx.annotation.registration.RegisterClass;

@RegisterClass(registry = "BLOCK", priority = 1)
public class ModBlocks {

    // LibX injects the registry ID into the properties passed to this constructor call.
    public static final TravelAnchorBlock travelAnchor = new TravelAnchorBlock(
            Properties.of()
                    .dynamicShape()
                    .strength(2f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
    );
}
