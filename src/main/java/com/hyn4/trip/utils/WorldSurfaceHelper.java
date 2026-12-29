package com.hyn4.trip.utils;

import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.protocol.BlockMaterial;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import org.joml.Vector3dc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class WorldSurfaceHelper {

    private WorldSurfaceHelper() {
    }

    @Nullable
    public static BlockType getBlockTypeAt(@Nonnull World world, int blockX, int blockY, int blockZ) {
        var chunkStore = world.getChunkStore();
        var sectionRef = chunkStore.getChunkSectionReferenceAtBlock(blockX, blockY, blockZ);
        if (sectionRef == null || !sectionRef.isValid()) {
            return null;
        }
        var blockSection = chunkStore.getStore().getComponent(sectionRef, BlockSection.getComponentType());
        if (blockSection == null) {
            return null;
        }
        int blockId = blockSection.get(blockX, blockY, blockZ);
        if (blockId == BlockType.EMPTY_ID || blockId == BlockType.UNKNOWN_ID) {
            return null;
        }
        return BlockType.getAssetMap().getAsset(blockId);
    }

    @Nullable
    public static BlockType getGroundBlockUnderPlayer(@Nonnull World world, @Nonnull Vector3dc pos) {
        int blockX = MathUtil.floor(pos.x());
        int blockZ = MathUtil.floor(pos.z());

        BlockType primary = getBlockTypeAt(world, blockX, MathUtil.floor(pos.y() - 0.2), blockZ);
        if (primary != null && primary.getMaterial() != BlockMaterial.Empty) {
            return primary;
        }
        return getBlockTypeAt(world, blockX, MathUtil.floor(pos.y() - 0.65), blockZ);
    }

    public static boolean isSolidWallAhead(@Nonnull World world, @Nonnull Vector3dc pos, double vx, double vz) {
        double speed = Math.hypot(vx, vz);
        if (speed < 1e-4) {
            return false;
        }
        double nx = vx / speed;
        double nz = vz / speed;
        int probeX = MathUtil.floor(pos.x() + nx * 0.65);
        int probeZ = MathUtil.floor(pos.z() + nz * 0.65);

        BlockType shinBlock = getBlockTypeAt(world, probeX, MathUtil.floor(pos.y() + 0.35), probeZ);
        if (shinBlock != null && shinBlock.getMaterial() == BlockMaterial.Solid) {
            return true;
        }
        BlockType torsoBlock = getBlockTypeAt(world, probeX, MathUtil.floor(pos.y() + 1.1), probeZ);
        return torsoBlock != null && torsoBlock.getMaterial() == BlockMaterial.Solid;
    }
}
