package dev.honse.whistle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Finds ground near the player that a horse fits on and can walk from. */
final class Places {
    /** Tries in front of the player first, so that the player sees it come out, then all around. */
    static @Nullable Vec3 find(ServerPlayer player, AbstractHorse horse, float nearest, float farthest) {
        ServerLevel level = player.level();
        RandomSource random = level.getRandom();
        AbstractHorse scout = scout(horse);
        int paths = 0;
        for (int attempt = 0; attempt < 90 && paths < 10; attempt++) {
            float spread = attempt < 45 ? 40 : 180;
            float angle = (player.getYRot() + (random.nextFloat() * 2 - 1) * spread) * Mth.DEG_TO_RAD;
            double distance = nearest + random.nextFloat() * (farthest - nearest);
            Vec3 ground = ground(level, horse, player.getX() - Mth.sin(angle) * distance, player.getY(), player.getZ() + Mth.cos(angle) * distance);
            if (ground != null) {
                paths++;
                if (canWalk(scout, ground, player)) {
                    return ground;
                }
            }
        }
        return null;
    }

    static @Nullable Vec3 ground(ServerLevel level, AbstractHorse horse, double x, double y, double z) {
        for (int offset : new int[]{0, 1, -1, 2, -2, 3, -3, 4, -4, 5, -5, 6, -6}) {
            BlockPos feet = BlockPos.containing(x, y + 0.01 + offset, z);
            BlockState floor = level.getBlockState(feet.below());
            Vec3 place = new Vec3(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
            if (floor.isFaceSturdy(level, feet.below(), Direction.UP) && !floor.is(Blocks.MAGMA_BLOCK) && !floor.is(BlockTags.CAMPFIRES)
                    && level.getBlockState(feet).getFluidState().isEmpty() && !level.getBlockState(feet).is(BlockTags.FIRE)
                    && level.noCollision(horse, horse.getDimensions(horse.getPose()).makeBoundingBox(place))) {
                return place;
            }
        }
        return null;
    }

    /**
     * Path finding starts where a horse is. Moving the real one around for that told players about places it never was,
     * and they saw it jump around or not at all. This stand-in never enters the world.
     */
    private static @Nullable AbstractHorse scout(AbstractHorse horse) {
        if (!(horse.getType().create(horse.level(), EntitySpawnReason.COMMAND) instanceof AbstractHorse scout)) {
            return null;
        }
        scout.setAge(horse.getAge());
        scout.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(horse.getAttributeValue(Attributes.JUMP_STRENGTH));
        scout.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(horse.getAttributeValue(Attributes.STEP_HEIGHT));
        scout.setOnGround(true);
        return scout;
    }

    private static boolean canWalk(@Nullable AbstractHorse scout, Vec3 from, ServerPlayer player) {
        if (scout == null) {
            return true;
        }
        scout.setPos(from);
        Path path = RunToPlayer.findPath(scout, player);
        return path != null && path.canReach();
    }

    private Places() {}
}
