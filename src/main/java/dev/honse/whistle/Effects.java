package dev.honse.whistle;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Sounds and particles. All of them are vanilla ones that the server sends, so the game versions don't matter. */
final class Effects {
    /** By name, because some of these fields have another type in 26.4. */
    static void sound(ServerLevel level, Vec3 at, String name, SoundSource source, float volume, float pitch) {
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace(name));
        if (sound != null) {
            level.playSound(null, at.x, at.y, at.z, sound, source, volume, pitch);
        }
    }

    private static void send(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double x, double y, double z, double speed) {
        level.sendParticles(particle, true, false, at.x, at.y, at.z, count, x, y, z, speed);
    }

    static void neigh(AbstractHorse horse) {
        String kind = BuiltInRegistries.ENTITY_TYPE.getKey(horse.getType()).getPath();
        sound((ServerLevel) horse.level(), horse.position(), "entity." + kind + ".angry", horse.getSoundSource(), 1.5F, 1);
    }

    static void link(ServerLevel level, AbstractHorse horse) {
        send(level, ParticleTypes.NOTE, horse.position().add(0, horse.getBbHeight() + 0.3, 0), 6, 0.6, 0.3, 0.6, 1);
        send(level, ParticleTypes.HEART, horse.position().add(0, horse.getBbHeight(), 0), 5, 0.5, 0.3, 0.5, 0);
    }

    static void vanish(ServerLevel level, Entity horse) {
        send(level, ParticleTypes.POOF, horse.position().add(0, 0.8, 0), 30, 0.6, 0.6, 0.6, 0.03);
        sound(level, horse.position(), "entity.illusioner.mirror_move", horse.getSoundSource(), 0.8F, 1.2F);
    }

    private static BlockParticleOption floor(ServerLevel level, Vec3 at) {
        BlockState state = level.getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z));
        return new BlockParticleOption(ParticleTypes.BLOCK, state.isAir() ? Blocks.DIRT.defaultBlockState() : state);
    }

    static void dust(ServerLevel level, Vec3 at, int count) {
        send(level, floor(level, at), at.add(0, 0.2, 0), count * 2, 0.8, 0.2, 0.8, 0.2);
        send(level, ParticleTypes.POOF, at.add(0, 0.3, 0), count, 0.8, 0.3, 0.8, 0.04);
    }

    static void hooves(ServerLevel level, AbstractHorse horse) {
        send(level, floor(level, horse.position()), horse.position().add(0, 0.1, 0), 10, 0.4, 0.1, 0.4, 0.15);
        send(level, ParticleTypes.POOF, horse.position().add(0, 0.1, 0), 2, 0.3, 0.05, 0.3, 0.01);
        sound(level, horse.position(), "entity.horse.gallop", horse.getSoundSource(), 0.5F, 0.9F + level.getRandom().nextFloat() * 0.2F);
    }

    static void dig(ServerLevel level, Vec3 at, int count) {
        BlockParticleOption floor = floor(level, at);
        send(level, floor, at.add(0, 0.1, 0), count, 0.6, 0.1, 0.6, 0.3);
        send(level, new BlockParticleOption(ParticleTypes.DUST_PILLAR, floor.getState()), at.add(0, 0.1, 0), count / 6, 0.7, 0, 0.7, 0.4);
    }

    private Effects() {}
}
