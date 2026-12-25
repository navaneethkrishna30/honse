package dev.honse.whistle;

import dev.honse.Honse;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Gallops to the player. It only jumps where walking doesn't get it further: up two blocks, or over a gap. */
final class RunToPlayer extends Goal {
    private static final double ARRIVED = 3.5;
    private static final int TIME_LIMIT = 900;
    private static final float PATH_LENGTH = 48;
    /** What a horse needs to get up two blocks. Weaker ones look for a way around. */
    private static final double STRONG_JUMP = 0.6;
    private static final double LEDGE_JUMP = 0.6;
    private static final double GAP_JUMP = 0.46;
    private static final int GAP_AIR_TIME = 12;

    private final AbstractHorse horse;
    private final ServerPlayer player;
    private int time;
    private int stuck;
    private double best = Double.MAX_VALUE;
    /** Sideways speed of the current jump. */
    private @Nullable Vec3 jump;
    private int jumpTime;
    boolean done;

    RunToPlayer(AbstractHorse horse, ServerPlayer player) {
        this.horse = horse;
        this.player = player;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); // looks where it runs
    }

    /** Vanilla only plans one block up, as far as a horse can step. This also plans what it can jump. */
    static @Nullable Path findPath(AbstractHorse horse, ServerPlayer player) {
        AttributeInstance step = horse.getAttribute(Attributes.STEP_HEIGHT);
        AttributeModifier jump = new AttributeModifier(Honse.id("jump_up"), 1, AttributeModifier.Operation.ADD_VALUE);
        boolean strong = step != null && horse.getAttributeValue(Attributes.JUMP_STRENGTH) >= STRONG_JUMP;
        horse.getNavigation().stop(); // or it hands out its old path again
        horse.getNavigation().setRequiredPathLength(PATH_LENGTH);
        if (strong) {
            step.addOrUpdateTransientModifier(jump);
        }
        try {
            return horse.getNavigation().createPath(player, 2);
        } finally {
            if (strong) {
                step.removeModifier(jump.id());
            }
        }
    }

    @Override
    public boolean canUse() {
        return !this.done;
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        this.horse.getNavigation().stop();
    }

    @Override
    public void tick() {
        ServerLevel level = this.player.level();
        double distance = this.horse.distanceTo(this.player);
        if (distance < ARRIVED && this.jump == null) {
            this.horse.standIfPossible();
            Effects.neigh(this.horse);
            this.done = true;
            return;
        }
        this.time++;
        if (this.jump != null) {
            this.fly();
        } else if (this.horse.onGround() || this.horse.isInWater()) {
            this.gallop(level, distance);
        }
        this.stuck++;
        if (distance < this.best - 1) {
            this.best = distance;
            this.stuck = 0;
        }
        if (this.stuck > 80 || this.time > TIME_LIMIT) {
            this.skipAhead(level);
        }
    }

    private void gallop(ServerLevel level, double distance) {
        if (this.time % 10 == 1 || this.horse.getNavigation().isDone()) {
            Path path = findPath(this.horse, this.player);
            if ((path == null || !path.canReach()) && this.jumpGap(level)) {
                return;
            }
            // Mobs move with the square of their speed. This makes it as fast as when it is ridden.
            double speed = 1 / Math.sqrt(Math.max(0.03, this.horse.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            this.horse.getNavigation().moveTo(path, distance < 6 ? speed * 0.7 : speed);
        }
        if (this.time % 4 == 0) {
            Effects.hooves(level, this.horse);
        }
        this.jumpLedge(level);
    }

    /** A little before the ledge, because vanilla would jump as high as the horse can. */
    private void jumpLedge(ServerLevel level) {
        Path path = this.horse.getNavigation().getPath();
        if (path == null || path.isDone()) {
            return;
        }
        for (int next = path.getNextNodeIndex(); next < Math.min(path.getNodeCount(), path.getNextNodeIndex() + 2); next++) {
            Vec3 ledge = Vec3.atBottomCenterOf(path.getNodePos(next));
            Vec3 way = ledge.subtract(this.horse.position());
            double up = way.y;
            way = way.multiply(1, 0, 1);
            if (up > this.horse.maxUpStep() + 0.05 && up < 2.1 && way.length() < 2.4) {
                this.startJump(level, way.normalize().scale(0.3), LEDGE_JUMP);
                return;
            }
        }
    }

    /** Only when there is no way to walk: a gap of up to four blocks in the direction of the player. */
    private boolean jumpGap(ServerLevel level) {
        Vec3 way = this.player.position().subtract(this.horse.position()).multiply(1, 0, 1).normalize();
        if (this.hasFloor(level, way, 1.2)) {
            return false;
        }
        for (double far = 2.2; far <= 5.7; far += 0.5) {
            if (!level.noCollision(this.horse, this.horse.getBoundingBox().move(way.scale(far)).expandTowards(0, 0.8, 0))) {
                return false;
            }
            if (this.hasFloor(level, way, far) && this.hasFloor(level, way, far + 0.6)) {
                this.startJump(level, way.scale((far + 0.6) / GAP_AIR_TIME), GAP_JUMP);
                return true;
            }
        }
        return false;
    }

    private boolean hasFloor(ServerLevel level, Vec3 way, double far) {
        Vec3 at = this.horse.position().add(way.scale(far));
        BlockPos floor = BlockPos.containing(at.x, at.y - 0.5, at.z);
        return level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP);
    }

    private void startJump(ServerLevel level, Vec3 sideways, double up) {
        this.jump = sideways;
        this.jumpTime = 0;
        this.horse.getNavigation().stop();
        this.horse.setDeltaMovement(sideways.x, up, sideways.z);
        this.horse.needsSync = true;
        Effects.sound(level, this.horse.position(), "entity.horse.jump", this.horse.getSoundSource(), 0.4F, 1);
    }

    /** Keeps going forward in the air, also when the ledge stopped it on the way up. */
    private void fly() {
        if (++this.jumpTime > 3 && this.horse.onGround() || this.jumpTime > 40) {
            this.jump = null;
            return;
        }
        this.horse.setDeltaMovement(this.jump.x, this.horse.getDeltaMovement().y, this.jump.z);
    }

    /** The way got blocked, or the player keeps running away. */
    private void skipAhead(ServerLevel level) {
        for (int turn = 0; turn < 16; turn++) {
            float angle = (this.player.getYRot() + turn * 22.5F) * Mth.DEG_TO_RAD;
            Vec3 place = Places.ground(level, this.horse, this.player.getX() - Mth.sin(angle) * 3, this.player.getY(), this.player.getZ() + Mth.cos(angle) * 3);
            if (place != null) {
                Effects.vanish(level, this.horse);
                this.horse.teleportTo(place.x, place.y, place.z);
                Effects.dust(level, place, 30);
                break;
            }
        }
        Effects.neigh(this.horse);
        this.done = true;
    }
}
