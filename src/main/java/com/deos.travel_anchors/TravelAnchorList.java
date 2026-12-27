package com.deos.travel_anchors;

import com.deos.travel_anchors.block.ModBlocks;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Stream;

public class TravelAnchorList extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Codec<Anchor> ANCHOR_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(Anchor::pos),
            Codec.STRING.fieldOf("name").forGetter(Anchor::name),
            BlockState.CODEC.fieldOf("state").forGetter(Anchor::state)
    ).apply(instance, Anchor::new));
    public static final Codec<TravelAnchorList> CODEC = ANCHOR_CODEC.listOf().fieldOf("anchors").codec()
            .xmap(TravelAnchorList::new, TravelAnchorList::snapshot);
    private static final SavedDataType<TravelAnchorList> TYPE = new SavedDataType<>(
            TravelAnchors.location("anchors"), TravelAnchorList::new, CODEC);
    private static final Codec<List<LegacyAnchor>> LEGACY_CODEC = RecordCodecBuilder.<LegacyAnchor>create(instance -> instance.group(
            Codec.INT.fieldOf("x").forGetter(LegacyAnchor::x),
            Codec.INT.fieldOf("y").forGetter(LegacyAnchor::y),
            Codec.INT.fieldOf("z").forGetter(LegacyAnchor::z),
            Codec.STRING.fieldOf("name").forGetter(LegacyAnchor::name)
    ).apply(instance, LegacyAnchor::new)).listOf().fieldOf("anchors").codec();
    private static final Map<Level, TravelAnchorList> CLIENT_LISTS = new WeakHashMap<>();
    private final Map<BlockPos, Anchor> anchors = new HashMap<>();

    private TravelAnchorList() {}

    private TravelAnchorList(List<Anchor> entries) {
        entries.forEach(anchor -> this.anchors.put(anchor.pos(), anchor));
    }

    public static TravelAnchorList get(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return CLIENT_LISTS.computeIfAbsent(level, ignored -> new TravelAnchorList());
        }
        var storage = serverLevel.getDataStorage();
        TravelAnchorList loaded = storage.get(TYPE);
        if (loaded != null) {
            return loaded;
        }
        Path root = serverLevel.getServer().getWorldPath(LevelResource.ROOT);
        Path data = DimensionType.getStorageFolder(level.dimension(), root).resolve("data");
        Path current = TYPE.id().withSuffix(".dat").resolveAgainst(data);
        if (Files.exists(current)) {
            throw new IllegalStateException("Unreadable Travel Anchors index; refusing to overwrite " + current);
        }
        Path oldDimension = switch (level.dimension().identifier().toString()) {
            case "minecraft:overworld" -> root;
            case "minecraft:the_nether" -> root.resolve("DIM-1");
            case "minecraft:the_end" -> root.resolve("DIM1");
            default -> DimensionType.getStorageFolder(level.dimension(), root);
        };
        Path legacy = oldDimension.resolve("data/travelanchors.dat");
        if (!Files.exists(legacy)) {
            legacy = data.resolve("travelanchors.dat");
        }
        if (!Files.exists(legacy)) {
            return storage.computeIfAbsent(TYPE);
        }
        TravelAnchorList migrated;
        try {
            var tag = NbtIo.readCompressed(legacy, NbtAccounter.create(64 * 1024 * 1024));
            var entries = LEGACY_CODEC.parse(NbtOps.INSTANCE, tag.get("data")).getOrThrow();
            // Numeric block-state IDs were local to the old registries and may now name a different block.
            // Keep every named destination; the block entities restore their named mimic states on chunk load.
            migrated = new TravelAnchorList(entries.stream().filter(entry -> !entry.name().isEmpty())
                    .map(entry -> new Anchor(new BlockPos(entry.x(), entry.y(), entry.z()), entry.name(),
                            ModBlocks.travelAnchor.defaultBlockState())).toList());
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Unreadable legacy Travel Anchors index; original left intact: " + legacy, e);
        }
        LOGGER.info("Imported {} Travel Anchors destinations from {}; the original is unchanged. "
                + "Legacy mimic states are refreshed when their anchor chunks load.", migrated.anchors.size(), legacy);
        storage.set(TYPE, migrated);
        return migrated;
    }

    public static void replaceClient(Level level, TravelAnchorList list) {
        if (level.isClientSide()) {
            CLIENT_LISTS.put(level, list);
        }
    }

    public void setAnchor(Level level, BlockPos pos, @Nullable String name, @Nullable BlockState state) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos immutablePos = pos.immutable();
            boolean changed;
            if (name == null || name.trim().isEmpty()) {
                changed = this.anchors.remove(immutablePos) != null;
            } else {
                var anchor = new Anchor(immutablePos, name, state == null ? ModBlocks.travelAnchor.defaultBlockState() : state);
                changed = !anchor.equals(this.anchors.put(immutablePos, anchor));
            }
            if (changed) {
                this.setDirty();
                TravelAnchors.getNetwork().updateTravelAnchorList(serverLevel, this);
            }
        }
    }

    public TravelAnchorList copyForNetwork() {
        return new TravelAnchorList(this.snapshot());
    }

    public List<Anchor> snapshot() {
        return List.copyOf(this.anchors.values());
    }

    public Stream<Pair<BlockPos, String>> getAnchorsAround(Vec3 pos, double maxDistanceSq) {
        return this.anchors.values().stream()
                .filter(anchor -> anchor.pos().distToCenterSqr(pos) < maxDistanceSq)
                .map(anchor -> Pair.of(anchor.pos(), anchor.name()));
    }

    public record Anchor(BlockPos pos, String name, BlockState state) {}
    private record LegacyAnchor(int x, int y, int z, String name) {}
}
