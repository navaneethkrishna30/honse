package dev.honse.whistle;

import com.mojang.serialization.Codec;
import dev.honse.Honse;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.jspecify.annotations.Nullable;

/** Where each linked horse was last seen. Without it, a horse in an unloaded chunk could not be found. Saved with the world. */
final class Herd {
    private static final AttachmentType<Map<UUID, GlobalPos>> LAST_SEEN = AttachmentRegistry.createPersistent(
            Honse.id("linked_horses"), Codec.unboundedMap(UUIDUtil.STRING_CODEC, GlobalPos.CODEC));

    static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> update(entity));
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            Entity.RemovalReason reason = entity.getRemovalReason();
            if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
                forget(entity);
            } else if (reason != Entity.RemovalReason.CHANGED_DIMENSION) {
                update(entity);
            }
        });
    }

    static @Nullable GlobalPos lastSeen(MinecraftServer server, UUID horse) {
        return all(server).get(horse);
    }

    static void remember(AbstractHorse horse) {
        save(horse.level().getServer(), horse.getUUID(), GlobalPos.of(horse.level().dimension(), horse.blockPosition()));
    }

    /** Now and then for loaded horses, so a server crash loses little. */
    static void refresh(MinecraftServer server) {
        for (UUID id : all(server).keySet()) {
            Entity horse = server.overworld().getEntityInAnyDimension(id);
            if (horse != null) {
                update(horse);
            }
        }
    }

    private static void update(Entity entity) {
        if (entity instanceof AbstractHorse horse && all(horse.level().getServer()).containsKey(horse.getUUID())) {
            remember(horse);
        }
    }

    private static void forget(Entity entity) {
        if (entity instanceof AbstractHorse horse && all(horse.level().getServer()).containsKey(horse.getUUID())) {
            save(horse.level().getServer(), horse.getUUID(), null);
        }
    }

    private static Map<UUID, GlobalPos> all(MinecraftServer server) {
        // The first worlds load entities before the overworld exists
        return server.overworld() == null ? Map.of() : server.overworld().getAttachedOrElse(LAST_SEEN, Map.of());
    }

    private static void save(MinecraftServer server, UUID horse, @Nullable GlobalPos place) {
        Map<UUID, GlobalPos> old = all(server);
        if (place != null && place.equals(old.get(horse))) {
            return;
        }
        Map<UUID, GlobalPos> changed = new HashMap<>(old);
        if (place == null) {
            changed.remove(horse);
        } else {
            changed.put(horse, place);
        }
        server.overworld().setAttached(LAST_SEEN, Map.copyOf(changed));
    }

    private Herd() {}
}
