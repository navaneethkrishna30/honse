package dev.honse.whistle;

import dev.honse.Config;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

/** Every call from the whistle until the horse stands next to the player. */
public final class Calls {
    private static final int SEARCH_TIME = 200;
    private static final int CLOSE = 6;

    private static final List<Search> SEARCHES = new ArrayList<>();
    private static final Map<UUID, Arrival> ARRIVALS = new HashMap<>();

    /** A horse whose chunk is being loaded. */
    private record Search(ServerPlayer player, Bond bond, ServerLevel level, int until) {}

    public static void init() {
        Herd.init();
        ServerTickEvents.END_SERVER_TICK.register(Calls::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ARRIVALS.values().forEach(Arrival::abort);
            ARRIVALS.clear();
            SEARCHES.clear();
            Tune.clear();
        });
        // Being halfway in the ground must not hurt it
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !ARRIVALS.containsKey(entity.getUUID()));
    }

    static void call(ServerPlayer player, Bond bond) {
        UUID id = bond.horse();
        ServerLevel level = player.level();
        MinecraftServer server = level.getServer();
        if (ARRIVALS.containsKey(id) || SEARCHES.stream().anyMatch(search -> search.bond.horse().equals(bond.horse()))) {
            tell(player, "coming", bond);
            return;
        }
        Entity found = level.getEntityInAnyDimension(id);
        if (found instanceof AbstractHorse horse) {
            if (horse.level() == level) {
                begin(player, bond, horse);
            } else {
                tell(player, "other_dimension", bond);
            }
            return;
        }
        GlobalPos seen = Herd.lastSeen(server, id);
        if (seen == null) {
            tell(player, "gone", bond);
        } else if (seen.dimension() != level.dimension()) {
            tell(player, "other_dimension", bond);
        } else if (tooFar(player, Vec3.atCenterOf(seen.pos()))) {
            tell(player, "too_far", bond);
        } else {
            level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(seen.pos()), 1);
            SEARCHES.add(new Search(player, bond, level, server.getTickCount() + SEARCH_TIME));
        }
    }

    private static void begin(ServerPlayer player, Bond bond, AbstractHorse horse) {
        if (horse.hasPassenger(player)) {
            return;
        }
        if (horse.isVehicle()) {
            tell(player, "ridden", bond);
            return;
        }
        if (tooFar(player, horse.position())) {
            tell(player, "too_far", bond);
            return;
        }
        if (horse.distanceTo(player) < CLOSE) {
            horse.standIfPossible();
            Effects.neigh(horse);
            return;
        }
        Vec3 place = Places.find(player, horse, Config.get().nearest, Config.get().farthest);
        if (place == null) {
            place = Places.find(player, horse, 4, 8);
        }
        if (place == null) {
            place = Places.find(player, horse, 1.5F, 4); // small rooms
        }
        if (place == null) {
            tell(player, "no_room", bond);
            return;
        }
        horse.stopRiding();
        if (horse.isLeashed()) {
            horse.dropLeash();
        }
        ARRIVALS.put(horse.getUUID(), new Arrival(player, horse, place));
    }

    private static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        Tune.tick(now);
        for (Search search : List.copyOf(SEARCHES)) {
            if (search.player.isRemoved() || search.player.level() != search.level) {
                SEARCHES.remove(search);
            } else if (search.level.getEntity(search.bond.horse()) instanceof AbstractHorse horse) {
                SEARCHES.remove(search);
                begin(search.player, search.bond, horse);
            } else if (now > search.until) {
                SEARCHES.remove(search);
                tell(search.player, "gone", search.bond);
            }
        }
        ARRIVALS.values().removeIf(Arrival::tick);
        if (now % 600 == 0) {
            Herd.refresh(server);
        }
    }

    private static boolean tooFar(ServerPlayer player, Vec3 horse) {
        int limit = Config.get().maxDistance;
        return limit > 0 && player.position().distanceTo(horse) > limit;
    }

    private static void tell(ServerPlayer player, String message, Bond bond) {
        player.sendOverlayMessage(Component.translatable("message.honse." + message, bond.name()));
    }

    private Calls() {}
}
