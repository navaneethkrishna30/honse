package dev.honse.whistle;

import dev.honse.mixin.MobAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.phys.Vec3;

/** One horse on its way: it comes out of the ground, then it runs to the player. */
final class Arrival {
    private final ServerPlayer player;
    private final AbstractHorse horse;
    private final ServerLevel level;
    private final Vec3 place;
    private int time;
    private RunToPlayer run;

    Arrival(ServerPlayer player, AbstractHorse horse, Vec3 place) {
        this.player = player;
        this.horse = horse;
        this.level = player.level();
        this.place = place;
    }

    /** True once it is over. */
    boolean tick() {
        boolean lost = this.horse.isRemoved() || !this.horse.isAlive() || this.horse.level() != this.level;
        if (lost || this.player.isRemoved() || this.player.level() != this.level || this.horse.isVehicle()) {
            this.abort();
            return true;
        }
        if (this.horse.isEating()) {
            this.horse.setEating(false); // it doesn't move while it eats
        }
        if (this.run != null) {
            if (this.run.done) {
                this.abort();
            }
            return this.run.done;
        }
        boolean finished = this.rise();
        this.time++;
        if (finished) {
            // Gravity has pulled it a little into the ground since the last tick
            this.horse.noPhysics = false;
            this.horse.setPos(this.place);
            this.horse.setOnGround(true);
            this.run = new RunToPlayer(this.horse, this.player);
            ((MobAccessor) this.horse).honse$goals().addGoal(0, this.run);
        }
        return false;
    }

    void abort() {
        this.horse.noPhysics = false;
        if (this.run != null) {
            ((MobAccessor) this.horse).honse$goals().removeGoal(this.run);
        } else if (this.horse.getY() < this.place.y && this.horse.position().distanceToSqr(this.place) < 9) {
            this.horse.setPos(this.place); // not left stuck in the ground
        }
    }

    /** Out of the ground, like a warden. */
    private boolean rise() {
        int start = 18, end = 58;
        if (this.time == 0) {
            Effects.vanish(this.level, this.horse);
        }
        if (this.time == 4) {
            Effects.sound(this.level, this.place, "entity.warden.emerge", this.horse.getSoundSource(), 1.2F, 1.5F);
        }
        Effects.dig(this.level, this.place, this.time < start ? 12 : 45);
        // It waits below from the first moment on. Its old chunk may unload any time, and with it the horse.
        float progress = Math.clamp((this.time - start) / (float) (end - start), 0, 1);
        // Two shoves with a pause, as if it had to climb
        float climbed = progress < 0.45F ? Mth.sin(progress / 0.45F * Mth.HALF_PI) * 0.5F : progress < 0.55F ? 0.5F : 0.5F + Mth.sin((progress - 0.55F) / 0.45F * Mth.HALF_PI) * 0.5F;
        this.put((climbed - 1) * (this.horse.getBbHeight() + 0.8));
        if (this.time == end) {
            this.horse.standIfPossible();
            Effects.neigh(this.horse);
            Effects.dust(this.level, this.place, 40);
        }
        return this.time >= end + 18;
    }

    /**
     * Makes players see it as a new horse. Otherwise they first get it at its old place, maybe thousands of blocks away
     * where they have no chunks, and are then told to move it.
     */
    private void introduce() {
        if (this.level.getEntity(this.horse.getId()) == this.horse) {
            this.level.getChunkSource().removeEntity(this.horse);
            this.level.getChunkSource().addEntity(this.horse);
        }
    }

    /** Holds the horse at the place, this much above it, looking at the player. */
    private void put(double above) {
        this.horse.noPhysics = true;
        Vec3 to = this.place.add(0, above, 0);
        float turn = (float) (Mth.atan2(this.player.getZ() - to.z, this.player.getX() - to.x) * Mth.RAD_TO_DEG) - 90;
        this.horse.setYRot(turn);
        this.horse.setYBodyRot(turn);
        this.horse.setYHeadRot(turn);
        if (this.horse.position().distanceToSqr(to) > 64) {
            this.horse.teleportTo(to.x, to.y, to.z);
            this.introduce();
        } else {
            this.horse.setPos(to);
        }
        this.horse.setDeltaMovement(Vec3.ZERO);
        this.horse.resetFallDistance();
    }
}
